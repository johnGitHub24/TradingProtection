# run-api-smoke.ps1 - L1 API Runtime Smoke (TradingProtection)
# Encoding: UTF-8 with BOM preferred for Windows PowerShell 5.1
param(
    [string]$BaseUrl = 'http://localhost:8098'
)

. "$PSScriptRoot\smoke-utf8.ps1"
$ErrorActionPreference = 'Stop'
$BaseUrl = $BaseUrl.TrimEnd('/')
$healthUrl = '{0}/actuator/health' -f $BaseUrl

Write-Host "API Smoke L1 -> $BaseUrl" -ForegroundColor Cyan

$h = Invoke-RestMethod -Uri $healthUrl -TimeoutSec 5
if ($h.status -ne 'UP') { throw "health not UP: $($h.status)" }
Write-Host 'health=UP' -ForegroundColor Green

$ui = Invoke-WebRequest -Uri $BaseUrl -UseBasicParsing -TimeoutSec 5
if ($ui.StatusCode -ne 200) { throw "UI home not 200: $($ui.StatusCode)" }
Write-Host 'UI=200' -ForegroundColor Green

$results = @{}

# PRIV-001 Happy: create masked customer
$suffix = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$email = "smoke$suffix@example.com"
$nationalId = "S$suffix"
# Use here-string JSON to avoid PowerShell hashtable date parsing / encoding issues
$body = @"
{
  "name": "Smoke User",
  "nationalId": "$nationalId",
  "phone": "0911111222",
  "email": "$email",
  "address": "Taichung City Xitun Dist Road 1",
  "birthDate": "1988-03-03"
}
"@

$created = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/customers" `
    -ContentType 'application/json; charset=utf-8' -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
if ($created.revealed -eq $true) { throw 'PRIV-001: revealed should be false' }
if ($created.name -eq 'Smoke User') { throw 'PRIV-001: name must be masked' }
if ([string]::IsNullOrWhiteSpace($created.addressGeneralized)) { throw 'PRIV-001: address generalized empty' }
$results['PRIV-001'] = "id=$($created.id)"
Write-Host 'PRIV-001 PASS' -ForegroundColor Green

# PRIV-002 Happy: OFFICER reveal + audit
$id = $created.id
$headers = @{ 'X-Privacy-Role' = 'OFFICER'; 'X-Actor' = 'api-smoke' }
$revealed = Invoke-RestMethod -Uri "$BaseUrl/api/v1/customers/${id}?reveal=true" -Headers $headers
if (-not $revealed.revealed) { throw 'PRIV-002: expected revealed' }
if ($revealed.name -ne 'Smoke User') { throw 'PRIV-002: plaintext name' }
$audit = Invoke-RestMethod -Uri "$BaseUrl/api/v1/audit/decrypts"
$hit = @($audit | Where-Object { $_.customerId -eq $id -and $_.actor -eq 'api-smoke' })
if ($hit.Count -lt 1) { throw 'PRIV-002: audit missing' }
$results['PRIV-002'] = 'reveal+audit'
Write-Host 'PRIV-002 PASS' -ForegroundColor Green

# PRIV-003 Error: VIEWER reveal -> 403
try {
    Invoke-WebRequest -Uri "$BaseUrl/api/v1/customers/${id}?reveal=true" `
        -Headers @{ 'X-Privacy-Role' = 'VIEWER' } -UseBasicParsing -TimeoutSec 5 | Out-Null
    throw 'PRIV-003: expected 403'
} catch {
    if ($_.Exception.Message -eq 'PRIV-003: expected 403') { throw }
    $resp = $_.Exception.Response
    if ($null -eq $resp -or [int]$resp.StatusCode -ne 403) {
        throw "PRIV-003: expected 403 got $($resp.StatusCode)"
    }
}
$results['PRIV-003'] = '403'
Write-Host 'PRIV-003 PASS' -ForegroundColor Green

Write-Host ''
Write-Host 'ALL_API_SMOKE_OK' -ForegroundColor Green
Write-Host ('cases: ' + (($results.GetEnumerator() | ForEach-Object { '{0}={1}' -f $_.Key, $_.Value }) -join ' ; '))
