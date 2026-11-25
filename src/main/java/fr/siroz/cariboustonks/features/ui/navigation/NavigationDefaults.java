package fr.siroz.cariboustonks.features.ui.navigation;

import fr.siroz.cariboustonks.core.model.NavigationSlotModel;
import fr.siroz.cariboustonks.core.skyblock.item.HeadTextures;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;

public final class NavigationDefaults {

	private NavigationDefaults() {
	}

	public static @NonNull List<NavigationSlotModel> all() {
		List<NavigationSlotModel> defaults = new ArrayList<>(NavigationTabs.SLOT_COUNT);
		for (int i = 0; i < NavigationTabs.SLOT_COUNT; i++) {
			defaults.add(forSlot(i));
		}
		return List.copyOf(defaults);
	}

	public static @NonNull NavigationSlotModel forSlot(int index) {
		return switch (index) {
			case 0 -> vanilla("Skills", "/skills", "minecraft:netherite_sword");
			case 1 -> vanilla("Collections", "/collections", "minecraft:painting");
			case 2 -> vanilla("Pets", "/pets", "minecraft:bone");
			case 3 -> vanilla("Loadout", "/loadout", "minecraft:armor_stand");
			case 4 -> skull("Sacks", "/sacks", HeadTextures.SACKS);
			case 5 -> skull("Accessories", "/accessories", HeadTextures.ACCESSORIES);
			case 6 -> vanilla("Storage", "/storage", "minecraft:ender_chest");
			//
			case 7 -> skull("Private Island", "/is", HeadTextures.PRIVATE_ISLAND);
			case 8 -> skull("Hub", "/hub", HeadTextures.HUB);
			case 9 -> skull("Garden", "/warp garden", HeadTextures.GARDEN);
			case 10 -> skull("Dungeon Hub", "/warp dungeon_hub", HeadTextures.MORT);
			case 11 -> vanilla("Auction House", "/ah", "minecraft:gold_block");
			case 12 -> skull("Bazaar", "/bz", HeadTextures.BAZAAR);
			case 13 -> vanilla("Crafting Table", "/craft", "minecraft:crafting_table");

			default -> NavigationSlotModel.EMPTY;
		};
	}

	private static NavigationSlotModel vanilla(String name, String command, String itemId) {
		return new NavigationSlotModel(name, command, NavigationIconType.VANILLA, itemId);
	}

	private static NavigationSlotModel skull(String name, String command, String skullTexture) {
		return new NavigationSlotModel(name, command, NavigationIconType.SKULL, skullTexture);
	}
}
