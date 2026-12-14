$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$patterns = @(
  "ghp_[A-Za-z0-9]{20,}",
  "github_pat_[A-Za-z0-9_]{20,}",
  "sk-[A-Za-z0-9]{20,}",
  "AKIA[0-9A-Z]{16}",
  "-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----"
)
$files = Get-ChildItem -LiteralPath $root -Recurse -File |
  Where-Object { $_.FullName -notmatch '\\(node_modules|target|dist|\.git|__pycache__|\.pytest_cache)\\' }
$hits = @()
foreach ($file in $files) {
  foreach ($pattern in $patterns) {
    $match = Select-String -LiteralPath $file.FullName -Pattern $pattern -AllMatches -ErrorAction SilentlyContinue
    if ($match) { $hits += $match }
  }
}
if ($hits.Count -gt 0) {
  $hits | ForEach-Object { Write-Host "$($_.Path):$($_.LineNumber): potential secret" }
  throw "Potential secrets detected."
}
Write-Host "No high-confidence secret patterns found."
