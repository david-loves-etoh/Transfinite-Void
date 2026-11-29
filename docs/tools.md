# 工具与武器 / Tools & Weapons

Crafting materials are documented in [ores.md](ores.md). Every tool / weapon follows the project-wide
[tooltip format](../README.md#tooltip-format-all-gear).

## 钛 Titanium

| Content | Notes |
|---|---|
| 钛镐 `titanium_pickaxe` | Mining level 5, 6767 durability, 18.0 mining speed (2x netherite's 9.0), built-in Fortune III. |
| 钛斧 `titanium_axe` | Mining level 5, 5555 durability, 22.5 mining speed (2.5x netherite), built-in Silk Touch, scrapes waxed copper by one oxidation step **without** removing the wax. |
| 钛剑 `titanium_sword` | 10 attack damage, 8848 durability, Mending repair x2, applies Bleeding III for 20 s on hit. |

## 蓝曜石 Cyanisidian

| Content | Notes |
|---|---|
| 蓝曜镐 `cyanisidian_pickaxe` | Mining level 6, 666666 durability, 27.0 mining speed (3x netherite), built-in Fortune V. |
| 蓝曜斧 `cyanisidian_axe` | Mining level 6, 666666 durability, netherite axe base speed + built-in Efficiency V (`mining_efficiency` +26, exactly what the enchantment grants), chain-mines connected logs (`#minecraft:logs` only, max 64 blocks, 1 durability per 4 logs), no Silk Touch. |
| 蓝曜剑 `cyanisidian_sword` | 18 attack damage, 1,000,000 durability; held: +0.1 movement speed, +0.1 jump strength, Ascension II, Strength II. |

## 星陨 Stardust

| Content | Notes |
|---|---|
| 星陨镐 `stardust_pickaxe` | Mining level 7, 99999 durability, 54.0 mining speed (2x the cyanisidian pickaxe). |
| 星陨斧 `stardust_axe` | Mining level 7, 199999 durability, 70.0 mining speed (2x the cyanisidian axe's effective 35). |
| 星陨剑 `stardust_sword` | 30 attack damage, 299999 durability, attack speed 4.8/s (a third of a netherite sword's cooldown), +10 true damage per hit, 10% chance to chain a double-damage follow-up hit (each follow-up can chain again). |
| 星陨拳剑 `stardust_fist_sword` | Unbreakable. Shapeless: stardust axe + pickaxe + sword + 3 stardust ingots. 42 attack damage, attack speed 4.8/s. Right-click: three guaranteed 20-damage hits on every hostile mob (`Enemy`) inside a 6x6x6 cube around the player, each hit with the same recursive 10% double-damage combo. No cooldown. Sprite is a katar silhouette (ProjectE red-matter katar as shape reference) painted in the stardust blue/gold palette. |

## 绿晶 Greenraystans

| Content | Notes |
|---|---|
| 绿晶镐 `greenraystans_pickaxe` | Unbreakable. Mining level 8, 162.0 speed (3x the stardust pickaxe's 54.0), built-in Fortune V (a real enchantment component, so it applies to netherite-tier blocks too) and auto-smelting of every drop. |
| 绿晶斧 `greenraystans_axe` | Unbreakable. Mining level 8, 140.0 speed (2x the stardust axe's 70.0). |
| 绿晶剑 `greenraystans_sword` | Unbreakable. 60 attack damage, attack speed 8.0/s (five times a netherite sword's 1.6 — i.e. its cooldown /5), +30 true damage, 15% recursive double-damage combo, `1 存在抹除` (each hit permanently drains 1 point of the target's maximum health, **no cap**), and on hit: Poison III / Wither III / Bleeding III for 60 s plus one tick (0.05 s) of Instant Damage III. |

## Implementation notes

* **Built-in enchantments** (Fortune III/V, Silk Touch, Unbreaking V) are stored as real `enchantments` components and
  baked onto the stack when the item is used — `Item#mineBlock` runs before the loot table rolls, and the pickaxes also
  bake from `inventoryTick` so the enchantment is visible before the first block. Vanilla loot, anvil and durability
  code paths therefore see them. Efficiency V on the cyanisidian axe is instead a
  `minecraft:player.mining_efficiency` attribute modifier.
* **Mending x2** is a small `EnchantmentHelper#modifyDurabilityToRepairFromXp` mixin.
* **Auto-smelt** (绿晶镐) lives in `AutoSmelt` + `BlockMixin`: `Item#mineBlock` raises a thread-local flag before the
  loot table is rolled and `Block#popResource` swaps each dropped stack for its furnace result.
* **Chain mining** only follows `#minecraft:logs`, is capped at 64 blocks and spends 1 durability per 4 logs.
* **True damage** uses the `transfinite_void:true_damage` damage type (bypasses armour, effects, enchantments,
  resistance and the invulnerability window); the combo chain clears `invulnerableTime` before each follow-up hit so a
  hit is never swallowed by i-frames.
