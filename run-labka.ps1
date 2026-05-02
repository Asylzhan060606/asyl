param(
    [int]$Port = 8080
)

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$mainClass = "com.example.labka.LabkaApplication"
$localEnvScript = Join-Path $scriptDir ".env.labka.ps1"

function Get-LabkaJavaProcesses {
    Get-CimInstance Win32_Process | Where-Object {
        $_.Name -match "^java(w)?\.exe$" -and
        $_.CommandLine -and
        $_.CommandLine.Contains($mainClass)
    }
}

function Wait-ProcessStopped {
    param(
        [int]$ProcessId,
        [int]$TimeoutSeconds = 10
    )

    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        if (-not (Get-Process -Id $ProcessId -ErrorAction SilentlyContinue)) {
            return $true
        }
        Start-Sleep -Milliseconds 300
    }

    return $false
}

$projectProcesses = Get-LabkaJavaProcesses
if (Test-Path $localEnvScript) {
    Write-Host "Loading local environment from $localEnvScript"
    . $localEnvScript
}

foreach ($processInfo in $projectProcesses) {
    Write-Host "Stopping old Labka process PID $($processInfo.ProcessId)..."
    Stop-Process -Id $processInfo.ProcessId -Force -ErrorAction SilentlyContinue
    if (-not (Wait-ProcessStopped -ProcessId $processInfo.ProcessId)) {
        throw "Process PID $($processInfo.ProcessId) did not stop in time."
    }
}

$existingConnection = Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue |
    Where-Object { $_.State -eq "Listen" } |
    Select-Object -First 1

if ($existingConnection) {
    $processId = $existingConnection.OwningProcess
    $processInfo = Get-CimInstance Win32_Process -Filter "ProcessId = $processId" -ErrorAction SilentlyContinue
    $processName = if ($processInfo) { $processInfo.Name } else { "unknown" }
    throw "Port $Port is busy by PID $processId ($processName)."
}

Write-Host "Starting Labka on port $Port..."
& (Join-Path $scriptDir "mvnw.cmd") spring-boot:run "-Dspring-boot.run.jvmArguments=-Dserver.port=$Port"
