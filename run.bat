@echo off
rem Starts Typhoon Ready (JavaFX). Builds the game first if TyphoonReady.jar is missing.
setlocal
cd /d "%~dp0"
call "%~dp0find_java.bat" || (pause & exit /b 1)
if not exist TyphoonReady.jar call "%~dp0build.bat" || exit /b 1
start "Typhoon Ready" "%JDKBIN%\javaw.exe" --module-path "%FXLIB%" --add-modules javafx.controls -jar TyphoonReady.jar
endlocal
