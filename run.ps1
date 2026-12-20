$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$bin = Join-Path $root "bin"
$lib = Join-Path $root "lib\*"

Set-Location $root
& "$root\build.ps1"
java -cp "$bin;$lib" com.blooddonor.Main
