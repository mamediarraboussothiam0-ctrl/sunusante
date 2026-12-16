@echo off
rem Ouvre SunuSante en un seul double-clic : demarre MySQL (si besoin), puis l'application.
chcp 65001 >nul
title Ouverture de SunuSante
tasklist | findstr /i "mysqld.exe" >nul
if errorlevel 1 (
  echo Demarrage de la base de donnees MySQL...
  start "" /MIN "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
)
set /a essais=0
:attendre
"C:\xampp\mysql\bin\mysqladmin.exe" -u root ping >nul 2>&1
if not errorlevel 1 goto pret
set /a essais+=1
if %essais% geq 30 (
  echo.
  echo La base de donnees MySQL ne demarre pas. Appelez de l'aide.
  pause
  exit /b 1
)
timeout /t 1 /nobreak >nul
goto attendre
:pret
echo Base de donnees prete. Ouverture de SunuSante...
cd /d "C:\Users\hp\Desktop\SunuSante"
start "" javaw -Dfile.encoding=UTF-8 -jar "target\sunusante.jar"
timeout /t 3 /nobreak >nul
