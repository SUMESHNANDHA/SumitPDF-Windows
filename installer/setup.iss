#ifndef AppVersion
  #define AppVersion "1.3.3"
#endif

#define AppName "SumitPDF"
#define AppPublisher "Sumesh Nandha"
#define AppURL "https://github.com/SUMESHNANDHA/SumitPDF-Windows"
#define AppExeName "SumitPDF.exe"
#define SourceDir "..\desktopApp\build\compose\binaries\main\app\SumitPDF"

[Setup]
AppId={{8F2A9C40-6B7C-4F2D-9E3A-2B1C4D5E6F70}}
AppName={#AppName}
AppVersion={#AppVersion}
AppVerName={#AppName} {#AppVersion}
AppPublisher={#AppPublisher}
AppPublisherURL={#AppURL}
AppSupportURL={#AppURL}/issues
AppUpdatesURL={#AppURL}/releases
DefaultDirName={autopf}\{#AppName}
DefaultGroupName={#AppName}
AllowNoIcons=yes
LicenseFile=..\LICENSE
PrivilegesRequired=lowest
PrivilegesRequiredOverridesAllowed=dialog
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
ChangesAssociations=yes
Compression=lzma2/ultra64
SolidCompression=yes
WizardStyle=modern
OutputDir=..\dist
OutputBaseFilename=SumitPDF-Setup-{#AppVersion}-x64
SetupIconFile=..\desktopApp\src\main\resources\sumitpdf.ico
UninstallDisplayIcon={app}\{#AppExeName}
VersionInfoVersion={#AppVersion}
VersionInfoCompany={#AppPublisher}
VersionInfoDescription=SumitPDF - Free Offline Windows PDF Editor
VersionInfoProductName={#AppName}
VersionInfoProductVersion={#AppVersion}

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked
Name: "associatepdf"; Description: "Associate .pdf files and add 'Open with SumitPDF' context menu"; GroupDescription: "File Integration:"

[Files]
Source: "{#SourceDir}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\{#AppName}"; Filename: "{app}\{#AppExeName}"
Name: "{group}\Uninstall {#AppName}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#AppName}"; Filename: "{app}\{#AppExeName}"; Tasks: desktopicon

[Registry]
; Per-user (HKCU) or system-wide (HKLM) via HKA depending on install mode; cleaned up on uninstall
Root: HKA; Subkey: "Software\Classes\.pdf\OpenWithProgids"; ValueType: none; ValueName: "SumitPDF.Document"; Flags: uninsdeletevalue; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SumitPDF.Document"; ValueType: string; ValueName: ""; ValueData: "SumitPDF Document"; Flags: uninsdeletekey; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SumitPDF.Document\DefaultIcon"; ValueType: string; ValueName: ""; ValueData: "{app}\{#AppExeName},0"; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SumitPDF.Document\shell\open\command"; ValueType: string; ValueName: ""; ValueData: """{app}\{#AppExeName}"" ""%1"""; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF"; ValueType: string; ValueName: "MUIVerb"; ValueData: "SumitPDF"; Flags: uninsdeletekey; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF"; ValueType: string; ValueName: "Icon"; ValueData: """{app}\{#AppExeName}"",0"; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF"; ValueType: string; ValueName: "SubCommands"; ValueData: ""; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\01_open"; ValueType: string; ValueName: ""; ValueData: "Open with SumitPDF"; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\01_open\command"; ValueType: string; ValueName: ""; ValueData: """{app}\{#AppExeName}"" ""%1"""; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\02_compress"; ValueType: string; ValueName: ""; ValueData: "Compress PDF"; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\02_compress\command"; ValueType: string; ValueName: ""; ValueData: """{app}\{#AppExeName}"" --tool=compress ""%1"""; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\03_unlock"; ValueType: string; ValueName: ""; ValueData: "Remove Password / Unlock"; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\03_unlock\command"; ValueType: string; ValueName: ""; ValueData: """{app}\{#AppExeName}"" --tool=unlock ""%1"""; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\04_ocr"; ValueType: string; ValueName: ""; ValueData: "Make Searchable (OCR)"; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\04_ocr\command"; ValueType: string; ValueName: ""; ValueData: """{app}\{#AppExeName}"" --tool=ocr ""%1"""; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\05_merge"; ValueType: string; ValueName: ""; ValueData: "Merge PDFs"; Tasks: associatepdf
Root: HKA; Subkey: "Software\Classes\SystemFileAssociations\.pdf\shell\SumitPDF\shell\05_merge\command"; ValueType: string; ValueName: ""; ValueData: """{app}\{#AppExeName}"" --tool=merge ""%1"""; Tasks: associatepdf

[Run]
Filename: "{app}\{#AppExeName}"; Description: "{cm:LaunchProgram,{#StringChange(AppName, '&', '&&')}}"; Flags: nowait postinstall skipifsilent
