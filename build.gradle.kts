plugins {
    kotlin("jvm") version "2.1.21" apply false
    id("org.jetbrains.kotlin.plugin.spring") version "2.1.21" apply false
}

group = "org.rustygnome.pulse"
version = "0.1.0-SNAPSHOT"

allprojects {
    repositories {
        mavenCentral()
    }
}

subprojects {
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
