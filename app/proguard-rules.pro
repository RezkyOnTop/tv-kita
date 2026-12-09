# kotlinx.serialization keeps generated serializers and companions reachable.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class id.rezky.tvkita.**$$serializer { *; }
-keepclassmembers class id.rezky.tvkita.** {
    *** Companion;
}
-keepclasseswithmembers class id.rezky.tvkita.** {
    kotlinx.serialization.KSerializer serializer(...);
}
