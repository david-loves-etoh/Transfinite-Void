# 维度 / Dimension — 矿域 / Ore Realm

| Piece | Notes |
|---|---|
| Dimension `transfinite_void:ore_realm` | `data/transfinite_void/dimension_type/ore_realm.json` (min_y 0, height 256, no skylight, end-style sky, no natural mob spawns) + `data/transfinite_void/dimension/ore_realm.json` (generator `transfinite_void:ore_realm`, fixed biome `transfinite_void:ore_realm`). |
| Terrain | `OreRealmChunkGenerator` (`fillFromNoise`): every block is cobblestone, hollowed out by a deterministic sinusoid density field — measured ~17% hollow volume, distributed as blobs throughout the full 256-block height. **y = 0 is a solid bedrock floor** so nothing can fall out of the realm. No carvers, no surface pass, no features; generation is per-block deterministic so it stays thread-safe. |
| Ores | Per-chunk seeded veins of diamond / redstone / emerald / titanium / cyanisidian / stardust / greenraystans ore **plus each of their block forms** (one-block veins for the blocks). Veins only replace cobblestone, so they never fill a hollow. |
| 圆石传送门 | Frame out of `#transfinite_void:ore_realm_portal_frame` (`minecraft:cobblestone`) around a hole of at least 2x3, lit with flint and steel (`UseBlockCallback`). Frames up to 21x21 are accepted, both X- and Z-oriented. **With Immersive Portals installed the frame becomes a real IP portal** (see [below](#immersive-portals-compatibility-位面纵向堆叠)) instead of portal blocks, so you can see through it; without IP the portal block is used — it has no item form (it never shows up in the creative tab) and reuses the vanilla nether-portal swirl texture recoloured to deep blue. |
| Activation | Filling the frame immediately detonates a radius-5 explosion at the matching X/Z coordinates in 矿域 (same Y) and opens a pocket, then builds a complete 2x3 portal — cobblestone ring, portal blocks inside, cleared air around it — three blocks next to the arrival point, so the player never arrives inside solid cobblestone and always has a proper way back. With Immersive Portals the same frame instead spawns an IP portal pair (one at the frame, one at the arrival point) — no portal blocks are placed. |
| Travel | Standing in a portal block teleports to the other side at the same X/Z (10 s cooldown). Arrival also opens a 3x3x3 pocket if the spot is blocked, so suffocation is impossible even if the terrain regrew. Breaking one portal block **or any cobblestone of the frame** collapses the whole portal (flood fill, capped at 256 blocks) and, with Immersive Portals installed, removes both IP portals of the pair as well, so a broken frame never leaves a floating sheet or a dangling portal behind. |

## Portal texture

The portal block reuses the vanilla `nether_portal.png` swirl (a 16x512 animated strip, `mcmeta` animation copied as
well), hue-shifted from purple to roughly 221° deep blue with the original alpha kept, and rendered translucent.

## Immersive Portals compatibility (位面纵向堆叠)

Immersive Portals lists every dimension in its dimension-stack / dimension-selection screens, and resolves the entry
itself (`McHelper.getDimensionName` / `CHelper.getDimensionIconPath`):

| What | IP looks for | What we ship |
|---|---|---|
| Name | translation key `dimension.<namespace>.<path>` — missing → fallback `imm_ptl.a_dimension_of` (`"<mod name> 的位面"`) plus the raw id | `dimension.transfinite_void.ore_realm` = **矿域** / *Ore Realm* in `assets/transfinite_void/lang/{zh_cn,en_us}.json` |
| Icon | texture `assets/<namespace>/textures/dimension/<path>.png`, else the namespace's mod icon | `assets/transfinite_void/textures/dimension/ore_realm.png` — a 200x200 isometric snapshot of the realm (same hollow field, bedrock floor and vein counts as `OreRealmChunkGenerator`, quarter-cut so the hollows and ore veins are visible) |

Because language files are merged across namespaces and IP's blit samples the whole texture (it passes the sample window
as the texture size), a plain lang entry and a 200x200 PNG are all that is needed — nothing else about the dimension
changes, and the mod still works without Immersive Portals installed.

### See-through portals

IP renders a portal by drawing the other dimension through its own portal entities; a block of ours can never be
see-through. So when IP is installed, lighting a cobblestone frame creates **Immersive Portals portal entities** instead
of portal blocks (`io.transfinite_void.compat.ImmersivePortalsCompat`, compiled against IP and only loaded when it is
present):

* the frame side: `Portal.ENTITY_TYPE.create(level)`, oriented along the frame (`axisW` = frame width direction,
  `axisH` = up), sized to the interior, destination = the arrival point in the other dimension;
* the arrangement is completed with IP's own `PortalManipulation.completeBiWayBiFacedPortal`, which adds a **flipped
  twin at the same spot** (so both faces of the frame look into the other dimension and can be entered) plus the
  **reversed pair in the destination dimension** — 4 portals in total, exactly like IP's own nether portals;
* both are spawned with the plain `level.addFreshEntity(portal)` (there is no other registration step), IP handles
  teleporting, chunk viewing and rendering;
* the arrival crater/pocket is always cleared **in the destination dimension**, never in the dimension the frame was
  built in, so lighting a frame can never blow up its own frame;
* breaking any frame cobblestone removes all of them again (`removePortalsNear` around the frame and around the matching
  position in the other dimension).

Frames work in both directions: a frame built in 矿域 leads back to the overworld (`OreRealmPortal.counterpart` — 矿域
from anywhere else, the overworld from 矿域), at the same X/Z. Note that in 矿域 cobblestone is both the wall *and* the
frame material, so **the smallest valid rectangle wins**: a large carved-out air pocket around the frame can otherwise
pass the ring check and turn into a giant portal.

Without IP the frame is filled with `transfinite_void:ore_realm_portal` blocks exactly as before (also in both
directions), so the feature degrades gracefully. IP is only a `compileOnly` dependency
(`modCompileOnly "maven.modrinth:immersiveportals:…"` in `build.gradle`, plus `modLocalRuntime` entries so dev runs can
exercise it); nothing of it is bundled into the jar.

Sodium does not interact with this at all: it only replaces the vanilla chunk renderer, and the ore realm uses ordinary
vanilla chunk data, so no extra work is required there (see-through rendering is IP's own code path, already compatible
with Sodium).

## Notes

* Coordinate scale is 1:1 — the arrival point is the same X/Z as the source portal, so a portal at y=70 lands at y=70.
* The generator is registered as a chunk generator codec (`BuiltInRegistries.CHUNK_GENERATOR`), referenced by the
  datapack dimension JSON.
* Ores documented in [ores.md](ores.md).
