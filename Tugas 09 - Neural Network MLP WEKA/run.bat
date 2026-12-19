@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib\weka.jar" -d bin src\mlp\*.java
if errorlevel 1 exit /b 1
java --add-opens java.base/java.lang=ALL-UNNAMED -cp "bin;lib\weka.jar" mlp.WekaMlpGermanCreditApp
