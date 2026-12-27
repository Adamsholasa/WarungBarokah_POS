# ProGuard rules untuk POS Warung Barokah Bu'de Nita
-keepattributes *Annotation*, InnerClasses, Signature
-dontwarn kotlinx.serialization.**
-dontwarn io.ktor.**
-dontwarn io.github.jan.supabase.**
-dontwarn org.slf4j.**
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.budenita.pos.data.model.**$$serializer { *; }
-keepclassmembers class com.budenita.pos.data.model.** {
    *** Companion;
}
# Keep Ktor / OkHttp engine service discovery
-keep class io.ktor.client.engine.okhttp.** { *; }
-keep class io.github.jan.supabase.** { *; }
