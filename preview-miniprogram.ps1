param([switch]$SyncOnly)
$ErrorActionPreference = 'Stop'
$source = Join-Path $PSScriptRoot 'wx_healthy_diet'
$preview = Join-Path $PSScriptRoot '.local/miniprogram-preview'
$previewAppId = $env:MINIPROGRAM_PREVIEW_APPID
$existingConfig = Join-Path $preview 'project.config.json'
if (-not $previewAppId -and (Test-Path -LiteralPath $existingConfig)) {
    $previous = Get-Content -LiteralPath $existingConfig -Raw -Encoding UTF8 | ConvertFrom-Json
    $previewAppId = $previous.appid
}
New-Item -ItemType Directory -Path $preview -Force | Out-Null
Get-ChildItem -LiteralPath $source | Where-Object { $_.Name -ne 'node_modules' } | Copy-Item -Destination $preview -Recurse -Force
$configPath = Join-Path $preview 'project.config.json'
$config = Get-Content -LiteralPath $configPath -Raw -Encoding UTF8 | ConvertFrom-Json
$config.appid = if ($previewAppId) { $previewAppId } else { 'touristappid' }
$config | Add-Member -NotePropertyName projectname -NotePropertyValue '青禾食光本地预览' -Force
$config | ConvertTo-Json -Depth 20 | Set-Content -LiteralPath $configPath -Encoding UTF8
$privatePath = Join-Path $preview 'project.private.config.json'
$privateConfig = if (Test-Path -LiteralPath $privatePath) { Get-Content -LiteralPath $privatePath -Raw -Encoding UTF8 | ConvertFrom-Json } else { [pscustomobject]@{} }
if (-not $privateConfig.setting) { $privateConfig | Add-Member -NotePropertyName setting -NotePropertyValue ([pscustomobject]@{}) }
foreach ($pair in @{ compileHotReLoad = $true; urlCheck = $false; ignoreDevUnusedFiles = $false; ignoreUploadUnusedFiles = $false }.GetEnumerator()) {
    $privateConfig.setting | Add-Member -NotePropertyName $pair.Key -NotePropertyValue $pair.Value -Force
}
$privateConfig | ConvertTo-Json -Depth 20 | Set-Content -LiteralPath $privatePath -Encoding UTF8
if ($SyncOnly) { Write-Host "Synced source to $preview"; return }
$cli = @(
    'D:\WeChatDevTools\cli.bat',
    'D:\Program Files (x86)\Tencent\微信web开发者工具\cli.bat',
    'C:\Program Files (x86)\Tencent\微信web开发者工具\cli.bat'
) | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
if (-not $cli) { throw "Cannot find WeChat DevTools cli.bat; update the CLI path in this script and re-run." }
& $cli close --project $preview
$closeDeadline = (Get-Date).AddSeconds(20)
do {
    Start-Sleep -Milliseconds 500
    $projectWindows = @(Get-Process -Name wechatdevtools -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -match '青禾食光|wx_healthy_diet' })
} while ($projectWindows.Count -gt 0 -and (Get-Date) -lt $closeDeadline)
& $cli open --project $preview
if ($LASTEXITCODE -ne 0) { throw 'WeChat DevTools could not open the local preview.' }
