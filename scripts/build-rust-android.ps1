param(
    [switch]$Debug
)

$ErrorActionPreference = "Stop"

$RepoRoot = Split-Path -Parent $PSScriptRoot
$CrateDir = Join-Path $RepoRoot "rust\artos-core"
$JniLibsDir = Join-Path $RepoRoot "app\src\main\jniLibs"

# Use Rust installed on D:\ if present
if (Test-Path "D:\rust\cargo\bin") {
    $env:RUSTUP_HOME = "D:\rust\rustup"
    $env:CARGO_HOME = "D:\rust\cargo"
    $env:PATH = "D:\rust\cargo\bin;" + $env:PATH
}

# Locate Android NDK
$NdkRoot = $env:ANDROID_NDK_HOME
if (-not $NdkRoot -or -not (Test-Path $NdkRoot)) {
    $SdkRoot = $env:ANDROID_HOME
    if (-not $SdkRoot) { $SdkRoot = $env:ANDROID_SDK_ROOT }
    if (-not $SdkRoot) { $SdkRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk" }
    $NdkParent = Join-Path $SdkRoot "ndk"
    if (-not (Test-Path $NdkParent)) {
        throw "Android NDK tidak ditemukan di $NdkParent. Set ANDROID_NDK_HOME terlebih dahulu."
    }
    $LatestNdk = Get-ChildItem -Path $NdkParent -Directory | Sort-Object Name -Descending | Select-Object -First 1
    if (-not $LatestNdk) {
        throw "Tidak ada folder versi NDK di $NdkParent"
    }
    $NdkRoot = $LatestNdk.FullName
}

$ToolchainBin = Join-Path $NdkRoot "toolchains\llvm\prebuilt\windows-x86_64\bin"
if (-not (Test-Path $ToolchainBin)) {
    throw "NDK LLVM toolchain tidak ditemukan di $ToolchainBin"
}

Write-Host "Using Android NDK: $NdkRoot"

$ProfileDir = if ($Debug) { "debug" } else { "release" }

$Targets = @(
    @{ RustTarget = "aarch64-linux-android";    Abi = "arm64-v8a";   CcPrefix = "aarch64-linux-android24-clang" },
    @{ RustTarget = "armv7-linux-androideabi";  Abi = "armeabi-v7a"; CcPrefix = "armv7a-linux-androideabi24-clang" },
    @{ RustTarget = "x86_64-linux-android";     Abi = "x86_64";      CcPrefix = "x86_64-linux-android24-clang" }
)

$ArPath = Join-Path $ToolchainBin "llvm-ar.exe"

# Ensure host Windows RUSTFLAGS (e.g. from test-rust.ps1) never leak into Android targets
Remove-Item Env:RUSTFLAGS -ErrorAction SilentlyContinue

Push-Location $CrateDir
try {
    foreach ($t in $Targets) {
        $rustTarget = $t.RustTarget
        $abi = $t.Abi
        $ccCmd = Join-Path $ToolchainBin ($t.CcPrefix + ".cmd")
        if (-not (Test-Path $ccCmd)) {
            throw "Compiler tidak ditemukan: $ccCmd"
        }

        $envTargetUpper = $rustTarget.ToUpper().Replace("-", "_")
        $envTargetLower = $rustTarget.Replace("-", "_")

        Set-Item -Path "Env:CC_$envTargetLower" -Value $ccCmd
        Set-Item -Path "Env:AR_$envTargetLower" -Value $ArPath
        Set-Item -Path "Env:CARGO_TARGET_${envTargetUpper}_LINKER" -Value $ccCmd

        Write-Host "`n==> Building artos-core for $rustTarget ($abi)..."
        if ($Debug) {
            & cargo build --target $rustTarget
        } else {
            & cargo build --target $rustTarget --release
        }
        if ($LASTEXITCODE -ne 0) {
            throw "Cargo build gagal untuk target $rustTarget"
        }

        $soSrc = Join-Path $CrateDir "target\$rustTarget\$ProfileDir\libartos_core.so"
        $abiOutDir = Join-Path $JniLibsDir $abi
        New-Item -ItemType Directory -Force -Path $abiOutDir | Out-Null
        Copy-Item -Path $soSrc -Destination (Join-Path $abiOutDir "libartos_core.so") -Force
        Write-Host "    Copied -> $abiOutDir\libartos_core.so"
    }
} finally {
    Pop-Location
}

Write-Host "`nDone! All Android JNI libraries built successfully."
