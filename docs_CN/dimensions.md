# 维度 / Dimension —— 矿域 / Ore Realm

| 项目 | 说明 |
|---|---|
| 维度 `transfinite_void:ore_realm` | `data/transfinite_void/dimension_type/ore_realm.json`（min_y 0、高度 256、无天空光、末地风格天空、无自然怪物生成）+ `data/transfinite_void/dimension/ore_realm.json`（生成器 `transfinite_void:ore_realm`，固定生物群系 `transfinite_void:ore_realm`）。 |
| 地形 | `OreRealmChunkGenerator`（`fillFromNoise`）：所有方块都是圆石，用一条确定性正弦密度场挖出空洞 —— 实测空洞约占体积的 17%，以血泡状分布在完整的 256 格高度中。**y = 0 是实心基岩地板**，玩家不会掉出该维度。没有 carver、没有地表生成、没有特征；逐方块确定性生成，因此线程安全。 |
| 矿石 | 按区块种子分布矿脉：钻石 / 红石 / 绿宝石 / 钛 / 蓝曜石 / 星陨 / 绿晶矿石，**外加它们各自的块形态**（块形态是单方块矿脉）。矿脉只替换圆石，因此不会填满空洞。 |
| 圆石传送门 | 用 `#transfinite_void:ore_realm_portal_frame`（`minecraft:cobblestone`）围出至少 2x3 的洞，用打火石点燃（`UseBlockCallback`）。支持最大 21x21 的框架，X/Z 两种朝向都行。**装了沉浸式传送门时框架会变成真正的 IP 传送门**（见下文「可透视的传送门」）而不是传送门方块，因此可以看穿；没装 IP 时使用传送门方块 —— 它没有物品形态（不会出现在创造菜单中），贴图复用原版下界门的漩涡纹理并重上色为深蓝。 |
| 激活 | 填满框架时会立刻在矿域**对应 X/Z 坐标**（同 Y）炸出半径 5 的坑并清出空间，然后在落点旁 3 格处建一座完整的 2x3 传送门 —— 圆石框、内部传送门方块、周围清空的空气 —— 玩家绝不会落在实心圆石里，并且始终有正规的回程通道。装了沉浸式传送门时改为在同一框架与到达点各生成一个 IP 传送门实体，不再放置传送门方块。 |
| 穿行 | 站进传送门方块即传送到另一侧的同 X/Z（10 秒冷却）。落点若被方块占据，还会额外清出一个 3x3x3 的空间，所以即使地形重新生成也不会窒息。破坏任意一块传送门方块**或框架上任意一块圆石**都会导致整个传送门坍塌（洪水填充，上限 256 块）；装了 IP 时还会同时移除这一对 IP 传送门，因此拆掉框架后既不会留下悬空方块，也不会留下孤立的传送门。 |

## 传送门贴图

传送门方块复用原版 `nether_portal.png` 漩涡（16x512 的动画条带，`mcmeta` 动画一并复制），色相从紫移到约 221° 深蓝，
保留原始 alpha，并以半透明方式渲染。

## 沉浸式传送门兼容（位面纵向堆叠）

沉浸式传送门（Immersive Portals）会在位面纵向堆叠 / 选择位面的界面里列出所有维度，名称与图标由它自己解析
（`McHelper.getDimensionName` / `CHelper.getDimensionIconPath`）：

| 项目 | IP 查找的内容 | 本模组提供的内容 |
|---|---|---|
| 名称 | 翻译键 `dimension.<命名空间>.<路径>` —— 找不到时回退成 `imm_ptl.a_dimension_of`（即「<模组名> 的位面」）加原始 id | `dimension.transfinite_void.ore_realm` = **矿域** / *Ore Realm*，写在 `assets/transfinite_void/lang/{zh_cn,en_us}.json` |
| 图标 | 贴图 `assets/<命名空间>/textures/dimension/<路径>.png`，找不到则用该命名空间的模组图标 | `assets/transfinite_void/textures/dimension/ore_realm.png` —— 200x200 的矿域等轴测快照（同一套空洞密度场、基岩地板与矿脉数量，做四分之一剖切以露出空洞与矿脉） |

因为语言文件是跨命名空间合并的，而 IP 贴图采样时把采样窗口当作贴图尺寸（因此整张图都会被缩放进 46x46），所以只需要一个
语言键 + 一张 200x200 PNG，维度本身不需要任何改动；没装沉浸式传送门时这些资源也不会产生任何影响。

### 可透视的传送门

沉浸式传送门是靠自己的传送门实体把另一侧的维度「画」在传送门表面上的，我们的方块永远做不到透视。所以装了 IP 时，点燃圆石
框架会创建 **IP 传送门实体**而不是传送门方块（`io.transfinite_void.compat.ImmersivePortalsCompat`，编译期依赖 IP，
且只在 IP 存在时才会被加载）：

* 框架侧：`Portal.ENTITY_TYPE.create(level)`，朝向沿框架（`axisW` = 框架宽度方向，`axisH` = 竖直），尺寸取开口大小，
  目的地 = 另一维度内的到达点；
* 用 IP 自带的 `PortalManipulation.completeBiWayBiFacedPortal` 补全整套结构：在同一位置再加一个**朝向相反的双胞胎**
  （这样框架的两面都能看到另一侧、也都能进入），以及在目的维度里生成**方向相反的同一对** —— 一共 4 个传送门，
  与 IP 自己的下界传送门完全一致；
* 都用普通的 `level.addFreshEntity(portal)` 生成（没有别的注册步骤），传送、视距与渲染全部交给 IP；
* 到达点的爆炸与清空**始终发生在目的维度**，绝不会炸掉玩家刚点燃的那个框架；
* 拆掉框架任意一块圆石时，四个传送门会被一并移除（`removePortalsNear` 分别按框架位置和对侧对应位置搜索）。

两个方向都可用：在矿域里搭的框架会通向主世界（`OreRealmPortal.counterpart` —— 非矿域通向矿域，矿域通向主世界），
坐标同 X/Z。注意矿域里「圆石」既是墙壁又是框架材料，所以**只取最有效矩形中最小的那个**：否则框架周围被炸空的大片空气
也会通过边框检查，变成一个巨大的传送门。

没装 IP 时框架照旧被填成 `transfinite_void:ore_realm_portal` 方块（同样是双向的），功能自动降级。IP 只是
`compileOnly` 依赖（`build.gradle` 里的 `modCompileOnly "maven.modrinth:immersiveportals:…"`，另加
`modLocalRuntime` 便于开发环境实测），jar 里不会打包进任何 IP 内容。

Sodium 与本问题无关：它只替换原版区块渲染器，矿域用的是普通原版区块数据；透视渲染走的是 IP 自己的渲染路径，IP 已自带
Sodium 兼容。

## 备注

* 坐标比例是 1:1 —— 落点与源传送门同 X/Z，所以 y=70 的传送门会落在 y=70。
* 生成器注册为区块生成器 codec（`BuiltInRegistries.CHUNK_GENERATOR`），由数据包的维度 JSON 引用。
* 矿石本身见 [ores.md](ores.md)。
