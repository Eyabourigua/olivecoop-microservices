# =====================================================================
#  OliveCoop - scenario de demonstration (Windows PowerShell 5+)
#  Lancement depuis la racine du projet :
#      powershell -ExecutionPolicy Bypass -File demo\demo.ps1
#  Prerequis : les 8 micro-services + postgres, rabbitmq et mailpit demarres.
# =====================================================================
$G = "http://localhost:8080"

function Titre($texte) { Write-Host "`n=== $texte ===" -ForegroundColor Cyan }

function Code-Http($methode, $url, $headers) {
    try {
        Invoke-RestMethod -Method $methode -Uri $url -Headers $headers | Out-Null
        return 200
    } catch {
        return [int]$_.Exception.Response.StatusCode
    }
}

Titre "1. Sans token : la Gateway refuse l'acces (401 attendu)"
Write-Host ("Code HTTP : " + (Code-Http "Get" "$G/agriculteur-service/api/agriculteurs" @{}))

Titre "2. Sign up d'un agent du moulin (role ROLE_AGENT)"
$nom = "agent" + (Get-Random -Maximum 9999)
$signup = @{ username = $nom; email = "$nom@olivecoop.tn"; password = "Agent@2026"; nomComplet = "Agent de pesee" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$G/auth-service/auth/signup" -ContentType "application/json" -Body $signup | Format-List

Titre "3. Sign in de l'agent : recuperation du JWT"
$agent = Invoke-RestMethod -Method Post -Uri "$G/auth-service/auth/signin" -ContentType "application/json" -Body (@{ username = $nom; password = "Agent@2026" } | ConvertTo-Json)
Write-Host ("Token (a coller sur jwt.io) : " + $agent.accessToken)
$HA = @{ Authorization = "Bearer " + $agent.accessToken }

Titre "4. Avec le token : liste des agriculteurs (200)"
Invoke-RestMethod -Uri "$G/agriculteur-service/api/agriculteurs" -Headers $HA | Format-Table id, nomComplet, region, nombreOliviers, densiteOliviersParHa

Titre "5. Communication SYNCHRONE : livraison d'olives (OpenFeign verifie l'agriculteur)"
$liv = Invoke-RestMethod -Method Post -Uri "$G/livraison-service/api/livraisons" -Headers $HA -ContentType "application/json" -Body (@{ agriculteurId = 1; variete = "CHEMLALI"; poidsKg = 1000; observations = "Olives saines" } | ConvertTo-Json)
$liv | Select-Object reference, variete, poidsKg, statut | Format-List
Write-Host ("Agriculteur recupere par Feign : " + $liv.agriculteur.nomComplet + " (" + $liv.agriculteur.email + ")")

Titre "6. Agriculteur inexistant : livraison refusee (400 attendu)"
try {
    Invoke-RestMethod -Method Post -Uri "$G/livraison-service/api/livraisons" -Headers $HA -ContentType "application/json" -Body (@{ agriculteurId = 99; variete = "CHETOUI"; poidsKg = 100 } | ConvertTo-Json)
} catch { Write-Host ("Refuse : " + $_.ErrorDetails.Message) -ForegroundColor Yellow }

Titre "7. Trituration : lot d'huile (Feign + calcul rendement/qualite + RabbitMQ)"
$lot = Invoke-RestMethod -Method Post -Uri "$G/production-service/api/lots" -Headers $HA -ContentType "application/json" -Body (@{ livraisonId = $liv.id; quantiteHuileLitres = 210; aciditePourcent = 0.5 } | ConvertTo-Json)
$lot | Select-Object codeLot, livraisonReference, quantiteHuileLitres, rendementPourcent, aciditePourcent, qualite | Format-List

Titre "8. La livraison est passee au statut TRITUREE"
(Invoke-RestMethod -Uri ("$G/livraison-service/api/livraisons/" + $liv.id) -Headers $HA).statut

Titre "9. Communication ASYNCHRONE : notifications envoyees par notification-service"
Start-Sleep -Seconds 2
Invoke-RestMethod -Uri "$G/notification-service/api/notifications" -Headers $HA | Select-Object -First 2 | Format-Table type, statut, destinataireEmail, sujet
Write-Host "Emails visibles dans Mailpit : http://localhost:8025" -ForegroundColor Green

Titre "10. Un AGENT ne peut pas supprimer (403 attendu)"
Write-Host ("Code HTTP : " + (Code-Http "Delete" ("$G/livraison-service/api/livraisons/" + $liv.id) $HA))

Titre "11. L'ADMIN peut lister les comptes (200)"
$admin = Invoke-RestMethod -Method Post -Uri "$G/auth-service/auth/signin" -ContentType "application/json" -Body (@{ username = "admin"; password = "Admin@2026" } | ConvertTo-Json)
Invoke-RestMethod -Uri "$G/auth-service/api/users" -Headers @{ Authorization = "Bearer " + $admin.accessToken } | Format-Table username, email, roles

Titre "12. Le Config Server n'est pas expose par la Gateway (403 attendu)"
Write-Host ("Code HTTP : " + (Code-Http "Get" "$G/config-service/application/default" @{ Authorization = "Bearer " + $admin.accessToken }))

Write-Host "`nDemo terminee." -ForegroundColor Green
