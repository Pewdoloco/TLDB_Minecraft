param([switch]$Staged, [switch]$Models, [switch]$Tests, [switch]$Hook)
# TASK-0003: one entry point; direct checks need no third-party packages.
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$pythonCandidates = @()
$venvPython = Join-Path $projectRoot '.venv\Scripts\python.exe'
if (Test-Path -LiteralPath $venvPython) { $pythonCandidates += $venvPython }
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
    if ($Hook) {
        if (-not (Test-Path -LiteralPath $venvPython)) {
            throw 'Local pre-commit environment is missing. See docs/WORKFLOW.md for project-only setup.'
        }
        $env:PRE_COMMIT_HOME = Join-Path $projectRoot 'scratch\pre-commit-cache'
        & $venvPython -I -B -m pre_commit run --hook-stage pre-commit --all-files
        exit $LASTEXITCODE
    }
    $checkArgs = @('-I', '-B', 'scripts/check_project.py')
    if ($Staged) { $checkArgs += '--staged' }
    & $pythonPath @checkArgs
    $resultCode = $LASTEXITCODE
    if ($resultCode -eq 0) {
        $docArgs = @('-I', '-B', 'scripts/validate_docs.py')
        if ($Staged) { $docArgs += '--staged' }
        & $pythonPath @docArgs
        $resultCode = $LASTEXITCODE
    }
    if ($Tests -and $resultCode -eq 0) {
        $taskTemp = Join-Path $projectRoot 'scratch\qa-temp'
        [void][IO.Directory]::CreateDirectory($taskTemp)
        $env:TEMP = $taskTemp
        $env:TMP = $taskTemp
        foreach ($testScript in @('scripts/test_check_project.py', 'scripts/test_validate_docs.py', 'scripts/test_project_hook.py', 'scripts/test_server_smoke.py', 'scripts/test_patch_soundattract.py', 'scripts/test_profile_report.py')) {
            & $pythonPath -I -B $testScript
            if ($LASTEXITCODE -ne 0) { $resultCode = $LASTEXITCODE; break }
        }
    }
    if ($Models -and $resultCode -eq 0) {
        & $pythonPath -I -B scripts/visual_audit.py --models
        $resultCode = $LASTEXITCODE
    }
    exit $resultCode
} finally { Pop-Location }
