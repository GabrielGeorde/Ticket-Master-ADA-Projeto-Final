@echo off
setlocal

set "ROOT_DIR=%~dp0"
set "PS_SCRIPT=%ROOT_DIR%scripts\start-all-services.ps1"

if not exist "%PS_SCRIPT%" (
  echo [ERRO] Script nao encontrado: "%PS_SCRIPT%"
  pause
  exit /b 1
)

set "JWT_SECRET=%~1"
if "%JWT_SECRET%"=="" set "JWT_SECRET=troque-este-segredo"

powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%PS_SCRIPT%" -JwtSecret "%JWT_SECRET%" -OpenBrowser
if errorlevel 1 (
  echo.
  echo [ERRO] Falha ao iniciar os servicos.
  pause
  exit /b 1
)

echo.
echo Servicos iniciados. Pode fechar esta janela.
endlocal
