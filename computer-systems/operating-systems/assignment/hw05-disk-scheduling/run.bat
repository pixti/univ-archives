@echo off
rem Disk Scheduling Simulator - GUI mode (reads Input.txt in this folder)
cd /d "%~dp0"
start "" pythonw main.py %*
