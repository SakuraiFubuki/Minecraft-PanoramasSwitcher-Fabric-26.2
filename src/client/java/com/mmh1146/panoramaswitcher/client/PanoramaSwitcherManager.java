package com.mmh1146.panoramaswitcher.client;

import com.mmh1146.panoramaswitcher.PanoramaSwitcherConfig;
import com.mmh1146.panoramaswitcher.PanoramasSwitcher;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class PanoramaSwitcherManager {
	public static final Identifier VANILLA_PANORAMA = Identifier.withDefaultNamespace("textures/gui/title/background/panorama");
	public static final Identifier VANILLA_OVERLAY = Identifier.withDefaultNamespace("textures/gui/title/background/panorama_overlay.png");

	private static final Map<String, String> VERSION_LABELS = Map.ofEntries(
		Map.entry("b1.8", "b1.8 - b1.8.1"),
		Map.entry("1.0", "1.0 - 1.4.7"),
		Map.entry("1.5.1", "1.5.1 - 1.8.9"),
		Map.entry("1.9", "1.9 - 1.10.2"),
		Map.entry("1.11", "1.11 - 1.12.2"),
		Map.entry("1.13", "1.13 - 1.13.2"),
		Map.entry("1.14", "1.14 - 1.14.4"),
		Map.entry("1.15", "1.15 - 1.15.2"),
		Map.entry("1.16", "1.16 - 1.16.5"),
		Map.entry("1.17", "1.17 - 1.17.1"),
		Map.entry("1.18", "1.18 - 1.18.2"),
		Map.entry("1.19", "1.19 - 1.19.4"),
		Map.entry("1.20", "1.20 - 1.20.6"),
		Map.entry("1.21", "1.21 - 1.21.3"),
		Map.entry("1.21.4", "1.21.4"),
		Map.entry("1.21.5", "1.21.5"),
		Map.entry("1.21.6", "1.21.6 - 1.21.8"),
		Map.entry("1.21.9", "1.21.9 - 1.21.10"),
		Map.entry("1.21.11", "1.21.11"),
		Map.entry("26.1", "26.1 - 26.1.2"),
		Map.entry("26.2", "26.2"),
		Map.entry("26.3", "26.3"),
		Map.entry("26.4", "26.4"),
		Map.entry("26.4.1", "26.4.1")
	);
	private static final Map<String, String> UPDATE_NAME_KEYS = Map.ofEntries(
		Map.entry("b1.8", "panoramas-switcher.update.beta_1_8"),
		Map.entry("1.13", "panoramas-switcher.update.1_13"),
		Map.entry("1.14", "panoramas-switcher.update.1_14"),
		Map.entry("1.15", "panoramas-switcher.update.1_15"),
		Map.entry("1.16", "panoramas-switcher.update.1_16"),
		Map.entry("1.17", "panoramas-switcher.update.1_17"),
		Map.entry("1.18", "panoramas-switcher.update.1_18"),
		Map.entry("1.19", "panoramas-switcher.update.1_19"),
		Map.entry("1.20", "panoramas-switcher.update.1_20"),
		Map.entry("1.21", "panoramas-switcher.update.1_21"),
		Map.entry("1.21.4", "panoramas-switcher.update.1_21_4"),
		Map.entry("1.21.5", "panoramas-switcher.update.1_21_5"),
		Map.entry("1.21.6", "panoramas-switcher.update.1_21_6"),
		Map.entry("1.21.9", "panoramas-switcher.update.1_21_9"),
		Map.entry("1.21.11", "panoramas-switcher.update.1_21_11"),
		Map.entry("26.1", "panoramas-switcher.update.26_1"),
		Map.entry("26.2", "panoramas-switcher.update.26_2"),
		Map.entry("26.3", "panoramas-switcher.update.26_3"),
		Map.entry("26.4", "panoramas-switcher.update.26_4")
	);
	private static final Map<String, String> RESOURCE_ALIASES = Map.of("26.4.1", "26.4");
	private static final List<String> BETA_GROUP_IDS = List.of("1.11", "1.9", "1.5.1", "1.0", "b1.8");
	private static final Set<String> BETA_GROUP_SET = Set.copyOf(BETA_GROUP_IDS);
	private static final List<String> V26_4_GROUP_IDS = List.of("26.4.1", "26.4");
	private static final Set<String> V26_4_GROUP_SET = Set.copyOf(V26_4_GROUP_IDS);

	private static final Comparator<String> PANORAMA_COMPARATOR = (a, b) -> {
		int rank = Integer.compare(eraRank(a), eraRank(b));
		if (rank != 0) {
			return rank;
		}
		if (eraRank(a) == 0) {
			return a.compareTo(b);
		}
		String[] partsA = stripEraPrefix(a).split("\\.");
		String[] partsB = stripEraPrefix(b).split("\\.");
		int length = Math.min(partsA.length, partsB.length);
		for (int i = 0; i < length; i++) {
			Integer intA = parseOrNull(partsA[i]);
			Integer intB = parseOrNull(partsB[i]);
			if (intA != null && intB != null && !intA.equals(intB)) {
				return intA.compareTo(intB);
			}
			int compared = partsA[i].compareTo(partsB[i]);
			if (compared != 0) {
				return compared;
			}
		}
		return Integer.compare(partsA.length, partsB.length);
	};

	private static boolean startupApplied = false;
	private static boolean legacyDirtActive = false;
	private static Identifier legacyDirtTexture = null;

	public record Entry(String id, Component label, Identifier previewKey, Identifier previewResource, boolean dirt, List<Entry> children) {
		public boolean isGroup() {
			return !this.children.isEmpty();
		}
	}

	private static int eraRank(String name) {
		if (name.startsWith("classic")) {
			return 0;
		}
		if (name.startsWith("b")) {
			return 1;
		}
		return 2;
	}

	private static String stripEraPrefix(String name) {
		return eraRank(name) == 1 ? name.substring(1) : name;
	}

	private static Integer parseOrNull(String value) {
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	public static List<String> discoverPanoramas() {
		List<String> discovered = new ArrayList<>(Minecraft.getInstance()
			.getResourceManager()
			.listResources("background", id -> id.getPath().endsWith("/panorama_0.png") || id.getPath().endsWith("/dirt.png"))
			.keySet()
			.stream()
			.filter(id -> PanoramasSwitcher.MOD_ID.equals(id.getNamespace()))
			.map(id -> {
				String path = id.getPath();
				return path.substring("background/".length(), path.lastIndexOf('/'));
			})
			.filter(name -> !name.isBlank())
			.distinct()
			.sorted(PANORAMA_COMPARATOR)
			.toList());
		for (Map.Entry<String, String> alias : RESOURCE_ALIASES.entrySet()) {
			if (discovered.contains(alias.getValue()) && !discovered.contains(alias.getKey())) {
				discovered.add(alias.getKey());
			}
		}
		discovered.sort(PANORAMA_COMPARATOR);
		return discovered;
	}

	public static List<Entry> selectionEntries() {
		List<String> discovered = discoverPanoramas();
		Set<String> available = Set.copyOf(discovered);
		List<String> descending = new ArrayList<>(discovered);
		Collections.reverse(descending);
		Set<String> consumed = new HashSet<>();
		List<Entry> entries = new ArrayList<>();
		entries.add(vanillaEntry());
		for (String id : descending) {
			if (consumed.contains(id)) {
				continue;
			}
			if (BETA_GROUP_SET.contains(id)) {
				List<Entry> members = buildGroupMembers(BETA_GROUP_IDS, available);
				if (members.size() > 1) {
					entries.add(groupEntry(
						"group-beta",
						Component.translatable("panoramas-switcher.entry.group.beta"),
						members
					));
					members.forEach(member -> consumed.add(member.id()));
					continue;
				}
			} else if (V26_4_GROUP_SET.contains(id)) {
				List<Entry> members = buildGroupMembers(V26_4_GROUP_IDS, available);
				if (members.size() > 1) {
					entries.add(groupEntry(
						"group-26.4",
						Component.translatable("panoramas-switcher.update.26_4")
							.append(Component.literal(" 26.4 - 26.4.1")),
						members
					));
					members.forEach(member -> consumed.add(member.id()));
					continue;
				}
			}
			entries.add(singleEntry(id));
		}
		return entries;
	}

	private static List<Entry> buildGroupMembers(List<String> orderedIds, Set<String> available) {
		List<Entry> members = new ArrayList<>();
		for (String id : orderedIds) {
			if (available.contains(id)) {
				members.add(singleEntry(id));
			}
		}
		return members;
	}

	private static Entry singleEntry(String id) {
		return new Entry(id, versionLabel(id), previewKey(id), previewResource(id), isLegacyDirt(id), List.of());
	}

	private static Entry vanillaEntry() {
		return new Entry(
			PanoramaSwitcherConfig.VANILLA_PANORAMA,
			versionLabel(PanoramaSwitcherConfig.VANILLA_PANORAMA),
			previewKey(PanoramaSwitcherConfig.VANILLA_PANORAMA),
			Identifier.withDefaultNamespace("textures/gui/title/background/panorama_0.png"),
			false,
			List.of()
		);
	}

	private static Entry groupEntry(String key, Component label, List<Entry> members) {
		Entry preview = members.get(0);
		return new Entry(key, label, previewKey(key), preview.previewResource(), false, List.copyOf(members));
	}

	public static Component versionLabel(String panorama) {
		if (PanoramaSwitcherConfig.VANILLA_PANORAMA.equals(panorama)) {
			return Component.translatable("panoramas-switcher.entry.vanilla");
		}
		if ("classic-0.0.12a-b1.7.3".equals(panorama)) {
			return Component.literal("0.0.12a - b1.7.3");
		}
		String versionRange = VERSION_LABELS.getOrDefault(panorama, panorama);
		String updateNameKey = UPDATE_NAME_KEYS.get(panorama);
		if (updateNameKey != null) {
			return Component.translatable(updateNameKey).append(Component.literal(" " + versionRange));
		}
		return Component.literal(versionRange);
	}

	private static Identifier previewKey(String panorama) {
		String name = PanoramaSwitcherConfig.VANILLA_PANORAMA.equals(panorama) ? "minecraft" : panorama;
		return PanoramasSwitcher.id("preview/" + name);
	}

	private static Identifier previewResource(String panorama) {
		if (isLegacyDirt(panorama)) {
			return dirtTexture(panorama);
		}
		return PanoramasSwitcher.id("background/" + assetId(panorama) + "/panorama_0.png");
	}

	private static String assetId(String panorama) {
		return RESOURCE_ALIASES.getOrDefault(panorama, panorama);
	}

	public static void onTitleScreenInit() {
		if (!startupApplied) {
			startupApplied = true;
			String saved = PanoramaSwitcherConfig.getPanorama();
			if (!PanoramaSwitcherConfig.VANILLA_PANORAMA.equals(saved) && !discoverPanoramas().contains(saved)) {
				PanoramaSwitcherConfig.setPanorama(PanoramaSwitcherConfig.VANILLA_PANORAMA);
			} else if (!PanoramaSwitcherConfig.VANILLA_PANORAMA.equals(saved)) {
				apply(saved);
			}
		}
	}

	public static void apply(String panorama) {
		TextureManager textureManager = Minecraft.getInstance().getTextureManager();
		if (PanoramaSwitcherConfig.VANILLA_PANORAMA.equals(panorama)) {
			legacyDirtActive = false;
			textureManager.registerAndLoad(VANILLA_PANORAMA, new CubeMapTexture(VANILLA_PANORAMA));
			textureManager.registerAndLoad(VANILLA_OVERLAY, new SimpleTexture(VANILLA_OVERLAY));
		} else if (isLegacyDirt(panorama)) {
			Identifier dirtTexture = dirtTexture(panorama);
			textureManager.registerAndLoad(dirtTexture, new SimpleTexture(dirtTexture));
			legacyDirtTexture = dirtTexture;
			legacyDirtActive = true;
		} else {
			legacyDirtActive = false;
			String asset = assetId(panorama);
			textureManager.registerAndLoad(VANILLA_PANORAMA, new CubeMapTexture(PanoramasSwitcher.id("background/" + asset + "/panorama")));
			Identifier overlay = PanoramasSwitcher.id("background/" + asset + "/panorama_overlay.png");
			// 部分版本（如 1.12）没有叠加层文件，回退到原版叠加层
			boolean hasOverlay = Minecraft.getInstance().getResourceManager().getResource(overlay).isPresent();
			textureManager.registerAndLoad(VANILLA_OVERLAY, new SimpleTexture(hasOverlay ? overlay : VANILLA_OVERLAY));
		}
		PanoramaSwitcherConfig.setPanorama(panorama);
		PanoramasSwitcher.LOGGER.info("Switched title panorama to {}", panorama);
	}

	private static Identifier dirtTexture(String panorama) {
		return PanoramasSwitcher.id("background/" + panorama + "/dirt.png");
	}

	private static boolean isLegacyDirt(String panorama) {
		return Minecraft.getInstance().getResourceManager().getResource(dirtTexture(panorama)).isPresent();
	}

	public static boolean isLegacyDirtActive() {
		return legacyDirtActive && legacyDirtTexture != null;
	}

	public static void extractLegacyDirt(GuiGraphicsExtractor graphics, int width, int height) {
		if (legacyDirtTexture != null) {
			Screen.extractMenuBackgroundTexture(graphics, legacyDirtTexture, 0, 0, 0.0F, 0.0F, width, height);
		}
	}
}
