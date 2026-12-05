package io.transfinite_void.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.transfinite_void.TransfiniteVoid;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 模组配置 / Mod config — {@code config/transfinite_void.json}.
 * <p>
 * Loaded from {@link TransfiniteVoid#onInitialize()}. Missing keys fall back to the defaults below, and the file is
 * rewritten on load so keys added by a mod update show up in an existing file.
 */
public final class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static ModConfig instance = new ModConfig();

	/** 机械巨人在岩浆中是否被削弱：护甲降到 5、近战降到 2、受到的伤害 ×3（默认 false）。 */
	public boolean lavaCanNerf = false;

	/** 机械巨人在其它模组的流体中是否被削弱（默认 false）。 */
	public boolean otherLiquidsCanNerf = false;

	public static ModConfig get() {
		return instance;
	}

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(TransfiniteVoid.MOD_ID + ".json");

		try {
			ModConfig defaults = new ModConfig();

			if (Files.notExists(path)) {
				save(path, defaults);
				instance = defaults;
				return;
			}

			ModConfig loaded = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), ModConfig.class);
			instance = loaded == null ? defaults : loaded;

			// rewrite so keys added by a mod update appear in an existing file
			save(path, instance);
		} catch (IOException | RuntimeException exception) {
			TransfiniteVoid.LOGGER.error("Could not read {}, using defaults", path, exception);
			instance = new ModConfig();
		}
	}

	private static void save(Path path, ModConfig config) throws IOException {
		Files.createDirectories(path.getParent());
		Files.writeString(path, GSON.toJson(config), StandardCharsets.UTF_8);
	}
}
