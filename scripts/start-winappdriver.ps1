param(
  [string]$WinAppDriverExe = "C:\Program Files (x86)\Windows Application Driver\WinAppDriver.exe",
  [string]$HostIp = "127.0.0.1",
  [int]$Port = 4723
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $WinAppDriverExe)) {
  throw "WinAppDriver.exe not found at: $WinAppDriverExe"
}

& $WinAppDriverExe $HostIp $Port

