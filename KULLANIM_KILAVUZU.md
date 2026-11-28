# 🛡️ CobbleAdmin - Sunucu Yöneticisi Komut Seti ve Kullanım Kılavuzu

> **Dil / Language:** [🇹🇷 Türkçe (Aktif)] • [🇬🇧 English Manual (USER_MANUAL.md)](./USER_MANUAL.md)

**CobbleAdmin**, Minecraft 1.20.1 Fabric ortamında çalışan **Cobblemon 1.5.2+** sunucuları için özel olarak geliştirilmiş, tamamen **sunucu-taraflı (Server-Side)** bir yönetim modudur.

> [!IMPORTANT]
> **Sunucu-Taraflı (Server-Side) Mod:** Bu mod yalnızca Minecraft sunucusunun `mods/` klasörüne kurulur. Sunucuya bağlanan oyuncuların bu modu indirmesine veya kurmasına **kesinlikle gerek yoktur**. Oyuncular standart Cobblemon istemcisiyle doğrudan giriş yapabilirler.

---

## 📋 İçindekiler
1. [Özellikler Özeti](#özellikler-özeti)
2. [Kurulum ve Gereksinimler](#kurulum-ve-gereksinimler)
3. [Yetki Sistemi (LuckPerms & Vanilla OP)](#yetki-sistemi)
4. [Tüm Admin Komutları ve Örnekler](#tüm-admin-komutları-ve-örnekler)
   - [1. `/cadmin heal` (İyileştirme)](#1-cadmin-heal)
   - [2. `/cadmin inspect` (Detaylı Parti İnceleme)](#2-cadmin-inspect)
   - [3. `/cadmin give` (Özelleştirilmiş Pokémon Verme)](#3-cadmin-give)
   - [4. `/cadmin edit` (Canlı Pokémon Özellik Düzenleme)](#4-cadmin-edit)
   - [5. `/cadmin openpc` (Oyuncu PC Deposunu Açma)](#5-cadmin-openpc)
   - [6. `/cadmin freeze` (Oyuncuyu Dondurma/Kilitleme)](#6-cadmin-freeze)
   - [7. `/cadmin wipe` (Pokémon Verilerini Sıfırlama)](#7-cadmin-wipe)
   - [8. `/cadmin admin` (OP Yönetici Tanımlama)](#8-cadmin-admin)
   - [9. `/cadmin reload` (Yapılandırmayı Yenileme)](#9-cadmin-reload)
5. [Yapılandırma (`config.json`)](#yapılandırma-configjson)
6. [Modu Derleme (Build Talimatları)](#modu-derleme)

---

## 🌟 Özellikler Özeti
- **Tek Tıkla Can & PP Doldurma:** Kendinizin veya seçilen oyuncunun tüm partisini anında iyileştirin.
- **Gelişmiş Chat Denetim Kartı (`inspect`):** Oyuncunun partisindeki Pokémon'ların türü, seviyesi, cinsiyeti, parlaklık (Shiny) durumu, doğası, yeteneği, dostluğu, IV'leri (yüzdelik başarı oranıyla) ve EV'leri detaylıca listelenir.
- **Canlı Düzenleyici (`edit`):** Oyuncuların partisindeki Pokémon'ların Seviyesini, Shiny durumunu, Doğasını, Cinsiyetini, Dostluğunu, IV (0-31) ve EV (0-252) değerlerini sunucuyu yeniden başlatmadan anında değiştirin.
- **Gelişmiş Verme Sistemi (`give`):** Cobblemon'un zengin özellik sözdizimi ile istenilen seviye, parlaklık, doğa ve IV'lerde Pokémon oluşturup oyuncunun partisine (doluysa PC'sine) aktarın.
- **Admin PC Erişimi (`openpc`):** Çevrimiçi herhangi bir oyuncunun PC depolama kutusunu doğrudan yönetici ekranında açın.
- **Güvenlik & Ceza Dondurması (`freeze`):** Şüpheli takas, kural ihlali veya hile durumunda oyuncunun Pokémon çağırmasını ve savaş başlatmasını anında engelleyin.
- **Depolama Sıfırlama (`wipe`):** Parti, PC veya her ikisini tek komutla temizleyin.
- **LuckPerms & Vanilla OP Desteği:** İster LuckPerms ile ince izin düğümleri tanımlayın, ister klasik Minecraft OP seviyeleriyle yönetin.

---

## 🚀 Kurulum ve Gereksinimler

### Gereksinimler
- **Minecraft:** 1.20.1
- **Mod Loader:** Fabric Loader (>= 0.15.0)
- **Modlar (Sunucuda yüklü olmalıdır):**
  - `fabric-api-0.92.2+1.20.1.jar`
  - `Cobblemon-fabric-1.5.2+1.20.1.jar`
  - *(İsteğe Bağlı)* `LuckPerms-Fabric.jar` (İzin yönetimi için)

### Adım Adım Kurulum
1. Derlenmiş `CobbleAdmin-1.0.0.jar` dosyasını sunucunuzun `mods/` klasörüne kopyalayın.
2. Sunucunuzu başlatın.
3. Sunucu açıldığında konsolda şu çıktıyı göreceksiniz:
   ```text
   [CobbleAdmin] Dedicated Server ortamı algılandı. İstemci (Client) kurulumu gerekmez.
   [CobbleAdmin] Tüm admin komutları ve koruma modülleri başarıyla yüklendi!
   ```
4. İlk açılışta `config/cobbleadmin/config.json` dosyası otomatik oluşturulacaktır.

---

## 🔑 Yetki Sistemi (LuckPerms & Vanilla OP)

CobbleAdmin, hem **LuckPerms** (Fabric Permissions API) izin düğümlerini hem de standart **Vanilla OP** seviyelerini destekler.

| Komut | LuckPerms Yetki Düğümü | Varsayılan OP Seviyesi | Açıklama |
| :--- | :--- | :--- | :--- |
| **Ana Komut** | `cobbleadmin` | Seviye 2 | Komut kökünü kullanabilme |
| **Tam Yönetici** | `cobbleadmin.admin` | Seviye 4 | Tüm alt komutlara sınırsız erişim |
| **Admin Tanımlama** | *Yalnızca OP / Konsol* | Seviye 4 | Oyunculara CobbleAdmin yetkisi verme / alma |
| **Heal** | `cobbleadmin.heal` | Seviye 2 | Kendi veya başkasının partisini iyileştirme |
| **Inspect** | `cobbleadmin.inspect` | Seviye 2 | Oyuncu Pokémon verilerini inceleme |
| **Give** | `cobbleadmin.give` | Seviye 3 | Oyuncuya özel Pokémon tanımlama |
| **Edit** | `cobbleadmin.edit` | Seviye 3 | Pokémon özelliklerini canlı değiştirme |
| **Open PC** | `cobbleadmin.openpc` | Seviye 3 | Başkasının PC deposunu açma |
| **Freeze** | `cobbleadmin.freeze` | Seviye 3 | Oyuncuyu dondurma / kilitleme |
| **Wipe** | `cobbleadmin.wipe` | Seviye 4 | Oyuncu Pokémon verilerini sıfırlama |
| **Reload** | `cobbleadmin.reload` | Seviye 4 | Mod ayarlarını yeniden yükleme |

---

## 💻 Tüm Admin Komutları ve Örnekler

> **İpucu:** Tüm komutlar hem `/cobbleadmin` hem de kısa takma ad olan `/cadmin` ile çalışır.

### 1. `/cadmin heal`
Oyuncunun partisindeki tüm Pokémon'ların canını, statü sorunlarını (zehir, yanma, uyku vb.) ve saldırı PP'lerini anında yeniler.
- Kendi partinizi iyileştirme:
  ```mcfunction
  /cadmin heal
  ```
- Başka bir oyuncunun partisini iyileştirme:
  ```mcfunction
  /cadmin heal Steve
  ```

---

### 2. `/cadmin inspect <oyuncu>`
Belirtilen oyuncunun partisindeki 6 yuvayı tarar ve her Pokémon için şık, renkli bir denetim kartı yazdırır:
```mcfunction
/cadmin inspect Alex
```
**Çıktı Örneği:**
```text
------------------------------------------------
Slot #1: Charizard (Lv. 50) ★ (Shiny) ♂
 Doğa: Adamant | Yetenek: Solar Power | Eşya: Choice Band
 Dostluk: 255/255 | Can: 153/153
 IVs (100%): HP: 31 | Atk: 31 | Def: 31 | SpA: 31 | SpD: 31 | Spe: 31
 EVs (508/510): HP: 4 | Atk: 252 | Def: 0 | SpA: 0 | SpD: 0 | Spe: 252
 Hamleler: Flare Blitz (15/15) • Dragon Claw (15/15) • Roost (10/10) • Earthquake (10/10)
 [⚡ Düzenle] [💖 İyileştir]
------------------------------------------------
```

---

### 3. `/cadmin give <oyuncu> <özellikler>`
Cobblemon'un gelişmiş sözdizimini kullanarak doğrudan oyuncunun partisine özel Pokémon verir. Parti doluysa otomatik olarak PC'ye aktarır.

- **Örnek 1: Seviye 50 Shiny Charizard:**
  ```mcfunction
  /cadmin give Steve charizard level=50 shiny=yes nature=adamant
  ```
- **Örnek 2: Mükemmel 6x31 IV ve Gizli Yetenekli Rayquaza:**
  ```mcfunction
  /cadmin give Steve rayquaza level=70 ivs=31/31/31/31/31/31 pokeball=master_ball
  ```
- **Örnek 3: Formlu Pokémon (Örn: Alolan Raichu):**
  ```mcfunction
  /cadmin give Alex raichu form=alola level=35 shiny=no
  ```

---

### 4. `/cadmin edit <oyuncu> <slot> <özellik> <değer>`
Oyuncunun partisindeki belirli bir yuvada (1 ile 6 arası) bulunan Pokémon'un özelliklerini canlı olarak günceller.

- **Seviye Değiştirme (1-100):**
  ```mcfunction
  /cadmin edit Steve 1 level 100
  ```
- **Parlaklık (Shiny) Değiştirme:**
  ```mcfunction
  /cadmin edit Steve 1 shiny true
  /cadmin edit Steve 1 shiny false
  ```
- **Doğa (Nature) Değiştirme:**
  ```mcfunction
  /cadmin edit Steve 1 nature jolly
  /cadmin edit Steve 1 nature modest
  /cadmin edit Steve 1 nature adamant
  ```
- **Cinsiyet Değiştirme (`male`, `female`, `genderless`):**
  ```mcfunction
  /cadmin edit Steve 1 gender female
  ```
- **Dostluk Değeri (0-255):**
  ```mcfunction
  /cadmin edit Steve 1 friendship 255
  ```
- **Tek Bir IV Değerini Ayarlama (0-31):**
  *(Statlar: `hp`, `attack`, `defence`, `special_attack`, `special_defence`, `speed`)*
  ```mcfunction
  /cadmin edit Steve 1 iv speed 31
  /cadmin edit Steve 1 iv attack 31
  ```
- **Tüm IV'leri Tek Seferde 31 Yapma:**
  ```mcfunction
  /cadmin edit Steve 1 iv all 31
  ```
- **Tek Bir EV Değerini Ayarlama (0-252):**
  ```mcfunction
  /cadmin edit Steve 1 ev speed 252
  /cadmin edit Steve 1 ev attack 252
  ```
- **Tüm EV'leri Sıfırlama:**
  ```mcfunction
  /cadmin edit Steve 1 ev all 0
  ```

---

### 5. `/cadmin openpc <oyuncu>`
Yöneticinin doğrudan oyun içinden hedef oyuncunun tüm PC kutularını açmasını sağlar. Depodaki Pokémon'ları inceleyebilir veya düzenleyebilirsiniz.
```mcfunction
/cadmin openpc Steve
```

---

### 6. `/cadmin freeze <oyuncu> [durum]`
Şüpheli bir oyuncuyu anında dondurur. Dondurulan oyuncu:
- Pokémon çağıramaz veya fırlatamaz.
- Başka oyuncularla veya vahşi Pokémon'larla savaşa giremez.
- Takas yapamaz.

- **Dondur / Çöz (Toggle):**
  ```mcfunction
  /cadmin freeze Steve
  ```
- **Açıkça Dondurma (`true` / `false`):**
  ```mcfunction
  /cadmin freeze Steve true
  /cadmin freeze Steve false
  ```

---

### 7. `/cadmin wipe <oyuncu> <hedef>`
Oyuncunun Pokémon verilerini sıfırlar:
- Sadece partiyi temizleme:
  ```mcfunction
  /cadmin wipe Steve party
  ```
- Sadece PC deposunu temizleme:
  ```mcfunction
  /cadmin wipe Steve pc
  ```
- Hem partiyi hem PC'yi tamamen sıfırlama:
  ```mcfunction
  /cadmin wipe Steve all
  ```

---

### 8. `/cadmin reload`
`config/cobbleadmin/config.json` dosyasını sunucuyu kapatıp açmadan anında yeniler.
```mcfunction
/cadmin reload
```

---

### 9. `/cadmin admin <add|remove|list>` (OP Yönetici Tanımlama)
Sunucuda **OP (Operatör)** olan kişi veya Konsol, başka hiçbir yetki eklentisine (LuckPerms vb.) veya dosya düzenlemeye gerek kalmadan doğrudan oyun içinden diğer oyunculara CobbleAdmin yöneticiliği tanımlayabilir ya da yetkilerini kaldırabilir.

Tanımlanan yöneticiler `config.json` dosyasına kaydedilir ve sunucu yeniden başlatılsa dahi kalıcıdır.

- **Oyuncuya Admin Yetkisi Verme:**
  ```mcfunction
  /cadmin admin add Steve
  ```
  *(Steve artık sunucuda Minecraft OP olmasa dahi tüm `/cadmin` komutlarını kullanabilir)*

- **Oyuncunun Admin Yetkisini Kaldırma:**
  ```mcfunction
  /cadmin admin remove Steve
  ```

- **Tanımlanmış Yöneticileri Listeleme:**
  ```mcfunction
  /cadmin admin list
  ```

---

## ⚙️ Yapılandırma (`config.json`)

Sunucu klasöründeki `config/cobbleadmin/config.json` dosyasından genel davranışları özelleştirebilirsiniz:

```json
{
  "chatPrefix": "§8[§cCobble§4Admin§8]§r ",
  "broadcastAdminActionsToOps": true,
  "logActionsToConsole": true,
  "allowSelfInspect": true,
  "confirmWipeActions": true,
  "language": "tr"
}
```

- **`chatPrefix`:** Mesajların başında görünecek renkli önek.
- **`broadcastAdminActionsToOps`:** Yapılan admin işlemlerinin çevrimiçi diğer yöneticilere chat üzerinden loglanması.
- **`logActionsToConsole`:** Admin eylemlerinin sunucu konsoluna kaydedilmesi.

---

## 🔨 Modu Derleme (Build Talimatları)

Modun kaynak kodlarını derleyip kendi `.jar` dosyanızı üretmek için:

1. Bilgisayarınızda **Java 17 JDK** kurulu olduğundan emin olun (`java -version`).
2. `CobbleAdmin` klasörüne girin.
3. Windows'ta hazır derleyici betiğini çalıştırın:
   ```cmd
   build_mod.bat
   ```
   veya komut satırından:
   ```cmd
   gradlew.bat build
   ```
4. Derleme tamamlandığında çıktınız `build/libs/CobbleAdmin-1.0.0.jar` konumunda hazır olacaktır!
