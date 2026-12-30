package com.mmh1146.panoramaswitcher;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class PanoramaSwitcherConfig {
	public static final String VANILLA_PANORAMA = "minecraft";

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("panoramas-switcher.json");

	private static String panorama = VANILLA_PANORAMA;

	public static String getPanorama() {
		return panorama;
	}

	public static void setPanorama(String panorama) {
		PanoramaSwitcherConfig.panorama = panorama;
		save();
	}

	public static void load() {
		try {
			if (Files.exists(CONFIG_PATH)) {
				JsonObject json = GSON.fromJson(Files.readString(CONFIG_PATH), JsonObject.class);
				String value = json.get("panorama").getAsString();
				if (!value.isBlank()) {
					panorama = value;
				}
			}
		} catch (Exception e) {
			PanoramasSwitcher.LOGGER.warn("Failed to load panoramas-switcher config", e);
		}
	}

	private static void save() {
		try {
			JsonObject json = new JsonObject();
			json.addProperty("panorama", panorama);
			Files.writeString(CONFIG_PATH, GSON.toJson(json));
		} catch (IOException e) {
			PanoramasSwitcher.LOGGER.warn("Failed to save panoramas-switcher config", e);
		}
	}
}
