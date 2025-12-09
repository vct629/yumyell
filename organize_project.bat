@echo off
echo Organizing project structure...

:: Create necessary directories if they don't exist
if not exist "src" mkdir src
if not exist "bin" mkdir bin
if not exist "lib" mkdir lib
if not exist "dist" mkdir dist
if not exist "resources" mkdir resources

:: Move source files to src
echo Moving source files to src directory...
move /Y *.java src\ >nul 2>&1

:: Move resource files to resources
echo Organizing resource files...
if exist "*.json" move /Y *.json resources\ >nul 2>&1
if exist "*.txt" move /Y *.txt resources\ >nul 2>&1
if exist "*.ico" move /Y *.ico resources\ >nul 2>&1

:: Create a proper build script
echo Creating build script...
echo @echo off > build.bat
echo setlocal enabledelayedexpansion >> build.bat
echo echo Cleaning... >> build.bat
echo if exist "bin" rmdir /s /q bin >> build.bat
echo mkdir bin >> build.bat
echo. >> build.bat
echo echo Compiling Java files... >> build.bat
echo javac -d bin -cp ".;lib/gson-2.10.1.jar" -sourcepath src src\*.java >> build.bat
echo if !ERRORLEVEL! NEQ 0 ( >> build.bat
echo     echo Compilation failed. >> build.bat
echo     pause >> build.bat
echo     exit /b 1 >> build.bat
echo ) >> build.bat
echo. >> build.bat
echo echo Creating JAR file... >> build.bat
echo copy /Y resources\*.* bin\ >nul >> build.bat
echo copy /Y lib\*.* bin\lib\ >nul >> build.bat >> build.bat
echo cd bin >> build.bat
echo jar cvfm ..\dist\UngratefulBarbers.jar ..\manifest.txt * >> build.bat
echo cd .. >> build.bat
echo. >> build.bat
echo echo Creating launcher... >> build.bat
echo echo @echo off > "dist\\RunUngratefulBarbers.bat" >> build.bat
echo echo setlocal >> "dist\\RunUngratefulBarbers.bat" >> build.bat
echo echo chcp 65001 ^>nul >> "dist\\RunUngratefulBarbers.bat" >> build.bat
echo echo java -Dfile.encoding=UTF-8 -jar "%%~dp0UngratefulBarbers.jar" %%* >> "dist\\RunUngratefulBarbers.bat" >> build.bat
echo echo pause >> "dist\\RunUngratefulBarbers.bat" >> build.bat
echo. >> build.bat
echo echo Build complete! Run the application using 'dist\\RunUngratefulBarbers.bat' >> build.bat
echo pause >> build.bat

echo Project structure organized! >> build_log.txt
echo. >> build_log.txt
echo Next steps: >> build_log.txt
echo 1. Place any JAR dependencies in the 'lib' folder >> build_log.txt
echo 2. Run 'build.bat' to compile and package your application >> build_log.txt
echo 3. Find the distributable files in the 'dist' folder >> build_log.txt
echo. >> build_log.txt
echo Your project structure is now organized as follows: >> build_log.txt
echo. >> build_log.txt
echo FINALS/ >> build_log.txt
echo ├── src/         # Java source files >> build_log.txt
echo ├── bin/         # Compiled class files >> build_log.txt
echo ├── lib/         # Library dependencies (e.g., gson-2.10.1.jar) >> build_log.txt
echo ├── dist/        # Distribution files (JAR, launcher) >> build_log.txt
echo ├── resources/   # Resource files (images, configs, etc.) >> build_log.txt
echo ├── build.bat    # Build script >> build_log.txt
echo └── manifest.txt # JAR manifest >> build_log.txt
echo. >> build_log.txt

echo Project organization complete!
echo.
echo Next steps:
echo 1. Place any JAR dependencies in the 'lib' folder
echo 2. Run 'build.bat' to compile and package your application
echo 3. Find the distributable files in the 'dist' folder
echo.
echo A detailed log has been saved to build_log.txt
pause
