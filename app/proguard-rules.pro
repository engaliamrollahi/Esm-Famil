# R8 / ProGuard optimization rules for Esm Famil Notebook

# Preserve generic signatures, annotations & metadata required by Kotlin/Coroutines/Firestore
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}
-keep @androidx.annotation.Keep class * { *; }

# Keep BuildConfig & resource identifiers
-keep class com.example.BuildConfig { *; }

# Preserve data/model classes used with Firestore reflection / state serialization
-keep class com.example.model.** { *; }
-keep class com.example.online.** { *; }
-keep class com.example.network.** { *; }

# Google Play In-App Updates, Play Games v2 & Credential Manager
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**
-keep class com.google.android.gms.games.** { *; }

# Firebase AI Logic, Firestore, Auth & App Check
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-dontwarn okio.**
-dontwarn java.lang.invoke.**
