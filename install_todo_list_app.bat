@echo off
setlocal enabledelayedexpansion

set "APP_NAME=TodoListApp"
set "INSTALL_DIR=%USERPROFILE%\Desktop\%APP_NAME%"
set "SHORTCUT=%USERPROFILE%\Desktop\%APP_NAME%.lnk"

echo Installing %APP_NAME% to Desktop...
if not exist "%INSTALL_DIR%" mkdir "%INSTALL_DIR%"

pushd "%~dp0"

REM Download SQLite JDBC if not present
if not exist lib mkdir lib
if not exist lib\sqlite-jdbc.jar (
    echo Downloading SQLite JDBC...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.42.0.0/sqlite-jdbc-3.42.0.0.jar' -OutFile 'lib\sqlite-jdbc.jar'"
)

echo Compiling Java sources...
javac -cp "lib\sqlite-jdbc.jar" Main.java TodoListApp.java DatabaseManager.java SplashScreen.java
if errorlevel 1 (
    echo Compilation failed. Make sure JDK is installed and javac is on PATH.
    pause
    exit /b 1
)

echo Creating JAR package...
jar cfe "%INSTALL_DIR%\%APP_NAME%.jar" Main *.class
if errorlevel 1 (
    echo JAR creation failed.
    del /q manifest.txt 2>nul
    pause
    exit /b 1
)

REM Copy SQLite JDBC to install directory
copy /Y "lib\sqlite-jdbc.jar" "%INSTALL_DIR%\sqlite-jdbc.jar" >nul

del /q manifest.txt 2>nul

echo Copying source files to install folder...
copy /Y Main.java TodoListApp.java DatabaseManager.java SplashScreen.java "%INSTALL_DIR%\" >nul

echo Creating launcher shortcut on Desktop...
powershell -NoProfile -Command "$s=(New-Object -ComObject WScript.Shell).CreateShortcut('%SHORTCUT%'); $s.TargetPath='javaw'; $s.Arguments='-cp \"%INSTALL_DIR%\%APP_NAME%.jar;%INSTALL_DIR%\sqlite-jdbc.jar\" Main'; $s.WorkingDirectory='%INSTALL_DIR%'; $s.IconLocation='%SystemRoot%\System32\shell32.dll,44'; $s.Save()"
if errorlevel 1 (
    echo Shortcut creation failed.
    pause
    exit /b 1
)

echo Installation complete.
echo You can launch %APP_NAME% from your Desktop.
pause
endlocal

