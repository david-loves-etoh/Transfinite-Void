# Transfinite Void（超限虚空）

一个面向 Minecraft 1.21.1 的 Fabric 模组（mojmap 官方映射，Java 21）。

## 文档

| 文档 | 内容 |
|---|---|
| [docs_CN/ores.md](docs_CN/ores.md) | 矿物 —— 矿石、开采等级、锭 / 块 / 板 / 棍 / 核心 / 粒 / 碎片 |
| [docs_CN/tools.md](docs_CN/tools.md) | 工具与武器 —— 镐、斧、剑、拳剑，自带附魔、连锁挖掘、自动烧炼 |
| [docs_CN/armors.md](docs_CN/armors.md) | 盔甲 —— 四套护甲、穿戴效果、魔法 / 真实伤害减免、属性上限 |
| [docs_CN/dimensions.md](docs_CN/dimensions.md) | 维度 —— 矿域与圆石传送门 |
| [docs_CN/items.md](docs_CN/items.md) | 物品 —— 万神殿、高维怀表、创造菜单 |
| [docs_CN/potions.md](docs_CN/potions.md) | 状态效果 —— 流血、飞升及对应药水 |
| [docs_CN/boss.md](docs_CN/boss.md) | BOSS —— 机械巨人、水晶骑士与水晶战马（血条颜色、流体弱点与配置、刷怪蛋、万神殿召唤、马跳） |

> 新增任何矿物 / 装备 / 维度 / 物品 / 状态效果时，请同时更新 `docs/` 与 `docs_CN/` 里对应的文件
> （以及本文件与 `README.md`）。

## 词缀格式（全部装备）

所有工具、武器与盔甲都通过 `GearTooltip` 渲染词缀，顺序固定如下：

```
时运 III / 精准采集 / 效率 V / 耐久 V      （自带附魔，位于标题行之上，不缩进）
无法破坏                                  （仅限无法破坏的物品）
在主手时： / 戴在头上时： / 穿在身上时： / 穿在腿上时： / 穿在脚上时：
 +N 护甲值  /  +N 盔甲韧性  /  +N 最大生命值  /  +N 魔法/真实伤害减免  /  +N 击退抗性 …
 30 攻击伤害 / 4.8 攻击速度                （原版属性「equals」行，深绿色）
 1 存在抹除                                （特殊行：黑字白描边，见下）
 连锁挖掘 … / 经验修补效率 x2 …             （能力说明行，灰色）
 水下呼吸 III / 急迫 III                   （持续效果，I 级不显示数字）
```

「存在抹除」是唯一一处原版文字样式不够用的情况：tooltip 组件本身只带一个不可见的 `insertion` 标记
（`GearTooltip.ERASURE_MARKER`），客户端 `FontMixin` 在 `Font#drawInBatch(FormattedCharSequence, …)` 中识别该标记，
改用原版的八方向描边渲染器 `Font#drawInBatch8xOutline` 重绘该行 —— 文字 `0xFF000000`、描边 `0xFFFFFFFF`。在没有本模组的
客户端上，这一行会退回普通白色文字。

模组装备关闭了原版属性 tooltip（`attributes(...).withTooltip(false)`），因此上面这些行是唯一显示的内容。
`WornEffectsItem` / `HeldEffectsItem` 把效果列表挂在物品自身，由唯一的 `GearEffectHandler` 每 tick 读取 ——
词缀与实际行为不会出现不一致。

## 配置

`config/transfinite_void.json` 在首次启动时按默认值生成（模组更新会自动补上新键）：

```json
{
  "lavaCanNerf": false,
  "otherLiquidsCanNerf": false
}
```

| 键 | 作用 |
|---|---|
| `lavaCanNerf` | 机械巨人在岩浆中是否被削弱（护甲 5、近战 2、受到的伤害 ×3）—— 水始终削弱 |
| `otherLiquidsCanNerf` | 机械巨人在其它模组的流体中是否被削弱（既非 `#minecraft:water` 也非 `#minecraft:lava` 的流体） |

细节见 [docs_CN/boss.md](docs_CN/boss.md)。

## HUD 血条 / 护甲条

数值超出原版显示上限后，两条客户端血条会取代原版那一排；未达阈值时原版的心与盔甲图标照常绘制。

| 条 | 触发条件 | 位置 | 填充 | 文字 |
|---|---|---|---|---|
| 血条 | 最大生命 > 40（超过两排心） | 原版血量行：x = 宽/2 - 91，y = 高 - 39 | 从左向右红色 `0xFFD32F2F`，其余黑色 | `当前/最大`（取整），白色 |
| 护甲条 | 护甲 > 20（超过一排图标） | 原版护甲行：x = 宽/2 - 91，y = 高 - 49 —— 但最大生命在 21-40 时原版仍画两排心，此时条上移一格（高 - 59）；最大生命 > 40 由血条接管后回到高 - 49 | 始终整条填满，灰色 `0xFFB0B0B0` | 当前护甲值，白色 |

两条总宽均为 81 px，因此与原版行严格对齐：左侧 9x9 的原版 HUD 贴图（`hud/heart/full` / `hud/armor_full`，即原版 HUD
自己 blit 的同一批精灵），2 px 间隔，再接一条 70x9 的条，数值用原版字体（`Minecraft#font`）居中显示。

`GuiMixin`（客户端 mixin，`transfinite_void.client.mixins.json`）只在自己的阈值被超过时取消 `Gui#renderHearts` /
`Gui#renderArmor`，然后原地画条，因此饥饿度、氧气、经验条完全不受影响。

## 构建

| 命令 | 产物 |
|---|---|
| `gradlew build` | `build/libs/transfinite_void-<版本>.jar`（另有 `-sources.jar`） |
| `gradlew build_encrypt [加密方式]` | `build/libs/transfinite_void-<版本>_encrypted_<加密方式>.jar` |
| `gradlew build_encrypt_all` | 一次生成全部加密方式 |

加密方式可以作为额外任务名给出（Gradle 没有位置参数，所以每种方式同时注册成一个只负责选择模式的空任务），也可以用
`-Pencrypt=<方式>`，或者单独运行方式名任务（`gradlew string`）。默认是 `heavy`；写错方式名会让构建失败并列出可选值。

| 方式 | 字符串 | 字符串池 | 数字 | 垃圾代码 | 重命名 | 易混名 | 属性剥离 | 水印 |
|---|---|---|---|---|---|---|---|---|
| `debug` | — | — | — | — | 不重命名 | — | 仅调试信息 | 有 |
| `light` | — | — | — | — | 仅类名 | — | 仅调试信息 | 有 |
| `string` | 有 | — | — | — | 不重命名 | — | 仅调试信息 | 有 |
| `proguard` | — | — | — | — | 全量 | — | 仅调试信息 | 有 |
| `heavy`（默认） | 有 | — | — | — | 全量 | — | 仅调试信息 | 有 |
| `numbers` | — | — | 有 | — | 全量 | — | 仅调试信息 | 有 |
| `array` | — | 有 | 有 | — | 全量 | — | 仅调试信息 | 有 |
| `flow` | — | — | — | 有 | 全量 | — | 仅调试信息 | 有 |
| `confuse` | — | — | — | — | 全量 | 有（并重打包） | 仅调试信息 | 有 |
| `extreme` | — | 有 | 有 | 有 | 全量 | 有（并重打包） | 另加 Signature/InnerClasses/EnclosingMethod | 有 |

* **字符串加密** —— `EncryptTool` 用 ASM 把 `LDC "…"` 改写为 `StringCipher.d("<base64+xor>")`。
* **字符串池** —— 把一个类的所有字符串搬进一个惰性构建的 `String[]`（`pool$t()` 调用 `StringCipher.batch`），
  每个调用点变成 `pool$t()[i]`。mixin 类与接口退回简单的单点形式，因为它们不能新增字段或静态初始化
  （mixin 成员会被合并进目标类）。
* **数字混淆** —— int 常量存成 `n ^ StringCipher.K`，运行时用 `GETSTATIC K; IXOR` 还原。
* **垃圾代码** —— 在方法入口与每个 `return` 前插入平衡的算术垃圾。它加长字节码、干扰朴素的反编译器，但**不新建
  分支目标**，因此栈帧始终有效（重算栈帧需要 Minecraft 的类型层级，而那份 classpath 只在 `remapJar` 之前存在）。
  正因如此，本工具**没有**实现完整的控制流平坦化。
* **重命名** —— ProGuard 7.6.1 **只作为改名表生成器**：它算出改名（`-printmapping`），真正的改名由 ASM 的
  `ClassRemapper` 施加在保留栈帧的 jar 上。这层中转是必需的，因为 ProGuard 在 `-dontpreverify` 下会丢弃
  `StackMapTable` 属性，而没有栈帧的类在加载时会验证失败（`Expecting a stackmap frame at branch target …`）。
  * 只有 **static 或 private 方法** 与 **非 public 字段** 会被改名。ProGuard 运行时没有 Minecraft 的 library jar，
    看不到例如 `ModTier#getSpeed` 实现的是 `net.minecraft…Tier#getSpeed`；把这类方法改名会让接口方法变成未实现的
    抽象方法（运行时 `AbstractMethodError`）。因此 public / protected 实例方法一律保留原名。
  * 两个入口点与全部七个 mixin 类按名字保留，因为 `fabric.mod.json` / `*.mixins.json` 以字符串引用它们。
  * `confuse` 额外地重打包到包 `i`，并使用只由 `I/l/i` 组成的易混字典
    （`GreenraystansSwordItem -> i.lIII`，其私有字段 `lIil`、`lIii` ……）。
* **属性剥离** —— 由 ASM 阶段完成（不是 ProGuard）：始终剥离 `LineNumberTable`、`LocalVariableTable`、`SourceFile`；
  `extreme` 额外剥离 `Signature`、`InnerClasses`、`EnclosingMethod`。栈帧永不改动。
* **水印** —— manifest 属性 `Transfinite-Void-Encryption` / `Transfinite-Void-Build`，以及
  `META-INF/transfinite_void/encrypt.txt`（写明启用的层）。

每个被重写的类在写出前都会用 ASM 的 `BasicVerifier` 校验，**并且**要求每个分支目标都有栈帧
（带分支的合成方法——例如字符串池的 `pool$t()`——必须显式发帧，否则 JVM 会以
`Expecting a stackmap frame at branch target …` 拒载）。任何一项不通过都会让构建失败，而不是产出坏 jar。

每种方式都会把改名表写到 `build/reports/encrypt-mapping-<方式>.txt`（故意不在 `build/libs` 里，发布 jar 时不会连带泄漏）——
需要读发行版堆栈时保留它。

注意 mod 的 jar 无法真正「加密」：加载器/JVM 必须读取字节码，所以解包出来的永远是能加载的字节码。上面的方式叠加了
loader 常驻 jar 能做的全部手段，让解包/反编译失去意义，而不是数学上不可能。

## 实现笔记

* **伤害类型** —— `transfinite_void:bleeding`（无视护甲）与 `transfinite_void:true_damage`（无视护甲、效果、附魔、
  抗性以及无敌帧）。装备相关的具体用法见 [tools.md](docs_CN/tools.md) 与 [armors.md](docs_CN/armors.md)。
* **贴图** —— 以原版铁制物品贴图为形状模板、换成钛配色（几何不变，木柄保留），盔甲用原版铁盔甲层同理；每一档的矿石
  都是原版石头为底 + 该档的晶体簇。板是同一七级色阶手绘的。
* **模组图标** —— `assets/transfinite_void/icon.png`（256x256）由项目横幅合成：把 915x143 横幅的单行标题与副标题放到
  渲染出的星场上（星云、银河带、眩光星），因为 Mod Menu 的图标位是正方形。
* **客户端 mixin** —— `transfinite_void.client.mixins.json` 里是 `GuiMixin`（HUD 血条/护甲条）与 `FontMixin`
  （描边词缀行）；七个服务端/通用 mixin 在 `transfinite_void.mixins.json`。
