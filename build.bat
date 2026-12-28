@echo off
rem Compiles the game from src\ and packages it as TyphoonReady.jar (JavaFX version)
setlocal
cd /d "%~dp0"
call "%~dp0find_java.bat" || (pause & exit /b 1)
echo Using Java in %JDKBIN%
echo Using JavaFX in %FXLIB%
if exist build\classes rmdir /s /q build\classes
"%JDKBIN%\javac.exe" --release 17 -encoding UTF-8 --module-path "%FXLIB%" --add-modules javafx.controls -d build\classes -sourcepath src src\typhoonready\Main.java || (pause & exit /b 1)
"%JDKBIN%\jar.exe" --create --file TyphoonReady.jar --main-class typhoonready.Main -C build\classes . || (pause & exit /b 1)
echo Built TyphoonReady.jar
endlocal
