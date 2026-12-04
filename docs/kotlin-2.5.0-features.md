# Kotlin 2.5.0 — New Features

Each entry includes a KDoc block that describes the feature. Status is taken from the
official "What's new in Kotlin 2.5.0" page (<https://kotlinlang.org/docs/whatsnew25.html>).
Where the page gives no status, the entry says so.

> **Note:** The release notes do not give full signatures or DSL syntax for every API. The declarations and snippets below are illustrative, reconstructed from the notes. They were not compiled against 2.5.0. Only the Gradle plugin bump was built and tested.

## Status summary

| Area | Feature | Status |
|---|---|---|
| Language | Companion extensions and blocks | Experimental |
| Language | Full value classes | Experimental |
| Language | Strict equality for structural classes | Not stated (opt-in flag) |
| Language | Improved compile-time constants | Stable (from 2.4) |
| Language | `@IntroducedAt` | Stable (from 2.4) |
| Language | Unused return value checker | Stable (from 2.3), on by default in `check` mode |
| Language | Name-based destructuring in `only-syntax` mode | Stable, now the default |
| Stdlib | `TAU` | Stable |
| Stdlib | `onTrue()`, `onFalse()`, `ifOrNull()` | Experimental |
| Stdlib | `CodePoint` and `kotlin.text.unicode` | Experimental |
| Reflection | `KCallable.container` | Stable |
| JVM | Java 28 bytecode generation | — |
| Multiplatform | SwiftPM import | Beta |
| Multiplatform | New common-source compilation scheme | Experimental |
| Multiplatform | `.kar` publication format | Experimental (publishing); consuming is supported |
| Multiplatform | Incremental compilation of common sources (JVM/Android) | Experimental |
| Native | Xcode 27.0 support | — |
| Native | Swift export DSL (`export { swift {} }`) | Beta |
| Native | SwiftPM package generation | Experimental |
| Wasm | Kotlin/Wasm | Stable |
| Wasm | Suspend lambda class sharing | — |
| Wasm | Webpack-free browser mode | Not stated |
| Wasm | Browser test DSL (Playwright) | In active development |
| JS | `es2020` target | — |
| JS | npm DSL (`npm`, `npmDev`, `npmOptional`, `npmPeer`) | Stable |
| JS | Node.js toolchain provisioning | Experimental |
| JS | Default Node.js 24.22.1 | — |
| JS | Rich TypeScript declaration generation | Enabled by default; some flags not stated |
| JS | Suspend function interface diagnostic | — |
| JS | Integer division check | Experimental |
| Gradle | Kotlin settings plugin | Stable (only feature: Node.js toolchain service, experimental) |
| Gradle | `returnValueCheckerMode` / `returnValueCheckerModeForTests` | — |
| Gradle | Build Tools API used by default for JS, Wasm, metadata | — |
| Gradle | Compiler caches kept for the whole build session | — |
| Compiler | Cross-module klib inlining on by default | — |
| Compiler | Compiler reference index (CRI) | — |
| Compiler | Fewer constraints in type inference | — |
| Plugins | Lombok improvements | — |
| Plugins | kapt direct stub generation | Experimental |

---

## Language

### Companion extensions and blocks — Experimental

```kotlin
/**
 * Adds a `UnitX` property to [Vector] as a companion extension.
 *
 * Companion extensions let a top-level extension carry the `companion` modifier
 * even when the receiver type has no companion object. The member is accessed
 * through the type name, as if it were declared in a companion object.
 *
 * Opt-in flags: `-Xcompanion-blocks-and-extensions` (both features) or
 * `-Xcompanion-blocks` (blocks only).
 */
companion val Vector.UnitX get() = Vector(1.0, 0.0)

/**
 * A two-dimensional vector.
 *
 * The `companion { }` block declares members that belong to the companion of
 * [Vector]. On the JVM these compile to static members, so `@JvmStatic` is not
 * required.
 */
data class Vector(val x: Double, val y: Double) {
    companion {
        /** The zero vector, `(0.0, 0.0)`. */
        val Zero: Vector get() = Vector(0.0, 0.0)
    }
}
```

### Full value classes — Experimental

```kotlin
/**
 * A value class with several properties, enabled by `-Xfull-value-classes`.
 *
 * The compiler generates `equals()`, `hashCode()` and `toString()` for the class.
 * It does **not** generate `componentN()` or `copy()`; use name-based
 * destructuring instead.
 *
 * Full value classes can also be `abstract` or `sealed`, can contain `init`
 * blocks, and can declare `protected` constructors. Subclasses run the parent's
 * `init` logic.
 */
value class Point(val x: Int, val y: Int)

/**
 * A value object: a `value` declaration with no properties.
 *
 * Use it for singleton-like variants of a sealed hierarchy.
 */
sealed interface UserResponse
value object UserUnknown : UserResponse
```

### Strict equality for structural classes — status not stated (opt-in flag)

```kotlin
/**
 * Equality checks between unrelated structural types are reported.
 *
 * Applies to data classes, data objects, final value classes and enum classes.
 * The compiler reports a comparison that is always `false` for `==` or always
 * `true` for `!=`, based on the static types of the operands. For example,
 * comparing a [Vector] with a [Point] is flagged.
 *
 * Opt-in flag: `-Xstrict-equality-for-structural-classes`.
 */
data class Vector(val x: Double, val y: Double)
data class Point(val x: Double, val y: Double)
```

### Stabilized in 2.5.0

- **Improved compile-time constants** (stable since 2.4).
- **`@IntroducedAt`**: declares the version in which an optional parameter was added, so that overloads for older versions can be generated (stable since 2.4).
- **Unused return value checker**: reports unused return values. Enabled by default in `check` mode (stable since 2.3).
- **Name-based destructuring** in `only-syntax` mode. The default is now name-based.
  - `val (x, y)` keeps position-based behavior.
  - `(val x, val y)` performs name-based destructuring.

---

## Standard library

### `TAU` — Stable

```kotlin
import kotlin.math.TAU

/**
 * The circle constant τ, equal to `2 * PI`.
 *
 * This is a compile-time `Double` constant in `kotlin.math`.
 */
const val TAU: Double = 2 * PI
```

### `onTrue()`, `onFalse()`, `ifOrNull()` — Experimental

```kotlin
/**
 * Runs [block] when this [Boolean] is `true` and returns the original value.
 *
 * Requires opt-in: `@OptIn(ExperimentalStdlibApi::class)` or
 * `-opt-in=kotlin.ExperimentalStdlibApi`.
 *
 * `onFalse()` is the mirror image: it runs its block when the value is `false`.
 */
fun Boolean.onTrue(block: () -> Unit): Boolean

/**
 * Evaluates [block] and returns its result when [condition] is `true`;
 * otherwise returns `null`.
 *
 * ```kotlin
 * @OptIn(ExperimentalStdlibApi::class)
 * val message = ifOrNull("wasm" in tags) { "Wasm tag is available" }
 * ```
 */
inline fun <T : Any> ifOrNull(condition: Boolean, block: () -> T): T?
```

### `CodePoint` and `kotlin.text.unicode` — Experimental

```kotlin
import kotlin.text.unicode.CodePoint

/**
 * A Unicode code point, represented as an inline value class over [Int].
 *
 * It provides operations to count and iterate code points, convert case, edit
 * text by code point, compare and do arithmetic on code points, create ranges,
 * and traverse in both directions.
 *
 * Text APIs still use UTF-16 code-unit offsets for positions.
 *
 * Requires opt-in: `@OptIn(ExperimentalUnicodeApi::class)` or
 * `-opt-in=kotlin.text.unicode.ExperimentalUnicodeApi`.
 */
@JvmInline
value class CodePoint(val value: Int)
```

---

## Reflection

### `KCallable.container` — Stable

```kotlin
/**
 * The declaring container of this callable.
 *
 * - For a member, the declaring `KClass`.
 * - For a top-level declaration, the file class.
 * - `null` for local functions and local delegated properties.
 */
val KCallable<*>.container: KDeclarationContainer?
```

---

## Kotlin/JVM

### Java 28 bytecode — no status stated

The compiler can emit classes that contain Java 28 bytecode.

---

## Kotlin Multiplatform

### SwiftPM import — Beta

KMP projects can import iOS SDKs such as Firebase and Google Maps through
Swift packages. KMP libraries can also depend on Swift packages.

### New common-source compilation scheme — Experimental

Common source sets are resolved the same way as in the IDE. Platform declarations
are no longer visible to common code. Incremental compilation of common source
sets is enabled by this scheme.

### `.kar` publication format — Experimental (publishing)

Non-JVM, non-Android platform artifacts are published as a single XZ-compressed ZIP archive with the `.kar` extension. Consuming `.kar` artifacts is supported for all projects.

```kotlin
/**
 * Publishes this module's platform artifacts in the `.kar` format.
 *
 * Equivalent project-wide setting in `gradle.properties`:
 * `kotlin.publicationFormat=KOTLIN_ARCHIVE`.
 */
kotlin {
    publishing {
        publicationFormat.set(KotlinPublicationFormat.KOTLIN_ARCHIVE)
    }
}
```

### Incremental compilation of common sources for JVM/Android — Experimental

```properties
# gradle.properties
# Enables incremental compilation of common sources for JVM and Android targets.
kotlin.jvm.enableIncrementalCompilationOfCommonSources=true
```

---

## Kotlin/Native

### Xcode 27.0 support

Kotlin/Native supports Xcode 27.0.

### Swift export DSL — Beta

```kotlin
/**
 * Entry point of the new Swift export DSL (Beta).
 *
 * Replaces `swiftExport {}`. Other changes in this DSL:
 * - `flattenPackage` is renamed to `rootPackage`.
 * - Declared dependencies are exported automatically, so `export(project(...)) {}` is no longer needed.
 * - Dependency overrides move to `xcodeIntegration { configure(libs.utils) {} }`.
 * - `configure { freeCompilerArgs.add("-Xexpect-actual-classes") }` is removed.
 *
 * Configuration is publishable, so library-provided overrides are applied automatically.
 */
export {
    swift {
        rootPackage = "com.example"
    }
}
```

### SwiftPM package generation — Experimental

Swift packages can be generated through the `export.swift.swiftPackageIntegration` DSL. It cannot yet be used in projects that import Swift packages; that is planned for 2.5.20 (KT-90005).

---

## Kotlin/Wasm

### Kotlin/Wasm is Stable

Stable APIs follow Kotlin's compatibility rules. JS interop, the WebAssembly Component Model, and `@WasmImport`/`@WasmExport` are still evolving.

### Suspend lambda class sharing

Suspend lambdas share classes, which makes binaries about 3–4% smaller on average. This may affect runtime performance.

### Webpack-free browser mode — status not stated

```kotlin
/**
 * Builds the `wasmJs` browser target without webpack.
 *
 * Output uses ES modules and import maps. Webpack remains the default bundler.
 */
kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser(bundler = KotlinBrowserBundler.NONE)
    }
}
```

### Browser test DSL for `wasmJs` — in active development

```kotlin
/**
 * Configures browser tests for `wasmJs` with Playwright.
 *
 * Cannot be combined with `testTask { useKarma { } }` in the same target.
 * Requires opt-in: `@OptIn(ExperimentalJsTestDsl::class)`.
 */
kotlin {
    wasmJs {
        browser {
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                timeout = 30.seconds
                headless = providers.environmentVariable("CI").map { it.toBoolean() }.orElse(false)
                chromium()
                firefox()
                webkit()
            }
        }
    }
}
```

---

## Kotlin/JS

### `es2020` compilation target

```kotlin
/**
 * Compiles JS output for ECMAScript 2020.
 *
 * Features up to ES2020, such as `BigInt`, are available without extra configuration.
 */
kotlin {
    js {
        compilerOptions {
            target.set("es2020")
        }
    }
}
```

### npm DSL — Stable

```kotlin
/**
 * Declares npm dependencies directly in a source set's `dependencies {}` block.
 *
 * - `npm(name, version)` adds to `dependencies`.
 * - `npmDev()` adds to `devDependencies` (replaces `devNpm()`).
 * - `npmOptional()` replaces `optionalNpm()`.
 * - `npmPeer()` replaces `peerNpm()`. It does not support file-based dependencies.
 *
 * Versions and local locations can be `Provider`s or `File`s. Duplicate declarations
 * are merged: identical ones are deduplicated, and version ranges are intersected.
 * Conflicting location specifiers produce a diagnostic.
 * Adding npm dependencies to Gradle configurations is deprecated.
 */
kotlin {
    sourceSets {
        jsMain.dependencies {
            npm("react", "^18.0.0")
            npmDev("typescript", "^5.0.0")
        }
    }
}
```

### Node.js toolchain provisioning — Experimental

```properties
# gradle.properties
# Downloads Node.js to ~/.kotlin/toolchains/nodejs on demand.
kotlin.js.nodeJsToolchainMode=download
```

Alternatively, `preinstalled` mode uses `kotlin.js.nodeJsToolchainPreinstalledExecutable`, `kotlin.js.nodeJsToolchainInstallationDir`, and `kotlin.js.nodeJsToolchainDownloadBaseUrl`. The Gradle DSL equivalents are `toolchainManagement { nodeJs { ... } }` and `PreInstalledNodeJsToolchainService`.

### Default Node.js version: 24.22.1

The default Node.js version is 24.22.1 (previously 24.16.0). Set a different default with the `kotlin.defaultNodeJsVersion` Gradle property.

### Rich TypeScript declaration generation

```kotlin
/**
 * Exports a Kotlin type alias to TypeScript.
 *
 * This generation schema is enabled by default. Disable it with
 * `kotlin.js.generateRichTypeScriptDeclarations=false`.
 *
 * Related flags (status not stated):
 * - `-Xexport-kdoc`: copies KDoc into `.d.ts` files.
 * - `-Xdts-use-unknown-instead-of-any`: generates `unknown` instead of `any` for
 *   `dynamic`, `Any`, and implicitly exported types.
 */
@JsExport
typealias UserId = String
```

### Suspend function interface diagnostic

A warning is reported for classes that implement a suspend function interface. Upcasting such a class causes a `TypeError` at runtime. Suppress the warning with `@Suppress("IMPLEMENTING_SUSPEND_FUNCTION_INTERFACE")` only if the class is never upcast.

### Integer division check — Experimental

Integer division by zero throws `ArithmeticException`. Enable with the `-Xinteger-division-check` compiler flag. The check adds a small runtime overhead.

---

## Gradle and build tools

### Kotlin settings plugin — Stable

```kotlin
/**
 * Plugin ID: `org.jetbrains.kotlin.ecosystem`, version `2.5.0`.
 *
 * Configures settings that apply across a build. It currently supports only the
 * Node.js toolchain service, which is experimental.
 */
```

### `returnValueCheckerMode` and `returnValueCheckerModeForTests`

```kotlin
/**
 * Sets how the unused return value checker runs for the main code and for tests.
 *
 * If `returnValueCheckerModeForTests` is not set, `returnValueCheckerMode` is used.
 * Requires opt-in: `ExperimentalKotlinGradlePluginApi`.
 */
@OptIn(ExperimentalKotlinGradlePluginApi::class)
kotlin {
    returnValueCheckerMode = ReturnValueCheckerMode.Full
    returnValueCheckerModeForTests = ReturnValueCheckerMode.Disabled
}
```

### Build Tools API by default

The Build Tools API is used by default for Kotlin/JS, Kotlin/Wasm, and Kotlin metadata. Opt out with `kotlin.wasm.runViaBuildToolsApi=false`, `kotlin.js.runViaBuildToolsApi=false`, or `kotlin.metadata.runViaBuildToolsApi=false`.

### Compiler caches for the whole build session

Compiler caches persist for the whole build session. Reported gains are about 5–10% on Ktor; memory use may be higher.

### Gradle compatibility

Kotlin 2.5.0 is documented as compatible with Gradle 8.14 through 9.8.1. Later Gradle versions may produce deprecation warnings. Minimum AGP is 8.8.2.

---

## Compiler

### Cross-module klib inlining on by default

Cross-module function inlining during klib compilation is enabled by default. Disable it with `-Xklib-ir-inliner=disabled`.

### Compiler reference index (CRI)

The CRI is generated by default for Gradle and Maven, except on CI. It covers JVM compilations only and speeds up usage search in IntelliJ IDEA. Control it with the `kotlin.compiler.generateCompilerRefIndex` property.

### Fewer constraints in type inference

Type inference generates fewer constraints. This can change inferred types, overload selection, or diagnostics in edge cases. Revert with `-XXLanguage:-EliminateSecondKindIncorporation`.

### JDK 17 required to run the compiler

The compiler reports an error on JDK versions below 17. Temporarily bypass it with `-Xallow-pre-17-runtime-jdk`; this option is removed in 2.5.20 or 2.6.0.

---

## Compiler plugins

### Lombok improvements

- Multiple Lombok annotations can be applied to one Kotlin class. Generated companion members are merged.
- `AccessLevel.PROTECTED` maps to `protected`. `AccessLevel.MODULE` and `AccessLevel.PACKAGE` now produce compiler errors.
- `@EqualsAndHashCode` generates `canEqual()` for class hierarchies and uses distinct hash constants for null values.
- `lombok.fieldDefaults.defaultPrivate` is honored.

### kapt direct stub generation — Experimental

```kotlin
/**
 * Writes kapt Java stubs directly, instead of building them with JCTree.
 *
 * Equivalent flag: `-Kapt-stub-generation-scheme=direct`.
 * Maven: `<stubGenerationScheme>direct</stubGenerationScheme>`.
 */
kapt {
    stubGenerationScheme = KaptStubGenerationScheme.DIRECT
}
```

---

## Breaking changes and deprecations

These are not features, but they affect migration to 2.5.0.

- **JVM / compiler:** the compiler requires JDK 17 or newer to run.
- **Kotlin/JS:** casting `null` to a non-nullable type (for example `T & Any`) throws `NullPointerException` instead of `ClassCastException`.
- **Kotlin/Native:**
  - `watchosArm32` deprecation is raised to an error.
  - `macosX64`, `tvosX64`, and `watchosX64` produce compiler errors.
  - Android NDK targets (`androidNativeArm32`, `androidNativeArm64`, `androidNativeX86`, `androidNativeX64`) are deprecated.
  - From 2.6.0, prebuilt archives must be named `kotlin-native-prebuilt-<version>-<platform>`.
- **Language versions:** `-language-version=2.0` and `2.1` are no longer supported.
- **Android:** direct integration via `kotlin-android` or `androidTarget` is deprecated. Use AGP 9.0+ with its built-in Kotlin support.
- **Kotlin/Wasm:** the `COMPANION_OBJECT_IN_EXTERNAL_INTERFACE` error replaces `NESTED_CLASS_IN_EXTERNAL_INTERFACE` for companion objects in external interfaces.
- **klib:** compilers older than 1.6.0 (ABI 1.5.0 and earlier) are no longer consumed.
- **Gradle npm functions:** `devNpm()`, `optionalNpm()`, and `peerNpm()` are deprecated in favor of `npmDev()`, `npmOptional()`, and `npmPeer()`.
