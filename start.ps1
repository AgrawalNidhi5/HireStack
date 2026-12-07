Set-Location $PSScriptRoot
Write-Host "Loading environment variables..."

Get-Content .env.local | ForEach-Object {
    if ($_ -match '^\s*([^#=\s]+)=(.*)$') {
        [System.Environment]::SetEnvironmentVariable(
            $matches[1], $matches[2], "Process"
        )
    }
}

Write-Host "Starting HireStack..."

.\mvnw.cmd spring-boot:run