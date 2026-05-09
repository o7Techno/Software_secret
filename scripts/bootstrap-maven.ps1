$ErrorActionPreference = "Stop"

$toolsDir = Join-Path $PSScriptRoot "..\.tools"
$mavenVersion = "3.9.9"
$mavenDir = Join-Path $toolsDir "apache-maven-$mavenVersion"
$mvnCmd = Join-Path $mavenDir "bin\mvn.cmd"

if (-not (Test-Path $mvnCmd)) {
  New-Item -ItemType Directory -Force -Path $toolsDir | Out-Null

  $zipName = "apache-maven-$mavenVersion-bin.zip"
  $zipPath = Join-Path $toolsDir $zipName
  $downloadUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/$zipName"

  Write-Host "Downloading Maven $mavenVersion..."
  Invoke-WebRequest -Uri $downloadUrl -OutFile $zipPath

  Write-Host "Extracting Maven..."
  Expand-Archive -Path $zipPath -DestinationPath $toolsDir -Force
}

Write-Output $mvnCmd

