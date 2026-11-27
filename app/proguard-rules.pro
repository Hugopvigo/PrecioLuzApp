# Proguard rules for PrecioLuz App

# kotlinx-serialization DTOs
-keepattributes *Annotation*, Signature
-keep class com.precioluz.app.data.api.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
