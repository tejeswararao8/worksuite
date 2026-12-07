param(
    [string]$KcUrl     = "http://localhost:8080",
    [string]$Realm     = "vve-platform",
    [string]$AdminUser = "admin",
    [string]$AdminPass = "admin123"
)

$ErrorActionPreference = "Stop"

Write-Host "Getting Keycloak admin token..." -ForegroundColor Cyan
$tokenResp = Invoke-RestMethod `
    -Uri "$KcUrl/realms/master/protocol/openid-connect/token" `
    -Method Post `
    -ContentType "application/x-www-form-urlencoded" `
    -Body "grant_type=password&client_id=admin-cli&username=$AdminUser&password=$AdminPass"

$token = $tokenResp.access_token
$headers = @{ Authorization = "Bearer $token"; "Content-Type" = "application/json" }
Write-Host "  Token obtained." -ForegroundColor Green

function Create-KcUser($Email, $FirstName, $LastName, $Password, $CompanyId, $Roles) {
    $existing = Invoke-RestMethod `
        -Uri "$KcUrl/admin/realms/$Realm/users?email=$([uri]::EscapeDataString($Email))&exact=true" `
        -Headers $headers `
        -Method Get

    if ($existing.Count -gt 0) {
        Write-Host "  SKIP  $Email" -ForegroundColor Yellow
        return
    }

    $body = @{
        username    = $Email
        email       = $Email
        firstName   = $FirstName
        lastName    = $LastName
        enabled     = $true
        attributes  = @{ companyId = @($CompanyId) }
        credentials = @(@{ type = "password"; value = $Password; temporary = $false })
    } | ConvertTo-Json -Depth 5

    $resp = Invoke-WebRequest `
        -Uri "$KcUrl/admin/realms/$Realm/users" `
        -Headers $headers `
        -Method Post `
        -Body $body `
        -ContentType "application/json"

    $location = $resp.Headers["Location"]
    $userId = $location -replace ".*/", ""

    foreach ($roleName in $Roles) {
        try {
            $roleObj = Invoke-RestMethod `
                -Uri "$KcUrl/admin/realms/$Realm/roles/$roleName" `
                -Headers $headers `
                -Method Get
            $roleBody = ConvertTo-Json @($roleObj) -Depth 3
            Invoke-RestMethod `
                -Uri "$KcUrl/admin/realms/$Realm/users/$userId/role-mappings/realm" `
                -Headers $headers `
                -Method Post `
                -Body $roleBody `
                -ContentType "application/json" | Out-Null
        } catch {
            Write-Host "    WARN: role '$roleName' not found, skipping" -ForegroundColor Yellow
        }
    }

    Write-Host "  CREATE $Email  id=$userId" -ForegroundColor Green
}

$T1 = "00000000-0000-0000-0000-000000000001"
$T2 = "00000000-0000-0000-0000-000000000002"
$PA = "Admin@1234"
$PH = "HrAdmin@1234"
$PM = "Manager@1234"
$PE = "Employee@1234"

Write-Host "`nTenant 1 - Platform Admin" -ForegroundColor Cyan
Create-KcUser "platform-admin@worksuite.test"   "Alex"   "Admin"   $PA $T1 @("HR_ADMIN")
Create-KcUser "platform-hr@worksuite.test"      "Hannah" "HR"      $PH $T1 @("HR_MANAGER")
Create-KcUser "platform-manager@worksuite.test" "Mike"   "Manager" $PM $T1 @("MANAGER")
Create-KcUser "platform-emp1@worksuite.test"    "Emma"   "Engineer" $PE $T1 @("EMPLOYEE")
Create-KcUser "platform-emp2@worksuite.test"    "David"  "Dev"     $PE $T1 @("EMPLOYEE")
Create-KcUser "platform-finance@worksuite.test" "Fiona"  "Finance" $PE $T1 @("FINANCE_ADMIN")
Create-KcUser "platform-intern@worksuite.test"  "Ivan"   "Intern"  $PE $T1 @("EMPLOYEE")

Write-Host "`nTenant 2 - Acme Corp" -ForegroundColor Cyan
Create-KcUser "acme-corp-admin@worksuite.test"   "Alex"   "Admin"   $PA $T2 @("HR_ADMIN")
Create-KcUser "acme-corp-hr@worksuite.test"      "Hannah" "HR"      $PH $T2 @("HR_MANAGER")
Create-KcUser "acme-corp-manager@worksuite.test" "Mike"   "Manager" $PM $T2 @("MANAGER")
Create-KcUser "acme-corp-emp1@worksuite.test"    "Emma"   "Engineer" $PE $T2 @("EMPLOYEE")
Create-KcUser "acme-corp-emp2@worksuite.test"    "David"  "Dev"     $PE $T2 @("EMPLOYEE")
Create-KcUser "acme-corp-finance@worksuite.test" "Fiona"  "Finance" $PE $T2 @("FINANCE_ADMIN")
Create-KcUser "acme-corp-intern@worksuite.test"  "Ivan"   "Intern"  $PE $T2 @("EMPLOYEE")

Write-Host "`nDone. All test users seeded." -ForegroundColor Green
