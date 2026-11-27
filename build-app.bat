@echo off
rem Bug0x build script. Usage:  build-app.bat basic     or     build-app.bat premium  (default: basic)
rem Output: dist\Bug0x-Basic\Bug0x-Basic.exe  or  dist\Bug0x-Premium\Bug0x-Premium.exe
rem Copyright 2026 Developong Services (Enoch Opong), Accra, Ghana. Apache License 2.0.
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
  echo Usage: build-app.bat basic ^| premium
  exit /b 1
)

where javac >nul 2>&1
if errorlevel 1 (
  echo ERROR: javac was not found. Install a JDK 17 or newer and tick "Add to PATH".
  exit /b 1
)
where jpackage >nul 2>&1
if errorlevel 1 (
  echo ERROR: jpackage was not found. Use a full JDK 17 or newer.
  exit /b 1
)

echo Building %APP% ...
if exist "build\%ED%" rmdir /s /q "build\%ED%"
if exist "dist\%APP%" rmdir /s /q "dist\%APP%"
mkdir "build\%ED%\classes"
mkdir "build\%ED%\lib"

javac -encoding UTF-8 -d "build\%ED%\classes" "src\%CLS%.java"
if errorlevel 1 exit /b 1

jar --create --file "build\%ED%\lib\%APP%.jar" --main-class %CLS% -C "build\%ED%\classes" .
if errorlevel 1 exit /b 1

rem java.se + jdk.compiler are required so the bundled Java can compile the user's code.
jpackage --type app-image --name %APP% --app-version 1.0.0 ^
  --vendor "Developong Services" --copyright "Copyright 2026 Developong Services (Enoch Opong)" ^
  --description "Bug0x %ED% edition - offline code checker and fixer" ^
  --input "build\%ED%\lib" --main-jar "%APP%.jar" --main-class %CLS% ^
  --add-modules java.se,jdk.compiler --dest dist
if errorlevel 1 exit /b 1

copy /Y LICENSE "dist\%APP%\" >nul
copy /Y NOTICE "dist\%APP%\" >nul
copy /Y THIRD_PARTY.md "dist\%APP%\" >nul

echo.
echo Done. Open dist\%APP%\%APP%.exe
endlocal
