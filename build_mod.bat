@echo off
setlocal
cd /d "%~dp0"

echo ========================================================
echo   CobbleAdmin (Minecraft 1.20.1 Fabric) Mod Compiler
echo ========================================================
echo.

if defined JAVA_HOME goto check_javahome
goto search_java

:check_javahome
if exist "%JAVA_HOME%\bin\javac.exe" goto java_ready

:search_java
if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\javac.exe" (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
    goto java_ready
)

where javac >nul 2>nul
if %errorlevel% equ 0 goto java_ready

echo [HATA / ERROR] Java 17 JDK bulunamadi!
echo Lutfen Java 17 JDK kurulu oldugundan emin olun.
pause
exit /b 1

:java_ready
set "PATH=%JAVA_HOME%\bin;C:\Gradle\gradle-8.7\bin;%PATH%"

echo Java Path    : %JAVA_HOME%
echo Project Path : %~dp0
echo.
echo [1/2] Gradle build baslatiliyor...
echo.

call "%~dp0gradlew.bat" build
set "BUILD_RESULT=%ERRORLEVEL%"

if "%BUILD_RESULT%"=="0" (
    echo.
    echo ========================================================
    echo   [BASARILI / SUCCESS] Mod basariyla derlendi!
    echo   Cikti: build\libs\CobbleAdmin-1.0.0.jar
    echo ========================================================
    echo.
    echo Bu .jar dosyasini sunucunuzun 'mods' klasorune atabilirsiniz.
) else (
    echo.
    echo [HATA / FAILED] Derleme sirasinda hata olustu!
)

echo.
pause
endlocal