# 矿物 / Ores & Materials

Every tier adds one ore plus the materials made from it. **None of them generate in the world yet** — the ores are
creative-tab only. The blocks, loot tables and tags already exist, so adding a configured/placed feature plus a biome
modifier is all that is needed to make them spawn.

## Mining levels

A mining level is expressed through the vanilla `incorrect for … tool` tags: a tier only refuses drops for blocks listed
in its tag, so an **empty tag means "can take drops from everything"**.

| Tier | Mining level | Gate |
|---|---|---|
| vanilla netherite | 4 | — |
| 钛 titanium | 5 | `#transfinite_void:incorrect_for_titanium_tool` (empty) |
| 蓝曜石 cyanisidian | 6 | `#transfinite_void:incorrect_for_cyanisidian_tool` (empty) |
| 星陨 stardust | 7 | `#transfinite_void:incorrect_for_stardust_tool` (empty) |
| 绿晶 greenraystans | 8 | `#transfinite_void:incorrect_for_greenraystans_tool` (empty) |

A block that requires a level is added to `#minecraft:needs_diamond_tool`, `#minecraft:incorrect_for_diamond_tool`,
`#minecraft:incorrect_for_netherite_tool` and to the `incorrect_for_*` tag of every tier below its own.

## Titanium (钛)

| Content | Notes |
|---|---|
| 钛矿 `titanium_ore` | Mining level 4 (needs a netherite pickaxe, it is in `#minecraft:incorrect_for_diamond_tool`). Drops titanium directly, 3-7 XP. |
| 钛 `titanium` | Base material (the ingot form). |
| 钛块 `titanium_block` | Mining level 4 like the ore. 9 titanium <-> 1 block (crafting table, both directions). |
| 钛板 `titanium_plate` | 2 titanium -> 1 plate. Crafting material of all titanium gear. |
| 钛棍 `titanium_stick` | 2 plates -> 2 rods. Handle of the pickaxe / axe / sword. |

## Cyanisidian (蓝曜石)

| Content | Notes |
|---|---|
| 蓝曜石矿 `cyanisidian_ore` | Mining level 5 (listed in `#needs_diamond_tool` + `#incorrect_for_diamond_tool` + `#incorrect_for_netherite_tool`, so only the titanium/cyanisidian tiers take drops). Hardness 165 = 3x reinforced deepslate (55), blast resistance 3600. Drops cyanisidian, 5-12 XP. |
| 蓝曜石 `cyanisidian` | Gem material (the old ruby, in blue). |
| 蓝曜核心 `cyanisidian_core` | 4 redstone blocks (corners) + 5 cyanisidian (plus). |
| 蓝曜块 `cyanisidian_block` | 4 cyanisidian -> 1 block, and 1 block -> 4 cyanisidian (crafting table, both ways). Same mining level as the ore. |
| 蓝曜板 `cyanisidian_plate` | 2 blocks -> 3 plates. |
| 蓝曜棍 `cyanisidian_rod` | 1 cyanisidian + 1 plate. |

## Stardust (星陨)

| Content | Notes |
|---|---|
| 星陨矿 `stardust_ore` | Mining level 6 (vanilla tiers **and** the titanium tier are listed in its incorrect tags; the cyanisidian tier's empty tag allows it). Hardness/blast 165 / 3600 (not specified in the design, same as the cyanisidian ore). Drops stardust dust, 8-20 XP. |
| 星陨粒 `stardust_dust` | 9 -> 1 ingot. |
| 星陨锭 `stardust_ingot` | 9 -> 1 block (and 1 block -> 9 ingots, matching the cyanisidian block). |
| 星陨块 `stardust_block` | Same mining level as the ore. |

Textures use a hand-built deep-blue/yellow material with a horizontal motion-blur smear (`stardust_pattern` in the
generator): the block is the raw material, the ore is that material in vanilla stone, tools/armour are vanilla iron
shapes painted with it (wood handles kept).

## Greenraystans (绿晶)

| Content | Notes |
|---|---|
| 绿晶矿 `greenraystans_ore` | Mining level 7 — listed in `#minecraft:needs_diamond_tool`, `#incorrect_for_diamond_tool`, `#incorrect_for_netherite_tool`, `#transfinite_void:incorrect_for_titanium_tool` and `#transfinite_void:incorrect_for_cyanisidian_tool`, so only the stardust (7) and greenraystans (8) tiers take drops. Hardness/blast 165 / 3600, 10-25 XP. Drops 绿晶碎片. |
| 绿晶碎片 `greenraystans_shard` | Olivine sphere. 4 shards <-> 1 block. Repair material for the whole set. |
| 绿晶块 `greenraystans_block` | 2x2 shards. It is the crafting material of every tool / armour piece: vanilla patterns, blocks as the material, shards where vanilla uses sticks. |

The ore textures of every tier are the vanilla stone base with the tier's crystal clusters on top; the block forms are
the raw material.

## See also

* [tools.md](tools.md) — 镐 / 斧 / 剑 made from these materials
* [armors.md](armors.md) — the armour sets
* [dimensions.md](dimensions.md) — 矿域, where all of these ores can be found
