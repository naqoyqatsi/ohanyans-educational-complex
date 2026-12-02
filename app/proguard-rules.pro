# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class store.schoolm.ohanyan.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class store.schoolm.ohanyan.data.model.**$$serializer { *; }
-keepclassmembers class store.schoolm.ohanyan.data.model.** { *; }
