@echo off
rem Lance SunuSante depuis le dossier du projet (la configuration est lue dans config\).
rem Prerequis : Java 21 et MySQL (XAMPP) demarre. Construire le JAR une fois avec : mvn package -DskipTests
cd /d "%~dp0"
if not exist "target\sunusante.jar" (
  echo Le fichier target\sunusante.jar est introuvable. Executez d'abord : mvn package -DskipTests
  pause
  exit /b 1
)
start "" javaw -Dfile.encoding=UTF-8 -jar "target\sunusante.jar"
