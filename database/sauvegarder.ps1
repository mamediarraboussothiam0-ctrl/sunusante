<#
.SYNOPSIS
  Sauvegarde complète de la base SunuSanté (schéma, triggers, données) dans sauvegardes\ (ignoré par Git).

.DESCRIPTION
  - Dump cohérent sans bloquer l'application (--single-transaction, InnoDB).
  - Compressé en .zip ; les 14 sauvegardes les plus récentes sont conservées.
  - À planifier chaque jour (Planificateur de tâches Windows) :
      powershell -ExecutionPolicy Bypass -File C:\...\SunuSante\database\sauvegarder.ps1
  - EN PRODUCTION : chiffrer la sauvegarde et en garder une copie hors site (données de santé).

.EXAMPLE
  .\database\sauvegarder.ps1
#>
param(
    [string]$MysqlBin = 'C:\xampp\mysql\bin',
    [string]$Base = 'sunusante',
    [string]$Utilisateur = 'root',
    [string]$MotDePasse = '',
    [int]$Conserver = 14
)
$ErrorActionPreference = 'Stop'
$racine = Split-Path -Parent $PSScriptRoot
$dossier = Join-Path $racine 'sauvegardes'
New-Item -ItemType Directory -Force $dossier | Out-Null

$horodatage = Get-Date -Format 'yyyyMMdd-HHmmss'
$sql = Join-Path $dossier "$Base-$horodatage.sql"
$dump = Join-Path $MysqlBin 'mysqldump.exe'
if (-not (Test-Path $dump)) { throw "mysqldump introuvable dans $MysqlBin" }

$args2 = @("--user=$Utilisateur", '--single-transaction', '--routines', '--triggers', '--events',
           '--default-character-set=utf8mb4', '--hex-blob', "--result-file=$sql", $Base)
if ($MotDePasse) { $args2 = @("--password=$MotDePasse") + $args2 }
& $dump @args2
if ($LASTEXITCODE -ne 0) { throw "Échec de mysqldump (code $LASTEXITCODE)" }

$zip = "$sql.zip"
Compress-Archive -Path $sql -DestinationPath $zip -Force
[IO.File]::Delete($sql)

# Rotation : on garde les $Conserver plus récentes
Get-ChildItem $dossier -Filter "$Base-*.sql.zip" | Sort-Object LastWriteTime -Descending |
    Select-Object -Skip $Conserver | ForEach-Object { [IO.File]::Delete($_.FullName) }

$taille = [math]::Round((Get-Item $zip).Length / 1KB, 1)
Write-Host "Sauvegarde créée : $zip ($taille Ko)"
