# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ===========================================
# SQLCipher Database Encryption
# ===========================================
-keep,includedescriptorclasses class net.sqlcipher.** { *; }
-keep,includedescriptorclasses interface net.sqlcipher.** { *; }
-keep class net.zetetic.database.sqlcipher.** { *; }
-keep,includedescriptorclasses class net.zetetic.database.sqlcipher.** { *; }
-keep,includedescriptorclasses interface net.zetetic.database.sqlcipher.** { *; }

# ===========================================
# Gson Serialization Rules
# ===========================================
# Keep all classes that use @SerializedName annotations
-keep class com.f19.model.** { *; }
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep generic signature of Call, Response (R8 full mode strips signatures from non-kept items).
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class retrofit2.Call

# ===========================================
# Hilt Dependency Injection Rules
# ===========================================
# Keep all Hilt modules and components
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager
-keep class * extends dagger.hilt.android.internal.managers.FragmentComponentManager
-keep class * extends dagger.hilt.android.internal.managers.ActivityComponentManager
-keep class * extends dagger.hilt.android.internal.managers.ServiceComponentManager
-keep class * extends dagger.hilt.android.internal.managers.ApplicationComponentManager

# Keep all @Module classes
-keep @dagger.Module class *
-keep @dagger.hilt.InstallIn class *

# Keep all @Provides methods
-keepclassmembers class * {
    @dagger.Provides <methods>;
}

# Keep all @Inject constructors and fields
-keepclassmembers class * {
    @javax.inject.Inject <fields>;
    @javax.inject.Inject <methods>;
}

# ===========================================
# Room Database Rules
# ===========================================
# Keep all Room entities
-keep @androidx.room.Entity class *
-keep @androidx.room.Database class *
-keep @androidx.room.Dao class *

# Keep all Room database classes and their methods
-keep class com.f19.local.dao.** { *; }
-keep class com.f19.local.model.** { *; }
-keep class com.f19.local.entity.** { *; }

# Keep Room database implementations
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase$Callback

# ===========================================
# Firebase Rules
# ===========================================
# Keep Firebase classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep Firebase Analytics
-keep class com.google.firebase.analytics.** { *; }
-keep class com.google.firebase.crashlytics.** { *; }

# Keep Google Play Services
-keep class com.google.android.play.** { *; }

# ===========================================
# Retrofit and OkHttp Rules
# ===========================================
# Keep Retrofit interfaces and annotations
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep all API interfaces
-keep interface com.f19.network.api.** { *; }

# ===========================================
# Jetpack Compose Rules
# ===========================================
# Keep Compose classes
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.foundation.** { *; }
-keep class androidx.compose.material3.** { *; }

# Keep Compose state and effects
-keep class androidx.compose.runtime.State
-keep class androidx.compose.runtime.MutableState
-keep class androidx.compose.runtime.Composable

# ===========================================
# Navigation Rules
# ===========================================
# Keep Navigation Compose
-keep class androidx.navigation.** { *; }
-keep class androidx.hilt.navigation.** { *; }

# ===========================================
# Coil Image Loading Rules
# ===========================================
-keep class coil.** { *; }
-keep class coil3.** { *; }

# ===========================================
# General Android Rules
# ===========================================
# Keep all Activities, Services, Receivers, and Providers
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.Application

# Keep all ViewModels
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep class * extends androidx.lifecycle.AndroidViewModel { *; }

# Keep all Parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep all Serializable classes
-keep class * implements java.io.Serializable { *; }

# ===========================================
# Kotlin Coroutines Rules
# ===========================================
# Keep coroutines
-keep class kotlinx.coroutines.** { *; }
-keep class kotlin.coroutines.** { *; }

# ===========================================
# Phone Number Library Rules
# ===========================================
-keep class com.google.i18n.phonenumbers.** { *; }

# ===========================================
# Biometric Rules
# ===========================================
-keep class androidx.biometric.** { *; }

# ===========================================
# Work Manager Rules
# ===========================================
-keep class androidx.work.** { *; }

# ===========================================
# AdMob Rules
# ===========================================
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.ads.identifier.** { *; }

# ===========================================
# Splash Screen Rules
# ===========================================
-keep class androidx.core.splashscreen.** { *; }

# ===========================================
# General Rules for Reflection
# ===========================================
# Keep all classes that might be accessed via reflection
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Keep all enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep all native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# ===========================================
# Debugging Rules
# ===========================================
# Uncomment for debugging
# -keepattributes SourceFile,LineNumberTable
# -renamesourcefileattribute SourceFile

##---------------Begin: proguard configuration for in -app class ----------
# Keep Resource sealed class and all its subclasses
-keep class com.f19.model.common.Resource { *; }
-keep class com.f19.model.common.Resource$* { *; }

# Keep custom exceptions
-keep class com.f19.model.common.CustomException.*
##---------------End: proguard configuration for in -app class ----------

-dontwarn afu.org.checkerframework.dataflow.qual.Pure
-dontwarn afu.org.checkerframework.dataflow.qual.SideEffectFree
-dontwarn afu.org.checkerframework.framework.qual.EnsuresQualifierIf
-dontwarn afu.org.checkerframework.framework.qual.EnsuresQualifiersIf
-dontwarn coil3.PlatformContext
-dontwarn com.google.firebase.crashlytics.buildtools.reloc.afu.org.checkerframework.checker.formatter.qual.ConversionCategory
-dontwarn com.google.firebase.crashlytics.buildtools.reloc.afu.org.checkerframework.checker.formatter.qual.ReturnsFormat
-dontwarn com.google.firebase.crashlytics.buildtools.reloc.afu.org.checkerframework.checker.nullness.qual.EnsuresNonNull
-dontwarn com.google.firebase.crashlytics.buildtools.reloc.afu.org.checkerframework.checker.regex.qual.Regex
-dontwarn com.google.firebase.crashlytics.buildtools.reloc.org.checkerframework.checker.formatter.qual.ConversionCategory
-dontwarn com.google.firebase.crashlytics.buildtools.reloc.org.checkerframework.checker.formatter.qual.ReturnsFormat
-dontwarn com.google.firebase.crashlytics.buildtools.reloc.org.checkerframework.checker.nullness.qual.EnsuresNonNull
-dontwarn javax.naming.InvalidNameException
-dontwarn javax.naming.NamingException
-dontwarn javax.naming.directory.Attribute
-dontwarn javax.naming.directory.Attributes
-dontwarn javax.naming.ldap.LdapName
-dontwarn javax.naming.ldap.Rdn
-dontwarn javax.servlet.ServletContextEvent
-dontwarn javax.servlet.ServletContextListener
-dontwarn org.apache.avalon.framework.logger.Logger
-dontwarn org.apache.log.Hierarchy
-dontwarn org.apache.log.Logger
-dontwarn org.apache.log4j.Level
-dontwarn org.apache.log4j.Logger
-dontwarn org.apache.log4j.Priority
-dontwarn org.ietf.jgss.GSSContext
-dontwarn org.ietf.jgss.GSSCredential
-dontwarn org.ietf.jgss.GSSException
-dontwarn org.ietf.jgss.GSSManager
-dontwarn org.ietf.jgss.GSSName
-dontwarn org.ietf.jgss.Oid
-dontwarn sun.nio.ch.DirectBuffer
