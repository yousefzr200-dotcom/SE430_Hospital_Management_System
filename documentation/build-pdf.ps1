# Runs all tests, measures coverage and builds the PDF from the results.
# Usage, from the project folder:  powershell -ExecutionPolicy Bypass -File documentation\build-pdf.ps1
# Add -SkipTests to reuse the results of the last complete test run.
param([switch]$SkipTests)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

if (-not $SkipTests) {
    .\mvnw.cmd -B clean test
    if ($LASTEXITCODE -ne 0) { throw 'The tests failed, so no documentation was built.' }
}

java -cp 'target\test-classes;target\classes' com.se430.hms.report.DocumentationGenerator
if ($LASTEXITCODE -ne 0) { throw 'The documentation could not be generated.' }

$edge = @("${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe",
          "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe") | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $edge) { throw 'Microsoft Edge is needed to print the PDF.' }
$pdf = Join-Path (Get-Location) 'documentation\SE430_Hospital_Management_System.pdf'
$page = ([Uri](Join-Path (Get-Location) 'target\documentation.html')).AbsoluteUri
$edgeProfile = Join-Path (Get-Location) 'target\edge-profile'
$options = '--headless', '--disable-gpu', '--no-pdf-header-footer', "--user-data-dir=`"$edgeProfile`"", "--print-to-pdf=`"$pdf`"", $page
$started = Get-Date
Start-Process $edge -ArgumentList $options -Wait
if (-not (Test-Path $pdf) -or (Get-Item $pdf).LastWriteTime -lt $started) { throw 'The PDF was not written. Close it if it is open in a viewer.' }
Write-Host "Created $pdf"
