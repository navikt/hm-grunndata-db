pluginManagement {
    val kotlinVersion = providers.gradleProperty("kotlinVersion").get()
    val kspVersion = providers.gradleProperty("kspVersion").get()
    val micronautApplicationPluginVersion = providers.gradleProperty("micronautApplicationPluginVersion").get()
    val shadowPluginVersion = providers.gradleProperty("shadowPluginVersion").get()
    val aotPluginVersion = providers.gradleProperty("aotPluginVersion").get()

    plugins {
        id("org.jetbrains.kotlin.jvm") version kotlinVersion
        id("org.jetbrains.kotlin.plugin.allopen") version kotlinVersion
        id("com.google.devtools.ksp") version kspVersion
        id("io.micronaut.application") version micronautApplicationPluginVersion
        id("com.gradleup.shadow") version shadowPluginVersion
        id("io.micronaut.aot") version aotPluginVersion
    }
}

rootProject.name = "hm-grunndata-db"
