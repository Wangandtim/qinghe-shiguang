$ErrorActionPreference = 'Stop'
$processFile = Join-Path $PSScriptRoot '.local/processes.json'
if (-not (Test-Path -LiteralPath $processFile)) { Write-Host 'No project processes recorded.'; return }
$projectProcesses = Get-Content -LiteralPath $processFile -Raw | ConvertFrom-Json
foreach ($entry in $projectProcesses.PSObject.Properties) {
    $process = Get-CimInstance Win32_Process -Filter "ProcessId = $($entry.Value)" -ErrorAction SilentlyContinue
    if ($process -and $process.CommandLine -like "*$PSScriptRoot*") {
        Stop-Process -Id $process.ProcessId -Force
        Write-Host "Stopped $($entry.Name)."
    }
}
Remove-Item -LiteralPath $processFile
