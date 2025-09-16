plugins {
    kotlin("jvm") version "1.9.22"
    application
}

group = "com.coinbase.cbmpc.examples"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":cb-mpc-kotlin"))
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.slf4j:slf4j-simple:2.0.9")
}

application {
    mainClass.set("com.coinbase.cbmpc.examples.ecdsampwithbackup.MainKt")
}

kotlin {
    jvmToolchain(17)
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}