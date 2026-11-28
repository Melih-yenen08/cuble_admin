# 🛡️ CobbleAdmin - Server Administrator Command Suite & User Manual

> **Language / Dil:** [🇬🇧 English (Active)] • [🇹🇷 Türkçe Kılavuza Git](./KULLANIM_KILAVUZU.md)

**CobbleAdmin** is an advanced, **pure server-side** administrator management mod built specifically for **Cobblemon 1.5.2+** servers on Minecraft **1.20.1 (Fabric)**.

> [!IMPORTANT]
> **Pure Server-Side Mod:** This mod is only placed into the Minecraft server's `mods/` directory. Players joining your server **do NOT need to install** this mod or any extra files. Players can connect with their standard Cobblemon client.

---

## 📋 Table of Contents
1. [Feature Highlights](#feature-highlights)
2. [Installation & Requirements](#installation--requirements)
3. [Permission System (LuckPerms & Vanilla OP)](#permission-system)
4. [Complete Command Reference & Examples](#complete-command-reference--examples)
   - [1. `/cadmin heal` (Heal Party)](#1-cadmin-heal)
   - [2. `/cadmin inspect` (Detailed Party Inspection)](#2-cadmin-inspect)
   - [3. `/cadmin give` (Give Custom Pokémon)](#3-cadmin-give)
   - [4. `/cadmin edit` (Live Pokémon Stat Editor)](#4-cadmin-edit)
   - [5. `/cadmin openpc` (Open Player PC Storage)](#5-cadmin-openpc)
   - [6. `/cadmin freeze` (Freeze / Restrict Player)](#6-cadmin-freeze)
   - [7. `/cadmin wipe` (Wipe Pokémon Data)](#7-cadmin-wipe)
   - [8. `/cadmin admin` (In-Game Admin Role Assignment)](#8-cadmin-admin)
   - [9. `/cadmin reload` (Reload Configuration)](#9-cadmin-reload)
5. [Configuration (`config.json`)](#configuration-configjson)
6. [Building from Source](#building-from-source)

---

## 🌟 Feature Highlights
- **1-Click Party Restoration (`heal`):** Instantly restore HP, clear all status conditions (poison, burn, sleep, paralysis, etc.), and replenish attack PP for yourself or any target player.
- **Detailed Chat Inspection Cards (`inspect`):** Displays species, level, gender, shiny symbol (★), nature, ability, held item, friendship score, calculated IVs (with overall percentage), and EVs for all 6 party slots.
- **Live In-Game Stat Editor (`edit`):** Modify Level, Shiny status, Nature, Gender, Friendship, individual or all IVs (0-31), and EVs (0-252) on the fly without rebooting the server.
- **Advanced Pokémon Spawning/Delivery (`give`):** Leverages Cobblemon's rich property syntax (`level=50 shiny=yes nature=adamant ivs=31/31/31/31/31/31`) to deliver Pokémon directly to player party (or PC if full).
- **Remote PC Storage Access (`openpc`):** Opens any online player's PC storage box directly in the admin's interface.
- **Anti-Grief / Sanction Freeze (`freeze`):** Instantly prevents rule-breaking or suspected players from throwing Pokéballs, initiating battles, or trading with others.
- **Storage Wipe Utilities (`wipe`):** Reset party, PC, or all Cobblemon data with a single command.
- **OP Dynamic Admin Role Assignment (`admin`):** Server OPs can assign CobbleAdmin permissions to trusted staff in-game without needing LuckPerms or configuration files.
- **Full LuckPerms & Vanilla OP Compatibility:** Seamless fallback to standard Minecraft OP levels (2, 3, 4).

---

## 🚀 Installation & Requirements

### Requirements
- **Minecraft:** 1.20.1
- **Mod Loader:** Fabric Loader (>= 0.15.0)
- **Required Server Mods:**
  - `fabric-api-0.92.2+1.20.1.jar`
  - `Cobblemon-fabric-1.5.2+1.20.1.jar`
  - *(Optional)* `LuckPerms-Fabric.jar` (For granular node permissions)

### Step-by-Step Installation
1. Copy the compiled `CobbleAdmin-1.0.0.jar` into your Minecraft server's `mods/` directory.
2. Start your server.
3. Upon server startup, you will see the following confirmation in your console:
   ```text
   [CobbleAdmin] Dedicated Server environment detected. Client installation is not required.
   [CobbleAdmin] All admin commands and protection modules successfully initialized!
   ```
4. The default configuration file will be automatically generated at `config/cobbleadmin/config.json`.

---

## 🔑 Permission System (LuckPerms & Vanilla OP)

CobbleAdmin supports both **LuckPerms** (Fabric Permissions API) permission nodes and standard **Minecraft Vanilla OP** levels.

| Command | LuckPerms Node | Default OP Level | Description |
| :--- | :--- | :--- | :--- |
| **Base Command** | `cobbleadmin` | Level 2 | Access to the root command structure |
| **Full Administrator** | `cobbleadmin.admin` | Level 4 | Unrestricted access to all subcommands |
| **Admin Assignment** | *OP Level 4 / Console Only* | Level 4 | Assign / revoke CobbleAdmin roles in-game |
| **Heal** | `cobbleadmin.heal` | Level 2 | Heal party HP, PP, and status ailments |
| **Inspect** | `cobbleadmin.inspect` | Level 2 | Inspect detailed Pokémon stats |
| **Give** | `cobbleadmin.give` | Level 3 | Give customized Pokémon to players |
| **Edit** | `cobbleadmin.edit` | Level 3 | Modify Pokémon stats in real time |
| **Open PC** | `cobbleadmin.openpc` | Level 3 | Open another player's PC storage boxes |
| **Freeze** | `cobbleadmin.freeze` | Level 3 | Freeze player from battling/trading |
| **Wipe** | `cobbleadmin.wipe` | Level 4 | Reset player Pokémon storage data |
| **Reload** | `cobbleadmin.reload` | Level 4 | Reload configuration from disk |

> **Note:** Any player assigned via `/cadmin admin add <player>` is automatically granted full CobbleAdmin access even if they do not possess Vanilla OP on the server.

---

## 💻 Complete Command Reference & Examples

> **Tip:** You can use either `/cobbleadmin` or the convenient shorthand alias `/cadmin`.

### 1. `/cadmin heal`
Instantly restores full health, cures status ailments, and replenishes move PP.
- Heal your own party:
  ```mcfunction
  /cadmin heal
  ```
- Heal another player's party:
  ```mcfunction
  /cadmin heal Steve
  ```

---

### 2. `/cadmin inspect <player>`
Scans all 6 slots of the target player's active party and prints a formatted, color-coded inspection card:
```mcfunction
/cadmin inspect Alex
```
**Sample Output:**
```text
------------------------------------------------
Slot #1: Charizard (Lv. 50) ★ (Shiny) ♂
 Nature: Adamant | Ability: Solar Power | Held Item: Choice Band
 Friendship: 255/255 | Health: 153/153
 IVs (100%): HP: 31 | Atk: 31 | Def: 31 | SpA: 31 | SpD: 31 | Spe: 31
 EVs (508/510): HP: 4 | Atk: 252 | Def: 0 | SpA: 0 | SpD: 0 | Spe: 252
 Moves: Flare Blitz (15/15) • Dragon Claw (15/15) • Roost (10/10) • Earthquake (10/10)
 [⚡ Edit] [💖 Heal]
------------------------------------------------
```

---

### 3. `/cadmin give <player> <properties>`
Generates a custom Pokémon using Cobblemon's property syntax and delivers it directly into the player's party (or PC storage if the party is full).

- **Example 1: Level 50 Shiny Charizard:**
  ```mcfunction
  /cadmin give Steve charizard level=50 shiny=yes nature=adamant
  ```
- **Example 2: Perfect 6x31 IV Rayquaza in a Master Ball:**
  ```mcfunction
  /cadmin give Steve rayquaza level=70 ivs=31/31/31/31/31/31 pokeball=master_ball
  ```
- **Example 3: Regional Form (Alolan Raichu):**
  ```mcfunction
  /cadmin give Alex raichu form=alola level=35 shiny=no
  ```

---

### 4. `/cadmin edit <player> <slot> <property> <value>`
Edits the Pokémon residing in party slot (1 to 6) in real time.

- **Set Level (1-100):**
  ```mcfunction
  /cadmin edit Steve 1 level 100
  ```
- **Toggle Shiny Status (`true` / `false`):**
  ```mcfunction
  /cadmin edit Steve 1 shiny true
  /cadmin edit Steve 1 shiny false
  ```
- **Set Nature:**
  ```mcfunction
  /cadmin edit Steve 1 nature jolly
  /cadmin edit Steve 1 nature modest
  /cadmin edit Steve 1 nature adamant
  ```
- **Set Gender (`male`, `female`, `genderless`):**
  ```mcfunction
  /cadmin edit Steve 1 gender female
  ```
- **Set Friendship (0-255):**
  ```mcfunction
  /cadmin edit Steve 1 friendship 255
  ```
- **Set Individual IV (0-31):**
  *(Available stats: `hp`, `attack`, `defence`, `special_attack`, `special_defence`, `speed`)*
  ```mcfunction
  /cadmin edit Steve 1 iv speed 31
  /cadmin edit Steve 1 iv attack 31
  ```
- **Set All IVs to 31 (Flawless):**
  ```mcfunction
  /cadmin edit Steve 1 iv all 31
  ```
- **Set Individual EV (0-252):**
  ```mcfunction
  /cadmin edit Steve 1 ev speed 252
  /cadmin edit Steve 1 ev attack 252
  ```
- **Reset All EVs to 0:**
  ```mcfunction
  /cadmin edit Steve 1 ev all 0
  ```

---

### 5. `/cadmin openpc <player>`
Allows administrators to remotely open any online player's PC storage boxes directly.
```mcfunction
/cadmin openpc Steve
```

---

### 6. `/cadmin freeze <player> [state]`
Freezes a player from initiating battles, throwing Pokémon, or engaging in trades. Ideal for handling suspect behavior, anti-cheat flags, or disciplinary inspections.

- **Toggle Freeze:**
  ```mcfunction
  /cadmin freeze Steve
  ```
- **Explicit Freeze (`true` / `false`):**
  ```mcfunction
  /cadmin freeze Steve true
  /cadmin freeze Steve false
  ```

---

### 7. `/cadmin wipe <player> <party|pc|all>`
Resets player Pokémon data:
- Wipe Party only:
  ```mcfunction
  /cadmin wipe Steve party
  ```
- Wipe PC Storage only:
  ```mcfunction
  /cadmin wipe Steve pc
  ```
- Wipe Both Party and PC completely:
  ```mcfunction
  /cadmin wipe Steve all
  ```

---

### 8. `/cadmin admin <add|remove|list>` (OP Only)
Allows server operators (Vanilla OP Level 4 or Console) to appoint trusted staff as CobbleAdmin managers in-game without touching config files or LuckPerms. Appointed admins are saved persistently to `config.json`.

- **Grant Admin Role:**
  ```mcfunction
  /cadmin admin add Steve
  ```
  *(Steve can now execute `/cadmin` commands even if he does not have Vanilla OP)*

- **Revoke Admin Role:**
  ```mcfunction
  /cadmin admin remove Steve
  ```

- **List Appointed Admins:**
  ```mcfunction
  /cadmin admin list
  ```

---

### 9. `/cadmin reload`
Reloads `config/cobbleadmin/config.json` without requiring a server reboot.
```mcfunction
/cadmin reload
```

---

## ⚙️ Configuration (`config.json`)

Located at `config/cobbleadmin/config.json`:

```json
{
  "chatPrefix": "§8[§cCobble§4Admin§8]§r ",
  "broadcastAdminActionsToOps": true,
  "logActionsToConsole": true,
  "allowSelfInspect": true,
  "confirmWipeActions": true,
  "language": "en",
  "customAdmins": {}
}
```

- **`chatPrefix`:** Prefix displayed before all mod chat messages.
- **`broadcastAdminActionsToOps`:** Broadcasts administrative actions to online staff.
- **`logActionsToConsole`:** Logs all admin actions to the server console.
- **`customAdmins`:** Dictionary of UUIDs and player names granted admin privileges via `/cadmin admin add`.

---

## 🔨 Building from Source

To compile the mod `.jar` yourself:

1. Ensure **Java 17 JDK** is installed (`java -version`).
2. Navigate to the `CobbleAdmin` directory.
3. Run the Windows build script:
   ```cmd
   build_mod.bat
   ```
   Or run Gradle directly:
   ```cmd
   gradlew.bat build
   ```
4. Upon completion, the compiled mod file will be located at `build/libs/CobbleAdmin-1.0.0.jar`.
