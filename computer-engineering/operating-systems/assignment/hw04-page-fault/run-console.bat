@echo off
rem Page Replacement Simulator - console mode (same I/O as the assignment example)
cd /d "%~dp0"
python main.py --cli %*
pause
