$ErrorActionPreference = "Stop"

$sdkRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk"
$env:Path = "$sdkRoot\platform-tools;" + [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")

$apk = Join-Path (Get-Location) "app\build\outputs\apk\debug\app-debug.apk"

if (-not (Test-Path $apk)) {
    .\build-apk.ps1
}

adb install -r $apk
