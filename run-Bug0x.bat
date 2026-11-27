@echo off
rem Runs Bug0x from source without building. Usage: run-Bug0x.bat basic   or   run-Bug0x.bat premium
setlocal
set "ED=%~1"
if "%ED%"=="" set "ED=basic"
if /I "%ED%"=="basic" (
  java "%~dp0src\Bug0xBasic.java"
) else if /I "%ED%"=="premium" (
  java "%~dp0src\Bug0xPremium.java"
) else (
  echo Usage: run-Bug0x.bat basic ^| premium
)
endlocal
