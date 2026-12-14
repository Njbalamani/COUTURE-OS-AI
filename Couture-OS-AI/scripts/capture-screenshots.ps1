$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$out = Join-Path $root "assets\screenshots"
New-Item -ItemType Directory -Path $out -Force | Out-Null

$edge = @(
  "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe",
  "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe",
  "$env:LOCALAPPDATA\Microsoft\Edge\Application\msedge.exe"
) | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1

if (-not $edge) { throw "Microsoft Edge was not found; capture screenshots manually in a browser." }

& $edge --headless --disable-gpu --hide-scrollbars --window-size=1440,1000 --screenshot="$out\login.png" "http://127.0.0.1:5173/login"
& $edge --headless --disable-gpu --hide-scrollbars --window-size=1440,1000 --screenshot="$out\public-showroom.png" "http://127.0.0.1:5173/showcase/aurora-runway"
Write-Host "Screenshots written to $out"
