param(
    [Parameter(Mandatory = $true)]
    [string]$ServicePath,

    [Parameter(Mandatory = $true)]
    [string]$ServiceName,

    [string]$JwtSecret
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $ServicePath)) {
    throw "Diretorio do servico nao encontrado: $ServicePath"
}

Set-Location $ServicePath

if ($Host -and $Host.UI -and $Host.UI.RawUI) {
    $Host.UI.RawUI.WindowTitle = "EventMaster - $ServiceName"
}

if ($PSBoundParameters.ContainsKey("JwtSecret")) {
    $env:JWT_SECRET = $JwtSecret
}

Write-Host "Iniciando $ServiceName em $ServicePath"
Write-Host "Comando: .\gradlew.bat bootRun"

& .\gradlew.bat bootRun
