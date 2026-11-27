@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.3.2
@REM ----------------------------------------------------------------------------

@IF "%MAVEN_BATCH_ECHO%"=="on" echo %MAVEN_BATCH_ECHO%

@REM Set %HOME% to equivalent of $HOME
if "%HOME%"=="" (SET "HOME=%HOMEDRIVE%%HOMEPATH%")

@setlocal

set ERROR_CODE=0

@REM Locate javacmd
if not "%JAVA_HOME%"=="" goto OkJHome
for %%i in (java.exe) do @set JAVACMD=%%~$PATH:i
if "%JAVACMD%"=="" (
  echo Error: JAVA_HOME not found. Please set JAVA_HOME to your JDK 17+ installation. >&2
  set ERROR_CODE=1
  goto error
)
goto EndJHome
:OkJHome
set JAVACMD=%JAVA_HOME%\bin\java
:EndJHome

@REM Find project base dir (folder containing .mvn)
set MAVEN_PROJECTBASEDIR=%MAVEN_BASEDIR%
IF NOT "%MAVEN_PROJECTBASEDIR%"=="" goto endDetectBaseDir
set EXEC_DIR=%CD%
set WDIR=%EXEC_DIR%
:findBaseDir
IF EXIST "%WDIR%"\.mvn goto baseDirFound
cd ..
IF "%WDIR%"=="%CD%" goto baseDirNotFound
set WDIR=%CD%
goto findBaseDir
:baseDirFound
set MAVEN_PROJECTBASEDIR=%WDIR%
cd "%EXEC_DIR%"
goto endDetectBaseDir
:baseDirNotFound
set MAVEN_PROJECTBASEDIR=%EXEC_DIR%
cd "%EXEC_DIR%"
:endDetectBaseDir

@REM If wrapper jar is present, use it; otherwise fall back to system maven
set WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar
if exist "%WRAPPER_JAR%" goto runWithWrapper

@REM No wrapper jar — try system Maven
where mvn >nul 2>&1
if %errorlevel% == 0 (
  mvn %*
  goto end
)
echo.
echo Maven wrapper jar not found and 'mvn' not on PATH. >&2
echo Please either: >&2
echo   1. Install Maven and add it to PATH, or >&2
echo   2. Download the wrapper jar by running: mvn -N wrapper:wrapper >&2
echo.
set ERROR_CODE=1
goto error

:runWithWrapper
set MAVEN_OPTS_LOCAL=%MAVEN_OPTS%
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
"%JAVACMD%" %MAVEN_OPTS_LOCAL% ^
  "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" ^
  -jar "%WRAPPER_JAR%" %*
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1
:end
@endlocal & set ERROR_CODE=%ERROR_CODE%
exit /B %ERROR_CODE%
