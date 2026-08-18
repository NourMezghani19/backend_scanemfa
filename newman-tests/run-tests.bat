@echo off
echo Lancement des tests Newman...
echo.

newman run collection.json -e environment.json -r cli,htmlextra --reporter-htmlextra-export report.html

echo.
echo Rapport genere : report.html
echo Ouverture du rapport...
start report.html