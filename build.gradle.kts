plugins {
    application
    id("com.gradleup.shadow") version "9.4.2"
    kotlin("jvm")
}

group = "ru.ynovka"

dependencies {
    implementation("net.minestom:minestom:2026.06.05-26.1.2")
    implementation("dev.rollczi:litecommands-minestom:3.10.9")

    testImplementation("net.minestom:testing:2026.06.05-26.1.2")
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.0")

    implementation(kotlin("stdlib-jdk8"))
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainClass = "ru.ynovka.Main"
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "ru.ynovka.Main"
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>().configureEach {
    mergeServiceFiles()
    archiveClassifier.set("all")
}

tasks.named("build") {
    dependsOn(tasks.named("shadowJar"))
}

tasks.register<JavaExec>("runDev") {
    group = "application"
    description = "Runs Minestom in dev mode with HotswapAgent"

    mainClass.set("ru.ynovka.Main")
    classpath = sourceSets.main.get().runtimeClasspath

    jvmArgs(
        "-XX:+AllowEnhancedClassRedefinition",
        "-XX:HotswapAgent=fatjar",
        "-Dhotswapagent.autoHotswap=true"
    )

    standardInput = System.`in`
}