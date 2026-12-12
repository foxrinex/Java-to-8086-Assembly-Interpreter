@echo off
setlocal DisableDelayedExpansion

cd /d "%~dp0"
if errorlevel 1 (
    echo [ERROR] Could not change directory to "%~dp0".
    goto EXIT_PAUSE
)

echo ============================================
echo    MiniJava to 8086 Assembly Transpiler
echo ============================================
echo.

set "JAVA_FILE=%~1"
set "JAVA_FILE=%JAVA_FILE:"=%"
if defined JAVA_FILE (
    if not exist "%JAVA_FILE%" (
        echo Dropped file not found: "%JAVA_FILE%"
        echo.
        set "JAVA_FILE="
    )
)

if defined JAVA_FILE goto HAVE_JAVA

:ASK_JAVA
set "INPUT_PATH="
set /p "INPUT_PATH=Enter path to .java file: "
set "INPUT_PATH=%INPUT_PATH:"=%"
if not defined INPUT_PATH (
    echo Please enter a valid path.
    echo.
    goto ASK_JAVA
)
if not exist "%INPUT_PATH%" (
    echo File not found: "%INPUT_PATH%"
    echo.
    goto ASK_JAVA
)
set "JAVA_FILE=%INPUT_PATH%"

:HAVE_JAVA
for %%F in ("%JAVA_FILE%") do (
    set "BASE_NAME=%%~nF"
)

set "OUT_DIR=%~dp0asm_output"
set "ASM_FILE=%OUT_DIR%\%BASE_NAME%.asm"

if not exist "%OUT_DIR%" (
    mkdir "%OUT_DIR%"
    if errorlevel 1 (
        echo [ERROR] Failed to create output folder "%OUT_DIR%".
        goto EXIT_PAUSE
    )
)

set "JAVAC_EXE="
set "JAVA_EXE="

where javac >nul 2>nul
if not errorlevel 1 set "JAVAC_EXE=javac"

where java >nul 2>nul
if not errorlevel 1 set "JAVA_EXE=java"

if not defined JAVAC_EXE (
    for /d %%D in (
        "C:\Program Files\Java\*"
        "C:\Program Files\Eclipse Adoptium\*"
        "C:\Program Files\Microsoft\*"
        "C:\Program Files\Zulu\*"
        "C:\Program Files (x86)\Java\*"
    ) do (
        if exist "%%~fD\bin\javac.exe" set "JAVAC_EXE=%%~fD\bin\javac.exe"
        if exist "%%~fD\bin\java.exe" set "JAVA_EXE=%%~fD\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    for /d %%D in (
        "C:\Program Files\Java\*"
        "C:\Program Files\Eclipse Adoptium\*"
        "C:\Program Files\Microsoft\*"
        "C:\Program Files\Zulu\*"
        "C:\Program Files (x86)\Java\*"
    ) do (
        if exist "%%~fD\bin\java.exe" set "JAVA_EXE=%%~fD\bin\java.exe"
    )
)

if defined JAVAC_EXE (
    echo.
    echo Compiling transpiler classes...
    "%JAVAC_EXE%" MiniJavaTo8086.java JavaTo8086Runner.java
    if errorlevel 1 (
        echo.
        echo [ERROR] Failed to compile Java transpiler.
        goto EXIT_PAUSE
    )
) else (
    if not exist "MiniJavaTo8086.class" (
        echo.
        echo [ERROR] 'javac' was not found and MiniJavaTo8086.class is missing.
        goto EXIT_PAUSE
    )
    if not exist "JavaTo8086Runner.class" (
        echo.
        echo [ERROR] 'javac' was not found and JavaTo8086Runner.class is missing.
        goto EXIT_PAUSE
    )
    echo.
    echo 'javac' not in PATH; using existing .class files...
)

if not defined JAVA_EXE (
    echo.
    echo [ERROR] 'java' was not found in PATH or standard installation folders.
    goto EXIT_PAUSE
)

echo Translating "%JAVA_FILE%" to "%ASM_FILE%"...
"%JAVA_EXE%" JavaTo8086Runner "%JAVA_FILE%" "%ASM_FILE%"
if errorlevel 1 (
    echo.
    echo [ERROR] Translation failed.
    goto EXIT_PAUSE
)

echo.
echo [DONE] Assembly saved to "%ASM_FILE%".
echo.

set "EMU_CFG=%~dp0emu8086_path.cfg"
set "EMU_EXE="

if not exist "%EMU_CFG%" goto CHECK_DEFAULT_EMU

set "SAVED_EMU_DIR="
set /p "SAVED_EMU_DIR="<"%EMU_CFG%"
set "SAVED_EMU_DIR=%SAVED_EMU_DIR:"=%"
:TRIM_SAVED
if not defined SAVED_EMU_DIR goto CHECK_DEFAULT_EMU
if "%SAVED_EMU_DIR:~-1%"==" " (
    set "SAVED_EMU_DIR=%SAVED_EMU_DIR:~0,-1%"
    goto TRIM_SAVED
)

for %%D in ("%SAVED_EMU_DIR%") do (
    if exist "%%~fD\emu8086.exe" (
        set "EMU_EXE=%%~fD\emu8086.exe"
    ) else if /i "%%~nxD"=="emu8086.exe" (
        if exist "%%~fD" set "EMU_EXE=%%~fD"
    )
)

if defined EMU_EXE goto LAUNCH_EMU

echo Saved EMU8086 path in "%EMU_CFG%" did not contain emu8086.exe: "%SAVED_EMU_DIR%"
echo.
goto ASK_EMU_DIR

:CHECK_DEFAULT_EMU
for %%P in (
    "C:\emu8086\emu8086.exe"
    "C:\Program Files (x86)\emu8086\emu8086.exe"
    "C:\Program Files\emu8086\emu8086.exe"
) do (
    if not defined EMU_EXE if exist "%%~fP" set "EMU_EXE=%%~fP"
)

if defined EMU_EXE goto LAUNCH_EMU

:ASK_EMU_DIR
set "EMU_DIR="
set /p "EMU_DIR=Enter EMU8086 folder path (containing emu8086.exe): "
set "EMU_DIR=%EMU_DIR:"=%"
:TRIM_ASKED
if not defined EMU_DIR (
    echo Please enter a valid folder path.
    echo.
    goto ASK_EMU_DIR
)
if "%EMU_DIR:~-1%"==" " (
    set "EMU_DIR=%EMU_DIR:~0,-1%"
    goto TRIM_ASKED
)

set "FOUND_EMU="
set "SAVE_EMU_DIR="

for %%I in ("%EMU_DIR%") do (
    if exist "%%~fI\emu8086.exe" (
        set "FOUND_EMU=%%~fI\emu8086.exe"
        set "SAVE_EMU_DIR=%%~fI"
    ) else if /i "%%~nxI"=="emu8086.exe" (
        if exist "%%~fI" (
            set "FOUND_EMU=%%~fI"
            for %%P in ("%%~dpI.") do set "SAVE_EMU_DIR=%%~fP"
        )
    )
)

if defined FOUND_EMU (
    set "EMU_EXE=%FOUND_EMU%"
    (<nul set /p "=%SAVE_EMU_DIR%")>"%EMU_CFG%"
    echo.>>"%EMU_CFG%"
    goto LAUNCH_EMU
)

echo emu8086.exe was not found in "%EMU_DIR%".
echo.
goto ASK_EMU_DIR

:LAUNCH_EMU
if not exist "%EMU_EXE%" (
    echo [ERROR] EMU8086 executable not found at "%EMU_EXE%".
    echo.
    set "EMU_EXE="
    goto ASK_EMU_DIR
)
echo Opening "%ASM_FILE%" in EMU8086...
start "" "%EMU_EXE%" "%ASM_FILE%"

echo Attempting to trigger Emulate in EMU8086...
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "Add-Type -AssemblyName System.Windows.Forms; " ^
  "Add-Type -AssemblyName UIAutomationClient; " ^
  "Start-Sleep -Milliseconds 1000; " ^
  "$root = [System.Windows.Automation.AutomationElement]::RootElement; " ^
  "$cond = New-Object System.Windows.Automation.PropertyCondition([System.Windows.Automation.AutomationElement]::NameProperty, 'Emulate'); " ^
  "$btn = $root.FindFirst([System.Windows.Automation.TreeScope]::Descendants, $cond); " ^
  "if ($null -ne $btn) { " ^
  "  try { $ip = $btn.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern); $ip.Invoke(); exit 0 } catch {} " ^
  "} " ^
  "[System.Windows.Forms.SendKeys]::SendWait('{F5}')"

echo Tip: If EMU8086 wasn't focused yet, press F5 (or click Emulate) inside EMU8086.
echo.

:EXIT_PAUSE
pause
endlocal
exit /b 0