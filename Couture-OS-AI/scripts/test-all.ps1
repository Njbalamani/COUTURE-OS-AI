$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

Write-Host "== Frontend =="
Push-Location (Join-Path $root "frontend")
try { & npm.cmd test -- --run } finally { Pop-Location }

Write-Host "== Backend =="
Push-Location (Join-Path $root "backend")
try { & .\mvnw.cmd -q test } finally { Pop-Location }

Write-Host "== AI engine =="
Push-Location (Join-Path $root "ai-engine")
try { & python -m pytest -q } finally { Pop-Location }

Write-Host "All configured test suites completed."
