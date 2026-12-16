# artos-core (Rust)

Core domain logic, deterministic integer financial calculations (`i64`), Argon2 password hashing, and safe SQLite storage/migration (`rusqlite`) for **Artos**.

## Run Unit Tests

From the repository root:

```powershell
.\scripts\test-rust.ps1
```

## Cross-Compile for Android (`libartos_core.so`)

From the repository root:

```powershell
.\scripts\build-rust-android.ps1
```

This compiles `libartos_core.so` for `arm64-v8a`, `armeabi-v7a`, and `x86_64` using the installed Android NDK and copies them into `app/src/main/jniLibs/`.
