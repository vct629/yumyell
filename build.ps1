# Build and Run Script for Ungrateful Barbers Appointment System

# Set the current directory to the script's directory
$scriptPath = $PSScriptRoot
Set-Location $scriptPath

# Check if Java is installed
try {
    $javaVersion = & java -version 2>&1
    Write-Host "Java version: $($javaVersion[0])" -ForegroundColor Green
} catch {
    Write-Host "Java is not installed or not in PATH. Please install Java and try again." -ForegroundColor Red
    exit 1
}

# Create lib directory if it doesn't exist
if (-not (Test-Path "$scriptPath\lib")) {
    New-Item -ItemType Directory -Path "$scriptPath\lib" | Out-Null
    Write-Host "Created lib directory. Please place gson-2.10.1.jar in it." -ForegroundColor Yellow
    exit 1
}

# Check if Gson JAR exists
$gsonJar = "$scriptPath\lib\gson-2.10.1.jar"
if (-not (Test-Path $gsonJar)) {
    Write-Host "Gson JAR not found at $gsonJar" -ForegroundColor Red
    Write-Host "Please download gson-2.10.1.jar and place it in the lib directory." -ForegroundColor Yellow
    exit 1
}

# Compile Java files
Write-Host "Compiling Java files..." -ForegroundColor Cyan
& javac -cp ".;lib/gson-2.10.1.jar" *.java

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed. Please fix the errors above." -ForegroundColor Red
    exit $LASTEXITCODE
}

# Create JAR file
Write-Host "`nCreating JAR file..." -ForegroundColor Cyan
& jar cvfm UngratefulBarbers.jar manifest.txt *.class

if ($LASTEXITCODE -ne 0) {
    Write-Host "Failed to create JAR file." -ForegroundColor Red
    exit $LASTEXITCODE
}

# Run the application
Write-Host "`nRunning the application..." -ForegroundColor Cyan
Write-Host "----------------------------------------" -ForegroundColor Green
& java -cp ".;lib/gson-2.10.1.jar" AppointmentSystemGUI

if ($LASTEXITCODE -ne 0) {
    Write-Host "`nApplication exited with error code $LASTEXITCODE" -ForegroundColor Red
    exit $LASTEXITCODE
}
