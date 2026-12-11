@echo off
rem Page Replacement Simulator - GUI mode (reads Input.txt in this folder)
cd /d "%~dp0"
start "" pythonw main.py %*
