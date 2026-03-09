param(
    [string]$JwtSecret = "troque-este-segredo",
    [switch]$Wait,
    [switch]$OpenBrowser
)

$ErrorActionPreference = "Stop"

$rootDir = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$runnerScript = Join-Path $PSScriptRoot "run-service.ps1"

if (-not (Test-Path $runnerScript)) {
    throw "Script auxiliar nao encontrado: $runnerScript"
}

$powershellExe = $null
$psCmd = Get-Command powershell.exe -ErrorAction SilentlyContinue
if ($psCmd) {
    $powershellExe = $psCmd.Source
}

if (-not $powershellExe) {
    $pwshCmd = Get-Command pwsh.exe -ErrorAction SilentlyContinue
    if ($pwshCmd) {
        $powershellExe = $pwshCmd.Source
    }
}

if (-not $powershellExe) {
    throw "Nao foi possivel localizar powershell.exe ou pwsh.exe no PATH."
}

$services = @(
    @{ Name = "event-service";   Dir = "event-service";   NeedsJwt = $false },
    @{ Name = "payment-service"; Dir = "payment-service"; NeedsJwt = $false },
    @{ Name = "order-service";   Dir = "order-service";   NeedsJwt = $false },
    @{ Name = "api-gateway";     Dir = "api-gateway";     NeedsJwt = $true }
)

function Start-ServiceProcess {
    param([hashtable]$Service)

    $servicePath = Join-Path $rootDir $Service.Dir
    $gradleWrapper = Join-Path $servicePath "gradlew.bat"

    if (-not (Test-Path $gradleWrapper)) {
        throw "gradlew.bat nao encontrado em $servicePath"
    }

    $args = @(
        "-NoExit",
        "-ExecutionPolicy", "Bypass",
        "-File", $runnerScript,
        "-ServicePath", $servicePath,
        "-ServiceName", $Service.Name
    )

    if ($Service.NeedsJwt) {
        $args += @("-JwtSecret", $JwtSecret)
    }

    return Start-Process `
        -FilePath $powershellExe `
        -ArgumentList $args `
        -PassThru
}

$started = @()
foreach ($service in $services) {
    $proc = Start-ServiceProcess -Service $service
    $started += [pscustomobject]@{
        Service = $service.Name
        Pid     = $proc.Id
        Path    = (Join-Path $rootDir $service.Dir)
    }
}

Write-Host ""
Write-Host "Servicos iniciados:"
$started | Format-Table -AutoSize

function Wait-ServiceUp {
    param(
        [string]$Name,
        [string]$Url,
        [int]$TimeoutSeconds = 120
    )

    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        try {
            $resp = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 3 -ErrorAction Stop
            if ($resp.StatusCode -ge 200 -and $resp.StatusCode -lt 500) {
                Write-Host "[OK] $Name em $Url"
                return $true
            }
        } catch {
            Start-Sleep -Seconds 2
        }
    }

    Write-Host "[WARN] $Name nao respondeu em ate $TimeoutSeconds s ($Url)"
    return $false
}

Write-Host ""
Write-Host "Aguardando servicos ficarem prontos..."
Wait-ServiceUp -Name "event-service" -Url "http://localhost:8081/" | Out-Null
Wait-ServiceUp -Name "order-service" -Url "http://localhost:8082/actuator/health" | Out-Null
Wait-ServiceUp -Name "payment-service" -Url "http://localhost:8083/actuator/health" | Out-Null
Wait-ServiceUp -Name "api-gateway" -Url "http://localhost:8084/actuator/health" | Out-Null

if ($OpenBrowser) {
    Start-Process "http://localhost:8084/"
}

if ($Wait) {
    Write-Host ""
    Write-Host "Aguardando processos finalizarem..."
    Wait-Process -Id $started.Pid
}
