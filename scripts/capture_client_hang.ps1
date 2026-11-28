param(
    [ValidateRange(1, 7200)][int]$TimeoutSeconds = 1800,
    [string]$StatusFile = ''
)

# One-shot local diagnostic. Never kills Minecraft or changes its settings.
# Command lines are used only to identify this profile; they are never saved.
$ErrorActionPreference = 'Stop'
$packRoot = Split-Path -Parent $PSScriptRoot
$pack = Get-Content -Raw -LiteralPath (Join-Path $packRoot 'modpack.json') | ConvertFrom-Json
$clientRoot = [IO.Path]::GetFullPath($pack.paths.client).TrimEnd('\')
$jcmd = Join-Path (Split-Path -Parent $pack.java) 'jcmd.exe'
if (-not (Test-Path -LiteralPath $jcmd)) { throw 'JDK jcmd.exe is missing.' }
if (-not $StatusFile) { $StatusFile = Join-Path $packRoot 'scratch/hang-monitor.json' }
$StatusFile = [IO.Path]::GetFullPath($StatusFile)
[void][IO.Directory]::CreateDirectory((Split-Path -Parent $StatusFile))

function Write-MonitorStatus([string]$State, [hashtable]$Details = @{}) {
    $record = @{ state = $State; time = (Get-Date).ToString('o'); monitor_pid = $PID }
    foreach ($key in $Details.Keys) { $record[$key] = $Details[$key] }
    $record | ConvertTo-Json | Set-Content -LiteralPath $StatusFile -Encoding utf8
}

$identityCache = @{}
function Test-ProfileClient([int]$CandidateId) {
    if ($identityCache.ContainsKey($CandidateId)) { return $identityCache[$CandidateId] }
    # CurseForge may put all arguments in an @argfile, so its command line need
    # not contain --gameDir. Inspect only JVM identity in memory, without saving
    # sun.java.command (which can contain access tokens) or other properties.
    $info = [Diagnostics.ProcessStartInfo]::new()
    $info.FileName = $jcmd
    $info.Arguments = "$CandidateId VM.system_properties"
    $info.UseShellExecute = $false
    $info.CreateNoWindow = $true
    $info.WindowStyle = [Diagnostics.ProcessWindowStyle]::Hidden
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    $probe = [Diagnostics.Process]::new()
    $probe.StartInfo = $info
    try {
        [void]$probe.Start()
        $stdoutTask = $probe.StandardOutput.ReadToEndAsync()
        $stderrTask = $probe.StandardError.ReadToEndAsync()
        if (-not $probe.WaitForExit(5000)) { $probe.Kill(); return $false }
        $properties = $stdoutTask.GetAwaiter().GetResult()
        [void]$stderrTask.GetAwaiter().GetResult()
        $directoryMatch = [regex]::Match($properties, '(?m)^user\.dir=(.*)\r?$')
        $directory = $directoryMatch.Groups[1].Value.Trim().Replace('\:', ':').Replace('\\', '\')
        $isGame = $properties -match '(?m)^sun\.java\.command=(cpw\.mods\.bootstraplauncher\.BootstrapLauncher|net\.minecraft\.client\.main\.Main)(\s|$)'
        $matchesProfile = $directory.Equals($clientRoot, [StringComparison]::OrdinalIgnoreCase) -and $isGame
        $identityCache[$CandidateId] = $matchesProfile
        return $matchesProfile
    } finally { $probe.Dispose() }
}

function Find-ProfileClient {
    $profileCandidates = @(Get-CimInstance Win32_Process -Filter "Name='javaw.exe'" |
        Where-Object {
            $_.ExecutablePath -and
            $_.ExecutablePath.Replace('/', '\').StartsWith('D:\Games\curseforge\', [StringComparison]::OrdinalIgnoreCase) -and
            (Test-ProfileClient -CandidateId $_.ProcessId)
        })
    if ($profileCandidates.Count -gt 1) { throw 'More than one client for this profile; refusing ambiguous attachment.' }
    if ($profileCandidates.Count -eq 1) { return Get-Process -Id $profileCandidates[0].ProcessId -ErrorAction SilentlyContinue }
}

$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
$unresponsiveSince = $null
$clientPid = $null
Write-MonitorStatus 'waiting_for_client'
try {
    while ((Get-Date) -lt $deadline) {
        $process = Find-ProfileClient
        if (-not $process) {
            if ($null -ne $clientPid) { Write-MonitorStatus 'client_exited'; exit 0 }
            Start-Sleep -Seconds 3
            continue
        }
        if ($null -eq $clientPid) {
            $clientPid = $process.Id
            Write-MonitorStatus 'watching' @{ client_pid = $clientPid }
        }
        if ($process.Id -ne $clientPid) { Write-MonitorStatus 'client_replaced'; exit 0 }
        $process.Refresh()
        # Ignore normal startup compilation/loading and short UI stalls.
        $pastStartup = ((Get-Date) - $process.StartTime).TotalSeconds -ge 90
        if ($pastStartup -and $process.MainWindowHandle -ne 0 -and -not $process.Responding) {
            if ($null -eq $unresponsiveSince) { $unresponsiveSince = Get-Date }
        } else { $unresponsiveSince = $null }
        if ($null -ne $unresponsiveSince -and ((Get-Date) - $unresponsiveSince).TotalSeconds -ge 15) {
            $outDir = Join-Path $packRoot ('scratch/inventory-hang-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + $clientPid)
            [void][IO.Directory]::CreateDirectory($outDir)
            Write-MonitorStatus 'capturing' @{ client_pid = $clientPid; output = $outDir }
            for ($sample = 1; $sample -le 3; $sample++) {
                $stdout = Join-Path $outDir "threads-$sample.txt"
                $stderr = Join-Path $outDir "threads-$sample-error.txt"
                $probe = Start-Process -FilePath $jcmd -ArgumentList @("$clientPid", 'Thread.print', '-l') `
                    -WindowStyle Hidden -PassThru -RedirectStandardOutput $stdout -RedirectStandardError $stderr
                if (-not $probe.WaitForExit(12000)) {
                    # Stop only our timed-out diagnostic helper, never Minecraft.
                    $probe.Kill()
                    "jcmd timed out; Minecraft was left running." | Add-Content -LiteralPath $stderr
                }
                if ($sample -lt 3) { Start-Sleep -Seconds 2 }
            }
            foreach ($name in @('latest.log', 'debug.log')) {
                $source = Join-Path $clientRoot "logs/$name"
                if (Test-Path -LiteralPath $source) { Copy-Item -LiteralPath $source -Destination (Join-Path $outDir $name) }
            }
            Get-ChildItem -LiteralPath (Join-Path $clientRoot 'mods') -File |
                Select-Object Name, Length | ConvertTo-Json |
                Set-Content -LiteralPath (Join-Path $outDir 'mod-files.json') -Encoding utf8
            $dumps = @(Get-ChildItem -LiteralPath $outDir -Filter 'threads-*.txt' |
                Where-Object { $_.Name -notlike '*-error.txt' -and (Select-String -LiteralPath $_.FullName -SimpleMatch 'Full thread dump' -Quiet) })
            Write-MonitorStatus 'capture_finished' @{ client_pid = $clientPid; output = $outDir; successful_dumps = $dumps.Count }
            exit 0
        }
        Start-Sleep -Seconds 3
    }
    Write-MonitorStatus 'timed_out' @{ client_pid = $clientPid }
} catch {
    Write-MonitorStatus 'error' @{ error = $_.Exception.Message }
    throw
}
