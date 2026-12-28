@rem Finds a JDK and sets JDKBIN (folder with java.exe, javaw.exe, javac.exe and jar.exe).
@rem Looks in JAVA_HOME first, then the JDKs IntelliJ downloads into %USERPROFILE%\.jdks, then PATH.
@rem Also sets FXLIB, the folder with the JavaFX SDK jars (lib\javafx-sdk-*\lib inside this project).
set "JDKBIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDKBIN=%JAVA_HOME%\bin"
if not defined JDKBIN for /d %%D in ("%USERPROFILE%\.jdks\*") do if exist "%%D\bin\javac.exe" set "JDKBIN=%%D\bin"
if not defined JDKBIN for /f "delims=" %%P in ('where javac 2^>nul') do if not defined JDKBIN set "JDKBIN=%%~dpP"
if defined JDKBIN if "%JDKBIN:~-1%"=="\" set "JDKBIN=%JDKBIN:~0,-1%"
if not defined JDKBIN (
    echo Hindi mahanap ang Java. Install a JDK 17 or newer, e.g. from https://adoptium.net or through IntelliJ.
    exit /b 1
)
set "FXLIB="
for /d %%D in ("%~dp0lib\javafx-sdk-*") do if exist "%%D\lib\javafx.controls.jar" set "FXLIB=%%D\lib"
if not defined FXLIB (
    echo JavaFX SDK not found. Download the OpenJFX SDK for Windows from https://gluonhq.com/products/javafx/
    echo and unzip it into the lib folder, so that lib\javafx-sdk-XX\lib\javafx.controls.jar exists.
    exit /b 1
)
exit /b 0
