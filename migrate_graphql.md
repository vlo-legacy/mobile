# 🚀 Comprehensive Migration Plan: Retrofit/OkHttp3 RESTful API → Apollo GraphQL

## 📋 Table of Contents
1. [Current Architecture Analysis](#current-architecture-analysis)
2. [Migration Strategy](#migration-strategy)
3. [Phase 1: Setup & Configuration](#phase-1-setup--configuration)
4. [Phase 2: Core Infrastructure](#phase-2-core-infrastructure)
5. [Phase 3: API Migration](#phase-3-api-migration)
6. [Phase 4: Testing & Validation](#phase-4-testing--validation)
7. [Phase 5: Cleanup & Optimization](#phase-5-cleanup--optimization)
8. [Risk Mitigation](#risk-mitigation)
9. [Timeline & Effort Estimation](#timeline--effort-estimation)

---

## 📊 Current Architecture Analysis

### Network Layer Components
| Component | Current Implementation | File Location |
|-----------|----------------------|---------------|
| HTTP Client | OkHttp3 4.12.0 | `core/network/di/NetworkModule.kt:40-58` |
| API Client | Retrofit 3.0.0 | `core/network/di/NetworkModule.kt:63-74` |
| Serialization | Gson 2.13.1 | `core/network/di/NetworkModule.kt:27-30` |
| Call Adapter | Custom `CallAdapterFactory` | `core/network/CallAdapterFactory.kt` |
| Error Handling | Custom exceptions mapped from HTTP codes | `core/network/CallAdapterFactory.kt:143-190` |

### API Interfaces (6 total)
- **UserApi** (45 endpoints) - Authentication, profile, settings
- **SearchApi** (22 endpoints) - Search operations, contacts
- **CallApi** - Call-related operations
- **QuoteApi** - Quote management
- **BankReportApi** - Bank account reporting
- **ContactVloApi** - VLO contact management

### Interceptors
1. **AuthInterceptor** (`core/network/api/AuthInterceptor.kt:17-31`)
   - Adds `Authorization: Bearer {token}` header
   - Retrieves token from `UserSettingLocalRepository`

2. **UnauthorizedInterceptor** (`core/network/api/UnauthorizedInterceptor.kt:20-40`)
   - Handles 401 responses
   - Clears session token
   - Notifies `SessionManager` for token expiration

3. **HttpLoggingInterceptor** (`core/network/di/NetworkModule.kt:44-50`)
   - Logs request/response in DEBUG mode

### Resource Wrapper Pattern
```kotlin
sealed class Resource<out T> {
    data object Idle : Resource<Nothing>()
    data class Loading<T>(val data: T? = null) : Resource<T>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val error: CustomException) : Resource<T>()
}
```
Located at: `core/model/src/main/java/com/f19/model/common/Resource.kt`

---

## 🎯 Migration Strategy

### Guiding Principles
1. **Backward Compatibility**: Run GraphQL alongside REST during transition
2. **Minimal Disruption**: No changes to Repository interfaces or ViewModels
3. **Incremental Migration**: One API module at a time
4. **Type Safety**: Leverage Apollo's code generation
5. **Maintain Architecture**: Preserve Clean Architecture, MVVM, Repository pattern

### Migration Approach: **Strangler Fig Pattern**
```
┌─────────────────────────────────────────────┐
│  ViewModels / UseCases (No Changes)         │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│  Repository Interface (No Changes)          │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│  Repository Implementation                   │
│  ┌────────────┐  ┌──────────────┐          │
│  │ REST API   │→ │ GraphQL API  │ (Gradual)│
│  │ (Retrofit) │  │ (Apollo)     │          │
│  └────────────┘  └──────────────┘          │
└─────────────────────────────────────────────┘
```

---

## 📦 Phase 1: Setup & Configuration

### 1.1 Update Dependencies (`core/network/build.gradle.kts`)

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.ksp)
    // ADD THIS:
    id("com.apollographql.apollo3") version "4.1.0"
}

dependencies {
    // Existing dependencies...

    // ADD Apollo GraphQL dependencies:
    implementation("com.apollographql.apollo3:apollo-runtime:4.1.0")
    implementation("com.apollographql.apollo3:apollo-normalized-cache:4.1.0")
    implementation("com.apollographql.apollo3:apollo-adapters:4.1.0")

    // Keep Retrofit for gradual migration
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.squareup.okhttp3)
    implementation(libs.squareup.okhttp3.logging.interceptor)

    // Existing dependencies...
}

// ADD Apollo configuration:
apollo {
    service("vlo") {
        packageName.set("com.f19.network.graphql")

        // GraphQL schema location
        schemaFile.set(file("src/main/graphql/schema.graphqls"))

        // Generate Kotlin models
        generateKotlinModels.set(true)

        // Use semantic naming for operations
        useSemanticNaming.set(true)

        // Generate operation output (for queries/mutations)
        generateOperationOutput.set(true)
    }
}
```

### 1.2 Update Version Catalog (`gradle/libs.versions.toml`)

```toml
[versions]
# ... existing versions ...
apollo = "4.1.0"

[libraries]
# ... existing libraries ...
apollo-runtime = { module = "com.apollographql.apollo3:apollo-runtime", version.ref = "apollo" }
apollo-cache = { module = "com.apollographql.apollo3:apollo-normalized-cache", version.ref = "apollo" }
apollo-adapters = { module = "com.apollographql.apollo3:apollo-adapters", version.ref = "apollo" }

[plugins]
# ... existing plugins ...
apollo = { id = "com.apollographql.apollo3", version.ref = "apollo" }
```

### 1.3 Directory Structure Setup

Create the following directory structure:
```
core/network/src/main/graphql/
├── schema.graphqls                 # GraphQL schema from backend
├── queries/
│   ├── GetUserProfile.graphql
│   ├── SearchPhoneNumbers.graphql
│   └── ...
├── mutations/
│   ├── Login.graphql
│   ├── UpdateProfile.graphql
│   └── ...
└── fragments/
    ├── UserFields.graphql
    ├── ErrorFields.graphql
    └── ...
```

### 1.4 Obtain GraphQL Schema

**Action Required:** Download the GraphQL schema from your backend:

```bash
# Using Apollo CLI (if backend supports introspection)
npx apollo client:download-schema \
  --endpoint=https://api6-vlo.osdev.cloud/graphql \
  --header="Authorization: Bearer YOUR_TOKEN" \
  core/network/src/main/graphql/schema.graphqls

# Or manually request from backend team
```

---

## 🏗️ Phase 2: Core Infrastructure

### 2.1 Create Apollo Client Configuration

**New File:** `core/network/src/main/java/com/f19/network/di/GraphQLModule.kt`

```kotlin
package com.f19.network.di

import com.apollographql.apollo3.ApolloClient
import com.apollographql.apollo3.network.okHttpClient
import com.apollographql.apollo3.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo3.cache.normalized.normalizedCache
import com.f19.network.BuildConfig as NetworkBuildConfig
import com.f19.network.graphql.AuthorizationInterceptor
import com.f19.network.graphql.ErrorLoggingInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GraphQLClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RestClient

@Module
@InstallIn(SingletonComponent::class)
object GraphQLModule {

    @Provides
    @Singleton
    fun provideGraphQLUrl(): String {
        return "${NetworkBuildConfig.BASE_URL}graphql"
    }

    @Provides
    @Singleton
    @GraphQLClient
    fun provideApolloClient(
        @RestClient okHttpClient: OkHttpClient,
        graphQLUrl: String
    ): ApolloClient {
        return ApolloClient.Builder()
            .serverUrl(graphQLUrl)
            .okHttpClient(okHttpClient) // Reuse existing OkHttp client with interceptors
            .normalizedCache(
                normalizedCacheFactory = MemoryCacheFactory(maxSizeBytes = 10 * 1024 * 1024) // 10MB
            )
            .build()
    }
}
```

**Update:** `core/network/src/main/java/com/f19/network/di/NetworkModule.kt`

```kotlin
// Add qualifier to existing OkHttpClient provider:
@Singleton
@Provides
@RestClient  // ADD THIS QUALIFIER
fun provideHttpClient(
    authInterceptor: AuthInterceptor,
    unauthorizedInterceptor: UnauthorizedInterceptor,
): OkHttpClient {
    // ... existing implementation
}

// Add qualifier to Retrofit provider:
@Provides
@Singleton
fun provideRetrofit(
    baseUrl: String,
    @RestClient okHttpClient: OkHttpClient,  // ADD QUALIFIER
    gson: Gson,
): Retrofit {
    // ... existing implementation
}
```

### 2.2 Create GraphQL Error Handling

**New File:** `core/network/src/main/java/com/f19/network/graphql/GraphQLException.kt`

```kotlin
package com.f19.network.graphql

import com.apollographql.apollo3.exception.ApolloException
import com.f19.model.common.CustomException

sealed class GraphQLException : CustomException() {
    data class NetworkError(
        override val message: String,
        val cause: Throwable?
    ) : GraphQLException()

    data class ServerError(
        val code: String?,
        override val message: String,
        val extensions: Map<String, Any?>?
    ) : GraphQLException()

    data class ValidationError(
        val fields: Map<String, String>,
        override val message: String
    ) : GraphQLException()

    data class AuthenticationError(
        override val message: String
    ) : GraphQLException()

    data class UnknownError(
        override val message: String,
        val cause: Throwable?
    ) : GraphQLException()
}

// Extension function to convert Apollo errors to custom exceptions
fun ApolloException.toCustomException(): GraphQLException {
    return when (this) {
        is com.apollographql.apollo3.exception.ApolloNetworkException -> {
            GraphQLException.NetworkError(
                message = "Network error: ${this.message}",
                cause = this
            )
        }
        is com.apollographql.apollo3.exception.ApolloHttpException -> {
            when (statusCode) {
                401 -> GraphQLException.AuthenticationError("Unauthorized")
                else -> GraphQLException.ServerError(
                    code = statusCode.toString(),
                    message = "HTTP $statusCode: ${this.message}",
                    extensions = null
                )
            }
        }
        else -> GraphQLException.UnknownError(
            message = this.message ?: "Unknown error",
            cause = this
        )
    }
}
```

### 2.3 Create GraphQL Response Wrapper

**New File:** `core/network/src/main/java/com/f19/network/graphql/ApolloExtensions.kt`

```kotlin
package com.f19.network.graphql

import com.apollographql.apollo3.ApolloCall
import com.apollographql.apollo3.api.ApolloResponse
import com.apollographql.apollo3.api.Operation
import com.apollographql.apollo3.exception.ApolloException
import com.f19.model.common.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Execute Apollo query/mutation and wrap result in Resource
 */
suspend fun <D : Operation.Data> ApolloCall<D>.executeAsResource(): Resource<D> {
    return try {
        val response = execute()
        response.toResource()
    } catch (e: ApolloException) {
        Resource.error(e.toCustomException())
    } catch (e: Exception) {
        Resource.error(
            GraphQLException.UnknownError(
                message = e.message ?: "Unknown error",
                cause = e
            )
        )
    }
}

/**
 * Convert ApolloResponse to Resource
 */
fun <D : Operation.Data> ApolloResponse<D>.toResource(): Resource<D> {
    return when {
        hasErrors() -> {
            val firstError = errors?.firstOrNull()
            Resource.error(
                GraphQLException.ServerError(
                    code = firstError?.extensions?.get("code")?.toString(),
                    message = firstError?.message ?: "GraphQL error",
                    extensions = firstError?.extensions
                )
            )
        }
        data != null -> Resource.success(data!!)
        else -> Resource.error(
            GraphQLException.UnknownError(
                message = "No data received",
                cause = null
            )
        )
    }
}

/**
 * Convert Apollo Flow to Resource Flow
 */
fun <D : Operation.Data> Flow<ApolloResponse<D>>.toResourceFlow(): Flow<Resource<D>> {
    return this
        .map { response -> response.toResource() }
        .catch { error ->
            val exception = if (error is ApolloException) {
                error.toCustomException()
            } else {
                GraphQLException.UnknownError(
                    message = error.message ?: "Unknown error",
                    cause = error
                )
            }
            emit(Resource.error(exception))
        }
}
```

### 2.4 Create Data Mappers Template

**New File:** `core/network/src/main/java/com/f19/network/graphql/mappers/UserMappers.kt`

```kotlin
package com.f19.network.graphql.mappers

import com.f19.model.response.UserProfileDomainEntity
import com.f19.network.graphql.GetUserProfileQuery

/**
 * Map GraphQL response to domain entity
 */
fun GetUserProfileQuery.Data.toDomainEntity(): UserProfileDomainEntity {
    return UserProfileDomainEntity(
        id = this.userProfile.id,
        firstName = this.userProfile.firstName,
        lastName = this.userProfile.lastName,
        // ... map other fields
    )
}

// Similar mappers for other queries/mutations
```

---

## 🔄 Phase 3: API Migration (Module by Module)

### 3.1 Migration Priority Order

| Priority | API Module | Complexity | Estimated Effort | Reason |
|----------|------------|------------|------------------|--------|
| 1 | QuoteApi | Low | 1-2 days | Simple, few endpoints, good pilot |
| 2 | UserApi (Auth only) | Medium | 2-3 days | Critical path, login/register |
| 3 | SearchApi | High | 4-5 days | Complex queries, pagination |
| 4 | UserApi (Profile) | Medium | 3-4 days | User management operations |
| 5 | CallApi | Medium | 2-3 days | Call-related operations |
| 6 | BankReportApi | Medium | 2-3 days | Bank reporting features |
| 7 | ContactVloApi | Medium | 2-3 days | Contact management |

### 3.2 Example Migration: QuoteApi

#### Step 1: Create GraphQL Operations

**File:** `core/network/src/main/graphql/queries/GetRandomQuote.graphql`
```graphql
query GetRandomQuote {
  randomQuote {
    id
    text
    author
    createdAt
  }
}
```

**File:** `core/network/src/main/graphql/mutations/CreateQuote.graphql`
```graphql
mutation CreateQuote($input: CreateQuoteInput!) {
  createQuote(input: $input) {
    id
    text
    author
    createdAt
  }
}
```

#### Step 2: Build Project (Generate Code)
```bash
./gradlew :core:network:generateApolloSources
```
This generates:
- `GetRandomQuoteQuery.kt`
- `CreateQuoteMutation.kt`

#### Step 3: Create GraphQL API Interface

**New File:** `core/network/src/main/java/com/f19/network/graphql/api/QuoteGraphQLApi.kt`

```kotlin
package com.f19.network.graphql.api

import com.apollographql.apollo3.ApolloClient
import com.f19.model.common.Resource
import com.f19.model.response.QuoteDomainEntity
import com.f19.model.request.CreateQuoteRequest
import com.f19.network.graphql.GetRandomQuoteQuery
import com.f19.network.graphql.CreateQuoteMutation
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.toDomainEntity
import com.f19.network.di.GraphQLClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuoteGraphQLApi @Inject constructor(
    @GraphQLClient private val apolloClient: ApolloClient
) {
    suspend fun getRandomQuote(): Resource<QuoteDomainEntity> {
        return apolloClient
            .query(GetRandomQuoteQuery())
            .executeAsResource()
            .map { it.randomQuote.toDomainEntity() }
    }

    suspend fun createQuote(request: CreateQuoteRequest): Resource<QuoteDomainEntity> {
        return apolloClient
            .mutation(CreateQuoteMutation(
                input = request.toGraphQLInput()
            ))
            .executeAsResource()
            .map { it.createQuote.toDomainEntity() }
    }
}
```

#### Step 4: Update Repository Implementation

**Update:** `core/remote/src/main/java/com/f19/remote/quote/QuoteRepositoryImpl.kt`

```kotlin
class QuoteRepositoryImpl @Inject constructor(
    // OLD: private val quoteApi: QuoteApi,
    // NEW:
    private val quoteGraphQLApi: QuoteGraphQLApi
) : QuoteRepository {

    override suspend fun getRandomQuote(): Resource<QuoteDomainEntity> {
        // OLD: return quoteApi.getRandomQuote().map { it.toDomainEntity() }
        // NEW:
        return quoteGraphQLApi.getRandomQuote()
    }

    override suspend fun createQuote(request: CreateQuoteRequest): Resource<QuoteDomainEntity> {
        // OLD: return quoteApi.createQuote(request).map { it.toDomainEntity() }
        // NEW:
        return quoteGraphQLApi.createQuote(request)
    }
}
```

#### Step 5: Update DI Module

**Update:** `core/remote/src/main/java/com/f19/remote/di/RemoteModule.kt`

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteModule {

    // Keep old binding commented during transition:
    // @Binds
    // abstract fun bindQuoteRepository(impl: QuoteRepositoryRestImpl): QuoteRepository

    // New GraphQL binding:
    @Binds
    abstract fun bindQuoteRepository(impl: QuoteRepositoryGraphQLImpl): QuoteRepository
}
```

### 3.3 Migration Checklist Template

For each API module, complete this checklist:

- [ ] **Define GraphQL Operations**
  - [ ] Write queries in `.graphql` files
  - [ ] Write mutations in `.graphql` files
  - [ ] Define fragments for reusable fields
  - [ ] Run code generation

- [ ] **Create API Interface**
  - [ ] Create `*GraphQLApi.kt` file
  - [ ] Inject ApolloClient
  - [ ] Implement methods using generated operations
  - [ ] Add proper error handling

- [ ] **Create Mappers**
  - [ ] GraphQL response → Domain entity mappers
  - [ ] Request DTO → GraphQL input mappers
  - [ ] Handle nullable fields

- [ ] **Update Repository**
  - [ ] Inject GraphQL API
  - [ ] Replace REST calls with GraphQL calls
  - [ ] Maintain same return types (Resource<T>)
  - [ ] Keep interface unchanged

- [ ] **Test**
  - [ ] Unit tests for mappers
  - [ ] Integration tests for API calls
  - [ ] UI/E2E tests still pass
  - [ ] Error scenarios

- [ ] **Remove REST Code**
  - [ ] Comment out old REST API
  - [ ] Remove after validation period
  - [ ] Update DI bindings

---

## 🧪 Phase 4: Testing & Validation

### 4.1 Unit Testing

**Example:** Test GraphQL mappers

**New File:** `core/network/src/test/java/com/f19/network/graphql/mappers/UserMappersTest.kt`

```kotlin
class UserMappersTest {
    @Test
    fun `test GetUserProfileQuery data maps to UserProfileDomainEntity correctly`() {
        // Given
        val graphQLResponse = GetUserProfileQuery.Data(
            userProfile = GetUserProfileQuery.UserProfile(
                id = "123",
                firstName = "John",
                lastName = "Doe"
            )
        )

        // When
        val domainEntity = graphQLResponse.toDomainEntity()

        // Then
        assertEquals("123", domainEntity.id)
        assertEquals("John", domainEntity.firstName)
        assertEquals("Doe", domainEntity.lastName)
    }
}
```

### 4.2 Integration Testing

**Example:** Test Apollo Client execution

```kotlin
class QuoteGraphQLApiTest {
    private lateinit var apolloClient: ApolloClient
    private lateinit var quoteGraphQLApi: QuoteGraphQLApi

    @Before
    fun setup() {
        // Use MockWebServer for testing
        val mockWebServer = MockWebServer()
        mockWebServer.start()

        apolloClient = ApolloClient.Builder()
            .serverUrl(mockWebServer.url("/graphql"))
            .build()

        quoteGraphQLApi = QuoteGraphQLApi(apolloClient)
    }

    @Test
    fun `getRandomQuote returns success when server responds correctly`() = runTest {
        // Given
        mockWebServer.enqueue(
            MockResponse()
                .setBody("""{"data": {"randomQuote": {"id": "1", "text": "Test", "author": "Author"}}}""")
        )

        // When
        val result = quoteGraphQLApi.getRandomQuote()

        // Then
        assertTrue(result is Resource.Success)
        assertEquals("Test", (result as Resource.Success).data.text)
    }
}
```

### 4.3 Validation Checklist

- [ ] **Functional Testing**
  - [ ] All API calls return expected data
  - [ ] Authentication flow works
  - [ ] Error handling works correctly
  - [ ] Edge cases handled (null fields, empty arrays)

- [ ] **Performance Testing**
  - [ ] Response times comparable to REST
  - [ ] Memory usage acceptable
  - [ ] Cache working correctly
  - [ ] No memory leaks

- [ ] **Error Scenarios**
  - [ ] Network errors handled
  - [ ] 401 triggers SessionManager
  - [ ] GraphQL errors mapped correctly
  - [ ] Validation errors displayed

- [ ] **Regression Testing**
  - [ ] All existing features work
  - [ ] No UI breakage
  - [ ] No crashes
  - [ ] User flows complete

---

## 🧹 Phase 5: Cleanup & Optimization

### 5.1 Remove Retrofit Dependencies

**Update:** `core/network/build.gradle.kts`

```kotlin
dependencies {
    // REMOVE these after full migration:
    // implementation(libs.retrofit)
    // implementation(libs.converter.gson)

    // KEEP OkHttp for Apollo:
    implementation(libs.squareup.okhttp3)
    implementation(libs.squareup.okhttp3.logging.interceptor)

    // GraphQL dependencies:
    implementation(libs.apollo.runtime)
    implementation(libs.apollo.cache)
    implementation(libs.apollo.adapters)

    // Other dependencies...
}
```

### 5.2 Code Cleanup Tasks

- [ ] **Delete REST API Files**
  - [ ] Remove `QuoteApi.kt`, `UserApi.kt`, etc.
  - [ ] Remove `CallAdapterFactory.kt` (no longer needed)
  - [ ] Remove Retrofit-specific response classes

- [ ] **Update Documentation**
  - [ ] Update README with GraphQL setup
  - [ ] Document GraphQL query patterns
  - [ ] Update API documentation
  - [ ] Add GraphQL best practices guide

- [ ] **Optimize Apollo Configuration**
  - [ ] Fine-tune cache size
  - [ ] Configure cache policies per query
  - [ ] Add query batching if supported
  - [ ] Implement cache eviction strategies

- [ ] **Code Review**
  - [ ] Review all GraphQL operations
  - [ ] Check for over-fetching/under-fetching
  - [ ] Optimize query performance
  - [ ] Ensure consistent error handling

### 5.3 Performance Optimization

```kotlin
// Example: Configure cache policies
apolloClient.query(GetUserProfileQuery())
    .fetchPolicy(FetchPolicy.CacheFirst) // Try cache first
    .execute()

// Example: Set custom cache key
apolloClient.query(GetUserProfileQuery())
    .cacheKey(userId)
    .execute()
```

---

## ⚠️ Risk Mitigation

### Identified Risks & Mitigation Strategies

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| **Backend doesn't support GraphQL** | HIGH | LOW | Coordinate with backend team early; implement backend GraphQL layer if needed |
| **Breaking changes to UI** | HIGH | MEDIUM | Keep repository interfaces unchanged; extensive regression testing |
| **Performance degradation** | MEDIUM | LOW | Performance testing; optimize queries; use caching |
| **Authentication issues** | HIGH | MEDIUM | Test auth flow thoroughly; reuse existing interceptors |
| **Data inconsistencies** | MEDIUM | MEDIUM | Validate data mappings; unit test all mappers |
| **Team learning curve** | LOW | HIGH | Training sessions; documentation; code reviews |
| **Incomplete migration** | MEDIUM | LOW | Clear migration tracking; module-by-module approach |

### Rollback Strategy

If critical issues arise:

1. **Module-Level Rollback**
   - Revert repository implementation to REST version
   - Update DI bindings
   - No UI changes needed

2. **Full Rollback**
   - Keep REST dependencies
   - Remove GraphQL module
   - Restore previous state

---

## 📅 Timeline & Effort Estimation

### Detailed Timeline (6-8 weeks)

| Week | Phase | Activities | Deliverables |
|------|-------|-----------|--------------|
| **Week 1** | Setup | • Add dependencies<br>• Obtain GraphQL schema<br>• Setup Apollo config | • Working Apollo client<br>• Code generation working |
| **Week 2** | Infrastructure | • Create error handling<br>• Create wrappers<br>• Setup DI | • GraphQL infrastructure ready<br>• Base mappers created |
| **Week 3** | Pilot Migration | • Migrate QuoteApi<br>• Create templates<br>• Document process | • QuoteApi on GraphQL<br>• Migration guide |
| **Week 4** | Auth Migration | • Migrate UserApi auth endpoints<br>• Test login/register flow | • Authentication on GraphQL |
| **Week 5-6** | Main Migration | • Migrate SearchApi<br>• Migrate remaining UserApi<br>• Migrate CallApi | • 75% APIs migrated |
| **Week 7** | Final Migration | • Migrate BankReportApi<br>• Migrate ContactVloApi<br>• Complete testing | • All APIs on GraphQL |
| **Week 8** | Cleanup | • Remove Retrofit<br>• Code cleanup<br>• Documentation | • Clean codebase<br>• Updated docs |

### Effort Breakdown by Role

| Role | Effort (Person-Days) | Activities |
|------|---------------------|------------|
| **Senior Android Developer** | 25 days | • Architecture decisions<br>• Core infrastructure<br>• Complex migrations<br>• Code review |
| **Android Developer** | 20 days | • API migrations<br>• Mapper creation<br>• Testing<br>• Bug fixes |
| **QA Engineer** | 10 days | • Test planning<br>• Integration testing<br>• Regression testing<br>• Bug verification |
| **Backend Developer** | 5 days | • GraphQL schema review<br>• Query optimization<br>• Support |

**Total Effort:** ~60 person-days (approximately 2-3 months with 1-2 developers)

---

## 📝 Additional Considerations

### GraphQL-Specific Features to Leverage

1. **Subscriptions** (Real-time updates)
   ```graphql
   subscription OnPhoneReportCreated {
     phoneReportCreated {
       id
       phoneNumber
       reportType
     }
   }
   ```

2. **Fragments** (Reusable field selections)
   ```graphql
   fragment UserFields on User {
     id
     firstName
     lastName
     avatar
   }
   ```

3. **Query Batching** (Multiple queries in one request)
   ```kotlin
   val results = apolloClient.batch(
       GetUserProfileQuery(),
       GetBlockSettingQuery()
   ).execute()
   ```

4. **Normalized Cache** (Automatic cache updates)
   - Reduces redundant network calls
   - Automatic UI updates when data changes

### Best Practices

1. **Query Naming Convention**
   - Use verb + noun: `GetUserProfile`, `CreatePhoneReport`, `UpdateBlockSetting`

2. **Error Handling**
   - Always check for both `errors` and `data` in responses
   - Map GraphQL errors to domain-specific exceptions

3. **Caching Strategy**
   - Use `CacheFirst` for user data
   - Use `NetworkOnly` for search/dynamic data
   - Use `CacheAndNetwork` for lists with updates

4. **Performance**
   - Request only needed fields
   - Use fragments to avoid duplication
   - Implement pagination for large lists
   - Monitor query performance

---

## 🎓 Training & Knowledge Transfer

### Recommended Resources

1. **Apollo Android Documentation**
   - https://www.apollographql.com/docs/kotlin/

2. **GraphQL Best Practices**
   - https://graphql.org/learn/best-practices/

3. **Kotlin Coroutines with Apollo**
   - https://www.apollographql.com/docs/kotlin/essentials/coroutines/

### Team Training Plan

1. **Week 1:** GraphQL fundamentals workshop (4 hours)
2. **Week 2:** Apollo Kotlin crash course (4 hours)
3. **Week 3:** Hands-on migration workshop (8 hours)
4. **Ongoing:** Code review sessions and pair programming

---

## ✅ Success Criteria

The migration is considered successful when:

- [ ] All API endpoints migrated to GraphQL
- [ ] No Retrofit dependencies remaining
- [ ] All tests passing (unit, integration, E2E)
- [ ] No performance regression
- [ ] No user-facing bugs reported
- [ ] Code coverage maintained or improved
- [ ] Documentation complete and up-to-date
- [ ] Team comfortable with GraphQL/Apollo

---

## 📞 Support & Resources

### Key Contacts
- **Backend Team:** For GraphQL schema and endpoint questions
- **Android Team Lead:** For architecture decisions
- **DevOps:** For environment configuration

### Useful Commands

```bash
# Generate GraphQL code
./gradlew :core:network:generateApolloSources

# Clean generated code
./gradlew :core:network:cleanGeneratedApolloSources

# Download schema from server
npx apollo client:download-schema \
  --endpoint=https://api6-vlo.osdev.cloud/graphql \
  --header="Authorization: Bearer TOKEN" \
  core/network/src/main/graphql/schema.graphqls
```

---

## 📊 Conclusion

This comprehensive migration plan provides a structured approach to migrate from Retrofit/OkHttp3 RESTful API to Apollo GraphQL while maintaining the existing Clean Architecture and minimizing disruption to the codebase. The key to success is:

1. **Incremental migration** - One module at a time
2. **Backward compatibility** - Run both REST and GraphQL during transition
3. **Thorough testing** - Validate each module before proceeding
4. **Clear documentation** - Keep the team aligned
5. **Continuous communication** - Coordinate with backend team

The estimated timeline is **6-8 weeks** with **1-2 developers**, but this can be adjusted based on:
- Complexity of GraphQL schema
- Backend readiness
- Team's GraphQL experience
- Testing requirements
- Business priorities

Good luck with your migration! 🚀
