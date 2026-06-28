@echo off
cd /d "%~dp0"
java -jar target\excel-charts-app-1.0.0.jar > server.log 2> server.err.log
