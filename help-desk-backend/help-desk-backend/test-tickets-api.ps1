# Manual API test script for ticket endpoints (run with server on http://localhost:8081)
$base = "http://localhost:8081/api/v1/tickets"

Write-Host "1. Create a ticket (POST)" -ForegroundColor Cyan
$body = @{
  summary     = "Cannot login after password reset"
  priority    = "HIGH"
  category    = "Auth"
  description = "User resets password but still cannot login."
  email       = "testuser@example.com"
  status      = "OPEN"
} | ConvertTo-Json
$created = Invoke-RestMethod -Uri $base -Method Post -Body $body -ContentType "application/json"
Write-Host "Created ticket id: $($created.id), email: $($created.email)" -ForegroundColor Green

Write-Host "`n2. List all tickets (GET)" -ForegroundColor Cyan
$list = Invoke-RestMethod -Uri $base -Method Get
Write-Host "Total tickets: $($list.Count)" -ForegroundColor Green

Write-Host "`n3. Get ticket by ID (GET /$($created.id))" -ForegroundColor Cyan
$byId = Invoke-RestMethod -Uri "$base/$($created.id)" -Method Get
Write-Host "Ticket: $($byId.summary), $($byId.email)" -ForegroundColor Green

Write-Host "`n4. Get ticket by email (GET /email/$($created.email))" -ForegroundColor Cyan
$byEmail = Invoke-RestMethod -Uri "$base/email/$($created.email)" -Method Get
Write-Host "Ticket: $($byEmail.summary)" -ForegroundColor Green

Write-Host "`n5. Update ticket (PUT)" -ForegroundColor Cyan
$created.status = "RESOLVED"
$updated = Invoke-RestMethod -Uri $base -Method Put -Body ($created | ConvertTo-Json) -ContentType "application/json"
Write-Host "Updated status: $($updated.status)" -ForegroundColor Green

Write-Host "`nDone. Ticket created, saved to DB, listed, fetched by id/email, and updated." -ForegroundColor Yellow
