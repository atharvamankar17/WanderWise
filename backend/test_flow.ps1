$baseUrl = "http://localhost:8080/api"

# 1. Register
$registerBody = @{
    name = "Test User"
    email = "test@example.com"
    password = "password123"
} | ConvertTo-Json
Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method Post -Body $registerBody -ContentType "application/json" -ErrorAction SilentlyContinue

# 2. Login
$loginBody = @{
    email = "test@example.com"
    password = "password123"
} | ConvertTo-Json
$loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
$token = $loginResponse.token

# 3. Post Recommendation
$headers = @{
    Authorization = "Bearer $token"
}
$recBody = @{
    destination = "Goa"
    attractionName = "Butterfly Beach"
    description = "Hidden peaceful beach"
    latitude = 15.299
    longitude = 74.123
} | ConvertTo-Json
$postRes = Invoke-RestMethod -Uri "$baseUrl/recommendations" -Method Post -Headers $headers -Body $recBody -ContentType "application/json"
Write-Host "Post Response:"
$postRes | ConvertTo-Json | Write-Host

# 4. Get Recommendations
$getRes = Invoke-RestMethod -Uri "$baseUrl/recommendations/Goa" -Method Get
Write-Host "Get Response:"
$getRes | ConvertTo-Json | Write-Host
