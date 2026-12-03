# ===================================================================
# ProGuard / R8 Rules for CollageKMPApp (Release & Minified Builds)
# ===================================================================

# -------------------------------------------------------------------
# 1. Complete Protection for App Code (No app code removed/obfuscated)
# -------------------------------------------------------------------
-keep class com.oem.collagekmpapp.** { *; }
-keepclassmembers class com.oem.collagekmpapp.** { *; }

# -------------------------------------------------------------------
# 2. Kotlin Runtime, Coroutines & Reflection Attributes
# -------------------------------------------------------------------
-keepattributes Exceptions, InnerClasses, Signature, Deprecated, SourceFile, LineNumberTable, *Annotation*, EnclosingMethod
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers class * {
    ** companion;
}
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**

# -------------------------------------------------------------------
# 3. Jetpack Compose & Compose Multiplatform
# -------------------------------------------------------------------
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
-dontwarn androidx.compose.**

# -------------------------------------------------------------------
# 4. Google Mobile Ads (AdMob) & User Messaging Platform (UMP) SDKs
# -------------------------------------------------------------------
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.ads.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.ads.**
-dontwarn com.google.android.ump.**

# Keep JavaScript Interfaces for WebViews used by Ads
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# -------------------------------------------------------------------
# 5. Firebase SDKs (Crashlytics, Messaging, Remote Config, Analytics, Firestore)
# -------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# -------------------------------------------------------------------
# 6. Google Play Services Core & Base Libraries
# -------------------------------------------------------------------
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# -------------------------------------------------------------------
# 7. Image Loading (Coil 3)
# -------------------------------------------------------------------
-keep class coil3.** { *; }
-dontwarn coil3.**

# -------------------------------------------------------------------
# 8. Lottie & Compottie Animations
# -------------------------------------------------------------------
-keep class io.github.alexzhirkevich.compottie.** { *; }
-dontwarn io.github.alexzhirkevich.compottie.**

# -------------------------------------------------------------------
# 9. Preservation of Stack Trace Line Numbers for Crashlytics
# -------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# -------------------------------------------------------------------
# 10. AndroidX WorkManager, Room & Startup
# -------------------------------------------------------------------
-keep class androidx.work.** { *; }
-keep class androidx.work.impl.** { *; }
-keep class androidx.room.** { *; }
-keep class androidx.startup.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl {
    public <init>(...);
}
-dontwarn androidx.work.**
-dontwarn androidx.room.**
-dontwarn androidx.startup.**

