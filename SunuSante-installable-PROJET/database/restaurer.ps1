<#
.SYNOPSIS
  Restaure une sauvegarde SunuSanté (.sql.zip produite par sauvegarder.ps1).

.DESCRIPTION
  ATTENTION : remplace entièrement la base cible. Par défaut, restaure dans une base de VÉRIFICATION
  (sunusante_restauration) pour contrôler une sauvegarde sans toucher à la base de production.
  Pour restaurer la vraie base : -Base sunusante -Confirmer
  Les privilèges de l'utilisateur applicatif (sunusante_app) portent sur la base « sunusante » et restent valables.

.EXAMPLE
  .\database\restaurer.ps1 -Fichier .\sauvegardes\sunusante-20260928-040000.sql.zip
  .\database\restaurer.ps1 -Fichier ... -Base sunusante -Confirmer
#>
param(
    [Parameter(Mandatory = $true)][string]$Fichier,
    [string]$Base = 'sunusante_restauration',
    [string]$MysqlBin = 'C:\xampp\mysql\bin',
    [string]$Utilisateur = 'root',
    [string]$MotDePasse = '',
    [switch]$Confirmer
)
$ErrorActionPreference = 'Stop'
if (-not (Test-Path $Fichier)) { throw "Fichier introuvable : $Fichier" }
if ($Base -eq 'sunusante' -and -not $Confirmer) {
    throw "Restaurer la base de production efface les données actuelles. Relancez avec -Confirmer si c'est voulu."
}
$mysql = Join-Path $MysqlBin 'mysql.exe'
$temp = Join-Path ([IO.Path]::GetTempPath()) ("sunu-restauration-" + [guid]::NewGuid())
New-Item -ItemType Directory $temp | Out-Null
try {
    Expand-Archive -Path $Fichier -DestinationPath $temp
    $sql = Get-ChildItem $temp -Filter '*.sql' | Select-Object -First 1
    if (-not $sql) { throw "Aucun fichier .sql dans l'archive." }

    $options = @("--user=$Utilisateur", '--default-character-set=utf8mb4')
    if ($MotDePasse) { $options = @("--password=$MotDePasse") + $options }
    & $mysql @options -e "DROP DATABASE IF EXISTS $Base; CREATE DATABASE $Base CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    if ($LASTEXITCODE -ne 0) { throw "Création de la base impossible" }
    $chemin = $sql.FullName.Replace('\', '/')
    & $mysql @options $Base -e "source $chemin"
    if ($LASTEXITCODE -ne 0) { throw "Restauration échouée (code $LASTEXITCODE)" }

    # Contrôle rapide
    $controle = & $mysql @options $Base --batch --skip-column-names -e "SELECT CONCAT((SELECT COUNT(*) FROM compte_utilisateur), ' comptes, ', (SELECT COUNT(*) FROM dossier_patient), ' dossiers, ', (SELECT COUNT(*) FROM rendez_vous), ' rendez-vous, ', (SELECT COUNT(*) FROM journal_audit), ' entrées d''audit');"
    Write-Host "Restauration terminée dans '$Base' : $controle"
} finally {
    Get-ChildItem $temp -Recurse | ForEach-Object { if (-not $_.PSIsContainer) { [IO.File]::Delete($_.FullName) } }
    [IO.Directory]::Delete($temp, $true)
}
