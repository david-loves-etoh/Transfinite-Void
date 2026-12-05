# BOSS —— 机械巨人 / Huge Robot

一个高 5 格、通体银白色、蓝色眼睛的大型机械生物。自定义实体、自定义模型与渲染器，血条颜色超出原版配色表，因此由客户端
自行绘制。

## 设定表

| 属性 | 数值 |
|---|---|
| 实体 id | `transfinite_void:huge_robot` |
| 尺寸 | 高 5 格，碰撞箱 2.4 x 5.0，视高 4.6 |
| 外观 | 银白色躯体，蓝色 `#64EEFE` 眼睛，胸口青色发光核心 |
| BOSS 条颜色 | `#64EEFE` |
| 刷怪蛋 | 底色 `#FEDCBA`，斑点 `#012345` |
| 召唤祭坛 | 用「万神殿」`pantheon` 对**钛块 `titanium_block`** 右键 → 机械巨人（**不附带飞升**） |
| 最大生命值 | 1800 |
| 护甲值 | 常态 **25**，处于削弱流体中 **5** |
| 近战伤害 | 常态 **10**，处于削弱流体中 **2** |
| 流体弱点 | 处于削弱流体中受到的伤害 **×3** |
| 削弱流体 | 水**始终**削弱；岩浆取决于 `lavaCanNerf`；其它模组流体取决于 `otherLiquidsCanNerf` |
| 掉落 | 无（空战利品表） |
| 经验 | 500 |
| 行为 | 近战攻击玩家、四处走动、永不自然消失 |
| 音效 | 铁傀儡的受伤 / 死亡 / 脚步 |

## 配置

`config/transfinite_void.json`（首次启动时按默认值生成）：

```json
{
  "lavaCanNerf": false,
  "otherLiquidsCanNerf": false
}
```

* `lavaCanNerf` —— 机械巨人在岩浆中是否被削弱。`false`（默认）时岩浆对机械巨人无影响：护甲保持 25、近战 10、
  伤害不翻倍；`true` 时与在水中完全一致（护甲 5、近战 2、受到的伤害 ×3）。
* `otherLiquidsCanNerf` —— 机械巨人在其它模组的流体中是否被削弱。`false`（默认）时只检测水与岩浆；`true` 时，
  只要碰撞箱内存在非空、且既不属于 `#minecraft:water` 也不属于 `#minecraft:lava` 的流体（即模组流体），
  就按同样方式削弱。

## 实现

* **实体** —— `HugeRobotEntity extends Monster`；属性由 `createAttributes()` 给出（生命 1800、护甲 25、韧性 10、攻击 10、
  跟随范围 48、击退抗性 1、跨步高度 1.5），在 `ModEntities.register()` 里通过 `FabricDefaultAttributeRegistry` 注册。
* **流体状态** —— 服务端每 tick 由 `updateLiquidAttributes()` 修改 `Attributes.ARMOR` 与 `Attributes.ATTACK_DAMAGE`
  的基础值：`isNerfingLiquid()` 为真时 5 / 2，否则 25 / 10。`isNerfingLiquid()` 的判定是：水始终为真；岩浆看
  `lavaCanNerf`；碰撞箱内既非水也非岩浆的流体（即模组流体）看 `otherLiquidsCanNerf`。
* **流体弱点** —— `hurt()` 在 `isNerfingLiquid()` 为真时把受到的伤害乘以 3。
* **召唤** —— `PantheonItem` 把钛块映射到机械巨人：祭坛方块 → 机械巨人，生成在方块上方并标记为持久存在，**不附带飞升**
  （`Summoning#hasAscension()` 只对原版那三个 BOSS 为真）。物品默认不消耗（`PantheonItem.CONSUME_ON_USE`）。
* **BOSS 条** —— 一个标题为 `entity.transfinite_void.huge_robot` 的 `ServerBossEvent`，每 tick 刷新进度，玩家在
  `startSeenByPlayer` / `stopSeenByPlayer` 中增减。`BossEvent.BossBarColor` 只有七种固定颜色，因此颜色在客户端处理：
  `BossHealthOverlayMixin` 对这只 BOSS 取消 `BossHealthOverlay#drawBar(…, BossEvent)`，改由 `HugeRobotBossBar` 重绘
  182x5 的血条（`#64EEFE` 填充、深色半透明底、上方白字标题）。数据包里发送的 `BossBarColor.BLUE` 只是未装本模组客户端的
  回退色。
* **客户端模型** —— `HugeRobotModel` 高 80 模型单位（= 5 格），沿用原版人形的坐标约定（髋部 y = 0、脚底 y = 24、
  头顶 y = -56）：躯干 20x36x12、头 16x16x16、手臂 6x30x6 挂在肩部、腿 6x28x6，另有两个 3x3x1 的「眼睛」方块从头部正面凸出，
  使眼睛不受头部贴图影响独立发光。模型层注册为 `transfinite_void:huge_robot#main`。
* **渲染器与贴图** —— `HugeRobotRenderer`（阴影半径 2.5），贴图为
  `assets/transfinite_void/textures/entity/huge_robot.png`（128x128）：银灰分块装甲、深色面甲带、胸口青色核心与眼睛色块。
* **刷怪蛋** —— `huge_robot_spawn_egg` 是 `SpawnEggItem(ModEntities.HUGE_ROBOT, 0xFEDCBA, 0x012345, …)`；物品模型用原版
  `minecraft:item/template_spawn_egg`，它会自动用这两个颜色做底色与斑点。刷怪蛋放进原版**刷怪蛋**创造菜单（不在本模组的
  两个菜单里）。
* **战利品** —— `data/transfinite_void/loot_table/entities/huge_robot.json` 存在但没有 pool，因此 BOSS 不掉落任何物品。

## 自行决定的设定

* 没有自然生成、也没有结构生成 —— 只能用刷怪蛋、「万神殿」对钛块右键，或 `/summon transfinite_void:huge_robot` 获取。
* 机械巨人会溺水；溺水伤害在它处于削弱流体时同样 ×3。
* 「万神殿」**不会**给它附加飞升 —— 只有铁傀儡、凋灵、末影龙这三个原版 BOSS 附带飞升。
* 没有单独的 BOSS 音乐与屏幕变暗效果（未启用 `setDarkenScreen`）。
