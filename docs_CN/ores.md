# 矿物 / Ores & Materials

每一档都新增一种矿石以及由它制成的材料。**目前它们都不会在世界中生成** —— 矿石只能在创造菜单获取。方块、战利品表与
标签都已就位，因此只差一个 configured/placed 特征加一个生物群系修改器就能让它们自然生成。

## 开采等级

开采等级通过原版的 `incorrect for … tool` 标签表达：某个等级只对它标签里列出的方块拒绝掉落，所以**空标签意味着
「可以从任何方块取得掉落」**。

| 等级 | 开采等级 | 门槛 |
|---|---|---|
| 原版下界合金 | 4 | — |
| 钛 titanium | 5 | `#transfinite_void:incorrect_for_titanium_tool`（空） |
| 蓝曜石 cyanisidian | 6 | `#transfinite_void:incorrect_for_cyanisidian_tool`（空） |
| 星陨 stardust | 7 | `#transfinite_void:incorrect_for_stardust_tool`（空） |
| 绿晶 greenraystans | 8 | `#transfinite_void:incorrect_for_greenraystans_tool`（空） |

需要某个等级的方块会被加进 `#minecraft:needs_diamond_tool`、`#minecraft:incorrect_for_diamond_tool`、
`#minecraft:incorrect_for_netherite_tool`，以及它自身等级以下每一档的 `incorrect_for_*` 标签。

## 钛 Titanium

| 内容 | 说明 |
|---|---|
| 钛矿 `titanium_ore` | 开采等级 4（需要下界合金镐，它在 `#minecraft:incorrect_for_diamond_tool` 里）。直接掉落钛，3-7 经验。 |
| 钛 `titanium` | 基础材料（锭形态）。 |
| 钛块 `titanium_block` | 与矿石同为开采等级 4。9 钛 <-> 1 块（工作台，双向可逆）。 |
| 钛板 `titanium_plate` | 2 钛 -> 1 板。全部钛装备的制作材料。 |
| 钛棍 `titanium_stick` | 2 板 -> 2 棍。镐 / 斧 / 剑的握柄。 |

## 蓝曜石 Cyanisidian

| 内容 | 说明 |
|---|---|
| 蓝曜石矿 `cyanisidian_ore` | 开采等级 5（同时列在 `#needs_diamond_tool` + `#incorrect_for_diamond_tool` + `#incorrect_for_netherite_tool`，所以只有钛 / 蓝曜石两级能取得掉落）。硬度 165 = 强化深板岩（55）的 3 倍，爆炸抗性 3600。掉落蓝曜石，5-12 经验。 |
| 蓝曜石 `cyanisidian` | 宝石材料（旧版红宝石，改成蓝色）。 |
| 蓝曜核心 `cyanisidian_core` | 4 个红石块（四角）+ 5 个蓝曜石（十字）。 |
| 蓝曜块 `cyanisidian_block` | 4 蓝曜石 -> 1 块，1 块 -> 4 蓝曜石（工作台，双向）。开采等级与矿石相同。 |
| 蓝曜板 `cyanisidian_plate` | 2 块 -> 3 板。 |
| 蓝曜棍 `cyanisidian_rod` | 1 蓝曜石 + 1 板。 |

## 星陨 Stardust

| 内容 | 说明 |
|---|---|
| 星陨矿 `stardust_ore` | 开采等级 6（原版各档**以及**钛这一档都列在它的 incorrect 标签里；蓝曜石档的空标签允许它）。硬度/爆炸抗性 165 / 3600（设计里未指定，与蓝曜石矿相同）。掉落星陨粒，8-20 经验。 |
| 星陨粒 `stardust_dust` | 9 -> 1 锭。 |
| 星陨锭 `stardust_ingot` | 9 -> 1 块（1 块 -> 9 锭，与蓝曜块一致）。 |
| 星陨块 `stardust_block` | 开采等级与矿石相同。 |

贴图使用手绘的深蓝/黄色材质加一条水平运动模糊拖影（生成器里的 `stardust_pattern`）：方块是原始材料，矿石是该材料
嵌在原版石头里，工具/盔甲则是用该材质涂在原版铁制形状上（木柄保留）。

## 绿晶 Greenraystans

| 内容 | 说明 |
|---|---|
| 绿晶矿 `greenraystans_ore` | 开采等级 7 —— 同时列在 `#minecraft:needs_diamond_tool`、`#incorrect_for_diamond_tool`、`#incorrect_for_netherite_tool`、`#transfinite_void:incorrect_for_titanium_tool` 与 `#transfinite_void:incorrect_for_cyanisidian_tool`，所以只有星陨（7）与绿晶（8）两级能取得掉落。硬度/爆炸抗性 165 / 3600，10-25 经验。掉落绿晶碎片。 |
| 绿晶碎片 `greenraystans_shard` | 橄榄石色的球体。4 碎片 <-> 1 块。整套装备的修理材料。 |
| 绿晶块 `greenraystans_block` | 2x2 碎片。它是全部工具 / 盔甲的制作材料：原版图案，材料换成绿晶块，原版木棍的位置换成绿晶碎片。 |

每一档的矿石贴图都是原版石头底 + 该档的晶体簇；块形态则是原始材料。

## 相关文档

* [tools.md](tools.md) —— 用这些材料制作的镐 / 斧 / 剑
* [armors.md](armors.md) —— 各套盔甲
* [dimensions.md](dimensions.md) —— 矿域，这些矿石都能在其中找到
