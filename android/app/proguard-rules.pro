# Start.io (StartApp) SDK
-keep class com.startapp.** {
    *;
}
-keepattributes Exceptions, InnerClasses, Signature, Deprecated, SourceFile, LineNumberTable, *Annotation*, EnclosingMethod
-dontwarn com.startapp.**

# Retrofit & OkHttp (already used in project)
-keepattributes Signature, InnerClasses, AnnotationDefault
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**

# Kotlin Serialization
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
