$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$privateEnvFile = Join-Path $env:LOCALAPPDATA 'SportX\sportx.env'
$backendDir = Join-Path $projectRoot 'backend'
$frontendDir = Join-Path $projectRoot 'frontend'

if (-not (Test-Path -LiteralPath $privateEnvFile)) {
    throw "SportX local settings are missing. Configure the MySQL connection in $privateEnvFile first; see START_SPORTX.md."
}

$settings = @{}
foreach ($line in Get-Content -LiteralPath $privateEnvFile) {
    if ($line -match '^\s*#' -or $line -notmatch '^\s*([^=\s]+)\s*=\s*(.*?)\s*$') { continue }
    $name = $Matches[1]
    $value = $Matches[2].Trim()
    if ($value.Length -ge 2 -and (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'")))) {
        $value = $value.Substring(1, $value.Length - 2)
    }
    $settings[$name] = $value
}

foreach ($required in 'DB_URL', 'DB_USERNAME', 'DB_PASSWORD', 'SPORTX_JWT_SECRET') {
    if (-not $settings.ContainsKey($required) -or [string]::IsNullOrWhiteSpace($settings[$required])) {
        throw "Required setting $required is missing from the private SportX environment file."
    }
}

if ($settings.DB_URL -notmatch '^jdbc:mysql://localhost:3306/sportx_db(?:\?|$)') {
    throw 'SportX is configured for MySQL only. Set DB_URL to the local sportx_db MySQL database.'
}

$mysqlService = Get-Service -Name 'MySQL80' -ErrorAction SilentlyContinue
if (-not $mysqlService) { throw 'The MySQL80 Windows service was not found. Install MySQL Server 8 before starting SportX.' }
if ($mysqlService.Status -ne 'Running') {
    try {
        Start-Service -Name 'MySQL80'
        $mysqlService.WaitForStatus('Running', [TimeSpan]::FromSeconds(30))
    } catch {
        throw 'MySQL80 is stopped and could not be started with the current Windows permissions.'
    }
}

$mysqlPort = Test-NetConnection -ComputerName '127.0.0.1' -Port 3306 -InformationLevel Quiet -WarningAction SilentlyContinue
if (-not $mysqlPort) { throw 'MySQL80 is running, but no MySQL server is accepting connections on localhost:3306.' }

foreach ($name in $settings.Keys) { [Environment]::SetEnvironmentVariable($name, $settings[$name], 'Process') }
Write-Host 'MySQL is available at localhost:3306.'

$backendReady = $false
$backendPort = Test-NetConnection -ComputerName '127.0.0.1' -Port 8080 -InformationLevel Quiet -WarningAction SilentlyContinue
if ($backendPort) {
    try {
        $api = Invoke-WebRequest -Uri 'http://127.0.0.1:8080/v3/api-docs' -UseBasicParsing -TimeoutSec 5
        $backendReady = $api.StatusCode -eq 200
    } catch { $backendReady = $false }
}

if (-not $backendReady) {
    $mavenSettings = Join-Path $backendDir '.m2\settings-sportx.xml'
    $mavenCmd = if (Test-Path -LiteralPath $mavenSettings) { 'mvn -s .m2/settings-sportx.xml spring-boot:run' } else { 'mvn spring-boot:run' }
    Start-Process -FilePath $env:ComSpec -ArgumentList @('/k', $mavenCmd) -WorkingDirectory $backendDir | Out-Null
    Write-Host 'Started the Spring Boot backend in a new terminal; waiting up to 60 seconds for Swagger.'
    for ($attempt = 0; $attempt -lt 30; $attempt++) {
        Start-Sleep -Seconds 2
        try {
            $api = Invoke-WebRequest -Uri 'http://127.0.0.1:8080/v3/api-docs' -UseBasicParsing -TimeoutSec 3
            if ($api.StatusCode -eq 200) { $backendReady = $true; break }
        } catch { }
    }
}

if (-not $backendReady) { Write-Warning 'Backend readiness was not confirmed. Check the backend terminal for Flyway or MySQL errors.' }
else { Write-Host 'Backend API is ready at http://localhost:8080.' }

$frontendPort = Test-NetConnection -ComputerName '127.0.0.1' -Port 5173 -InformationLevel Quiet -WarningAction SilentlyContinue
if (-not $frontendPort) {
    Start-Process -FilePath $env:ComSpec -ArgumentList @('/k', 'npm.cmd run dev -- --host 127.0.0.1') -WorkingDirectory $frontendDir | Out-Null
    Write-Host 'Started the React development server in a new terminal.'
} else {
    Write-Host 'Frontend is already responding on port 5173.'
}

Write-Host 'Frontend: http://localhost:5173'
Write-Host 'Swagger:  http://localhost:8080/swagger-ui.html'
