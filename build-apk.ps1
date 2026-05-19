$ErrorActionPreference = "Stop"

$sdkRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk"
$env:ANDROID_HOME = $sdkRoot
$env:ANDROID_SDK_ROOT = $sdkRoot
$env:Path = "$sdkRoot\platform-tools;" + [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path", "User")

.\tools\gradle-8.13\bin\gradle.bat assembleDebug

$apk = Join-Path (Get-Location) "app\build\outputs\apk\debug\app-debug.apk"
$copy = Join-Path (Get-Location) "PocketTodo-debug.apk"
Copy-Item -Force $apk $copy

Write-Host "APK built:"
Write-Host $copy
