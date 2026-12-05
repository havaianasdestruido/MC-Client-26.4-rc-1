# Minecraft client 26.4-rc-1 source snapshot

This repository contains decompiled Java sources in `sources/` and extracted
resources in `resources/`. It is **not currently a compilable client**: the
snapshot does not include dependency metadata, and decompilation left methods
such as `Timeline.validateInternal` as `UnsupportedOperationException` stubs.
Recovering those methods and the version's dependencies is required before a
Java compilation or a runnable client build is possible.

## Build

Install JDK 25 and run:

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. This Gradle build packages the checked-in
sources and resources, preserving their layout, into
`build/distributions/mc-client-26.4-rc-1-26.4-rc-1-sources-and-resources.zip`.
It does **not** compile or test the client and the resulting archive is not an
executable JAR. The original `META-INF` signatures are retained only as part
of the source snapshot and do not sign the distribution.

GitHub Actions runs the same build on pushes and pull requests and uploads the
source distribution as an artifact.
