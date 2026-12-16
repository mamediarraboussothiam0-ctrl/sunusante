# Envoie un email de test avec la configuration SMTP actuelle.
# Usage : .\config\tester-email.ps1 destinataire@gmail.com
param([string]$Destinataire = '')
$racine = Split-Path -Parent $PSScriptRoot
Push-Location $racine
try {
    mvn -q -B compile
    mvn -q -B org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=sn.sunusante.notification.TestEmail" "-Dexec.args=$Destinataire"
} finally {
    Pop-Location
}
