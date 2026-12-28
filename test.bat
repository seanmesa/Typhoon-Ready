@echo off
rem Runs the smoke test (60 complete games, no window). Optional: test.bat shots  -> saves screenshots to shots\
setlocal
cd /d "%~dp0"
call "%~dp0find_java.bat" || (pause & exit /b 1)
if exist build\test-classes rmdir /s /q build\test-classes
"%JDKBIN%\javac.exe" --release 17 -encoding UTF-8 --module-path "%FXLIB%" --add-modules javafx.controls -d build\test-classes -sourcepath "src;test" test\typhoonready\SmokeTest.java || (pause & exit /b 1)
"%JDKBIN%\java.exe" --module-path "%FXLIB%" --add-modules javafx.controls -cp build\test-classes typhoonready.SmokeTest %*
pause
endlocal
