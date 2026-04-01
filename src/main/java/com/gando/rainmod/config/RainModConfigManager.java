package com.gando.rainmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RainModConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private RainModConfigManager() {}

	public static RainModConfig loadOrCreate(RainModConfig defaults) {
		Path configDir = FabricLoader.getInstance().getConfigDir();
		Path configPath = configDir.resolve("rainmod.json");

		try {
			if (Files.exists(configPath)) {
				try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
					RainModConfig loaded = GSON.fromJson(reader, RainModConfig.class);
					return loaded != null ? loaded : defaults;
				} catch (JsonSyntaxException ignored) {
					// Fall back to defaults if the user config is corrupted.
				}
			}

			// Write defaults.
			createDirectoriesIfMissing(configDir);
			try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
				GSON.toJson(defaults, writer);
			}
		} catch (IOException e) {
			// If config IO fails, still keep the mod usable with defaults.
		}

		return defaults;
	}

	private static void createDirectoriesIfMissing(Path dir) throws IOException {
		if (!Files.exists(dir)) {
			Files.createDirectories(dir);
		}
	}
}

