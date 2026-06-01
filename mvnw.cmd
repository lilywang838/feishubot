@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="" (SET "MVN_CMD=mvn.cmd") ELSE (SET "MVN_CMD=%__MVNW_ARG0_NAME__%")
@SET MAVEN_PROJECTBASEDIR=%MAVEN_BASEDIR%
@IF NOT "%MAVEN_PROJECTBASEDIR%"=="" GOTO endDetectBaseDir
@SET EXEC_DIR=%CD%
@SET WDIR=%EXEC_DIR%
:findBaseDir
@IF EXIST "%WDIR%"\.mvn GOTO baseDirFound
@CD ..
@IF "%WDIR%"=="%CD%" GOTO baseDirNotFound
@SET WDIR=%CD%
@GOTO findBaseDir
:baseDirFound
@SET MAVEN_PROJECTBASEDIR=%WDIR%
@CD "%EXEC_DIR%"
@GOTO endDetectBaseDir
:baseDirNotFound
@SET MAVEN_PROJECTBASEDIR=%EXEC_DIR%
:endDetectBaseDir

@SET MVNW_USERNAME=%USERNAME%
@SET MVNW_REPODIR=%USERPROFILE%\.m2\wrapper

@SET MVNW_PROPERTIES_FILE="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties"

@FOR /F "usebackq tokens=1,2 delims==" %%a IN (%MVNW_PROPERTIES_FILE%) DO (
    @IF "%%a"=="distributionUrl" SET DISTRIBUTION_URL=%%b
)

@SET DISTRIBUTION_URL=%DISTRIBUTION_URL: =%
@FOR %%i IN ("%DISTRIBUTION_URL%") DO SET DISTRIBUTION_FILENAME=%%~ni
@SET DISTRIBUTION_ID=%DISTRIBUTION_FILENAME:-bin=%
@SET MAVEN_HOME=%MVNW_REPODIR%\dists\%DISTRIBUTION_ID%

@IF EXIST "%MAVEN_HOME%\bin\mvn.cmd" GOTO runMaven

@ECHO Downloading Maven %DISTRIBUTION_ID%...
@IF NOT EXIST "%MVNW_REPODIR%\dists" MKDIR "%MVNW_REPODIR%\dists"
@SET TMP_DOWNLOAD=%MVNW_REPODIR%\dists\%DISTRIBUTION_FILENAME%.zip
@powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = 'Tls12'; Invoke-WebRequest -Uri '%DISTRIBUTION_URL%' -OutFile '%TMP_DOWNLOAD%'}"
@powershell -Command "& {Expand-Archive -Path '%TMP_DOWNLOAD%' -DestinationPath '%MVNW_REPODIR%\dists' -Force}"
@DEL "%TMP_DOWNLOAD%"

:runMaven
@SET PATH=%MAVEN_HOME%\bin;%PATH%
@SET JAVA_HOME=%JAVA_HOME%
@"%MAVEN_HOME%\bin\mvn.cmd" %*
