$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
$mvn = & (Join-Path $PSScriptRoot "bootstrap-maven.ps1")

Push-Location $repoRoot
try {
  & $mvn "-Dtest=TestConfigTest,WinAppSessionFactoryTest" test
  Write-Host ""
  Write-Host "Reports:"
  Write-Host "  $repoRoot\target\surefire-reports"
}
finally {
  Pop-Location
}

