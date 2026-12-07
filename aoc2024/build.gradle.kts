plugins {
    kotlin("jvm")
}

repositories {
    mavenCentral()
}

sourceSets {
    main {
        kotlin.setSrcDirs(listOf("src"))
        kotlin.exclude("test/**")
        resources.setSrcDirs(listOf("resources"))
    }
}

dependencies {
    implementation(kotlin("test"))
    implementation("org.assertj:assertj-core:3.23.1")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.14.+")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0-RC")
}
