@echo off
rem Ouvre phpMyAdmin sur la base sunusante : demarre MySQL et Apache s'ils ne tournent pas, puis ouvre le navigateur.
chcp 65001 >nul
title Ouverture de phpMyAdmin

tasklist | findstr /i "mysqld.exe" >nul
if errorlevel 1 (
  echo Demarrage de la base de donnees MySQL...
  start "" /MIN "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone
) else (
  echo MySQL tourne deja.
)

tasklist | findstr /i "httpd.exe" >nul
if errorlevel 1 (
  echo Demarrage du serveur web Apache...
  start "" /MIN /D "C:\xampp\apache\bin" "C:\xampp\apache\bin\httpd.exe"
) else (
  echo Apache tourne deja.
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
echo Ouverture de phpMyAdmin (patientez une dizaine de secondes la premiere fois)...
timeout /t 3 /nobreak >nul
start "" "http://localhost/phpmyadmin/index.php?route=/database/structure&db=sunusante"
timeout /t 3 /nobreak >nul
