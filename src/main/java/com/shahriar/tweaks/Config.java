package com.shahriar.tweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Settings, saved to config/shahriarstweaks.json. Every feature is off until you switch it on. */
public class Config {
	private static final Logger LOGGER = LoggerFactory.getLogger("shahriarstweaks");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public boolean hideHelp = false;
	public boolean hotbarKeysInSearch = false;
	public boolean screenshotButtons = false;

	private static Config instance = new Config();

	public static Config get() {
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("shahriarstweaks.json");
	}

	public static void load() {
		if (!Files.exists(path())) {
			return;
		}

		try {
			Config loaded = GSON.fromJson(Files.readString(path()), Config.class);

			if (loaded != null) {
				instance = loaded;
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Could not read the config, using defaults", e);
		}
	}

	public static void save() {
		try {
			Files.writeString(path(), GSON.toJson(instance));
		} catch (IOException e) {
			LOGGER.warn("Could not save the config", e);
		}
	}
}
