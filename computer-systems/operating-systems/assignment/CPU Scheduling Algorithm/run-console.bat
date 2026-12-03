@echo off
rem CPU Scheduling Simulator - console mode
rem Reads Input.txt from this folder.
cd /d "%~dp0"
if not exist out\run mkdir out\run
javac -encoding UTF-8 -d out\run -sourcepath src src\scheduler\Main.java
if errorlevel 1 (
  echo Compile failed. Check that JDK 17+ is installed and javac is on PATH.
  pause
  exit /b 1
)
java -cp out\run scheduler.Main --cli %*
pause