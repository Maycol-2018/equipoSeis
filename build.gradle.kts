plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    // (Yair) Plugin de Google Services (Firebase), solo se declara aquí
    alias(libs.plugins.google.services) apply false
}