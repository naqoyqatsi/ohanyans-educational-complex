# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class io.github.naqoyqatsi.ohanyan.parent.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.github.naqoyqatsi.ohanyan.parent.data.model.**$$serializer { *; }
-keepclassmembers class io.github.naqoyqatsi.ohanyan.parent.data.model.** { *; }
