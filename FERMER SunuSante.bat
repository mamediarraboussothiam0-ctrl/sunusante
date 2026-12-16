@echo off
rem Ferme SunuSante puis arrete MySQL PROPREMENT (ne jamais utiliser le bouton Stop de XAMPP).
chcp 65001 >nul
title Fermeture de SunuSante
echo Fermeture de SunuSante...
taskkill /FI "WINDOWTITLE eq SunuSant*" >nul 2>&1
timeout /t 3 /nobreak >nul
echo Arret propre de la base de donnees MySQL...
"C:\xampp\mysql\bin\mysqladmin.exe" -u root shutdown >nul 2>&1
echo Arret du serveur web Apache (phpMyAdmin)...
taskkill /IM httpd.exe /F >nul 2>&1
echo.
echo Tout est ferme proprement. Vous pouvez eteindre l'ordinateur.
echo.
pause
