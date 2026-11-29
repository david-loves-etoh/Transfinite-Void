# 状态效果与药水 / Effects & Potions

## 流血 / Bleeding

每 3 秒造成 `2^(等级-1)` 点伤害（III 级 = 每跳 4 点生命）。使用自定义伤害类型 `transfinite_void:bleeding`
（无视护甲，有自己的死亡提示）。

注册为药水 `transfinite_void:bleeding_1` … `_10`（各 20 秒），于是原版「食物与饮品」会为它们自动生成药水、喷溅药水、
滞留药水与药箭条目。

## 飞升 / Ascension

等级 `n` 时：最大生命 `+n^2`、攻击伤害 `+n%`，每 15 秒回复 `n^2` 点生命。

注册为药水 `transfinite_void:ascension_1` … `_10`（各 3 分钟）。原版「食物与饮品」创造菜单会为每一种已注册药水生成一条
`minecraft:potion`、`minecraft:splash_potion`、`minecraft:lingering_potion` 与一条药箭，因此它们只出现在那里。物品名来自
`item.minecraft.{,splash_,lingering_}potion.effect.ascension_N` / `item.minecraft.tipped_arrow.effect.ascension_N` 键，
等级后缀来自 `potion.potency.<amplifier>`（本模组在原版 0-5 之外补了 6-9 = VII-X）。

## 效果来源一览

| 来源 | 效果 |
|---|---|
| 钛剑 `titanium_sword` | 命中施加流血 III，20 秒 |
| 钛胸甲 / 星陨胸甲 / 绿晶胸甲 | 生命恢复 II · III · V |
| 蓝曜胸甲 | 飞升 III + 生命提升 III |
| 星陨胸甲 | 飞升 V + 生命提升 III + 村庄英雄 III |
| 绿晶胸甲 | 飞升 X + 生命提升 X + 村庄英雄 III |
| 蓝曜剑 `cyanisidian_sword`（手持） | 飞升 II + 力量 II |
| 钛护腿 / 钛头盔 等 | 飞升 I、水下呼吸、急迫、跳跃提升、速度 —— 见 [armors.md](armors.md) |
| 绿晶剑 `greenraystans_sword` | 中毒 III / 凋灵 III / 流血 III 各 60 秒 + 瞬间伤害 III（0.05 秒） |

## 效果 HUD 图标

`assets/transfinite_void/textures/mob_effect/ascension.png` 与 `bleeding.png`（18x18）。1.21 会从效果的注册表键解析精灵，
而原版 `mob_effects` 图集是目录来源，所以在模组命名空间里放一张普通 PNG 就够了。
