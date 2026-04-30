@echo off
set "APP_NAME=TodoListApp"
set "INSTALL_DIR=%USERPROFILE%\Desktop\%APP_NAME%"
set "SHORTCUT=%USERPROFILE%\Desktop\%APP_NAME%.lnk"

echo Uninstalling %APP_NAME% from Desktop...
if exist "%SHORTCUT%" del /f /q "%SHORTCUT%"
if exist "%INSTALL_DIR%" rmdir /s /q "%INSTALL_DIR%"
echo Uninstallation complete.
pause
