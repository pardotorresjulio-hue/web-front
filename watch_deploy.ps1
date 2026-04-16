# watch_deploy.ps1
# Vigila src\ y pom.xml y dispara deploy_wildfly.ps1 cuando hay cambios.
# Windows only. No levanta WildFly.

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$deployScript = Join-Path $root 'deploy_wildfly.ps1'
$cooldownSec  = 3
$pollMs       = 500

function Is-Interesting($path) {
    if ([string]::IsNullOrEmpty($path)) { return $false }
    $norm = ($path -replace '/', '\')
    if ($norm.StartsWith($root, [StringComparison]::OrdinalIgnoreCase)) {
        $rel = $norm.Substring($root.Length).TrimStart('\')
    } else {
        $rel = $norm
    }

    # ignorados por carpeta
    if ($rel -like 'target\*')  { return $false }
    if ($rel -like '.git\*')    { return $false }
    if ($rel -like '.idea\*')   { return $false }
    if ($rel -like '.vscode\*') { return $false }

    # ignorados por extension de artefacto
    if ($rel -match '\.(class|war|jar)$') { return $false }

    # ignorar los propios scripts
    if ($rel -ieq 'start.bat')          { return $false }
    if ($rel -ieq 'watch_deploy.ps1')   { return $false }
    if ($rel -ieq 'deploy_wildfly.ps1') { return $false }

    # aceptar src\** y pom.xml en la raiz
    if ($rel -ieq 'pom.xml') { return $true }
    if ($rel -like 'src\*')  { return $true }

    return $false
}

function Invoke-Deploy($reason) {
    Write-Host ""
    Write-Host "[watch] >> Deploy disparado: $reason" -ForegroundColor Cyan
    & powershell.exe -ExecutionPolicy Bypass -NoProfile -File $deployScript
    $code = $LASTEXITCODE
    if ($code -eq 0) {
        Write-Host "[watch] << Deploy OK" -ForegroundColor Green
    } else {
        Write-Host "[watch] << Deploy fallo (exit $code). Se mantiene el watcher." -ForegroundColor Yellow
    }
}

# Cola compartida: las dos FileSystemWatcher empujan FullPath aqui.
$queue = [System.Collections.Concurrent.ConcurrentQueue[string]]::new()

$handler = {
    try {
        $q = $Event.MessageData
        $q.Enqueue($EventArgs.FullPath)
    } catch { }
}

function Make-Watcher($path, $filter, $subdirs) {
    $w = New-Object System.IO.FileSystemWatcher
    $w.Path = $path
    if ($filter) { $w.Filter = $filter }
    $w.IncludeSubdirectories = [bool]$subdirs
    $w.NotifyFilter = [System.IO.NotifyFilters]'FileName, LastWrite, Size, DirectoryName'
    $w.InternalBufferSize = 65536
    $w.EnableRaisingEvents = $true
    return $w
}

$srcPath = Join-Path $root 'src'
if (-not (Test-Path $srcPath)) {
    New-Item -ItemType Directory -Path $srcPath -Force | Out-Null
}

$watchers = @(
    (Make-Watcher $srcPath ''        $true),
    (Make-Watcher $root    'pom.xml' $false)
)

$subs = @()
foreach ($w in $watchers) {
    foreach ($evt in @('Changed','Created','Deleted','Renamed')) {
        $subs += Register-ObjectEvent -InputObject $w -EventName $evt -MessageData $queue -Action $handler
    }
}

Write-Host "=============================================="
Write-Host " web-front :: autodeploy watcher" -ForegroundColor Yellow
Write-Host "=============================================="
Write-Host "[watch] Raiz:      $root"
Write-Host "[watch] Vigila:    src\**, pom.xml"
Write-Host "[watch] Ignora:    target\, .git\, .idea\, .vscode\, *.class, *.war, *.jar, scripts propios"
Write-Host "[watch] Cooldown:  $cooldownSec s"
Write-Host "[watch] Salir:     Ctrl+C"
Write-Host ""

# Deploy inicial
Invoke-Deploy 'arranque inicial'

# Drenar eventos generados durante el build inicial
[string]$sink = $null
while ($queue.TryDequeue([ref]$sink)) { }

$lastTrigger = [DateTime]::MinValue

try {
    while ($true) {
        Start-Sleep -Milliseconds $pollMs

        # Drenar la cola y quedarse con el ultimo path interesante
        $triggerPath = $null
        [string]$item = $null
        while ($queue.TryDequeue([ref]$item)) {
            if (Is-Interesting $item) { $triggerPath = $item }
        }

        if (-not $triggerPath) { continue }

        $now = Get-Date
        if (($now - $lastTrigger).TotalSeconds -lt $cooldownSec) { continue }
        $lastTrigger = $now

        $label = try {
            (Resolve-Path -Relative $triggerPath -ErrorAction Stop).ToString()
        } catch {
            $triggerPath
        }

        Invoke-Deploy $label

        # Drenar eventos acumulados durante el deploy
        [string]$item = $null
        while ($queue.TryDequeue([ref]$item)) { }
    }
} finally {
    foreach ($s in $subs) {
        try { Unregister-Event -SourceIdentifier $s.Name -ErrorAction SilentlyContinue } catch { }
        try { Remove-Job $s -ErrorAction SilentlyContinue } catch { }
    }
    foreach ($w in $watchers) {
        try { $w.EnableRaisingEvents = $false } catch { }
        try { $w.Dispose() } catch { }
    }
}
