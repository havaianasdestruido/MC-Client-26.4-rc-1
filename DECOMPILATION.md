# State of the decompiled sources

`sources/` was produced by running **JADX** over the `26.4-rc-1` client jar. JADX
handles most classes, but not all of them, and it emits a few constructs that are
not valid Java or that javac refuses to compile.

A scan of the tree (`./gradlew decompilationReport`) reports:

| Metric | Value |
| --- | --- |
| Java files | 6,958 |
| Files containing JADX artifacts | **1,702** |
| `JADX ERROR` markers | 12,834 |
| `Method not decompiled` markers | 6,515 |
| `class ... extends Record` (invalid Java) | 2,151 |

Breakdown: 1,602 files under `net/minecraft/`, 100 under `com/mojang/`.

Because a single broken compilation unit fails the whole `javac` invocation, the
Gradle build **cannot currently produce a jar from `sources/`**. The build is set
up so that this is visible and actionable rather than a mystery:

* `./gradlew verifyDecompiledSources` fails and lists the affected files.
* `./gradlew decompilationReport` writes `build/reports/decompilation-audit.txt`.
* CI runs both, uploads the report, and only treats the jar step as a hard failure
  when the repository variable `REQUIRE_COMPILABLE_SOURCES=true` is set.

## The three artifact classes

1. **`class Foo extends Record`** — jadx renders `record Foo(...)` as a normal
   class with `extends Record` and `final` fields. Javac rejects it
   (`cannot inherit from final class` / `Record` is not a class you may extend).
   Fix: rewrite as `record Foo(Type a, Type b) { ... }`, or drop `extends Record`.

2. **`throw new UnsupportedOperationException("Method not decompiled: ...")`** —
   JADX could not decode the method body. The file still compiles, but the method
   is a stub. Fix: re-decompile that class with `--deobf`/another tool, or port
   the body by hand from the bytecode (`javap -c`).

3. **`JADX ERROR: ...` comment blocks** — the call-site/deobfuscation pass failed
   and the emitted code is incomplete (often missing `invokedynamic` /
   string-concat handling). These blocks usually come with a broken method
   alongside them.

## Automated repair: records

`tools/jadx_repair.py` fixes the mechanical `extends Record` artifact:

```bash
tools/jadx_repair.py records --dry-run   # what would change
tools/jadx_repair.py records             # rewrite sources/ in place
tools/jadx_repair.py report              # current counts
```

It makes two decisions per class:

| Class shape | Action |
| --- | --- |
| constructor only assigns its parameters to `final` fields | rewritten to `record Name(Type a, ...)` |
| constructor does more (validation, normalisation) | keeps the fields, drops `extends Record`, and gains `equals`/`hashCode`/`toString` only where they are missing |
| component has an initialiser, extra instance fields, or a non-public constructor | left as a class (a record cannot express it) |

A dry run over this tree reports **1,712 classes convertible to records and 436
kept as classes**. `./gradlew verifyRecordRepair` runs the transformer against
`tools/fixtures/RecordShapes.java`, compiles the result with javac and fails the
build if the output is not valid Java or still contains `extends Record`.

## What actually blocks compilation

Fixing records alone does not produce a jar. The numbers:

| | files |
| --- | --- |
| contain `extends Record` | 1,612 |
| ... of those, **also** contain a JADX error block or a decompiled-stub method | **1,607** |
| contain a JADX error block or a decompiled-stub method (total) | 1,702 |
| only need the record fix | 5 |

So 1,607 files have two independent problems: the record rendering, and a method
whose body JADX could not decode (`throws new UnsupportedOperationException(...)`
plus the `/* JADX ERROR ... */` block that explains why — usually an
`invokedynamic` call site, i.e. string concatenation or a lambda factory). Those
bodies must be recovered before `assemble` can succeed.

## Turning this into a working jar

In rough order of effort:

1. **Prefer upstream sources.** If the client jar was built from Mojang's own
   sources, use those instead of a decompilation. This is by far the cheapest
   route: 1,607 files carry an unrecoverable method body.
2. **Re-decompile with a better pipeline.** Modern JADX (`--show-bad-code` off,
   latest `jadx` release), or Vineflower/Fernflower, produce far fewer invalid
   constructs. Then re-run the audit until it reports 0 files.
3. **Patch by hand.** `build/reports/decompilation-audit.txt` is the work list;
   each entry is `file:line: marker`. The `extends Record` fixes are mechanical.
4. **Split the build.** If you want a green `assemble` in the meantime, exclude
   the uncompilable packages in `sourceSets.main.java` (`exclude("...")`) and
   build a partial jar — but the resulting client will not start.

## Why the jar is repackaged rather than reusing `resources/META-INF`

`resources/` is the original jar content. It contains:

* `META-INF/MOJANGCS.RSA` / `.SF` — signatures over the *original* `.class` files.
  Shipping them with recompiled classes makes the JVM throw
  `SecurityException: invalid signature file digest for Manifest`.
* `META-INF/MANIFEST.MF` — a digest entry for every file in the jar.

Both are excluded from the jar task and a fresh manifest
(`Main-Class: net.minecraft.client.main.Main`) is generated instead.
