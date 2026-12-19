@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
if not exist deploy\temp mkdir deploy\temp

powershell -NoProfile -Command "(Get-ChildItem -Recurse src -Filter *.java).FullName | ForEach-Object { '\"' + $_.Replace('\','/') + '\"' } | Set-Content -Encoding ASCII sources.txt"
javac --release 8 -encoding ISO-8859-1 -cp "lib\*;deploy\conf" -d bin @sources.txt
set BUILD_ERR=%ERRORLEVEL%
del sources.txt
if not "%BUILD_ERR%"=="0" exit /b %BUILD_ERR%

java -cp "bin;deploy\conf;lib\*" praktikum.PraktikumAllModulesRunner %*
