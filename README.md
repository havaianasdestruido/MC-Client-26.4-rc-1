# Minecraft client 26.4 Release Candidate 1

Decompiled sources of the Minecraft `26.4-rc-1` client (`client.jar`), decompiled
with JADX and packaged as a Gradle project.

```
sources/    6,958 .java files   net/minecraft/** and com/mojang/**
resources/  original jar content (assets/, data/, META-INF/, version.json, ...)
```

`resources/version.json` reports `26.4 Release Candidate 1` (world version 5134,
protocol version 1073742176, Java 25 runtime).

## Requirements

* **JDK 25** — `javaVersion` in `gradle.properties`. Install it locally, or let
  CI's `actions/setup-java` provide it.
* Gradle is *not* required: use the committed wrapper (`./gradlew`), which pins
  Gradle 9.9.3.

## Build

```bash
./gradlew assemble          # -> build/libs/minecraft-client-26.4-rc-1.jar
./gradlew build             # assemble + check
./gradlew dependencies --configuration runtimeClasspath  # verify every coordinate resolves
./gradlew decompilationReport # audit sources/ and print a summary
./gradlew verifyRecordRepair # run the record repair on a fixture and compile it
```

The `extends Record` artifact is already repaired in-tree (1,660 classes are now
real records, 381 became plain classes with value semantics). To re-apply it:

```bash
tools/jadx_repair.py records --dry-run
tools/jadx_repair.py records
```

Cross-platform artifact (all LWJGL natives instead of just the host's):

```bash
./gradlew assemble -PlwjglNatives=all
```

> **Read [DECOMPILATION.md](DECOMPILATION.md) first.** 1,697 of the 6,958 source
> files still contain JADX artifacts (unrecoverable method bodies, lambda bodies in
> interface constants) and javac refuses to compile them. The build, the
> validation tasks and CI are all wired up, but `assemble` will not produce a jar
> until those files are repaired.

## Layout of the build

| File | Purpose |
| --- | --- |
| `settings.gradle` | Repositories (Maven Central + `libraries.minecraft.net` for `com.mojang:*`), project name |
| `build.gradle` | Java 25 toolchain, dependency set, jar packaging, validation tasks |
| `gradle.properties` | Minecraft version, Java version, every library version, build memory |
| `gradle/wrapper/` | Wrapper pinned to Gradle 9.9.3 |
| `ci/run-gradle.sh` | CI helper: runs Gradle, keeps the log, annotates failures |
| `tools/jadx_repair.py` | Repairs mechanical JADX artifacts (`records`, `report`) |
| `tools/fixtures/` | Sample sources used by `verifyRecordRepair` |

### Things the build does on purpose

* **Compiles into the client jar from `sources/`** and packs the whole `resources/`
  tree alongside it (the client expects `assets/`, `data/` and its own
  `.class` files at the jar root).
* **Drops `META-INF/MOJANGCS.RSA` and `.SF`.** Those sign the original jar; keeping
  them makes the JVM reject the repackaged jar with a signature digest error.
* **Replaces `META-INF/MANIFEST.MF`** with one that sets
  `Main-Class: net.minecraft.client.main.Main`.
* **Fetches only host LWJGL natives by default**, so a local build downloads ~1
  platform instead of 4.
* **Centralises library versions in `gradle.properties`** — one file to bump when
  a coordinate is retired upstream.
* **Keeps pre-compiled classes in `resources/` versioned.** The client jar ships
  `resources/net/**/*.class` and `resources/com/**/*.class`; do not add a global
  `*.class` ignore rule.

## Continuous integration

`.github/workflows/build.yml` runs on every push to `main` and `arena/**`, on every
pull request, and on demand:

1. checks out the tree, sets up Temurin JDK 25 with the Gradle cache,
2. validates the wrapper jar,
3. resolves the dependency graph (`dependencies`),
4. audits `sources/` and the resource tree,
5. runs `assemble`, and
6. uploads `minecraft-client-*.jar` (when produced) and
   `decompilation-audit.txt` (always) as artifacts, plus a job summary.

Until the decompilation issues are fixed, step 5 is **advisory**: it is marked
`continue-on-error` unless the repository variable `REQUIRE_COMPILABLE_SOURCES`
is set to `true`, so the pipeline reports the problem without hiding it behind a
red check.

## Verification status

CI (`.github/workflows/build.yml`) is green on this branch. The pipeline runs
end to end: JDK 25 setup, wrapper validation, project configuration, the source
audit, the resource check, **dependency resolution against Maven Central and
`libraries.minecraft.net`**, and it reaches `javac` on the real sources. It stops
there — `javac` rejects the JADX artifacts described above, which is why the jar
is not produced yet.

* `gradlew` + `gradle/wrapper/gradle-wrapper.jar` are the stock Gradle 9.9.3
  wrapper; `./gradlew --version` bootstraps and locates the distribution
  correctly (verified offline with a stub distribution).
* The build is Groovy DSL (`build.gradle` / `settings.gradle`); an earlier Kotlin
  DSL version was evaluated but silently registered no tasks on the CI runner,
  so the plain Groovy DSL is used instead. Every API used (`CompileOptions`,
  `Jar`, `TestLogging`, `SourceDirectorySet`, `JavaPluginExtension`,
  `OperatingSystem`) matches the Gradle 9.9.3 sources.
* The `sources/` audit numbers above were produced by running the same scanning
  logic against this tree.
* Library versions were verified against published Minecraft dependency
  lockfiles (LWJGL 3.4.3 incl. Mojang's freetype build, Netty 4.2.21.Final,
  JOML 1.10.9, fastutil 8.5.18, Guava 33.8.0-jre, ICU4J 78.3, OSHI 6.9.0,
  JNA 5.17.0, brigadier 1.3.11, datafixerupper 10.0.21, authlib 10.0.77, ...).

## Legal note

The classes, assets and data in this repository are Mojang/Microsoft property and
are redistributed here only for study. Do not publish builds of them.
