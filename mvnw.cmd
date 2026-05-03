@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup script (only-script distribution) for Windows.
@REM ----------------------------------------------------------------------------
@echo off
setlocal

set "WRAPPER_PROPERTIES=%~dp0.mvn\wrapper\maven-wrapper.properties"
if not exist "%WRAPPER_PROPERTIES%" (
  echo Cannot find %WRAPPER_PROPERTIES%
  exit /b 1
)

for /f "tokens=1* delims==" %%A in ('findstr /b "distributionUrl=" "%WRAPPER_PROPERTIES%"') do set "DISTRIBUTION_URL=%%B"
for %%A in ("%DISTRIBUTION_URL%") do set "DIST_FILE=%%~nA"
set "MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\%DIST_FILE%"

if not exist "%MAVEN_HOME%" (
  echo Downloading Maven from %DISTRIBUTION_URL%
  powershell -Command "Invoke-WebRequest -Uri '%DISTRIBUTION_URL%' -OutFile '%TEMP%\maven.zip'"
  powershell -Command "Expand-Archive -Path '%TEMP%\maven.zip' -DestinationPath '%USERPROFILE%\.m2\wrapper\dists' -Force"
  del "%TEMP%\maven.zip"
)

call "%MAVEN_HOME%\bin\mvn.cmd" %*
endlocal
