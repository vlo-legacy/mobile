# This file is used to configure R8 when building a library.
# It is ignored when building an APK.

# Keep Compose related classes
-keep class androidx.compose.** { *; }
-keep class kotlinx.coroutines.** { *; }

# Keep Hilt related classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager { *; }

# Keep SMS/MMS related classes
-keep class android.provider.Telephony.** { *; }
-keep class android.provider.ContactsContract.** { *; }
