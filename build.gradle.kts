import java.io.File
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

/*
 * Build for the Minecraft 26.4 Release Candidate 1 client.
 *
 * The repository contains a decompiled client jar:
 *   sources/   - 6,958 .java files (net/minecraft/** and com/mojang/**)
 *   resources/ - the original jar content (assets, data, META-INF, ...)
 *
 *   ./gradlew assemble   compile + package -> build/libs/minecraft-client-26.4-rc-1.jar
 *   ./gradlew build      assemble + validation
 *
 * `build` runs `verifyDecompiledSources`, which fails as long as sources/ still
 * contains the JADX artifacts that make a class uncompilable (DECOMPILATION.md).
 * CI turns that failure into a published report instead of a red pipeline.
 */

plugins {
    java
}

logger.lifecycle("[build-script] marker-1 after plugins")

group = "net.minecraft"
version = providers.gradleProperty("minecraftVersion").get()

val javaVersion = providers.gradleProperty("javaVersion").get().toInt()
val compileMemory = providers.gradleProperty("compileMemory").getOrElse("4g")

fun v(name: String): String = project.providers.gradleProperty(name).get()

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
    withSourcesJar()
}

sourceSets {
    main {
        java {
            // The decompiled tree is laid out as <root>/<package path>.java
            setSrcDirs(listOf("sources"))
        }
        resources {
            setSrcDirs(listOf("resources"))
            // META-INF/MOJANGCS.{RSA,SF} sign the *original* Mojang jar. Shipping them
            // next to recompiled classes makes the JVM throw
            // "SecurityException: invalid signature file digest for Manifest".
            exclude("META-INF/MOJANGCS.RSA", "META-INF/MOJANGCS.SF")
            // The original manifest lists a digest per file; ours replaces it.
            exclude("META-INF/MANIFEST.MF")
        }
    }
}

// ---------------------------------------------------------------------------
// LWJGL natives
// ---------------------------------------------------------------------------
// Only natives for the host platform are fetched by default. Pass
// -PlwjglNatives=natives-linux,natives-windows,natives-macos,natives-macos-arm64
// (or `all`) to assemble a cross-platform artifact.
val currentOs = org.gradle.internal.os.OperatingSystem.current()
val hostNatives = when {
    currentOs.isWindows -> "natives-windows"
    currentOs.isMacOsX && System.getProperty("os.arch") == "aarch64" -> "natives-macos-arm64"
    currentOs.isMacOsX -> "natives-macos"
    else -> "natives-linux"
}
val allNatives = listOf("natives-linux", "natives-windows", "natives-macos", "natives-macos-arm64")
val lwjglNatives: List<String> =
    providers.gradleProperty("lwjglNatives")
        .map { raw -> if (raw == "all") allNatives else raw.split(",").map(String::trim).filter(String::isNotEmpty) }
        .getOrElse(listOf(hostNatives))

// Derived from the org.lwjgl.* imports in sources/ (SDL replaced GLFW in 26.x).
val lwjglModules = listOf(
    "lwjgl",
    "lwjgl-sdl",       // windowing, input, clipboard, message boxes
    "lwjgl-openal",    // sound engine
    "lwjgl-opengl",    // GL renderer
    "lwjgl-vulkan",    // Vulkan renderer
    "lwjgl-stb",       // image / rectangle-pack helpers
    "lwjgl-freetype",  // font rasterisation
    "lwjgl-shaderc",   // runtime GLSL -> SPIR-V
    "lwjgl-spvc",      // SPIR-V cross compiler
    "lwjgl-vma",       // Vulkan memory allocator
)

dependencies {
    lwjglModules.forEach { module ->
        implementation("org.lwjgl:$module:${v("lwjglVersion")}")
        lwjglNatives.forEach { platform ->
            runtimeOnly("org.lwjgl:$module:${v("lwjglVersion")}:$platform")
        }
    }

    implementation("org.joml:joml:${v("jomlVersion")}")

    implementation("io.netty:netty-buffer:${v("nettyVersion")}")
    implementation("io.netty:netty-codec:${v("nettyVersion")}")
    implementation("io.netty:netty-common:${v("nettyVersion")}")
    implementation("io.netty:netty-handler:${v("nettyVersion")}")
    implementation("io.netty:netty-transport:${v("nettyVersion")}")
    implementation("io.netty:netty-transport-native-unix-common:${v("nettyVersion")}")

    implementation("it.unimi.dsi:fastutil:${v("fastutilVersion")}")

    implementation("com.google.guava:guava:${v("guavaVersion")}")
    implementation("com.google.code.gson:gson:${v("gsonVersion")}")
    implementation("org.slf4j:slf4j-api:${v("slf4jVersion")}")
    runtimeOnly("org.slf4j:slf4j-simple:${v("slf4jVersion")}")

    implementation("commons-codec:commons-codec:${v("commonsCodecVersion")}")
    implementation("org.apache.commons:commons-compress:${v("commonsCompressVersion")}")
    implementation("commons-io:commons-io:${v("commonsIoVersion")}")
    implementation("org.apache.commons:commons-lang3:${v("commonsLangVersion")}")

    implementation("com.ibm.icu:icu4j:${v("icuVersion")}")
    implementation("com.github.oshi:oshi-core:${v("oshiVersion")}")
    implementation("net.java.dev.jna:jna:${v("jnaVersion")}")
    implementation("net.java.dev.jna:jna-platform:${v("jnaVersion")}")
    implementation("net.sf.jopt-simple:jopt-simple:${v("joptSimpleVersion")}")

    // Microsoft device-code authentication used by the account screens.
    implementation("com.microsoft.azure:msal4j:${v("msal4jVersion")}")

    // Ogg Vorbis decoding for the sound engine.
    implementation("com.jcraft:jorbis:${v("jorbisVersion")}")
    implementation("com.jcraft:jogg:${v("joggVersion")}")

    // LZ4 network compression + region file storage.
    implementation("org.lz4:lz4-java:${v("lz4Version")}")

    // macOS Cocoa bridge (ca.weblite.objc), only reachable on macOS.
    compileOnly("ca.weblite:java-objc-bridge:${v("objcBridgeVersion")}")

    // com.mojang:* libraries used by the client but not shipped inside the jar.
    implementation("com.mojang:brigadier:${v("brigadierVersion")}")
    implementation("com.mojang:datafixerupper:${v("datafixerupperVersion")}")
    implementation("com.mojang:authlib:${v("authlibVersion")}")
    implementation("com.mojang:logging:${v("mojangLoggingVersion")}")
    implementation("com.mojang:jtracy:${v("jtracyVersion")}")
    implementation("com.mojang:text2speech:${v("text2speechVersion")}")
    implementation("com.mojang:blocklist:${v("blocklistVersion")}")
    compileOnly("com.mojang:osx-util:${v("osxUtilVersion")}")

    compileOnly("org.jetbrains:annotations:${v("jetbrainsAnnotationsVersion")}")

    testImplementation("org.junit.jupiter:junit-jupiter:${v("junitVersion")}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
    // Decompiled code triggers many benign warnings; only hard errors should fail.
    options.compilerArgs.addAll(listOf("-Xlint:-options", "-nowarn", "-proc:none"))
    options.isFork = true
    // Gradle 9 moved the compiler heap setting onto the fork options.
    options.forkOptions.memoryMaximumSize = compileMemory
}

tasks.jar {
    manifest {
        attributes.putAll(
            mapOf(
                "Main-Class" to "net.minecraft.client.main.Main",
                "Implementation-Title" to "Minecraft",
                "Implementation-Version" to project.version.toString(),
                "Enable-Native-Access" to "ALL-UNNAMED",
            ),
        )
    }
    archiveFileName.set("minecraft-client-${project.version}.jar")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    maxHeapSize = "2g"
    testLogging {
        exceptionFormat = TestExceptionFormat.FULL
        events("passed", "skipped", "failed")
    }
}

// ---------------------------------------------------------------------------
// Source-tree validation
// ---------------------------------------------------------------------------

/** JADX artifacts that make a decompiled class uncompilable. */
val decompiledMarkers = listOf(
    // JADX could not decode a method body and emitted a throwing stub.
    "Method not decompiled" to Regex("Method not decompiled"),
    // JADX could not scan a call site, leaving a half-translated class.
    "JADX ERROR" to Regex("JADX ERROR"),
    // jadx writes records as `extends Record` + final fields, which javac rejects.
    "extends Record" to Regex("""\bclass\s+[\w$]+[^{;]*\bextends\s+Record\b"""),
)

data class DecompiledIssue(val file: String, val marker: String, val line: Int, val text: String)

val sourceRoot = layout.projectDirectory.dir("sources")

val javaSourceFiles = providers.provider {
    sourceRoot.asFile.walkTopDown().filter { it.isFile && it.extension == "java" }.sortedBy { it.path }.toList()
}

val decompiledIssues = providers.provider {
    val issues = mutableListOf<DecompiledIssue>()
    val root = sourceRoot.asFile
    javaSourceFiles.get().forEach { f ->
        f.useLines { lines ->
            lines.forEachIndexed { idx, line ->
                decompiledMarkers.forEach { (name, regex) ->
                    if (regex.containsMatchIn(line)) {
                        issues += DecompiledIssue(
                            f.relativeTo(root).invariantSeparatorsPath,
                            name,
                            idx + 1,
                            line.trim().take(160),
                        )
                    }
                }
            }
        }
    }
    issues
}

fun writeSourceAudit(issues: List<DecompiledIssue>): File {
    val total = javaSourceFiles.get().size
    val affected = issues.map { it.file }.distinct()
    val out = project.layout.buildDirectory.file("reports/decompilation-audit.txt").get().asFile
    out.parentFile.mkdirs()
    out.writeText(
        buildString {
            appendLine("Decompiled Minecraft 26.4-rc-1 client - source audit")
            appendLine("===================================================")
            appendLine()
            appendLine("java files scanned : $total")
            appendLine("files with issues  : ${affected.size}")
            appendLine()
            issues.groupingBy { it.marker }.eachCount()
                .forEach { (marker, count) -> appendLine("  $marker: $count occurrence(s)") }
            appendLine()
            appendLine("These files cannot be compiled until the JADX artifacts are repaired")
            appendLine("(see DECOMPILATION.md). Affected files:")
            appendLine()
            affected.forEach { appendLine("  $it") }
        },
    )
    project.logger.lifecycle("Source audit: ${affected.size}/$total files affected -> ${out.relativeTo(project.projectDir)}")
    return out
}

val decompilationReport = tasks.register("decompilationReport") {
    group = "verification"
    description = "Writes a report of the JADX artifacts left in sources/ (never fails)."
    outputs.file(layout.buildDirectory.file("reports/decompilation-audit.txt"))
    doLast { writeSourceAudit(decompiledIssues.get()) }
}

val verifyDecompiledSources = tasks.register("verifyDecompiledSources") {
    group = "verification"
    description = "Fails when sources/ still contains uncompilable JADX artifacts."
    outputs.upToDateWhen { false }
    doLast {
        val issues = decompiledIssues.get()
        writeSourceAudit(issues)
        if (issues.isNotEmpty()) {
            val affected = issues.map { it.file }.distinct()
            val total = javaSourceFiles.get().size
            throw GradleException(
                buildString {
                    appendLine("${affected.size} of $total decompiled source files contain JADX artifacts and cannot be compiled:")
                    affected.take(20).forEach { appendLine("  - $it") }
                    if (affected.size > 20) appendLine("  ... and ${affected.size - 20} more")
                    appendLine()
                    append("Full list: build/reports/decompilation-audit.txt  |  See DECOMPILATION.md")
                },
            )
        }
    }
}

val verifyResources = tasks.register("verifyResources") {
    group = "verification"
    description = "Checks that the resource tree carries everything the client jar needs."
    outputs.upToDateWhen { false }
    doLast {
        val root = layout.projectDirectory.dir("resources").asFile
        val missing = listOf(
            "version.json",
            "pack.png",
            "assets/minecraft",
            "data/minecraft",
            "net/minecraft/SharedConstants.class",
            "net/minecraft/client/main/Main.class",
        ).filterNot { File(root, it).exists() }
        if (missing.isNotEmpty()) {
            throw GradleException("resources/ is incomplete, missing: ${missing.joinToString()}")
        }
        val id = Regex(""""id"\s*:\s*"([^"]+)"""").find(File(root, "version.json").readText())?.groupValues?.get(1)
        if (id != project.version.toString()) {
            throw GradleException("resources/version.json reports id=$id but the project version is ${project.version}")
        }
        logger.lifecycle("resources/ OK (Minecraft $id)")
    }
}

tasks.named("check") {
    dependsOn(verifyDecompiledSources, verifyResources)
}

logger.lifecycle("[build-script] marker-2 end of script; registered: " +
    tasks.names.filter { it == "decompilationReport" || it == "verifyResources" || it == "verifyDecompiledSources" }.sorted())
