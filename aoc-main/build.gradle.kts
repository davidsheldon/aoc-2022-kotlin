plugins {
    kotlin("jvm")
}

sourceSets {
    main {
        kotlin.setSrcDirs(listOf("src/main/kotlin"))
        resources.setSrcDirs(listOf("src/main/resources"))
    }
}

dependencies {
    // Legacy dependencies
    testImplementation(kotlin("test"))
    testImplementation("org.assertj:assertj-core:3.23.1")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.14.+")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0-RC")
    implementation("org.jetbrains.bio:viktor:1.1.0")
}
