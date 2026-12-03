<div align="center">

# 🌱 SeedPlanter

**Plant a whole patch of crops in one click.**

A lightweight Spigot / Paper plugin that turns any hoe into a *SeedPlanter*:<br>
right-click farmland and it sows a 3×3 area (or larger) using the seeds in your inventory.

![Minecraft](https://img.shields.io/badge/Minecraft-1.20%20%E2%86%92%201.21%2B-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)
![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Platforms](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Purpur-supported-4A90D9?style=for-the-badge)
![License](https://img.shields.io/badge/License-Apache%202.0-blue?style=for-the-badge)

</div>

---

## ✨ Features

- 🧑‍🌾 **Area planting:** fills a 3×3 square by default; set the radius for 5×5, 7×7 and up.
- 🌾 **Every crop:** wheat, carrots, potatoes, beetroots, melon & pumpkin stems, torchflower, pitcher pods, and **nether wart on soul sand**.
- 🎒 **Smart seed picking:** uses seeds from your off-hand first, then the first stack it finds in your inventory (hotbar first).
- 🛡️ **Respects protection plugins:** each crop fires a real `BlockPlaceEvent`, so WorldGuard, GriefPrevention, Towny and similar plugins can block it.
- 🎨 **Fully configurable:** messages, lore, colours, allowed items, radius, sound.
- ✨ **Enchanted glint** on SeedPlanter items (1.20.5+).
- 🔄 **Hot reload** with `/seedplanter reload`, no restart needed.
- 🪶 **No dependencies, no NMS, no reflection hacks:** items are tagged with Bukkit's `PersistentDataContainer`, so updating the server won't break the plugin.

## 🎬 Demo

<table>
  <tr>
    <td align="center" width="50%">
      <a href="https://www.youtube.com/watch?v=6ClSirF7YEI">
        <img src="https://img.youtube.com/vi/6ClSirF7YEI/maxresdefault.jpg" alt="SeedPlanter: plant a 3x3 field in one click">
      </a>
      <br><b>Plant a 3×3 field in one click</b>
      <br><sub>Right-click farmland with a SeedPlanter hoe and the whole area is sown.</sub>
    </td>
    <td align="center" width="50%">
      <a href="https://www.youtube.com/watch?v=WELReY5WEEA">
        <img src="https://img.youtube.com/vi/WELReY5WEEA/maxresdefault.jpg" alt="SeedPlanter: add and remove the enchantment with /seedplanter">
      </a>
      <br><b>Enchant your hoe with <code>/seedplanter</code></b>
      <br><sub>Toggle the SeedPlanter enchantment on the item in your hand.</sub>
    </td>
  </tr>
</table>

## 📦 Installation

1. Download `SeedPlanter-x.y.z.jar` from the [Releases](https://github.com/69Nesta/SeedPlanter/releases) page, or [build it yourself](#-building).
2. Drop it into your server's `plugins/` folder.
3. Restart the server. A default `plugins/SeedPlanter/config.yml` is created.

## 🎮 Usage

1. Hold a supported item (a **Netherite Hoe** by default) in your main hand.
2. Run `/seedplanter`. The item gains the **SeedPlanter I** lore.
3. Put seeds in your off-hand or anywhere in your inventory.
4. **Right-click farmland** (or soul sand with nether wart). Every free block in range gets planted.

Run `/seedplanter` again while holding the item to remove the enchantment.

## ⌨️ Commands

| Command | Alias | Description | Permission |
|---|---|---|---|
| `/seedplanter` | `/sp` | Toggle SeedPlanter on the item in your main hand | `seedplanter.enchant` |
| `/seedplanter reload` | `/sp reload` | Reload `config.yml` | `seedplanter.reload` |

## 🔐 Permissions

| Permission | Description | Default |
|---|---|---|
| `seedplanter.use` | Plant crops with a SeedPlanter item | everyone |
| `seedplanter.enchant` | Add or remove SeedPlanter on an item | op |
| `seedplanter.reload` | Reload the configuration | op |
| `seedplanter.*` | All of the above | op |

## ⚙️ Configuration

<details>
<summary><b>Default <code>config.yml</code></b> (click to expand)</summary>

```yaml
prefix: "&6[&bSP&6]&r"

SeedPlanter:
  # Lore line added to SeedPlanter items.
  lore: "&7SeedPlanter I"

  # Make SeedPlanter items shimmer like enchanted items (Minecraft 1.20.5+ only).
  glint: true

  # Items that can receive SeedPlanter.
  # Full list: https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html
  items:
    - NETHERITE_HOE
    # - DIAMOND_HOE

  # Planting radius around the clicked block: 1 = 3x3, 2 = 5x5, ...
  radius: 1

  # Don't consume seeds for players in creative mode.
  creative-free: true

  # Sound key played when crops are planted (leave empty to disable).
  sound: "item.crop.plant"

  messages:
    added: "%prefix% &aThe SeedPlanter enchantment has been added!"
    removed: "%prefix% &aThe SeedPlanter enchantment has been removed!"
    wrong-item: "%prefix% &cThis item does not support SeedPlanter!"
    players-only: "%prefix% &cOnly players can use this command."
    reloaded: "%prefix% &aConfiguration reloaded."
    no-permission: "%prefix% &cYou don't have permission to do that."
```

</details>

| Option | Description |
|---|---|
| `items` | Materials that can become a SeedPlanter. Any [Material](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Material.html) name works. |
| `radius` | Area around the clicked block. `1` → 3×3, `2` → 5×5 (capped at `5`). |
| `glint` | Adds the enchanted shimmer to SeedPlanter items. Ignored below 1.20.5. |
| `creative-free` | Players in creative mode don't use up seeds. |
| `sound` | Any vanilla sound key such as `item.crop.plant` or `block.grass.place`. Leave empty to disable. |
| `messages.*` | Every chat message. Supports `&` colour codes and `%prefix%`. |

## 🌾 Supported crops

| Seed item | Planted crop | Soil |
|---|---|---|
| Wheat Seeds | Wheat | Farmland |
| Carrot | Carrots | Farmland |
| Potato | Potatoes | Farmland |
| Beetroot Seeds | Beetroots | Farmland |
| Melon Seeds | Melon Stem | Farmland |
| Pumpkin Seeds | Pumpkin Stem | Farmland |
| Torchflower Seeds | Torchflower Crop | Farmland |
| Pitcher Pod | Pitcher Crop | Farmland |
| Nether Wart | Nether Wart | Soul Sand |

## 🛠️ Building

Requires **JDK 17+** and **Maven 3.6+**.

```bash
git clone https://github.com/69Nesta/SeedPlanter.git
cd SeedPlanter
mvn package
```

The jar is written to `target/SeedPlanter-<version>.jar`.

### 🧪 Local test server

```bash
./scripts/dev-server.sh --accept-eula   # first run (accepts the Minecraft EULA)
./scripts/dev-server.sh                 # next runs
```

The script downloads the latest Paper build (checksum verified), builds the plugin, drops it into `run/plugins/` and starts a superflat creative server on `localhost:25565`. Use `PAPER_VERSION=1.21.11` to choose another version, and delete `run/world*` to reset the map.

## 📜 License

Released under the [Apache License 2.0](LICENSE.txt).

<div align="center">
<sub>Made with 🌱 by <a href="https://github.com/69Nesta">69Nesta</a></sub>
</div>
