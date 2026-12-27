# Run from the project root using JDK 17 and Kotlin CLI.
$ErrorActionPreference = 'Stop'
$root = (Get-Location).Path
$s = Join-Path $root 'app/src/main/java/ru/mindup'
$dest = Join-Path $root 'build/stand'
New-Item -ItemType Directory -Force "$dest/work/screens" | Out-Null
Get-Content "$s/MainActivity.kt" -Encoding UTF8 | Where-Object { $_ -notlike 'import android.*' } | Set-Content "$dest/MainActivity.kt" -Encoding UTF8
kotlinc "$root/tests/stand/Preview.kt" "$dest/MainActivity.kt" "$s/Training.kt" "$s/Forecast.kt" -nowarn -include-runtime -d "$dest/preview.jar"
if ($LASTEXITCODE) {throw 'Compilation failed'}
Push-Location $dest
try {
    java "-Djava.awt.headless=true" -jar preview.jar
    if ($LASTEXITCODE) {throw 'Preview failed'}
} finally { Pop-Location }
