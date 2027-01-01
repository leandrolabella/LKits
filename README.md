# LKits

**A simple and lightweight kits plugin for Spigot, with an in-game menu and persistent cooldowns.**

![Java](https://img.shields.io/badge/Java-21-orange)
![Spigot](https://img.shields.io/badge/Spigot-1.21%2B-yellow)
![Database](https://img.shields.io/badge/Database-SQLite%20%7C%20MySQL-blue)
[![Release](https://img.shields.io/github/v/release/leandrolabella/LKits)](https://github.com/leandrolabella/LKits/releases/latest)

## Description

LKits lets you create as many kits as you want from a single configuration file.
Players browse, preview and claim them through an inventory menu, and each kit has its own cooldown and permission.

Cooldowns are stored in a database, so they are kept when players reconnect or the server restarts.

## Features

- Unlimited kits, fully defined in `config.yml`
- Inventory menu with automatic pagination
- Kit preview before claiming
- Live cooldown countdown in the menu
- Per-kit cooldown and permission
- Custom item names, lore and enchantments, with color code support
- Inventory space check, so no items are lost
- SQLite (default) and MySQL support
- In-memory cache and asynchronous database writes
- Reload kits without restarting the server

## Requirements

- Java 21+
- Spigot 1.21 or newer (built against 1.21.11)
- Internet access on the first startup, so the server can download HikariCP

> Versions below 1.21 are not supported.

## Installation

1. Download `LKits.jar` from the [latest release](https://github.com/leandrolabella/LKits/releases/latest).
2. Place `LKits.jar` in your server's `plugins` folder.
3. Start the server to generate `plugins/LKits/config.yml`.
4. Edit your kits and run `/kits reload`.

## Usage

Open the menu with `/kits`:

- **Left click:** claim the kit
- **Right click:** preview its items

## Commands

| Command | Description | Permission |
|---|---|---|
| `/kits` or `/kit` | Opens the kits menu | None |
| `/kits reload` | Reloads the kits from `config.yml` | `lkits.reload` |

## Permissions

| Permission | Description |
|---|---|
| `lkits.kit.<name>` | Allows claiming a specific kit |
| `lkits.reload` | Allows using `/kits reload` |

The kit name must be in **lowercase**. For example, the kit `PvP` uses `lkits.kit.pvp`.
By default, only server operators have these permissions.

## Configuration

### Kits

```yaml
Kits:
  PvP:
    custom_name: '&cPvP Kit'
    display_item: IRON_SWORD
    delay: 60
    items:
      - material: IRON_SWORD
        quantity: 1
        name: '&cPvP Sword'
        lore:
          - '&7Good luck!'
        enchantments:
          sharpness: 2
          unbreaking: 3
      - material: GOLDEN_APPLE
        quantity: 8
```

| Option | Description |
|---|---|
| `custom_name` | Name shown in the menu |
| `display_item` | Item used as the menu icon |
| `delay` | Cooldown in **minutes** (`1440` = 1 day) |
| `material` | Bukkit [material name](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Material.html) |
| `quantity` | Item amount (default: `1`) |
| `name`, `lore` | Optional. Support `&` color codes |
| `enchantments` | Optional. Minecraft enchantment IDs and their levels |

> **Note:** cooldowns are linked to the kit name. Renaming a kit resets its cooldown for everyone.

### Database

SQLite works out of the box. To use MySQL, create the database and set:

```yaml
Config:
  sql:
    type: 'mysql'
    host: 'localhost'
    porta: 3306 # port
    database: 'lkits'
    user: 'root'
    pass: 'your_password'
```

Database changes require a server restart.

## Building

You need JDK 21 and Maven.

```bash
git clone https://github.com/leandrolabella/LKits.git
cd LKits
mvn clean package
```

The plugin will be available at `target/LKits.jar`.

To build directly into your server's folder:

```bash
mvn clean package "-Dplugin.output=/path/to/server/plugins/LKits.jar"
```

## Language

In-game messages are currently available in Brazilian Portuguese only.

## Issues

Found a bug or have a suggestion? [Open an issue](https://github.com/leandrolabella/LKits/issues).
