 function Get-Token($u, $p) {
     $b = @{username=$u; password=$p} | ConvertTo-Json
     $r = Invoke-RestMethod -Uri 'http://localhost:28080/api/admin/login' -Method POST -ContentType 'application/json' -Body $b
     return $r.data.token
 }
 $ta = Get-Token 'admin' '123456'
 $tm = Get-Token 'manager01' '123456'
 $tg = Get-Token 'agent01' '123456'
 function Test-Pool($name, $token, $type) {
     Write-Host "--- $name $type pool ---"
     try {
         $r = Invoke-RestMethod -Uri "http://localhost:28080/api/admin/house/$type/pool" -Headers @{Authorization="Bearer $token"}
         $r | ConvertTo-Json -Depth 3
     } catch {
         $status = $_.Exception.Response.StatusCode.Value__
         Write-Host "HTTP $status"
     }
 }
 Test-Pool 'admin' $ta 'sell'
 Test-Pool 'manager' $tm 'rent'
 Test-Pool 'agent' $tg 'sell'
