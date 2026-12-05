# Transfinite Void

A Fabric mod for Minecraft 1.21.1 (mojmap, Java 21).

## Documentation

| Doc | Contents |
|---|---|
| [docs/ores.md](docs/ores.md) | 矿物 — ores, mining levels, ingots / blocks / plates / rods / cores / dust / shards |
| [docs/tools.md](docs/tools.md) | 工具与武器 — pickaxes, axes, swords, the fist sword, built-in enchantments, chain mining, auto-smelt |
| [docs/armors.md](docs/armors.md) | 盔甲 — the four armour sets, worn effects, magic / true defence, attribute caps |
| [docs/dimensions.md](docs/dimensions.md) | 维度 — 矿域 / Ore Realm and the 圆石传送门 |
| [docs/items.md](docs/items.md) | 物品 — 万神殿, 高维怀表, creative tabs |
| [docs/potions.md](docs/potions.md) | 状态效果 — 流血 / Bleeding, 飞升 / Ascension and their potions |
| [docs/boss.md](docs/boss.md) | BOSS — 机械巨人 / Huge Robot and 水晶骑士 + 水晶战马 / Crystal Knight & Crystal Horse (boss bar colours, liquid weakness + config, spawn eggs, 万神殿 summons, 马跳) |

> 中文版 / Chinese translation: **[README_CN.md](README_CN.md)** and **[docs_CN/](docs_CN)**.
> When adding an ore / tool / armour piece / dimension / item / effect, update **both** `docs/` and `docs_CN/`
> (and both READMEs).

## Tooltip format (all gear)

Every tool, weapon and armour piece renders its block through `GearTooltip`, in this exact order:

```
时运 III / 精准采集 / 效率 V / 耐久 V      (built-in enchantments, above the header, flush left)
无法破坏                                  (only unbreakable items)
在主手时： / 戴在头上时： / 穿在身上时： / 穿在腿上时： / 穿在脚上时：
 +N 护甲值  /  +N 盔甲韧性  /  +N 最大生命值  /  +N 魔法/真实伤害减免  /  +N 击退抗性 …
 30 攻击伤害 / 4.8 攻击速度                (vanilla attribute "equals" lines, dark green)
 1 存在抹除                                (special line: black glyphs, white outline — see below)
 连锁挖掘 … / 经验修补效率 x2 …             (ability lines, gray)
 水下呼吸 III / 急迫 III                   (continuous effects, level I prints without a numeral)
```

The 存在抹除 line is the one place where vanilla text styling is not enough: the tooltip component only carries an
invisible `insertion` tag (`GearTooltip.ERASURE_MARKER`), and the client `FontMixin` recognises that tag inside
`Font#drawInBatch(FormattedCharSequence, …)` and redraws the line with vanilla's own eight-direction outline renderer
(`Font#drawInBatch8xOutline`) — text `0xFF000000`, outline `0xFFFFFFFF`. On a client without the mod the line simply
falls back to plain white text.

The vanilla attribute tooltip is switched off for mod gear (`attributes(...).withTooltip(false)`) so the lines above are
the only ones shown. `WornEffectsItem` / `HeldEffectsItem` hold the effect lists on the item itself, and the single
`GearEffectHandler` tick reads them — tooltip and actual behaviour cannot drift apart.

## Config

`config/transfinite_void.json` is created with the defaults on first launch (new keys are added on update):

```json
{
  "lavaCanNerf": false,
  "otherLiquidsCanNerf": false
}
```

| Key | Effect |
|---|---|
| `lavaCanNerf` | whether 机械巨人 is weakened in lava (armour 5, melee 2, damage x3) — water always weakens it |
| `otherLiquidsCanNerf` | whether 机械巨人 is weakened in other mods' fluids (any fluid that is neither `#minecraft:water` nor `#minecraft:lava`) |

Details: [docs/boss.md](docs/boss.md#config).

## HUD bars (health / armour)

Two client-side bars replace the vanilla rows once the values outgrow them; below the thresholds the vanilla hearts
and armour icons are drawn untouched.

| Bar | Shown when | Layout | Fill | Text |
|---|---|---|---|---|
| Health | max health > 40 (more than two rows of hearts) | vanilla health row: x = width/2 - 91, y = height - 39 | red `0xFFD32F2F` from the left, remainder black | `current/max` (rounded), white |
| Armour | armour > 20 (more than one row of icons) | vanilla armour row: x = width/2 - 91, y = height - 49 — but at max health 21-40, where vanilla still draws two rows of hearts, the bar moves one row up (height - 59) and returns to height - 49 once the health bar takes over above 40 | always completely filled, grey `0xFFB0B0B0` | armour value, white |

Both bars are 81 px wide in total, so they line up exactly with the vanilla rows: a 9x9 vanilla HUD sprite
(`hud/heart/full` / `hud/armor_full`, the very same sprites the vanilla HUD blits) as the left icon, a 2 px gap, then a
70x9 bar with the value centred on it in the vanilla font (`Minecraft#font`).

`GuiMixin` (client mixin, `transfinite_void.client.mixins.json`) cancels `Gui#renderHearts` / `Gui#renderArmor` only
while its own threshold is exceeded and then draws the bar in the same place, so food, air and XP stay untouched.

## Builds

| Command | Result |
|---|---|
| `gradlew build` | `build/libs/transfinite_void-<version>.jar` (+ `-sources.jar`) |
| `gradlew build_encrypt [method]` | `build/libs/transfinite_void-<version>_encrypted_<method>.jar` |
| `gradlew build_encrypt_all` | every method in one run |

The encryption method can be given as an extra task name (Gradle has no positional arguments, so each method is also a
no-op task that only selects the mode), via `-Pencrypt=<method>`, or by running the method task alone
(`gradlew string`). Default is `heavy`; an unknown name fails the build with the list of valid methods.

| method | strings | pooled strings | numbers | junk | rename | confusable names | attribute strip | watermark |
|---|---|---|---|---|---|---|---|---|
| `debug` | — | — | — | — | none | — | debug only | yes |
| `light` | — | — | — | — | classes only | — | debug only | yes |
| `string` | yes | — | — | — | none | — | debug only | yes |
| `proguard` | — | — | — | — | full | — | debug only | yes |
| `heavy` (default) | yes | — | — | — | full | — | debug only | yes |
| `numbers` | — | — | yes | — | full | — | debug only | yes |
| `array` | — | yes | yes | — | full | — | debug only | yes |
| `flow` | — | — | — | yes | full | — | debug only | yes |
| `confuse` | — | — | — | — | full | yes (+ repackage) | debug only | yes |
| `extreme` | — | yes | yes | yes | full | yes (+ repackage) | + Signature/InnerClasses/EnclosingMethod | yes |

* **string encryption** — `EncryptTool` rewrites `LDC "…"` with ASM into `StringCipher.d("<base64+xor>")`.
* **pooled strings** — all strings of a class move into one lazily built `String[]` (`pool$t()` calling
  `StringCipher.batch`), and each site becomes `pool$t()[i]`. Mixin classes and interfaces fall back to the simple form,
  because they must not gain fields or static initialisers (mixin members are merged into their targets).
* **numbers** — integer constants are stored as `n ^ StringCipher.K` and unmasked with `GETSTATIC K; IXOR`.
* **junk / dead code** — balanced arithmetic junk is inserted at method entry and before every return. It pads the
  bytecode and derails naive decompilers *without* creating branch targets, so the stack map frames stay valid (no frame
  recomputation, which would need the mapped Minecraft class hierarchy — that classpath is only available before
  `remapJar`). Full control-flow flattening is therefore deliberately not included.
* **rename** — ProGuard 7.6.1 is used **only as a name oracle**: it computes the renaming (`-printmapping`), and the
  renaming itself is then applied by ASM's `ClassRemapper` on the frame-preserving jar. This indirection is required
  because ProGuard drops the `StackMapTable` attribute under `-dontpreverify`, and a class without stack map frames
  fails verification at load time (`Expecting a stackmap frame at branch target …`).
  * Only **static or private methods** and **non-public fields** are renamed. ProGuard runs without Minecraft's library
    jars, so it cannot see that e.g. `ModTier#getSpeed` implements `net.minecraft…Tier#getSpeed`; renaming such a
    method turns the interface method into an unimplemented abstract one (`AbstractMethodError` at runtime). Public /
    protected instance methods therefore keep their names.
  * The two entrypoints and all seven mixin classes are kept by name because `fabric.mod.json` / `*.mixins.json`
    reference them as strings.
  * `confuse` additionally repackages into `i` and uses an `I/l/i`-only confusable dictionary
    (`GreenraystansSwordItem -> i.lIII`, its private fields `lIil`, `lIii`, …).
* **attribute strip** — done by the ASM pass (not ProGuard): `LineNumberTable`, `LocalVariableTable`, `SourceFile`
  always; `extreme` also drops `Signature`, `InnerClasses` and `EnclosingMethod`. Stack map frames are never touched.
* **watermark** — manifest attributes `Transfinite-Void-Encryption` / `Transfinite-Void-Build` plus
  `META-INF/transfinite_void/encrypt.txt` listing the active layers.

Every rewritten class is checked with ASM's `BasicVerifier` before it is written, **and** every branch target must have a
stack map frame (a synthesized method with a branch — e.g. the pooled-string `pool$t()` — needs its frames emitted
explicitly, otherwise the JVM rejects the class with `Expecting a stackmap frame at branch target …`). A transform that
breaks either check fails the build instead of shipping a broken jar.

Each method writes its renaming map to `build/reports/encrypt-mapping-<method>.txt` (kept out of `build/libs` so
publishing the jar can never leak it) — keep it if you have to read a release stack trace.

Note that a mod jar cannot be *encrypted*: the loader/JVM has to read the bytecode, so whatever you unzip is loadable
bytecode. The methods above stack everything a loader-resident jar can actually have; they make unzipping/decompiling
useless rather than mathematically impossible.

## Implementation notes

* **Damage types** — `transfinite_void:bleeding` (bypasses armour) and `transfinite_void:true_damage` (bypasses armour,
  effects, enchantments, resistance and the invulnerability window). The gear-specific uses are described in
  [tools.md](docs/tools.md) and [armors.md](docs/armors.md).
* **Textures** are titanium-palette recolours of the vanilla iron item sprites (same geometry, wood handles kept) and of
  the vanilla iron armour layers; the ore of every tier reuses a vanilla stone base with the tier's crystal clusters.
  The plate is hand drawn in the same seven-shade ramp.
* **Mod icon** — `assets/transfinite_void/icon.png` (256x256) is composed from the project banner: the 915x143 banner's
  single-line wordmark plus tagline are placed on a rendered starfield (nebula clouds, milky-way band, glare stars),
  because the icon slot in Mod Menu is square.
* **Client mixins** — `transfinite_void.client.mixins.json` holds `GuiMixin` (HUD bars) and `FontMixin` (outlined 工具
  line); the seven server/common mixins live in `transfinite_void.mixins.json`.
