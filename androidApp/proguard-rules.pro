# Project specific ProGuard & R8 rules

# ===================================================================
# 1. Firebase & FCM (Cloud Messaging, Remote Config, Analytics, Firestore)
# ===================================================================
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Keep FCM Service, Device Tracker, & Remote Config Manager
-keep class com.oem.collagekmpapp.firebase.CollageMessagingService { *; }
-keep class com.oem.collagekmpapp.firebase.DeviceTracker { *; }
-keep class com.oem.collagekmpapp.firebase.RemoteConfigManager { *; }

# ===================================================================
# 2. Kotlin Multiplatform & Compose Runtime Metadata
# ===================================================================
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}

# ===================================================================
# 3. App Data Models & Serialized Objects
# ===================================================================
-keep class com.oem.collagekmpapp.model.** { *; }
-keep class com.oem.collagekmpapp.data.** { *; }
-keep class com.oem.collagekmpapp.firebase.UpdateInfo { *; }

# ===================================================================
# 4. Image Loading (Coil 3)
# ===================================================================
-keep class coil3.** { *; }
-dontwarn coil3.**

# ===================================================================
# 5. Stack Trace Line Numbers & Debugging Attributes
# ===================================================================
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
