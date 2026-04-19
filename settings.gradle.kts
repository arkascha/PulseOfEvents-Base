pluginManagement {
    plugins {
        kotlin("jvm") version "2.3.0"
        id("org.jetbrains.kotlin.plugin.spring") version "2.3.0"
    }
}

rootProject.name = "pulse-base"

include("core", "spring")
