$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$src = Join-Path $root "src"
$bin = Join-Path $root "bin"
$res = Join-Path $root "resources"
$lib = Join-Path $root "lib\*"

if (!(Test-Path $bin)) { New-Item -ItemType Directory -Path $bin | Out-Null }

$sourcesFile = Join-Path $root "sources.txt"
Get-ChildItem -Path $src -Recurse -Filter "*.java" | ForEach-Object { "`"$($_.FullName -replace '\\', '/')`"" } | Set-Content -Path $sourcesFile -Encoding ASCII

javac -encoding UTF-8 -cp "$lib" -d "$bin" "@$sourcesFile"
$exitCode = $LASTEXITCODE
Remove-Item $sourcesFile -ErrorAction SilentlyContinue
if ($exitCode -ne 0) {
    throw "javac compilation failed with exit code $exitCode"
}

if (Test-Path $res) {
    Copy-Item -Path (Join-Path $res "*") -Destination $bin -Recurse -Force
}

Write-Host "Build succeeded!" -ForegroundColor Green
