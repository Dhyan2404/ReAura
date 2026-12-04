$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '..')
try {
  dotnet publish windows-compact/Regain.csproj -c Release -r win-x64 --self-contained true -o build/windows-full
  Write-Host 'Native Windows output: build/windows-full/Dhyan.exe. Keep the whole folder together. Character art and QR library are embedded.'
} finally { Pop-Location }
