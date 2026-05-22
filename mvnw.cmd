@REM ----------------------------------------------------------------------------
@REM Cambio Crypto - Maven Wrapper (script-only, based on Apache Maven Wrapper 3.3.2)
@REM
@REM Downloads Apache Maven into ~/.m2/wrapper/dists on first run and uses it to
@REM build this project. Requires only Java installed (JAVA_HOME or java on PATH).
@REM ----------------------------------------------------------------------------
@echo off
setlocal

set "WRAPPER_DIR=%~dp0.mvn\wrapper"
set "PROPS=%WRAPPER_DIR%\maven-wrapper.properties"

if not exist "%PROPS%" (
    echo [mvnw] Error: %PROPS% not found. 1>&2
    exit /b 1
)

for /f "usebackq tokens=1,2 delims==" %%A in ("%PROPS%") do (
    if "%%A"=="distributionUrl" set "DIST_URL=%%B"
)

if not defined DIST_URL (
    echo [mvnw] Error: distributionUrl missing in maven-wrapper.properties. 1>&2
    exit /b 1
)

for %%F in ("%DIST_URL%") do set "DIST_FILE=%%~nxF"
set "DIST_NAME=%DIST_FILE:.zip=%"
set "DIST_NAME=%DIST_NAME:-bin=%"

if defined MAVEN_USER_HOME (
    set "MVN_BASE=%MAVEN_USER_HOME%\wrapper\dists\%DIST_NAME%"
) else (
    set "MVN_BASE=%USERPROFILE%\.m2\wrapper\dists\%DIST_NAME%"
)

set "TMPZIP=%MVN_BASE%\dist.zip"

set "MVN_HOME="
if exist "%MVN_BASE%" (
    for /d %%D in ("%MVN_BASE%\*") do if exist "%%D\bin\mvn.cmd" set "MVN_HOME=%%D"
)

if not defined MVN_HOME (
    echo [mvnw] Downloading Apache Maven from %DIST_URL% ...
    if not exist "%MVN_BASE%" mkdir "%MVN_BASE%" >nul 2>&1
    powershell -NoProfile -Command ^
        "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12;" ^
        "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%TMPZIP%' -UseBasicParsing;" ^
        "Expand-Archive -Path '%TMPZIP%' -DestinationPath '%MVN_BASE%' -Force;" ^
        "Remove-Item '%TMPZIP%' -Force"
    if errorlevel 1 (
        echo [mvnw] Failed to download/extract Maven. 1>&2
        exit /b 1
    )
    for /d %%D in ("%MVN_BASE%\*") do if exist "%%D\bin\mvn.cmd" set "MVN_HOME=%%D"
)

if not defined MVN_HOME (
    echo [mvnw] Could not locate mvn.cmd after download. 1>&2
    exit /b 1
)

call "%MVN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
