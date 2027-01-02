# Start.io (StartApp) SDK
-keep class com.startapp.** { *; }
-keepattributes Exceptions, InnerClasses, Signature, Deprecated, SourceFile, LineNumberTable, *Annotation*, EnclosingMethod
-dontwarn com.startapp.**

# Retrofit & OkHttp
-keepattributes Signature, InnerClasses, AnnotationDefault, EnclosingMethod
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**

# Google Play Billing Library (R8 Keep Rules)
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Google Sign-In & Play Services Auth (R8 Keep Rules)
-keep class com.google.android.gms.auth.api.signin.** { *; }
-keep class com.google.android.gms.common.api.** { *; }
-keep class com.google.android.gms.tasks.** { *; }
-dontwarn com.google.android.gms.**

# Firebase Auth & Firestore (R8 Keep Rules)
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Application Models & Data Classes (Prevent R8 from stripping or obfuscating data models)
-keep class com.matchly.predictions.data.model.** { *; }
-keepclassmembers class com.matchly.predictions.data.model.** { *; }
-keep class com.matchly.predictions.data.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
    @kotlinx.serialization.Serializable <fields>;
}
-keep class kotlinx.serialization.** { *; }

# OneSignal, Lottie, Coil, MPAndroidChart
-keep class com.onesignal.** { *; }
-dontwarn com.onesignal.**
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**
-keep class coil.** { *; }
-dontwarn coil.**
-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**
