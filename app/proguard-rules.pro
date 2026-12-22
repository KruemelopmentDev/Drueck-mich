# Keep kotlinx.serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class de.kruemelopment.org.drckmichspiel.model.**$$serializer { *; }
-keepclassmembers class de.kruemelopment.org.drckmichspiel.model.** {
    *** Companion;
}
-keepclasseswithmembers class de.kruemelopment.org.drckmichspiel.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
