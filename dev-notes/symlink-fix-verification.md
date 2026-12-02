# Verification — `File.createSymlink` dangling-symlink fix

Date: 2026-12-02 · Commit: `96ef1dc` (Fix: Harden File extension helpers)
File: `app-common/src/main/java/com/kmtech/spacetidy/common/files/core/local/FileExtensionsBase.kt`

## What changed
`createSymlink` previously returned `this.exists()` to confirm success. `File.exists()` **follows** the
symlink, so a successfully-created **dangling** symlink (pointing at a target that does not exist yet) was
reported as a failure. The fix verifies with `isSymbolicLink()` (`Files.isSymbolicLink`, **NOFOLLOW**) and
wraps `Os.symlink` in try/catch so an `ErrnoException` returns `false` instead of propagating.

```kotlin
fun File.createSymlink(target: File): Boolean = try {
    Os.symlink(target.path, this.path)
    isSymbolicLink()   // NOFOLLOW — dangling target still counts as created
} catch (e: Exception) {
    log(TAG, WARN) { "createSymlink($this -> $target) failed: $e" }
    false
}
```

## How it was verified
The literal Kotlin call could not be exercised off-device (the method uses `android.system.Os`, absent from
JVM unit tests; the Windows host also refuses symlink creation without privilege). It was instead verified on a
connected Android device by reproducing the exact OS primitive the two methods wrap — a dangling symlink, then
follow (stat, = `exists()`) vs nofollow (lstat, = `isSymbolicLink()`):

```
$ ln -s missing_target mylink
$ ls -l mylink                 # lrwxrwxrwx ... mylink -> missing_target   (the link exists)
follow  (stat -L / exists())        -> FALSE   (target missing)  → old code wrongly returned false
nofollow(test -L / isSymbolicLink()) -> TRUE                      → new code returns true (correct)
```

## Result
Confirmed: the old `exists()`-based check returned `false` for a created dangling symlink (the bug); the new
`isSymbolicLink()`-based check returns `true`. `createSymlink` now reports success correctly.

A full on-device instrumented test (`androidTest`) exercising `File.createSymlink` directly is a possible
follow-up if this path warrants a permanent regression test.
