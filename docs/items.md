# 物品 / Items

## 万神殿 `pantheon`

Right-click an altar block to summon its master: iron block → iron golem (飞升 X, 10:00), wither skeleton skull → wither
(飞升 V, 10:00), dragon head → ender dragon (飞升 VI, 6:06), 钛块 titanium block → 机械巨人 / Huge Robot, 蓝曜块
cyanisidian block → 水晶战马 with its 水晶骑士 rider — the two non-vanilla bosses are summoned **without** 飞升. Not
consumed by default (`PantheonItem.CONSUME_ON_USE`).

## 高维怀表 `pocket_watch`

Unbreakable. Right-click freezes time — every non-player entity on the server skips its tick and the daylight cycle is
switched off — right-click again resumes it. Also resumes automatically when the holder dies or disconnects. No recipe,
creative only.

Implementation: `TimeStop` keeps the owner plus the previous `daylightCycle` gamerule value, and
`ServerLevelMixin` skips the level's entity tick (`tickNonPassenger` / `tickPassenger`) for every non-player entity while
it is active. Freezing at `Entity#tick` is not enough: `LivingEntity#tick` runs its AI around `super.tick()` and every
entity class overrides `tick()`.

## 新的开始 / A New Beginning

Granted once every titanium piece is in the player's inventory (armour slots included).

## Creative tabs

`transfinite_void:materials` (超限虚空-材料) holds every ore / ingot / block / plate / rod / core / dust / shard.

`transfinite_void:equipment` (超限虚空-装备) starts with the two hand-held artefacts above (万神殿, 高维怀表) and then
lists every tool, weapon and armour piece.

Potions are not in either tab — vanilla's *Food & Drinks* tab generates them from the potion registry (see
[potions.md](potions.md)). The 矿域 portal block has no item form at all (see [dimensions.md](dimensions.md)).
