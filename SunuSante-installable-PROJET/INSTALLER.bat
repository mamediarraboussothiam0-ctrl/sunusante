@echo off
rem Installation de SunuSante sur un nouveau PC (a faire une seule fois).
rem Prerequis : Java 21 et XAMPP installes, MySQL demarre dans le panneau XAMPP.
cd /d "%~dp0"
chcp 65001 >nul

where java >nul 2>nul
if errorlevel 1 (
  echo Java est introuvable. Installez Java 21 : https://adoptium.net  puis relancez INSTALLER.bat
  pause
  exit /b 1
)
if not exist "C:\xampp\mysql\bin\mysql.exe" (
  echo XAMPP est introuvable dans C:\xampp. Installez XAMPP : https://www.apachefriends.org  puis relancez INSTALLER.bat
  pause
  exit /b 1
)

echo Creation de la base de donnees avec les donnees de demonstration...
powershell -NoProfile -ExecutionPolicy Bypass -File "database\installer-base.ps1" -AvecDemo
if errorlevel 1 (
  echo.
  echo L'installation a echoue : lisez le message d'erreur ci-dessus.
  echo Verifiez que MySQL est demarre : bouton Start dans XAMPP. Voir aussi COMMENT-INSTALLER.txt, rubrique En cas d'erreur.
  pause
  exit /b 1
)
echo.
echo Installation terminee. Lancez l'application en double-cliquant sur SunuSante.bat
pause
