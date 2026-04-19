plugins {
    kotlin("jvm")
    id("org.jetbrains.kotlin.plugin.spring")
    `java-library`
}

kotlin {
    jvmToolchain(11)
}

dependencies {
    api(project(":core"))

    implementation(platform("org.springframework.boot:spring-boot-dependencies:2.7.18"))
    api("org.springframework.boot:spring-boot-autoconfigure")
    api("org.springframework:spring-webflux")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")
}
