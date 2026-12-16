<#
.SYNOPSIS
  Active l'envoi réel d'emails via Gmail. À exécuter PAR VOUS : le mot de passe d'application est saisi
  masqué et écrit uniquement dans config/application.local.properties (ignoré par Git, accès restreint).

.DESCRIPTION
  Prérequis sur le compte Google expéditeur :
    1. Validation en 2 étapes activée : https://myaccount.google.com/signinoptions/twosv
    2. Mot de passe d'application créé : https://myaccount.google.com/apppasswords
       (nom : « SunuSante ») -> Google affiche 16 lettres, ex. « abcd efgh ijkl mnop ».
#>
param([string]$Adresse = 'seckoudiao04@gmail.com')
$ErrorActionPreference = 'Stop'
$racine = Split-Path -Parent $PSScriptRoot
$fichier = Join-Path $racine 'config\application.local.properties'

$saisie = Read-Host "Adresse Gmail expéditrice [$Adresse]"
if ($saisie) { $Adresse = $saisie.Trim() }
$secure = Read-Host 'Mot de passe d''application Google (16 lettres, affichage masqué)' -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $mdp = ([Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)) -replace '\s', '' }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr) }
if ($mdp.Length -ne 16) { throw "Un mot de passe d'application Google contient 16 lettres (reçu : $($mdp.Length))." }

# Mise à jour des clés, sans toucher aux autres (mot de passe MySQL, clé HMAC…)
$props = [ordered]@{}
if (Test-Path $fichier) {
    Get-Content $fichier -Encoding UTF8 | Where-Object { $_ -match '^\s*([^#=]+?)\s*=\s*(.*)$' } | ForEach-Object {
        $props[$Matches[1].Trim([char]0xFEFF)] = $Matches[2]
    }
}
$props['email.mode'] = 'smtp'
$props['smtp.user'] = $Adresse
$props['smtp.password'] = $mdp
$lignes = @('# Généré par database/installer-base.ps1 et config/configurer-email.ps1 — NE PAS VERSIONNER')
foreach ($k in $props.Keys) { $lignes += "$k=$($props[$k])" }
Set-Content -Path $fichier -Value $lignes -Encoding UTF8
icacls $fichier /inheritance:r /grant:r "$($env:USERNAME):(R,W)" | Out-Null
$mdp = $null

Write-Host "Envoi réel activé (expéditeur : $Adresse)." -ForegroundColor Green
Write-Host "Test : .\config\tester-email.ps1 $Adresse"
