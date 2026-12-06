# BOSS —— 机械巨人 / Huge Robot

一个高 5 格、通体银白色、蓝色眼睛的大型机械生物。自定义实体、自定义模型与渲染器，血条颜色超出原版配色表，因此由客户端
自行绘制。

## 设定表

| 属性 | 数值 |
|---|---|
| 实体 id | `transfinite_void:huge_robot` |
| 尺寸 | 高 5 格，碰撞箱 2.4 x 5.0，视高 4.6 |
| 外观 | 银白色躯体，蓝色 `#64EEFE` 眼睛，胸口青色发光核心 |
| BOSS 条颜色 | `#64EEFE` | 血条中间显示 `当前血量/血量上限` |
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
  `BossHealthOverlayMixin` 对这只 BOSS 取消 `BossHealthOverlay#drawBar(…, BossEvent)`，改由 `CustomBossBars` 重绘
  （`#64EEFE` 填充、深色半透明底、上方白字标题、条内 `当前血量/血量上限`）。数据包里发送的 `BossBarColor.BLUE` 只是未装
  本模组客户端的回退色。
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

# 水晶骑士 / Crystal Knight 与 水晶战马 / Crystal Horse

一位身穿水晶铠甲的高大骑士，骑着一匹水晶战马。两者是一对 BOSS：召唤出战马就会连带骑士。

## 设定表

| 属性 | 水晶骑士 Crystal Knight | 水晶战马 Crystal Horse |
|---|---|---|
| 实体 id | `transfinite_void:crystal_knight` | `transfinite_void:crystal_horse` |
| 外观 | 水晶板甲、带发光面甲与羽饰的头盔、肩甲与披风（`CrystalKnightModel`） | 带马鞍的水晶战马，胸甲与臀甲为金边水晶，水晶鬃毛与长尾（`CrystalHorseModel`） |
| 尺寸 | 1.2 x 2.4，视高 2.1 | 1.4 x 1.6，视高 1.4 |
| BOSS 条颜色 | `#FE3299` | `#EE2166` |
| 最大生命值 | 6666 | 1618 |
| 护甲值 | 32 | 10 |
| 近战伤害 | 15 | 15 |
| 经验 | 800 | 300 |
| 掉落 | 无（空战利品表） | 无（空战利品表） |

| 获取方式 | 说明 |
|---|---|
| 刷怪蛋 | `crystal_knight_spawn_egg`，底色 `#ED66AC`，斑点 `#060606` —— 生成战马，战马在第一个 tick 把骑士放上马背 |
| 「万神殿」祭坛 | 对**蓝曜块 `cyanisidian_block`** 右键（不附带飞升） |
| 命令 | `/summon transfinite_void:crystal_horse`（连骑士一起）或 `/summon transfinite_void:crystal_knight`（单独的骑士） |

## 马跳 / horse jump

战马存活时，骑士每 200 tick（10 秒）发动一次跃击，对**以自身为中心的 5 x 5 范围内所有存活实体**造成等同于
「重锤从 3 格高度击打」的伤害：

```
重锤基础伤害 6 + 4.0 x 3 格 = 18
```

该公式对应原版 1.21.1 的 `MaceItem#getAttackDamageBonus`（坠落 ≤3 格为 `4.0 x 坠落距离`，≤8 格为
`12 + 2 x (坠落距离 - 3)`，再往上为 `22 + (坠落距离 - 8)`）。跃击需要战马存活且站在地面；同一对里的骑士与战马都不会被
自己的跃击命中。

## 实现

* **骑士** —— `CrystalKnightEntity extends Monster`（生命 6666、护甲 32、韧性 12、攻击 15、跟随范围 48）。
  `tickHorseJump()` 负责跃击：先找到战马（`getVehicle()`；如果被撞下马，取 8 格内最近的存活水晶战马），让它起跳，
  再对 `horseJumpArea()` 内所有 `LivingEntity` 造成伤害。
* **战马** —— `CrystalHorseEntity extends Horse`，即直接继承原版的马基类，因此 mob 骑乘时的坐骑位
  （`getPassengerRidingPosition`）与 `HorseModel` 的全部动画都是现成的。生命 1618、护甲 10、攻击 15、移动速度 0.32、
  跳跃强度 0.9、击退抗性 0.6。攻击目标在继承的马匹 AI 之上追加。
* **成对生成** —— 没有骑手的战马会在服务端第一个 tick 生成自己的骑士（`mountKnight()`），所以刷怪蛋、`/summon`、
  「万神殿」三条路径都得到一对；从存档读回的战马已经带着骑手，不会重复生成。`getBreedOffspring` 返回 `null`，
  因此这对 BOSS 无法被繁殖刷取。
* **客户端** —— 两个 BOSS 都有各自的方盒模型与 128x128 手绘贴图：
  * `CrystalKnightModel` —— 高 41 模型单位（约 2.6 格），脚底固定在 y = 24，靠渲染器的贴地偏移落在方块上：胫甲、腰甲、
    带发光胸晶的胸甲、独立手臂与肩甲、带羽饰的头盔（羽饰挂在头盔下，随头部转动）、会摆动的披风。贴图：
    `assets/transfinite_void/textures/entity/crystal_knight.png`。
  * `CrystalHorseModel` —— 同样的贴地约定：身体、马鞍、胸甲与臀甲、脖子（头 / 耳 / 鬃毛为其子部件）、垂下的尾巴与四条
    会走的腿。贴图：`assets/transfinite_void/textures/entity/crystal_horse.png`。
  * 两张贴图与 `createLayer()` 都由同一份方盒数据生成，因此面甲、胸晶、金边、蹄部、马鞍这些逐面细节一定落在正确的面上。
* **BOSS 条** —— 两个实体都通过共享的 `BossBar` 助手持有 `ServerBossEvent`；客户端 `CustomBossBars` 按标题键把它
  画成 `#FE3299` / `#EE2166`（与机械巨人同一套机制），血条中间显示 `当前血量/血量上限`。
* **特殊攻击伤害** —— `CrystalKnightEntity.HORSE_JUMP_DAMAGE` = 18，使用普通生物攻击伤害来源。

## BOSS 条血量文字

所有本模组 BOSS 血条都会在**条内正中**显示 `当前血量/血量上限`，上方是 BOSS 名称：

```
                      机械巨人
 ┌────────────────────────────────────────────────────────────────────────────┐
 │                          1200/1800                                          │
 └────────────────────────────────────────────────────────────────────────────┘
```

* 几何：182 x 10 像素（原版血条只有 5 像素高）、1 像素黑色外框、深色半透明底、BOSS 主色填充、白色带阴影文字。
  10 像素是「不会压到下一根血条标题」的最大高度——原版把下一根血条放在上一根顶部下方 19 像素处。
* 血条协议只传 0..1 的进度，所以真实的血量上限作为标题里一个（未被使用、因此不可见的）翻译参数发送，客户端读回来按
  `round(进度 × 上限)/上限` 显示。这样即使「存在抹除」永久降低了 BOSS 的血量上限，数字依然准确（实体常量只在连接旧版服务端
  时作为回退），并且会跟随原版血条的平滑插值动画。

## 自行决定的设定

* 15 点近战伤害同时用于骑士的攻击与战马的踢击。
* 5 x 5 是水平范围，以坐骑为中心：x/z ±2.5，y 从脚下 -1 到 +4。
* 跃击冷却（10 秒）与 800 / 300 经验值设计里没有指定。
* 骑士是敌对生物：会锁定玩家，并且这一对都不会自然消失。
