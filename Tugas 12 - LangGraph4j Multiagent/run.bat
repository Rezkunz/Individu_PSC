@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib\*" -d bin src\multiagent\*.java src\multiagent\artikel\*.java
if errorlevel 1 exit /b 1
java -cp "bin;lib\*" multiagent.LangGraphMultiAgentApp
