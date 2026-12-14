$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

Write-Host "== Frontend production build =="
Push-Location (Join-Path $root "frontend")
try { & npm.cmd run build } finally { Pop-Location }

Write-Host "== Backend package =="
Push-Location (Join-Path $root "backend")
try { & .\mvnw.cmd -q -DskipTests package } finally { Pop-Location }

Write-Host "Build artefacts are ready in frontend/dist and backend/target."
