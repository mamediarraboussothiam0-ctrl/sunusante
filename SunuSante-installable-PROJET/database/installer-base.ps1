<#
.SYNOPSIS
  Installe la base SunuSanté sur le MySQL/MariaDB local (XAMPP) :
  base, schéma, données de référence, (option) données de démonstration,
  et utilisateur applicatif à privilèges réduits.

.DESCRIPTION
  - Les secrets (mot de passe MySQL applicatif, clé HMAC) sont générés aléatoirement
    et écrits dans config/application.local.properties (ignoré par Git).
    S'ils existent déjà, ils sont réutilisés.
  - L'utilisateur applicatif n'a AUCUN droit DELETE / DROP / ALTER / GRANT,
    et seulement SELECT + INSERT sur le journal d'audit et les addenda.

.EXAMPLE
  .\database\installer-base.ps1 -AvecDemo
  .\database\installer-base.ps1 -AvecDemo -MysqlRootPassword "..."   # si root a un mot de passe
#>
param(
    [switch]$AvecDemo,
    [string]$MysqlBin = 'C:\xampp\mysql\bin',
    [string]$MysqlRootPassword = '',
    [string]$Base = 'sunusante'
)
$ErrorActionPreference = 'Stop'
$racine   = Split-Path -Parent $PSScriptRoot
$dbDir    = $PSScriptRoot
$mysql    = Join-Path $MysqlBin 'mysql.exe'
$localCfg = Join-Path $racine 'config\application.local.properties'

function Invoke-Sql([string]$sql, [string]$db = '') {
    $mysqlArgs = @('-u', 'root', '--default-character-set=utf8mb4', '--batch')
    if ($MysqlRootPassword) { $mysqlArgs += "--password=$MysqlRootPassword" }
    if ($db) { $mysqlArgs += $db }
    $mysqlArgs += @('-e', $sql)
    & $mysql @mysqlArgs
    if ($LASTEXITCODE -ne 0) { throw "Échec SQL (code $LASTEXITCODE)" }
}
function Invoke-SqlFile([string]$fichier, [string]$db) {
    Write-Host "  -> $fichier"
    # « source » : mysql lit le fichier lui-même en UTF-8 (pas de conversion d'encodage par PowerShell)
    $chemin = (Join-Path $dbDir $fichier).Replace('\', '/')
    Invoke-Sql "source $chemin" $db
}
function New-Secret([int]$octets) {
    $b = New-Object byte[] $octets
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
    return ([Convert]::ToBase64String($b)).Replace('+','A').Replace('/','B').TrimEnd('=')
}

if (-not (Test-Path $mysql)) { throw "mysql.exe introuvable dans $MysqlBin (XAMPP installé ?)" }

# 1. Secrets locaux (réutilisés s'ils existent)
$props = @{}
if (Test-Path $localCfg) {
    Get-Content $localCfg | Where-Object { $_ -match '^\s*([^#=]+?)\s*=\s*(.*)$' } | ForEach-Object {
        $props[$Matches[1]] = $Matches[2]
    }
}
if (-not $props['db.password'])       { $props['db.password'] = New-Secret 18 }
if (-not $props['securite.cle_hmac']) { $props['securite.cle_hmac'] = New-Secret 32 }
if (-not $props['email.mode'])        { $props['email.mode'] = 'console' }

$contenu = @(
  '# Généré par database/installer-base.ps1 — NE PAS VERSIONNER (ignoré par Git)',
  '# Envoi réel d''emails : email.mode=smtp + smtp.user / smtp.password (mot de passe d''application Gmail)'
)
foreach ($k in ($props.Keys | Sort-Object)) { $contenu += "$k=$($props[$k])" }
Set-Content -Path $localCfg -Value $contenu -Encoding UTF8
# Fichier lisible uniquement par l'utilisateur courant
icacls $localCfg /inheritance:r /grant:r "$($env:USERNAME):(R,W)" | Out-Null
Write-Host "Secrets locaux : $localCfg (accès restreint à $($env:USERNAME))"

# 2. Base + schéma + référence (+ démo)
Write-Host "Création de la base '$Base'…"
Invoke-Sql "DROP DATABASE IF EXISTS $Base; CREATE DATABASE $Base CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
Invoke-SqlFile '01_schema.sql' $Base
Invoke-SqlFile '02_donnees_reference.sql' $Base
if ($AvecDemo) { Invoke-SqlFile '03_donnees_demo.sql' $Base }

# 3. Utilisateur applicatif à privilèges réduits
# Les tables système de XAMPP (mysql.*) sont souvent endommagées après un arrêt brutal (« marked as crashed ») :
# on les vérifie et répare avant de créer l'utilisateur.
$mysqlcheck = Join-Path $MysqlBin 'mysqlcheck.exe'
if (Test-Path $mysqlcheck) {
    $checkArgs = @('-u', 'root', '--auto-repair', '--silent', 'mysql')
    if ($MysqlRootPassword) { $checkArgs += "--password=$MysqlRootPassword" }
    & $mysqlcheck @checkArgs | Out-Null
    if ($LASTEXITCODE -ne 0) { Write-Warning "Vérification des tables système MySQL incomplète (code $LASTEXITCODE) : on continue." }
}
$app = 'sunusante_app'
$motDePasseApp = $props['db.password']
$lectureEcriture = 'etablissement','service','specialite','compte_utilisateur','code_verification','administrateur',
  'medecin','patient','dossier_patient','doublon_suspect','antecedent','allergie','plage_disponibilite',
  'indisponibilite','creneau','rendez_vous','consultation','notification','parametre','suivi_a_programmer'
$grants = @(
  "DROP USER IF EXISTS '$app'@'localhost';",
  "CREATE USER '$app'@'localhost' IDENTIFIED BY '$motDePasseApp';"
)
foreach ($t in $lectureEcriture) { $grants += "GRANT SELECT, INSERT, UPDATE ON $Base.$t TO '$app'@'localhost';" }
$grants += "GRANT SELECT, INSERT, UPDATE, DELETE ON $Base.prescription TO '$app'@'localhost';"   # brouillon uniquement (trigger)
foreach ($t in 'role','permission','role_permission') { $grants += "GRANT SELECT ON $Base.$t TO '$app'@'localhost';" }
foreach ($t in 'journal_audit','consultation_addendum') { $grants += "GRANT SELECT, INSERT ON $Base.$t TO '$app'@'localhost';" }
$grants += 'FLUSH PRIVILEGES;'
Invoke-Sql ($grants -join "`n")
Write-Host "Utilisateur '$app'@'localhost' créé (SELECT/INSERT/UPDATE ciblés, aucun DELETE sauf brouillon de prescription)."

# 4. Vérification
$check = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$Base';"
$n = Invoke-Sql $check
Write-Host "Tables créées : $($n | Select-Object -Last 1)"
Write-Host 'Installation terminée.'
