package io.transfinite_void.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.transfinite_void.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 矿域 / Ore Realm — a solid sea of cobblestone with winding hollows, sprinkled with every tier's ore (and its block
 * form).
 * <p>
 * The realm is generated deterministically from the block coordinates, so chunk generation stays thread-safe: a
 * sinusoid density field carves the hollows, then a per-chunk seeded random spreads the ore veins.
 */
public class OreRealmChunkGenerator extends ChunkGenerator {
	public static final MapCodec<OreRealmChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource)
	).apply(instance, OreRealmChunkGenerator::new));

	public static final int MIN_Y = 0;
	public static final int HEIGHT = 256;
	/** Hollows appear where the sinusoid field exceeds this value (~15% of the volume). */
	private static final double HOLLOW_THRESHOLD = 0.85D;

	private static final BlockState COBBLESTONE = Blocks.COBBLESTONE.defaultBlockState();
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();
	/** 基岩地板: nothing can fall out of the realm. */
	private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();

	private static List<Vein> veins;

	public OreRealmChunkGenerator(BiomeSource biomeSource) {
		super(biomeSource);
	}

	@Override
	protected MapCodec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	@Override
	public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
			StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
		// Hollows are generated directly in fillFromNoise.
	}

	@Override
	public void buildSurface(WorldGenRegion region, StructureManager structureManager, RandomState randomState,
			ChunkAccess chunk) {
		// Every block is placed by fillFromNoise, there is no surface pass.
	}

	@Override
	public void spawnOriginalMobs(WorldGenRegion region) {
	}

	@Override
	public int getGenDepth() {
		return HEIGHT;
	}

	@Override
	public int getSeaLevel() {
		return MIN_Y;
	}

	@Override
	public int getMinY() {
		return MIN_Y;
	}

	@Override
	public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState,
			StructureManager structureManager, ChunkAccess chunk) {
		ChunkPos chunkPos = chunk.getPos();
		int baseX = chunkPos.getMinBlockX();
		int baseZ = chunkPos.getMinBlockZ();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				int worldX = baseX + x;
				int worldZ = baseZ + z;

				for (int y = MIN_Y; y < MIN_Y + HEIGHT; y++) {
					cursor.set(worldX, y, worldZ);

					BlockState state;

					if (y == MIN_Y) {
						// The realm is open to the void at y = 0, so the bottom layer is unbreakable bedrock.
						state = BEDROCK;
					} else {
						state = isHollow(worldX, y, worldZ) ? AIR : COBBLESTONE;
					}

					chunk.setBlockState(cursor, state, false);
				}
			}
		}

		placeOres(chunk, chunkPos);

		return CompletableFuture.completedFuture(chunk);
	}

	/** Sinusoid density field: two interfering wave sums plus a vertical component. */
	private static boolean isHollow(int x, int y, int z) {
		double first = Math.sin(x * 0.09D) * Math.cos(y * 0.13D)
				+ Math.sin(z * 0.11D + y * 0.07D) * Math.cos(x * 0.05D - z * 0.09D);
		double second = Math.sin((x + z) * 0.07D + y * 0.15D) * Math.cos(x * 0.03D - y * 0.11D);

		return first + second * 0.6D > HOLLOW_THRESHOLD;
	}

	private static void placeOres(ChunkAccess chunk, ChunkPos chunkPos) {
		RandomSource random = RandomSource.create(chunkPos.toLong() * 328415773L + 0x5DEECE66DL);
		int baseX = chunkPos.getMinBlockX();
		int baseZ = chunkPos.getMinBlockZ();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

		for (Vein vein : veins()) {
			for (int attempt = 0; attempt < vein.count(); attempt++) {
				int centreX = baseX + random.nextInt(16);
				int centreZ = baseZ + random.nextInt(16);
				int centreY = MIN_Y + 8 + random.nextInt(HEIGHT - 16);

				for (int blob = 0; blob < vein.size(); blob++) {
					int x = centreX + random.nextInt(3) - 1;
					int y = centreY + random.nextInt(3) - 1;
					int z = centreZ + random.nextInt(3) - 1;

					if (x < baseX || x >= baseX + 16 || z < baseZ || z >= baseZ + 16 || y < MIN_Y
							|| y >= MIN_Y + HEIGHT) {
						continue;
					}

					cursor.set(x, y, z);

					// Only cobblestone is replaced, so veins never flood the hollows.
					if (chunk.getBlockState(cursor).is(Blocks.COBBLESTONE)) {
						chunk.setBlockState(cursor, vein.state(), false);
					}
				}
			}
		}
	}

	/** Ore list, resolved lazily because the mod blocks are only registered after this class is loaded. */
	private static synchronized List<Vein> veins() {
		if (veins == null) {
			veins = List.of(
					vein(Blocks.DIAMOND_ORE, 10, 6),
					vein(Blocks.REDSTONE_ORE, 12, 7),
					vein(Blocks.EMERALD_ORE, 6, 4),
					vein(ModBlocks.TITANIUM_ORE, 10, 5),
					vein(ModBlocks.CYANISIDIAN_ORE, 8, 4),
					vein(ModBlocks.STARDUST_ORE, 6, 4),
					vein(ModBlocks.GREENRAYSTANS_ORE, 5, 3),
					// the block forms of every ore
					vein(Blocks.DIAMOND_BLOCK, 2, 1),
					vein(Blocks.REDSTONE_BLOCK, 2, 1),
					vein(Blocks.EMERALD_BLOCK, 2, 1),
					vein(ModBlocks.TITANIUM_BLOCK, 2, 1),
					vein(ModBlocks.CYANISIDIAN_BLOCK, 2, 1),
					vein(ModBlocks.STARDUST_BLOCK, 2, 1),
					vein(ModBlocks.GREENRAYSTANS_BLOCK, 2, 1));
		}

		return veins;
	}

	private static Vein vein(Block block, int count, int size) {
		return new Vein(block.defaultBlockState(), count, size);
	}

	@Override
	public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState randomState) {
		return MIN_Y + HEIGHT - 1;
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
		BlockState[] column = new BlockState[level.getHeight()];
		Arrays.fill(column, COBBLESTONE);

		return new NoiseColumn(level.getMinBuildHeight(), column);
	}

	@Override
	public void addDebugScreenInfo(List<String> lines, RandomState randomState, BlockPos pos) {
	}

	private record Vein(BlockState state, int count, int size) {
	}
}
