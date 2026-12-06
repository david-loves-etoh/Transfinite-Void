# 维度 / Dimension —— 矿域 / Ore Realm

| 项目 | 说明 |
|---|---|
| 维度 `transfinite_void:ore_realm` | `data/transfinite_void/dimension_type/ore_realm.json`（min_y 0、高度 256、无天空光、末地风格天空、无自然怪物生成）+ `data/transfinite_void/dimension/ore_realm.json`（生成器 `transfinite_void:ore_realm`，固定生物群系 `transfinite_void:ore_realm`）。 |
| 地形 | `OreRealmChunkGenerator`（`fillFromNoise`）：所有方块都是圆石，用一条确定性正弦密度场挖出空洞 —— 实测空洞约占体积的 17%，以血泡状分布在完整的 256 格高度中。**y = 0 是实心基岩地板**，玩家不会掉出该维度。没有 carver、没有地表生成、没有特征；逐方块确定性生成，因此线程安全。 |
| 矿石 | 按区块种子分布矿脉：钻石 / 红石 / 绿宝石 / 钛 / 蓝曜石 / 星陨 / 绿晶矿石，**外加它们各自的块形态**（块形态是单方块矿脉）。矿脉只替换圆石，因此不会填满空洞。 |
| 圆石传送门 | 用 `#transfinite_void:ore_realm_portal_frame`（`minecraft:cobblestone`）围出至少 2x3 的洞，用打火石点燃（`UseBlockCallback`）。支持最大 21x21 的框架，X/Z 两种朝向都行。传送门方块没有物品形态（不会出现在创造菜单中），贴图复用原版下界门的漩涡纹理并重上色为深蓝。 |
| 激活 | 填满框架时会立刻在矿域**对应 X/Z 坐标**（同 Y）炸出半径 5 的坑，然后在落点旁 3 格处建一座完整的 2x3 传送门 —— 圆石框、内部传送门方块、周围清空的空气 —— 玩家绝不会落在实心圆石里，并且始终有正规的回程通道。 |
| 穿行 | 站进传送门方块即传送到另一侧的同 X/Z（10 秒冷却）。落点若被方块占据，还会额外清出一个 3x3x3 的空间，所以即使地形重新生成也不会窒息。破坏任意一块传送门方块**或框架上任意一块圆石**都会导致整个传送门坍塌（洪水填充，上限 256 块），框架被拆掉时不会留下悬空的传送门方块。 |

## 传送门贴图

传送门方块复用原版 `nether_portal.png` 漩涡（16x512 的动画条带，`mcmeta` 动画一并复制），色相从紫移到约 221° 深蓝，
保留原始 alpha，并以半透明方式渲染。

## 备注

* 坐标比例是 1:1 —— 落点与源传送门同 X/Z，所以 y=70 的传送门会落在 y=70。
* 生成器注册为区块生成器 codec（`BuiltInRegistries.CHUNK_GENERATOR`），由数据包的维度 JSON 引用。
* 矿石本身见 [ores.md](ores.md)。
