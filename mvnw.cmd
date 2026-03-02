@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@echo off
setlocal EnableDelayedExpansion

set ERROR_CODE=0

@REM set project base dir
set MAVEN_PROJECTBASEDIR=%~dp0
@REM Remove trailing backslash
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%

set MAVEN_WRAPPER_DIR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper
set MAVEN_WRAPPER_JAR=%MAVEN_WRAPPER_DIR%\maven-wrapper.jar
set MAVEN_WRAPPER_PROPERTIES=%MAVEN_WRAPPER_DIR%\maven-wrapper.properties

if not exist "%MAVEN_WRAPPER_JAR%" (
  if exist "%MAVEN_WRAPPER_PROPERTIES%" (
    for /F "usebackq tokens=1,2 delims==" %%A in ("%MAVEN_WRAPPER_PROPERTIES%") do (
      if "%%A"=="wrapperUrl" set WRAPPER_URL=%%B
    )
  )
  if not defined WRAPPER_URL (
    set WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar
  )

  if not exist "%MAVEN_WRAPPER_DIR%" mkdir "%MAVEN_WRAPPER_DIR%"

  echo Downloading Maven Wrapper from !WRAPPER_URL!
  powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$ProgressPreference = 'SilentlyContinue';" ^
    "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12;" ^
    "Invoke-WebRequest -UseBasicParsing -Uri '!WRAPPER_URL!' -OutFile '!MAVEN_WRAPPER_JAR!'" || goto :error
)

@REM Find java.exe
if not defined JAVA_HOME (
  for %%i in (java.exe) do set JAVA_EXE=%%~$PATH:i
) else (
  set JAVA_EXE=%JAVA_HOME%\bin\java.exe
)

if not exist "%JAVA_EXE%" (
  echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
  goto :error
)

set MAVEN_OPTS=%MAVEN_OPTS%

set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
set WRAPPER_CLASS_PATH="%MAVEN_WRAPPER_JAR%"

"%JAVA_EXE%" %MAVEN_OPTS% -classpath %WRAPPER_CLASS_PATH% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %*
set ERROR_CODE=%ERRORLEVEL%
goto :end

:error
set ERROR_CODE=1

:end
endlocal & exit /b %ERROR_CODE%

