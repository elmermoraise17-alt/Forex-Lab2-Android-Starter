@rem
@rem Gradle Wrapper script for Windows
@rem

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

set GRADLE_USER_HOME=%GRADLE_USER_HOME:~1,-1%
if defined GRADLE_USER_HOME goto userHome
set GRADLE_USER_HOME=%USERPROFILE%\.gradle

:userHome
set WRAPPER_JAR_PATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar

if not defined JAVA_HOME goto javaHomeFromPath
set JAVACMD=%JAVA_HOME%\bin\java.exe
if exist "%JAVACMD%" goto init
echo. & ERRO: JAVA_HOME não está definido corretamente. & goto end

:javaHomeFromPath
set JAVACMD=java
if not exist "%JAVA_HOME%\bin\java.exe" goto end

:init
if not exist "%WRAPPER_JAR_PATH%" goto download

"%JAVACMD%" -jar "%WRAPPER_JAR_PATH%" %*

:end

:download
echo Baixando Gradle Wrapper...
if not exist "%APP_HOME%\gradle\wrapper" mkdir "%APP_HOME%\gradle\wrapper"
powershell -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' -OutFile '%TEMP%\gradle-8.9-bin.zip'"
powershell -Command "Expand-Archive -Path '%TEMP%\gradle-8.9-bin.zip' -DestinationPath '%USERPROFILE%\.gradle\wrapper\dists' -Force"
echo. & Concluído. Reexecutando... & goto init
