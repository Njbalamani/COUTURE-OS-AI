param(
  [string]$Backend = "http://127.0.0.1:8080",
  [string]$Ai = "http://127.0.0.1:8000"
)
$ErrorActionPreference = "Stop"

$aiHealth = Invoke-RestMethod -Uri "$Ai/health" -TimeoutSec 10
if ($aiHealth.status -ne "ok") { throw "AI health check failed." }
Write-Host "AI: $($aiHealth.status) / $($aiHealth.modelVersion)"

$login = Invoke-RestMethod -Method Post -Uri "$Backend/api/auth/login" -ContentType "application/json" -Body (@{
  tenantSlug = "maison-aurelia"
  email = "admin@coutureos.ai"
  password = "Couture#2026"
} | ConvertTo-Json) -TimeoutSec 15

$headers = @{ Authorization = "Bearer $($login.token)" }
$dashboard = Invoke-RestMethod -Uri "$Backend/api/analytics/dashboard" -Headers $headers -TimeoutSec 15
$showroom = Invoke-RestMethod -Uri "$Backend/api/public/showrooms/aurora-runway" -TimeoutSec 15
Write-Host "Backend: dashboard loaded for $($login.user.email); showroom=$($showroom.showroom.name); garments=$($dashboard.summary.garments)"
