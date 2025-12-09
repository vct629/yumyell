@echo off
echo Building Ungrateful Barbers...

:: Compile Java files
echo Compiling Java files...
if not exist "lib\gson-2.10.1.jar" (
    echo Error: gson-2.10.1.jar not found in lib folder
    pause
    exit /b 1
)

javac -cp ".;lib/gson-2.10.1.jar" *.java
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed. Please fix the errors above.
    pause
    exit /b 1
)

:: Create JAR file
echo Creating JAR file...
if not exist "dist" mkdir dist
jar cvfm dist\UngratefulBarbers.jar manifest.txt *.class
if %ERRORLEVEL% NEQ 0 (
    echo Failed to create JAR file.
    pause
    exit /b 1
)

:: Create launcher
echo Creating launcher...
echo @echo off > "dist\RunUngratefulBarbers.bat"
echo setlocal >> "dist\RunUngratefulBarbers.bat"
echo chcp 65001 ^>nul >> "dist\RunUngratefulBarbers.bat"
echo set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 >> "dist\RunUngratefulBarbers.bat"
echo java -Dfile.encoding=UTF-8 -Dconsole.encoding=UTF-8 -jar "%%~dp0UngratefulBarbers.jar" %%* >> "dist\RunUngratefulBarbers.bat"
echo pause >> "dist\RunUngratefulBarbers.bat"

:: Copy required files
echo Copying required files...
xcopy /Y "app.ico" "dist\" >nul 2>&1
if exist "lib" xcopy /E /Y "lib" "dist\lib\" >nul 2>&1

:: Create shortcut
echo Creating desktop shortcut...
echo Set oWS = WScript.CreateObject("WScript.Shell") > "%TEMP%\create_shortcut.vbs"
echo sLinkFile = oWS.SpecialFolders("Desktop") & "\\Ungrateful Barbers.lnk" >> "%TEMP%\create_shortcut.vbs"
echo Set oLink = oWS.CreateShortcut(sLinkFile) >> "%TEMP%\create_shortcut.vbs"
echo oLink.TargetPath = "%%~dp0dist\RunUngratefulBarbers.bat" >> "%TEMP%\create_shortcut.vbs"
echo oLink.WorkingDirectory = "%%~dp0dist" >> "%TEMP%\create_shortcut.vbs"
echo oLink.IconLocation = "%%~dp0app.ico" >> "%TEMP%\create_shortcut.vbs"
echo oLink.Save >> "%TEMP%\create_shortcut.vbs"

cscript //nologo "%TEMP%\create_shortcut.vbs"
del "%TEMP%\create_shortcut.vbs"

echo.
echo Build successful! You can now run the application by:
echo 1. Double-clicking 'RunUngratefulBarbers.bat' in the 'dist' folder

echo 2. Or using the desktop shortcut 'Ungrateful Barbers'
echo.
pause
