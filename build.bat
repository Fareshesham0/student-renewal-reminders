@echo off
rem Student Renewal Reminders - build script (version 3.1)
rem Double-click this file. It compiles the app and makes the Setup file.
setlocal enableextensions
cd /d "%~dp0"
if /i "%~1"=="run" goto :main
echo Building... this can take a few minutes. Please wait.
call "%~f0" run > build_log.txt 2>&1
type build_log.txt
echo.
echo (This text is also saved in build_log.txt)
pause
exit /b

:main
set "APPNAME=Student Renewal Reminders"
set "APPVER=3.1"

echo.
echo === Student Renewal Reminders: building ===
echo.

rem ---------- 1. Find Java (JDK 21 or newer) ----------
call :findjdk
if defined JAVA_OK goto :havejdk
echo Java JDK was not found. Trying to install it with Windows Package Manager...
where winget >nul 2>nul
if errorlevel 1 goto :nojdk
winget install --id EclipseAdoptium.Temurin.21.JDK -e --accept-package-agreements --accept-source-agreements
call :findjdk
if defined JAVA_OK goto :havejdk
:nojdk
echo.
echo Could not find or install the Java JDK automatically.
echo Please install "Temurin JDK 21" from https://adoptium.net then run build.bat again.
rem pause
exit /b 1

:havejdk
echo Using Java from: %JAVA_HOME_FOUND%
set "PATH=%JAVA_HOME_FOUND%\bin;%PATH%"

rem ---------- 2. Compile ----------
if exist build rmdir /s /q build
mkdir build\classes
mkdir build\input
pushd src
for %%F in (rr\*.java) do echo %%F>> ..\build\sources.txt
echo Compiling with: & where javac & javac -version
javac -encoding UTF-8 -Xlint:none -d ..\build\classes @..\build\sources.txt
set "JERR=%errorlevel%"
popd
if not "%JERR%"=="0" goto :fail
if exist src\resources xcopy /e /i /y /q src\resources build\classes >nul
jar --create --file build\input\RenewalReminder.jar --main-class rr.Main -C build\classes .
if errorlevel 1 goto :fail

rem ---------- 3. Make the app folder (runs without installing) ----------
taskkill /f /im "%APPNAME%.exe" >nul 2>&1
timeout /t 2 /nobreak >nul
set "OUT=dist"
if exist dist rmdir /s /q dist
if exist dist (
    set "OUT=dist_new_%RANDOM%"
    echo.
    echo The old dist folder is locked by another program, so the new app is built in a new folder next to it, named dist_new_ plus a number.
    echo You can delete the old dist folder later, after restarting Windows.
)
jpackage --type app-image --name "%APPNAME%" --app-version %APPVER% --input build\input --main-jar RenewalReminder.jar --main-class rr.Main --icon assets\logo.ico --dest "%OUT%" --java-options "-Dfile.encoding=UTF-8"
if errorlevel 1 goto :fail
echo.
echo App folder ready:  %OUT%\%APPNAME%\%APPNAME%.exe

rem ---------- 4. Make Setup.exe (needs WiX Toolset 3) ----------
call :findwix
if defined WIX_OK goto :makesetup
echo.
echo WiX Toolset not found. Trying to install it with Windows Package Manager...
where winget >nul 2>nul
if errorlevel 1 goto :nowix
winget install --id WiXToolset.WiXToolset -e --accept-package-agreements --accept-source-agreements
call :findwix
if defined WIX_OK goto :makesetup
:nowix
echo.
echo Setup.exe was NOT made because the WiX Toolset is missing.
echo Install "WiX Toolset 3.14" from https://github.com/wixtoolset/wix3/releases
echo then run build.bat again. Meanwhile you can run the app from the dist folder.
if defined GITHUB_ACTIONS goto :fail
goto :done

:makesetup
set "PATH=%WIX_BIN%;%PATH%"
mkdir "%OUT%\setup"
jpackage --type exe --name "%APPNAME%" --app-version %APPVER% --app-image "%OUT%\%APPNAME%" --dest "%OUT%\setup" --win-menu --win-shortcut --win-per-user-install --win-dir-chooser --win-menu-group "%APPNAME%" --vendor "Student Renewal Reminders" --description "Track international student visa renewals and reminder emails"
if errorlevel 1 goto :fail
if exist "%OUT%\setup\%APPNAME%-%APPVER%.exe" ren "%OUT%\setup\%APPNAME%-%APPVER%.exe" "%APPNAME% Setup.exe"
echo.
echo Setup file ready:  %OUT%\setup\%APPNAME% Setup.exe

:done
echo.
echo All done.
rem pause
exit /b 0

:fail
echo.
echo The build failed. Please read the messages above.
rem pause
exit /b 1

rem ---------- helpers ----------
:findjdk
set "JAVA_OK="
set "JAVA_HOME_FOUND="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jpackage.exe" set "JAVA_HOME_FOUND=%JAVA_HOME%"
if defined JAVA_HOME_FOUND goto :jdkfound
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-2*" "%ProgramFiles%\Java\jdk-2*" "%ProgramFiles%\Microsoft\jdk-2*" "%ProgramFiles%\Zulu\zulu-2*" "%LocalAppData%\Programs\Eclipse Adoptium\jdk-2*") do if exist "%%~D\bin\jpackage.exe" set "JAVA_HOME_FOUND=%%~D"
if defined JAVA_HOME_FOUND goto :jdkfound
where jpackage >nul 2>nul
if errorlevel 1 exit /b 0
for /f "delims=" %%P in ('where jpackage') do set "JP=%%P"
for %%Q in ("%JP%") do set "JAVA_HOME_FOUND=%%~dpQ.."
:jdkfound
set "JAVA_OK=1"
exit /b 0

:findwix
set "WIX_OK="
set "WIX_BIN="
where candle.exe >nul 2>nul
if not errorlevel 1 goto :wixpath
for /d %%W in ("%ProgramFiles(x86)%\WiX Toolset v3*" "%ProgramFiles%\WiX Toolset v3*") do if exist "%%~W\bin\candle.exe" set "WIX_BIN=%%~W\bin"
if defined WIX_BIN set "WIX_OK=1"
exit /b 0
:wixpath
set "WIX_OK=1"
exit /b 0
