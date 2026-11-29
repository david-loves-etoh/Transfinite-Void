# 状态效果与药水 / Effects & Potions

## 流血 / Bleeding

`2^(level-1)` damage every 3 s (level III = 4 HP per tick). Uses the custom damage type `transfinite_void:bleeding`
(bypasses armour, own death message).

Registered as potions `transfinite_void:bleeding_1` … `_10` (20 s each), which makes vanilla's *Food & Drinks* tab
generate the potion, splash, lingering and tipped arrow entries automatically.

## 飞升 / Ascension

For level `n`: `+n^2` max health, `+n%` attack damage, heals `n^2` every 15 s.

Registered as potions `transfinite_void:ascension_1` … `_10` (3 minutes each). Vanilla's *Food & Drinks* creative tab
generates one `minecraft:potion`, `minecraft:splash_potion`, `minecraft:lingering_potion` entry and one tipped arrow per
registered potion, so they appear there and only there. Item names come from the
`item.minecraft.{,splash_,lingering_}potion.effect.ascension_N` / `item.minecraft.tipped_arrow.effect.ascension_N` keys,
and level suffixes from `potion.potency.<amplifier>` (the mod adds 6-9 = VII-X on top of vanilla's 0-5).

## Where the effects are used

| Source | Effect |
|---|---|
| 钛剑 `titanium_sword` | Bleeding III for 20 s on hit |
| 钛胸甲 / 星陨胸甲 / 绿晶胸甲 | Regeneration II · Regeneration III · Regeneration V |
| 蓝曜胸甲 | Ascension III + Health Boost III |
| 星陨胸甲 | Ascension V + Health Boost III + Hero of the Village III |
| 绿晶胸甲 | Ascension X + Health Boost X + Hero of the Village III |
| 蓝曜剑 `cyanisidian_sword` (held) | Ascension II + Strength II |
| 钛护腿 / 钛头盔 etc. | Ascension I, Water Breathing, Haste, Jump Boost, Speed — see [armors.md](armors.md) |
| 绿晶剑 `greenraystans_sword` | Poison III / Wither III / Bleeding III for 60 s + Instant Damage III (0.05 s) |

## Effect HUD icons

`assets/transfinite_void/textures/mob_effect/ascension.png` and `bleeding.png` (18x18). 1.21 resolves the sprite from
the effect's registry key, and the vanilla `mob_effects` atlas is a directory source, so a plain PNG in the mod
namespace is enough.
