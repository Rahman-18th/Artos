$ErrorActionPreference = "Stop"

$RepoRoot = Split-Path -Parent $PSScriptRoot
$CrateDir = Join-Path $RepoRoot "rust\artos-core"

$prevRustflags = $env:RUSTFLAGS
if (Test-Path "D:\rust\cargo\bin") {
    $env:RUSTUP_HOME = "D:\rust\rustup"
    $env:CARGO_HOME = "D:\rust\cargo"
    $w64bin = "D:\rust\w64devkit\bin"
    if (Test-Path "$w64bin\gcc.exe") {
        $env:CC = "$w64bin\gcc.exe"
        $env:AR = "$w64bin\ar.exe"
    }
    $env:RUSTFLAGS = "-C link-self-contained=yes"
    $env:PATH = "D:\rust\cargo\bin;$w64bin;" + $env:PATH
}

Push-Location $CrateDir
try {
    & cargo test
    if ($LASTEXITCODE -ne 0) {
        throw "cargo test gagal"
    }
} finally {
    if ($null -eq $prevRustflags) {
        Remove-Item Env:RUSTFLAGS -ErrorAction SilentlyContinue
    } else {
        $env:RUSTFLAGS = $prevRustflags
    }
    Pop-Location
}
