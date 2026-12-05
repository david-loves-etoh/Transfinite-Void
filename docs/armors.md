# 盔甲 / Armour

Materials are documented in [ores.md](ores.md). Every piece follows the project-wide
[tooltip format](../README.md#tooltip-format-all-gear), and the HUD bars are described in
[the README](../README.md#hud-bars-health--armour).

## 钛 Titanium

| Content | Notes |
|---|---|
| 钛头盔 `titanium_helmet` | +12 armour, +2 toughness, 114514 durability, Water Breathing I + Health Boost II while worn. |
| 钛胸甲 `titanium_chestplate` | +15 armour, +3 toughness, 214719 durability, Regeneration II + Resistance II + Saturation I while worn. |
| 钛护腿 `titanium_leggings` | +13 armour, +2.5 toughness, 188888 durability, Ascension I + Jump Boost II while worn. |
| 钛靴子 `titanium_boots` | +11 armour, +1.5 toughness, 99999 durability (not specified in the design), Speed II while worn. |

## 蓝曜石 Cyanisidian

| Content | Notes |
|---|---|
| 蓝曜头盔 `cyanisidian_helmet` | +15 armour, +2 toughness, +1 knockback resistance, +1 max health, 1,000,000 durability, built-in Unbreaking V. |
| 蓝曜胸甲 `cyanisidian_chestplate` | +20 armour, +3 toughness, +1.5 knockback resistance, +2 max health, 2,000,000 durability, Unbreaking V, Ascension III + Health Boost III while worn. |
| 蓝曜护腿 `cyanisidian_leggings` | +17 armour, +2.5 toughness, +1.2 knockback resistance, +1 max health, 1,000,000 durability, Unbreaking V. |
| 蓝曜靴子 `cyanisidian_boots` | +10 armour, +2 toughness, +1 knockback resistance, +0.4 movement speed, +0.2 jump strength, 1,000,000 durability, Unbreaking V. |

## 星陨 Stardust

| Content | Notes |
|---|---|
| 星陨头盔 `stardust_helmet` | Unbreakable. +25 armour, +5 toughness, +5 max health, +3 magic/true defence. Worn: Water Breathing III, Haste III. |
| 星陨胸甲 `stardust_chestplate` | Unbreakable. +50 armour, +9 toughness, +10 max health, +6 magic/true defence. Worn: Hero of the Village III, Ascension V, Health Boost III, Regeneration III. |
| 星陨护腿 `stardust_leggings` | Unbreakable. +30 armour, +6 toughness, +8 max health, +4 magic/true defence. Worn: Jump Boost IV, Slow Falling. |
| 星陨靴子 `stardust_boots` | Unbreakable. +20 armour, +4 toughness, +15 max health, +1 magic/true defence. Worn: Speed V. |

## 绿晶 Greenraystans

| Content | Notes |
|---|---|
| 绿晶头盔 `greenraystans_helmet` | Unbreakable. +50 armour, +10 toughness, +10 max health, +10 magic/true defence. Worn: Water Breathing V, Haste V. |
| 绿晶胸甲 `greenraystans_chestplate` | Unbreakable. +88 armour, +16 toughness, +18 max health, +24 magic/true defence. Worn: Hero of the Village III, Ascension X, Health Boost X, Regeneration V. |
| 绿晶护腿 `greenraystans_leggings` | Unbreakable. +60 armour, +6 toughness, +8 max health, +4 magic/true defence. Worn: Jump Boost IV, Slow Falling. |
| 绿晶靴子 `greenraystans_boots` | Unbreakable. +30 armour, +10 toughness, +30 max health, +4 magic/true defence. Worn: Speed V. |

## Implementation notes

* **Unbreakable** pieces use the `unbreakable` component plus an explicit `stacksTo(1)` — without a `MAX_DAMAGE`
  component a piece would otherwise stack to 64.
* **Worn effects** are stored on the item itself (`WornEffectsItem`), and the single `GearEffectHandler` server tick
  reads them, so tooltip and behaviour cannot drift apart. Applying from a tick also means dispenser / `/item`
  equipment works.
* **魔法，真实防御 (magic & true defence)** is the mod's own value, not a vanilla attribute: the worn pieces implement
  `MagicDefenseItem`, their values are summed and subtracted from magic damage (`#minecraft:witch_resistant_to`) and
  from `transfinite_void:true_damage` in `LivingEntityMixin` (a thread-local guard re-enters `hurt` once with the
  reduced amount). Both the stardust and greenraystans sets share the interface, so mixing them adds up.
* **Attribute caps** — vanilla clamps armour to 30 and toughness to 20, which every late-game set exceeds.
  `AttributeCaps.widen()` (both entrypoints, via the `RangedAttributeAccessor` mixin on `maxValue`) lifts armour /
  toughness to 1024 and max health to 100000 (the 水晶骑士 boss alone has 6666). The vanilla damage formula still limits
  the *reduction* to 20 armour-equivalent, so higher values are display/attribute values.
* **Built-in Unbreaking V** on the cyanisidian set is a real `enchantments` component baked from `inventoryTick`.
