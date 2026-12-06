# BOSS — 机械巨人 / Huge Robot

A five-block-tall silver-white machine with blue eyes. Custom entity, custom model/renderer, and a boss bar in a colour
outside vanilla's palette. Every mod boss bar carries its `current/max` health centred inside the bar (see
[Boss bar health text](#boss-bar-health-text)).

## Spec sheet

| Property | Value |
|---|---|
| Entity id | `transfinite_void:huge_robot` |
| Size | 5 blocks tall, hitbox 2.4 x 5.0, eye height 4.6 |
| Look | silver-white body, blue `#64EEFE` eyes, glowing cyan chest core |
| Boss bar colour | `#64EEFE`, with `current/max` health inside the bar |
| Spawn egg | base `#FEDCBA`, spots `#012345` |
| Summoning altar | 万神殿 `pantheon` right-clicked on a **钛块 `titanium_block`** → 机械巨人 (summoned **without** 飞升) |
| Max health | 1800 |
| Armour | **25** while dry, **5** in a weakening liquid |
| Melee damage | **10** while dry, **2** in a weakening liquid |
| Liquid weakness | takes **x3** damage in a weakening liquid |
| Weakening liquids | water **always**; lava only with `lavaCanNerf`; other mods' fluids only with `otherLiquidsCanNerf` |
| Drops | none (empty loot table) |
| XP | 500 |
| Behaviour | melee attacks players, strolls around, never despawns |
| Sounds | iron golem hurt / death / step |

## Config

`config/transfinite_void.json` (created with the defaults on first launch):

```json
{
  "lavaCanNerf": false,
  "otherLiquidsCanNerf": false
}
```

* `lavaCanNerf` — 机械巨人在岩浆中是否被削弱. With `false` (default) lava is harmless for it: armour stays 25, melee
  10, no triple damage. With `true` it is weakened exactly like in water (armour 5, melee 2, damage x3).
* `otherLiquidsCanNerf` — 机械巨人在其它模组的流体中是否被削弱. With `false` (default) only water and lava are checked.
  With `true` any non-empty fluid that is neither `#minecraft:water` nor `#minecraft:lava` (i.e. a modded fluid) inside
  the hitbox weakens it the same way.

## Implementation

* **Entity** — `HugeRobotEntity extends Monster`; attributes from `createAttributes()` (health 1800, armour 25, toughness
  10, attack 10, follow range 48, knockback resistance 1, step height 1.5) registered through
  `FabricDefaultAttributeRegistry` in `ModEntities.register()`.
* **Liquid state** — every server tick `updateLiquidAttributes()` sets the base value of `Attributes.ARMOR` and
  `Attributes.ATTACK_DAMAGE` to 5 / 2 while `isNerfingLiquid()`, and back to 25 / 10 otherwise. `isNerfingLiquid()` is
  water always, lava when `lavaCanNerf`, and any fluid that is neither water nor lava (scanned inside the hitbox, so
  modded fluids count) when `otherLiquidsCanNerf`.
* **Liquid weakness** — `hurt()` multiplies the incoming amount by 3 while `isNerfingLiquid()`.
* **Summoning** — `PantheonItem` maps the titanium block to the robot: altar block → robot, spawned on top of the block
  and marked persistent, **without 飞升** (`Summoning#hasAscension()` is only true for the three vanilla bosses). The
  item is not consumed (`PantheonItem.CONSUME_ON_USE`).
* **Boss bar** — a `ServerBossEvent` titled `entity.transfinite_void.huge_robot`, progress refreshed every tick, players
  added / removed in `startSeenByPlayer` / `stopSeenByPlayer`. `BossEvent.BossBarColor` only has seven fixed colours, so
  the bar is coloured client side: `BossHealthOverlayMixin` cancels
  `BossHealthOverlay#drawBar(…, BossEvent)` for this boss and `CustomBossBars` redraws it (`#64EEFE` fill, dark
  translucent background, white title above it and `current/max` inside it). The `BossBarColor.BLUE` sent in the packet
  is only the fallback for a client without the mod.
* **Client model** — `HugeRobotModel` is 80 model units (5 blocks) tall, authored with the vanilla humanoid convention
  (hip at y = 0, feet at y = 24, head top at y = -56): torso 20x36x12, head 16x16x16, arms 6x30x6 hanging from the
  shoulders, legs 6x28x6, plus two 3x3x1 eye boxes that stick out of the head so the eyes glow independently of the head
  texture. Layer registered as `transfinite_void:huge_robot#main`.
* **Renderer / texture** — `HugeRobotRenderer` (shadow radius 2.5) with
  `assets/transfinite_void/textures/entity/huge_robot.png` (128x128): silver panels with seams, a dark visor band, a cyan
  chest core and the eye island.
* **Spawn egg** — `huge_robot_spawn_egg` is a `SpawnEggItem(ModEntities.HUGE_ROBOT, 0xFEDCBA, 0x012345, …)`; the item
  model is the vanilla `minecraft:item/template_spawn_egg`, which tints those two colours for you. It is added to
  vanilla's **Spawn Eggs** creative tab (not to the two mod tabs).
* **Loot** — `data/transfinite_void/loot_table/entities/huge_robot.json` exists but has no pools, so the boss drops
  nothing.

## Assumptions

* No natural spawning and no structure spawning — the spawn egg, the 万神殿 on a titanium block, and
  `/summon transfinite_void:huge_robot` are the only ways to get one.
* The robot can drown; drowning damage is also tripled while it is in a weakening liquid.
* The 万神殿 does **not** buff this boss with 飞升 — only the iron golem, the wither and the ender dragon are summoned
  with it.
* Nothing assigns a boss-music track or a screen darkening effect; `setDarkenScreen` is left off.

# 水晶骑士 / Crystal Knight & 水晶战马 / Crystal Horse

A tall crystal-armoured knight riding a crystal warhorse. They are a boss **pair**: summoning the horse also brings the
knight.

## Spec sheet

| Property | 水晶骑士 Crystal Knight | 水晶战马 Crystal Horse |
|---|---|---|
| Entity id | `transfinite_void:crystal_knight` | `transfinite_void:crystal_horse` |
| Look | crystal plate armour, crested helmet with a glowing visor, pauldrons and a cape (`CrystalKnightModel`) | crystal warhorse with a saddle, gold-trimmed chest / croup plates, shard mane and crystal tail (`CrystalHorseModel`) |
| Size | 1.2 x 2.4, eye height 2.1 | 1.4 x 1.6, eye height 1.4 |
| Boss bar colour | `#FE3299` | `#EE2166` |
| Max health | 6666 | 1618 |
| Armour | 32 | 10 |
| Melee damage | 15 | 15 |
| XP | 800 | 300 |
| Drops | none (empty loot table) | none (empty loot table) |

| Access | How |
|---|---|
| Spawn egg | `crystal_knight_spawn_egg`, base `#ED66AC`, spots `#060606` — spawns the horse, which mounts its knight on the first tick |
| 万神殿 altar | right-click a **蓝曜块 `cyanisidian_block`** (no 飞升) |
| Command | `/summon transfinite_void:crystal_horse` (the knight comes with it) or `/summon transfinite_void:crystal_knight` for a lone knight |

## 马跳 / horse jump

While the horse is alive the knight performs a leap every 200 ticks (10 s) and hits **every living entity in a 5 x 5 area**
centred on the pair for the damage of a mace strike after a 3-block fall:

```
重锤基础伤害 6 + 4.0 x 3 格 = 18
```

That mirrors vanilla 1.21.1 `MaceItem#getAttackDamageBonus` (`4.0 * fallDistance` up to 3 blocks, then
`12 + 2 * (fallDistance - 3)` up to 8, then `22 + (fallDistance - 8)`). The leap needs the horse to be alive and on the
ground; the knight and the horse are excluded from the damage, and the knight and horse of the same pack are excluded on
both sides.

## Implementation

* **Knight** — `CrystalKnightEntity extends Monster` (health 6666, armour 32, toughness 12, attack 15, follow range 48).
  `tickHorseJump()` runs the leap: it looks up the 战马 (`getVehicle()`, or the nearest living crystal horse within 8
  blocks if it was knocked off), asks it to jump, then damages every `LivingEntity` in `horseJumpArea()`.
* **Horse** — `CrystalHorseEntity extends Horse`, i.e. the vanilla horse base class, which gives the correct saddle
  position for a mob rider (`getPassengerRidingPosition`) and full `HorseModel` animation for free. Health 1618, armour
  10, attack 15, movement speed 0.32, jump strength 0.9, knockback resistance 0.6. Attack goals are added on top of the
  inherited horse goals.
* **Pairing** — a horse without a rider creates its knight on its first server tick
  (`mountKnight()`), so spawn egg, `/summon` and the 万神殿 all produce the pack; a horse loaded from disk already has its
  saved rider, so nothing is duplicated. `getBreedOffspring` returns `null`, so the pair cannot be farmed.
* **Client** — both bosses have their own box models and 128x128 hand-painted texture sheets:
  * `CrystalKnightModel` — 41 model units (≈2.6 blocks) tall with feet at y = 24, so the renderer's ground offset puts
    it on the floor: greaves, tasset skirt, breastplate with a glowing chest gem, separate arms with pauldrons, a crested
    helmet (the crest is parented to the helmet, so it turns with the head) and a cape that sways. Textures:
    `assets/transfinite_void/textures/entity/crystal_knight.png`.
  * `CrystalHorseModel` — same 24-unit ground convention: body, saddle, chest and croup plates, neck with head, ears and
    mane as children of the neck/head, a hanging tail and four legs that walk. Textures:
    `assets/transfinite_void/textures/entity/crystal_horse.png`.
  * Both sheets are generated from the same box layout that produces `createLayer()`, so the per-face artwork (visor,
    chest gem, gold trim, hooves, saddle) always lands on the right face.
* **Boss bars** — both entities own a `ServerBossEvent` through the shared `BossBar` helper; `CustomBossBars` on the
  client paints them in `#FE3299` / `#EE2166` (same mechanism as the 机械巨人 bar), including the
  `current/max` health text centred inside the bar.
* **Special attack damage** — `CrystalKnightEntity.HORSE_JUMP_DAMAGE` = 18, applied with a normal mob attack damage
  source.

## Boss bar health text

Every mod boss bar draws `current/max` centred **inside** the bar, with the boss name above it:

```
                      机械巨人
 ┌────────────────────────────────────────────────────────────────────────────┐
 │                          1200/1800                                          │
 └────────────────────────────────────────────────────────────────────────────┘
```

* Geometry: 182 x 10 px (vanilla strips are 5 px), 1 px black frame, dark translucent background, the boss colour as the
  fill, white shadowed text. 10 px is the tallest height that still clears the next bar's title, which vanilla places 19 px
  below the previous bar's top.
* The bar packet only carries a 0..1 progress, so the real max health is sent as a hidden (unused, therefore invisible)
  translation argument of the title; `CustomBossBars` reads it back and prints `round(maxHealth * progress)/maxHealth`.
  That keeps the numbers exact even after 存在抹除 has permanently lowered a boss' max health (the entity constant is only
  a fallback for an older server), and it follows the vanilla bar's lerp animation.

## Assumptions

* 15 melee is used for both the knight's blow and the horse's kick.
* The 5 x 5 area is horizontal, centred on the mount: x/z +/- 2.5, y from -1 to +4 relative to its feet.
* The jump cooldown (10 s) and the 800 / 300 XP values were not specified.
* The knight is a hostile mob: it targets players and keeps the pair from despawning.
