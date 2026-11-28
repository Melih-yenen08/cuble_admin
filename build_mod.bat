@echo off
chcp 65001 >nul
echo ========================================================
echo   CobbleAdmin (Minecraft 1.20.1 Fabric) Mod Derleyici
echo ========================================================
echo.

if not exist "%JAVA_HOME%\bin\javac.exe" (
    if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\javac.exe" (
        set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
        set "PATH=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin;C:\Gradle\gradle-8.7\bin;%PATH%"
    ) else (
        where javac >nul 2>nul
        if %errorlevel% neq 0 (
            echo [HATA] Java 17 JDK bulunamadı!
            echo Lütfen Java 17 veya daha güncel bir JDK kurup JAVA_HOME değişkenini ayarlayın.
            echo İndirme: https://adoptium.net/temurin/releases/?version=17
            pause
            exit /b 1
        )
    )
)

echo [1/2] Gradle derleme görevi başlatılıyor...
echo (İlk çalıştırmada Minecraft kütüphaneleri ve Cobblemon API indirilecektir)
echo.

call gradlew.bat build --no-daemon

if %errorlevel% equ 0 (
    echo.
    echo ========================================================
    echo   [BAŞARILI] Mod başarıyla derlendi!
    echo   Çıktı Dosyası: build\libs\CobbleAdmin-1.0.0.jar
    echo ========================================================
    echo.
    echo Bu .jar dosyasını Cobblemon sunucunuzun 'mods' klasörüne atmanız yeterlidir.
) else (
    echo.
    echo [HATA] Derleme sırasında bir hata oluştu! Yukarıdaki logları inceleyin.
)

pause
