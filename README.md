# 🛡️ CobbleAdmin (Minecraft 1.20.1 Fabric)

> **Language / Dil:** [🇬🇧 English](#-english) • [🇹🇷 Türkçe](#-türkçe)  
> **Manuals / Kılavuzlar:** [📖 User Manual (EN)](./USER_MANUAL.md) • [📖 Kullanım Kılavuzu (TR)](./KULLANIM_KILAVUZU.md)

---

## 🇬🇧 English

**CobbleAdmin** is an advanced, **pure server-side** administrator management mod built specifically for **Cobblemon 1.5.2+** servers on Minecraft **1.20.1 (Fabric)**.

### 🚀 Highlights
- **Minecraft Version:** 1.20.1
- **Mod Loader:** Fabric Loader (>= 0.15.0)
- **Cobblemon Version:** 1.5.2+
- **Execution Mode:** Pure Server-Side (Players do NOT need to install anything on client!)
- **Permissions:** LuckPerms & Fabric Permissions API (`cobbleadmin.*`) + Vanilla OP fallback + in-game OP admin role assignment.

### 📌 Command Quick Reference
- `/cadmin heal [player]` - Instantly heal party HP, PP, and status ailments.
- `/cadmin inspect <player>` - Interactive chat card showing IVs (with %), EVs, Nature, Ability, and Moves.
- `/cadmin give <player> <properties>` - Spawn/deliver customized species directly to party or PC.
- `/cadmin edit <player> <slot> <property> <value>` - Live editor for Level, Shiny, Nature, Gender, Friendship, IVs, EVs.
- `/cadmin openpc <player>` - Remotely open any player's PC storage boxes.
- `/cadmin freeze <player> [true|false]` - Restrict player from battling, throwing entities, or trading.
- `/cadmin wipe <player> <party|pc|all>` - Reset player storage data.
- `/cadmin admin <add|remove|list>` - OP in-game command to appoint or remove staff from CobbleAdmin.
- `/cadmin reload` - Reload `config.json` without rebooting the server.

### 🔨 How to Build / Compile
**Prerequisite:** Java 17 JDK (`java -version`).

1. Open a terminal in the `CobbleAdmin` directory.
2. Run the Gradle build task:
   - **Windows:**
     ```cmd
     gradlew.bat build
     ```
     *(Or double-click `build_mod.bat`)*
   - **Linux / macOS:**
     ```bash
     chmod +x gradlew
     ./gradlew build
     ```
3. Clean build (optional if upgrading dependencies):
   ```bash
   ./gradlew clean build --no-daemon
   ```
4. The output `.jar` will be generated in:
   ```text
   build/libs/CobbleAdmin-1.0.0.jar
   ```

📖 **Full English Documentation:** [USER_MANUAL.md](./USER_MANUAL.md)

---

## 🇹🇷 Türkçe

**CobbleAdmin**, Minecraft 1.20.1 Fabric ortamında çalışan **Cobblemon 1.5.2+** sunucuları için özel olarak geliştirilmiş, tamamen **sunucu-taraflı (Server-Side)** bir yönetim eklenti modudur.

### 🚀 Hızlı Bakış
- **Minecraft Sürümü:** 1.20.1
- **Mod Loader:** Fabric Loader (>= 0.15.0)
- **Cobblemon Sürümü:** 1.5.2+
- **Çalışma Modu:** Pure Server-Side (İstemcilerin mod yüklemesine gerek yoktur!)
- **İzin Sistemi:** LuckPerms & Fabric Permissions API + Vanilla OP Seviyeleri (2, 3, 4) + Oyun içi OP yönetici atama.

### 📌 Temel Komutlar
- `/cadmin heal [oyuncu]` - Partiyi tek tıkla iyileştirir (Can, PP ve statü sorunları).
- `/cadmin inspect <oyuncu>` - IV (başarı yüzdesiyle), EV, Doğa, Yetenek ve Saldırı detaylarını görüntüler.
- `/cadmin give <oyuncu> <özellikler>` - Seviye, Shiny, IV vb. kriterlerle canlı verir.
- `/cadmin edit <oyuncu> <slot> <özellik> <değer>` - Canlı Seviye, Shiny, Doğa, IV ve EV değiştirir.
- `/cadmin openpc <oyuncu>` - Oyuncunun PC deposunu yönetici ekranında açar.
- `/cadmin freeze <oyuncu>` - Oyuncunun savaş ve takas yapmasını kilitler.
- `/cadmin wipe <oyuncu> <party|pc|all>` - Oyuncu verilerini sıfırlar.
- `/cadmin admin <add|remove|list>` - OP yetkisiyle yeni CobbleAdmin yöneticileri tanımlar / kaldırır.
- `/cadmin reload` - Yapılandırma dosyasını sunucuyu kapatmadan yeniler.

### 🔨 Modu Derleme (Build Komutları)
**Gereksinim:** Java 17 JDK (`java -version`).

1. `CobbleAdmin` klasöründe komut satırı / terminal açın.
2. Gradle derleme komutunu yürütün:
   - **Windows:**
     ```cmd
     gradlew.bat build
     ```
     *(Veya tek tıkla `build_mod.bat` dosyasını çalıştırın)*
   - **Linux / macOS:**
     ```bash
     chmod +x gradlew
     ./gradlew build
     ```
3. Temiz derleme (isteğe bağlı):
   ```bash
   ./gradlew clean build --no-daemon
   ```
4. Derleme bittiğinde sunucunuza yükleyeceğiniz dosya:
   ```text
   build/libs/CobbleAdmin-1.0.0.jar
   ```

📖 **Detaylı Türkçe Kılavuz:** [KULLANIM_KILAVUZU.md](./KULLANIM_KILAVUZU.md)
