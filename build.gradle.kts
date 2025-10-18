// Arquivo: build.gradle.kts (na pasta raiz)

// Em vez de usar: alias(libs.plugins.android.application)
// Nós declaramos os plugins diretamente com suas versões:
plugins {
    id("com.android.application") version "8.11.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}
