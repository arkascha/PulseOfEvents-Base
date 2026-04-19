plugins {
    kotlin("jvm") apply false
    id("org.jetbrains.kotlin.plugin.spring") apply false
}

group = "org.rustygnome.pulse"
version = "0.1.0-SNAPSHOT"

// Only configure repositories when building standalone (not as submodule)
if (rootProject.name == "pulse-base") {
    allprojects {
        repositories {
            mavenCentral()
        }
    }
}

subprojects {
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
