param([switch]$SkipBuild)
$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$runtimeDir = Join-Path $projectRoot '.local'
New-Item -ItemType Directory -Path $runtimeDir -Force | Out-Null
$configFile = Join-Path $runtimeDir 'config.json'
if (Test-Path -LiteralPath $configFile) {
    $localConfig = Get-Content -LiteralPath $configFile -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($entry in $localConfig.PSObject.Properties) {
        [Environment]::SetEnvironmentVariable($entry.Name, [string]$entry.Value, 'Process')
    }
}
if (-not $env:DB_PASSWORD) { throw 'Set DB_PASSWORD or create .local/config.json using dev.config.example.json.' }
if (-not $env:JWT_SECRET) {
    $secretBytes = New-Object byte[] 48
    $secretGenerator = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $secretGenerator.GetBytes($secretBytes) } finally { $secretGenerator.Dispose() }
    $env:JWT_SECRET = [Convert]::ToBase64String($secretBytes)
    if (-not $localConfig) { $localConfig = [pscustomobject]@{} }
    $localConfig | Add-Member -NotePropertyName JWT_SECRET -NotePropertyValue $env:JWT_SECRET -Force
    $localConfig | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath $configFile -Encoding UTF8
}
if (-not $env:DB_NAME) { $env:DB_NAME = 'wx_jkys_local' }
if (-not $env:DB_HOST) { $env:DB_HOST = '127.0.0.1' }
if (-not $env:DB_PORT) { $env:DB_PORT = '3306' }
$env:DB_URL = "jdbc:mysql://$($env:DB_HOST):$($env:DB_PORT)/$($env:DB_NAME)?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=GMT%2B8"
$env:UPLOAD_PATH = Join-Path $projectRoot 'wx_serve/data/upload'
$env:LOG_PATH = Join-Path $projectRoot 'wx_serve/logs'
$env:SERVER_PORT = '8090'
$env:REDIS_DATABASE = '1'
$env:VUE_APP_PROXY_TARGET = 'http://127.0.0.1:8090'

foreach ($serviceName in @('MySQL', 'Redis')) {
    $service = Get-Service -Name $serviceName -ErrorAction SilentlyContinue
    if ($service -and $service.Status -ne 'Running') { Start-Service -Name $serviceName }
}
& node (Join-Path $projectRoot 'scripts/prepare-local.js')
if ($LASTEXITCODE -ne 0) { throw 'Database preparation failed.' }

function Wait-Http([string]$Url, [int]$Seconds = 120) {
    $deadline = (Get-Date).AddSeconds($Seconds)
    do {
        try {
            $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 3
            if ($response.StatusCode -eq 200) { return }
        } catch { }
        Start-Sleep -Seconds 1
    } while ((Get-Date) -lt $deadline)
    throw "Timed out waiting for $Url. Check .local/*.log."
}

$backendDir = Join-Path $projectRoot 'wx_serve'
$frontendDir = Join-Path $projectRoot 'wx_admin'
$processFile = Join-Path $runtimeDir 'processes.json'
$started = @{}
if (Test-Path -LiteralPath $processFile) {
    $previous = Get-Content -LiteralPath $processFile -Raw | ConvertFrom-Json
    foreach ($entry in $previous.PSObject.Properties) { $started[$entry.Name] = $entry.Value }
}
foreach ($portNumber in @(8090, 8081)) {
    $listener = Get-NetTCPConnection -LocalPort $portNumber -State Listen -ErrorAction SilentlyContinue
    foreach ($connection in $listener) {
        $owned = @($started.Values) -contains $connection.OwningProcess
        $command = (Get-CimInstance Win32_Process -Filter "ProcessId = $($connection.OwningProcess)").CommandLine
        if (-not $owned -or $command -notlike "*$projectRoot*") {
            throw "Port $portNumber is occupied by another process."
        }
    }
}
if (-not (Get-NetTCPConnection -LocalPort 8090 -State Listen -ErrorAction SilentlyContinue)) {
    if (-not $SkipBuild) {
        Push-Location $backendDir
        try {
            & mvn -B -DskipTests package *> (Join-Path $runtimeDir 'build.log')
            if ($LASTEXITCODE -ne 0) { throw 'Backend build failed. Check .local/build.log.' }
        } finally { Pop-Location }
    }
    $jar = Join-Path $backendDir 'ruoyi-admin/target/ruoyi-admin.jar'
    if (-not (Test-Path -LiteralPath $jar)) { throw 'Backend JAR is missing. Run without -SkipBuild.' }
    $backend = Start-Process -FilePath (Get-Command java).Source -ArgumentList @('-Xms128m', '-Xmx512m', '-jar', "`"$jar`"", '--server.address=127.0.0.1', '--spring.profiles.active=druid,local') -WorkingDirectory $backendDir -WindowStyle Hidden -RedirectStandardOutput (Join-Path $runtimeDir 'backend.log') -RedirectStandardError (Join-Path $runtimeDir 'backend-error.log') -PassThru
    $started.backend = $backend.Id
    $started | ConvertTo-Json | Set-Content -LiteralPath $processFile -Encoding UTF8
}
Wait-Http 'http://127.0.0.1:8090/captchaImage'
if (-not (Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue)) {
    if (-not (Test-Path -LiteralPath (Join-Path $frontendDir 'node_modules/@vue/cli-service/bin/vue-cli-service.js'))) {
        Push-Location $frontendDir
        try {
            & npm ci --no-audit --no-fund *> (Join-Path $runtimeDir 'install.log')
            if ($LASTEXITCODE -ne 0) { throw 'Frontend install failed. Check .local/install.log.' }
        } finally { Pop-Location }
    }
    $cli = Join-Path $frontendDir 'node_modules/@vue/cli-service/bin/vue-cli-service.js'
    $frontend = Start-Process -FilePath (Get-Command node).Source -ArgumentList @("`"$cli`"", 'serve', '--host', '127.0.0.1', '--port', '8081') -WorkingDirectory $frontendDir -WindowStyle Hidden -RedirectStandardOutput (Join-Path $runtimeDir 'frontend.log') -RedirectStandardError (Join-Path $runtimeDir 'frontend-error.log') -PassThru
    $started.frontend = $frontend.Id
    $started | ConvertTo-Json | Set-Content -LiteralPath $processFile -Encoding UTF8
}
Wait-Http 'http://127.0.0.1:8081/'
Write-Host 'Admin: http://127.0.0.1:8081'
Write-Host 'API:   http://127.0.0.1:8090'
