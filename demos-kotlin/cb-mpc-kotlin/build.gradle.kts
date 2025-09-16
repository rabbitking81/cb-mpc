plugins {
    kotlin("jvm") version "1.9.22"
    `java-library`
    `maven-publish`
}

group = "com.coinbase.cbmpc"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.slf4j:slf4j-api:2.0.9")

    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("org.junit.jupiter:junit-jupiter-engine:5.10.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(17)
}

// JNI library configuration
val jniLibDir = "${projectDir}/src/main/cpp"
val buildDir = layout.buildDirectory.asFile.get()

tasks.register("buildJNI", Exec::class) {
    description = "Build JNI library"
    workingDir = file(jniLibDir)

    val cmakeArgs = listOf(
        "cmake",
        "-B", "build",
        "-DCMAKE_BUILD_TYPE=Release",
        "-DCMAKE_LIBRARY_OUTPUT_DIRECTORY=${buildDir}/libs",
        "."
    )

    if (System.getProperty("os.name").contains("Windows")) {
        commandLine("cmd", "/c", cmakeArgs.joinToString(" "))
    } else {
        commandLine(cmakeArgs)
    }
}

tasks.register("compileJNI", Exec::class) {
    description = "Compile JNI library"
    dependsOn("buildJNI")
    workingDir = file("${jniLibDir}/build")

    if (System.getProperty("os.name").contains("Windows")) {
        commandLine("cmd", "/c", "cmake --build . --config Release")
    } else {
        commandLine("cmake", "--build", ".", "--config", "Release", "-j4")
    }
}

tasks.named("compileKotlin") {
    dependsOn("compileJNI")
}

// Copy JNI library to resources
tasks.register<Copy>("copyJNILib") {
    dependsOn("compileJNI")
    from("${buildDir}/libs")
    into("${buildDir}/resources/main")
    include("*.so", "*.dylib", "*.dll")
}

tasks.named("processResources") {
    dependsOn("copyJNILib")
}

java {
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}