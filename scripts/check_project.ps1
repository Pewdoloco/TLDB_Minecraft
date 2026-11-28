param([switch]$Staged, [switch]$Models)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$pythonCandidates = @()
$command = Get-Command python.exe -ErrorAction SilentlyContinue
if ($command) { $pythonCandidates += $command.Source }
$pythonCandidates += @(Get-ChildItem -Path "$env:LOCALAPPDATA\Programs\Python\Python*\python.exe" -ErrorAction SilentlyContinue | Select-Object -ExpandProperty FullName)
$pythonPath = $null
foreach ($candidate in ($pythonCandidates | Select-Object -Unique)) {
    & $candidate -I -c 'import sys; sys.exit(0 if sys.version_info >= (3,11) else 1)' 2>$null
    if ($LASTEXITCODE -eq 0) { $pythonPath = $candidate; break }
}
if (-not $pythonPath) { throw 'Python 3.11+ was not found. Install Python or add it to PATH.' }
Push-Location $projectRoot
try {
    $checkArgs = @('-I', '-B', 'scripts/check_project.py')
    if ($Staged) { $checkArgs += '--staged' }
    & $pythonPath @checkArgs
    $resultCode = $LASTEXITCODE
    if ($Models -and $resultCode -eq 0) {
        & $pythonPath -I -B scripts/visual_audit.py --models
        $resultCode = $LASTEXITCODE
    }
    exit $resultCode
} finally { Pop-Location }
