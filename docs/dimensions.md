# 维度 / Dimension — 矿域 / Ore Realm

| Piece | Notes |
|---|---|
| Dimension `transfinite_void:ore_realm` | `data/transfinite_void/dimension_type/ore_realm.json` (min_y 0, height 256, no skylight, end-style sky, no natural mob spawns) + `data/transfinite_void/dimension/ore_realm.json` (generator `transfinite_void:ore_realm`, fixed biome `transfinite_void:ore_realm`). |
| Terrain | `OreRealmChunkGenerator` (`fillFromNoise`): every block is cobblestone, hollowed out by a deterministic sinusoid density field — measured ~17% hollow volume, distributed as blobs throughout the full 256-block height. **y = 0 is a solid bedrock floor** so nothing can fall out of the realm. No carvers, no surface pass, no features; generation is per-block deterministic so it stays thread-safe. |
| Ores | Per-chunk seeded veins of diamond / redstone / emerald / titanium / cyanisidian / stardust / greenraystans ore **plus each of their block forms** (one-block veins for the blocks). Veins only replace cobblestone, so they never fill a hollow. |
| 圆石传送门 | Frame out of `#transfinite_void:ore_realm_portal_frame` (`minecraft:cobblestone`) around a hole of at least 2x3, lit with flint and steel (`UseBlockCallback`). Frames up to 21x21 are accepted, both X- and Z-oriented. The portal block has no item form (it never shows up in the creative tab) and reuses the vanilla nether-portal swirl texture recoloured to deep blue. |
| Activation | Filling the frame immediately detonates a radius-5 explosion at the matching X/Z coordinates in 矿域 (same Y), then builds a complete 2x3 portal — cobblestone ring, portal blocks inside, cleared air around it — three blocks next to the arrival point, so the player never arrives inside solid cobblestone and always has a proper way back. |
| Travel | Standing in a portal block teleports to the other side at the same X/Z (10 s cooldown). Arrival also opens a 3x3x3 pocket if the spot is blocked, so suffocation is impossible even if the terrain regrew. Breaking one portal block **or any cobblestone of the frame** collapses the whole portal (flood fill, capped at 256 blocks), so a broken frame never leaves a floating sheet behind. |

## Portal texture

The portal block reuses the vanilla `nether_portal.png` swirl (a 16x512 animated strip, `mcmeta` animation copied as
well), hue-shifted from purple to roughly 221° deep blue with the original alpha kept, and rendered translucent.

## Notes

* Coordinate scale is 1:1 — the arrival point is the same X/Z as the source portal, so a portal at y=70 lands at y=70.
* The generator is registered as a chunk generator codec (`BuiltInRegistries.CHUNK_GENERATOR`), referenced by the
  datapack dimension JSON.
* Ores documented in [ores.md](ores.md).
