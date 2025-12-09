; Inno Setup script - installs Ungrateful Barbers Appointment System
[Setup]
AppName=Ungrateful Barbers
AppVersion=1.0
AppVerName=Ungrateful Barbers v1.0
AppPublisher=Ungrateful Barbers
AppPublisherURL=https://ungratefulbarbers.com
AppSupportURL=https://ungratefulbarbers.com/support
AppUpdatesURL=https://ungratefulbarbers.com/updates
DefaultDirName={autopf}\UngratefulBarbers
DefaultGroupName=Ungrateful Barbers
UninstallDisplayName=Ungrateful Barbers v1.0
UninstallDisplayIcon={app}\resources\app.ico
Compression=lzma2
SolidCompression=yes
OutputDir=dist
OutputBaseFilename=UngratefulBarbers_Setup
SetupIconFile=resources\app.ico
PrivilegesRequired=lowest
PrivilegesRequiredOverridesAllowed=commandline
WizardStyle=modern
SetupLogging=yes

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked

[Files]
; Main JAR and launcher
Source: "dist\UngratefulBarbers.jar"; DestDir: "{app}"; Flags: ignoreversion
Source: "dist\RunUngratefulBarbers.bat"; DestDir: "{app}"; Flags: ignoreversion

; Resources
Source: "resources\*"; DestDir: "{app}\resources"; Flags: ignoreversion recursesubdirs createallsubdirs

; Libraries
Source: "lib\gson-2.10.1.jar"; DestDir: "{app}\lib"; Flags: ignoreversion

[Dirs]
Name: "{localappdata}\UngratefulBarbers"; Permissions: users-modify

[Icons]
Name: "{group}\Ungrateful Barbers"; Filename: "{app}\RunUngratefulBarbers.bat"; WorkingDir: "{app}"; IconFilename: "{app}\resources\app.ico"
Name: "{commondesktop}\Ungrateful Barbers"; Filename: "{app}\RunUngratefulBarbers.bat"; Tasks: desktopicon; WorkingDir: "{app}"; IconFilename: "{app}\resources\app.ico"

[UninstallDelete]
Type: filesandordirs; Name: "{localappdata}\UngratefulBarbers"

[UninstallRun]
Filename: "{cmd}"; Parameters: "/C timeout /t 3 >nul & rmdir /s /q ""{localappdata}\UngratefulBarbers"""; Flags: runhidden

[Run]
Filename: "{app}\RunUngratefulBarbers.bat"; Description: "{cm:LaunchProgram,Ungrateful Barbers}"; Flags: nowait postinstall skipifsilent

[Code]
// Constants for mutex checking
const
  AppMutex = 'UngratefulBarbersMutex';

// Function to check if application is running
function IsAppRunning: Boolean;
begin
  Result := CheckForMutexes(AppMutex);
end;

// Function to check if required files exist
function CheckRequiredFiles: Boolean;
begin
  Result := FileExists(ExpandConstant('{src}\dist\UngratefulBarbers.jar')) and
            FileExists(ExpandConstant('{src}\dist\RunUngratefulBarbers.bat')) and
            FileExists(ExpandConstant('{src}\resources\app.ico'));
  
  if not Result then
    MsgBox('Required installation files are missing. Please ensure all files are present and try again.', mbError, MB_OK);
end;

function CompareVersion(Version1, Version2: string): Integer;
var
  i, n1, n2: Integer;
  num1, num2: string;
  p1, p2: Integer;
begin
  Result := 0;
  p1 := 1;
  p2 := 1;
  
  while (p1 <= Length(Version1)) or (p2 <= Length(Version2)) do
  begin
    // Extract next number from version 1
    num1 := '0';
    while (p1 <= Length(Version1)) and (Version1[p1] in ['0'..'9']) do
    begin
      num1 := num1 + Version1[p1];
      Inc(p1);
    end;
    if p1 <= Length(Version1) then
      if Version1[p1] = '.' then
        Inc(p1);
    
    // Extract next number from version 2
    num2 := '0';
    while (p2 <= Length(Version2)) and (Version2[p2] in ['0'..'9']) do
    begin
      num2 := num2 + Version2[p2];
      Inc(p2);
    end;
    if p2 <= Length(Version2) then
      if Version2[p2] = '.' then
        Inc(p2);
    
    // Compare the numbers
    n1 := StrToIntDef(num1, 0);
    n2 := StrToIntDef(num2, 0);
    
    if n1 < n2 then
    begin
      Result := -1;
      Exit;
    end
    else if n1 > n2 then
    begin
      Result := 1;
      Exit;
    end;
  end;
end;

function InitializeSetup(): Boolean;
var
  JavaVersion: string;
  MinJavaVersion: string;
  JavaFound: Boolean;
  JavaPath: string;
begin
  Result := True;
  JavaFound := False;
  MinJavaVersion := '1.8';
  
  // Check if application is already running
  if IsAppRunning then
  begin
    MsgBox('Please close all instances of Ungrateful Barbers before continuing.', mbError, MB_OK);
    Result := False;
    Exit;
  end;
  
  // Check for required files
  if not CheckRequiredFiles then
  begin
    Result := False;
    Exit;
  end;
  
  // Check 64-bit Java
  if RegQueryStringValue(HKLM, 'SOFTWARE\JavaSoft\Java Runtime Environment', 'CurrentVersion', JavaVersion) then
  begin
    if CompareVersion(JavaVersion, MinJavaVersion) >= 0 then
    begin
      JavaFound := True;
      RegQueryStringValue(HKLM, 'SOFTWARE\JavaSoft\Java Runtime Environment\' + JavaVersion, 'JavaHome', JavaPath);
    end;
  end;
  
  // Check 32-bit Java on 64-bit Windows
  if not JavaFound and IsWin64 then
  begin
    if RegQueryStringValue(HKLM, 'SOFTWARE\WOW6432Node\JavaSoft\Java Runtime Environment', 'CurrentVersion', JavaVersion) then
    begin
      if CompareVersion(JavaVersion, MinJavaVersion) >= 0 then
      begin
        JavaFound := True;
        RegQueryStringValue(HKLM, 'SOFTWARE\WOW6432Node\JavaSoft\Java Runtime Environment\' + JavaVersion, 'JavaHome', JavaPath);
      end;
    end;
  end;
  
  // Check JDK if JRE not found
  if not JavaFound then
  begin
    if RegQueryStringValue(HKLM, 'SOFTWARE\JavaSoft\JDK', 'CurrentVersion', JavaVersion) then
    begin
      if CompareVersion(JavaVersion, MinJavaVersion) >= 0 then
      begin
        JavaFound := True;
        RegQueryStringValue(HKLM, 'SOFTWARE\JavaSoft\JDK\' + JavaVersion, 'JavaHome', JavaPath);
      end;
    end;
  end;
  
  if not JavaFound then
  begin
    if MsgBox('Java Runtime Environment ' + MinJavaVersion + ' or later is required but not found. The application requires Java to run. Do you want to download Java now?', 
      mbConfirmation, MB_YESNO) = IDYES then
    begin
      ShellExec('open', 'https://www.java.com/download/', '', '', SW_SHOW, ewNoWait, Result);
    end;
    Result := True; // Allow installation to continue
  end;
end;