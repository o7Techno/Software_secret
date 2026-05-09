param(
  [string]$KeePassXcExe,
  [string]$WinAppDriverUrl
)

$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
$mvn = & (Join-Path $PSScriptRoot "bootstrap-maven.ps1")

if ($WinAppDriverUrl) {
  $env:WINAPPDRIVER_URL = $WinAppDriverUrl
} elseif (-not $env:WINAPPDRIVER_URL) {
  $env:WINAPPDRIVER_URL = "http://127.0.0.1:4723"
}

if ($KeePassXcExe) {
  $env:KEEPASSXC_EXE = $KeePassXcExe
}

if (-not $env:KEEPASSXC_EXE) {
  $commonPaths = @(
    "C:\Program Files\KeePassXC\KeePassXC.exe",
    "C:\Program Files (x86)\KeePassXC\KeePassXC.exe"
  )

  foreach ($p in $commonPaths) {
    if (Test-Path $p) {
      $env:KEEPASSXC_EXE = $p
      break
    }
  }
}

if (-not $env:KEEPASSXC_EXE) {
  throw "KEEPASSXC_EXE is not set and KeePassXC was not found in common install paths. Example: .\scripts\run-tests.ps1 -KeePassXcExe 'C:\Program Files\KeePassXC\KeePassXC.exe'"
}

Push-Location $repoRoot
try {
  & $mvn "-Dtest=KeePassXcE2eTest,KeePassXcUnlockNegativeTest,KeePassXcSearchNegativeTest" test
  Write-Host ""
  Write-Host "Reports:"
  Write-Host "  $repoRoot\target\surefire-reports"
}
finally {
  Pop-Location
}

