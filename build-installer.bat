@echo off
rem Builds a normal Windows installer (.exe) with Start menu and desktop shortcuts.
rem Needs WiX Toolset 3 installed. Usage: build-installer.bat basic   or   build-installer.bat premium
setlocal
set "ED=%~1"
if "%ED%"=="" set "ED=basic"
if /I "%ED%"=="basic" (
  set "CLS=Bug0xBasic"
  set "APP=Bug0x-Basic"
) else if /I "%ED%"=="premium" (
  set "CLS=Bug0xPremium"
  set "APP=Bug0x-Premium"
) else (
  echo Usage: build-installer.bat basic ^| premium
  exit /b 1
)

call build-app.bat %ED%
if errorlevel 1 exit /b 1

if not exist installer-output mkdir installer-output
jpackage --type exe --name %APP% --app-version 1.0.0 ^
  --vendor "Developong Services" --license-file LICENSE ^
  --input "build\%ED%\lib" --main-jar "%APP%.jar" --main-class %CLS% ^
  --add-modules java.se,jdk.compiler ^
  --win-menu --win-shortcut --win-dir-chooser --dest installer-output
if errorlevel 1 exit /b 1

echo.
echo Done. The installer is in installer-output
endlocal
