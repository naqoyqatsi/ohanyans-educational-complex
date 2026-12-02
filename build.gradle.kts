// AGP 9 compiles Kotlin itself; declaring the Kotlin plugin here (without applying it) makes AGP
// use Kotlin ${libs.versions.kotlin} instead of its bundled default.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
