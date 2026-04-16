# deploy_wildfly.ps1
# Compila y despliega web-front al WildFly que YA esta corriendo.
# No levanta WildFly. Si WildFly no responde, aborta con mensaje claro.

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$mgmtHost = '127.0.0.1'
$mgmtPort = 9990
$httpUrl  = 'http://localhost:8080/web-front/'

function Step($msg) { Write-Host ""; Write-Host "==> $msg" -ForegroundColor Cyan }
function Ok($msg)   { Write-Host "[OK]  $msg"            -ForegroundColor Green }
function Fail($msg) { Write-Host "[ERR] $msg"            -ForegroundColor Red }
function Warn($msg) { Write-Host "[!]   $msg"            -ForegroundColor Yellow }

function Test-WildflyRunning {
    $client = $null
    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $iar = $client.BeginConnect($mgmtHost, $mgmtPort, $null, $null)
        $ok  = $iar.AsyncWaitHandle.WaitOne(1500, $false)
        if ($ok -and $client.Connected) {
            $client.EndConnect($iar)
            return $true
        }
        return $false
    } catch {
        return $false
    } finally {
        if ($client) { try { $client.Close() } catch { } }
    }
}

Step "Verificando WildFly en ${mgmtHost}:${mgmtPort}..."
if (-not (Test-WildflyRunning)) {
    Fail "WildFly no esta corriendo."
    Warn "Levantalo primero desde el backend con standalone.bat:"
    Warn "  ..\web-back\src\main\java\org\utp\web\back\wildfly-39.0.1.Final\bin\standalone.bat"
    exit 2
}
Ok "WildFly detectado en puerto $mgmtPort."

Step "Compilando con Maven (mvn clean package)..."
& mvn -q clean package
if ($LASTEXITCODE -ne 0) {
    Fail "Maven fallo. Abortando deploy."
    exit 3
}
Ok "Compilacion exitosa."

Step "Desplegando en WildFly (mvn wildfly:deploy)..."
& mvn -q wildfly:deploy
if ($LASTEXITCODE -ne 0) {
    Fail "Deploy fallo."
    Warn "Si ves 'Authentication failed': agrega credenciales al plugin"
    Warn "  o invoca con: mvn wildfly:deploy -Dwildfly.username=USER -Dwildfly.password=PASS"
    exit 4
}
Ok "Deploy exitoso."

Write-Host ""
Write-Host "==============================================" -ForegroundColor Green
Write-Host " Frontend disponible en:"                       -ForegroundColor Green
Write-Host "   $httpUrl"                                    -ForegroundColor Yellow
Write-Host "==============================================" -ForegroundColor Green
exit 0
