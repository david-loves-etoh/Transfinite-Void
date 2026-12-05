# BOSS — 机械巨人 / Huge Robot

A five-block-tall silver-white machine with blue eyes. Custom entity, custom model/renderer, and a boss bar in a colour
outside vanilla's palette.

## Spec sheet

| Property | Value |
|---|---|
| Entity id | `transfinite_void:huge_robot` |
| Size | 5 blocks tall, hitbox 2.4 x 5.0, eye height 4.6 |
| Look | silver-white body, blue `#64EEFE` eyes, glowing cyan chest core |
| Boss bar colour | `#64EEFE` |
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
  `BossHealthOverlay#drawBar(…, BossEvent)` for this boss and `HugeRobotBossBar` redraws the 182x5 bar
  (`#64EEFE` fill, dark translucent background, white title above it). The `BossBarColor.BLUE` sent in the packet is only
  the fallback for a client without the mod.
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
