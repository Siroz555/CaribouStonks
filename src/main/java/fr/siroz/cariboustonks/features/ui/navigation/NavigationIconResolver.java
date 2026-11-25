package fr.siroz.cariboustonks.features.ui.navigation;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.model.NavigationSlotModel;
import fr.siroz.cariboustonks.util.ItemUtil;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public final class NavigationIconResolver {

	private NavigationIconResolver() {
	}

	public static @Nullable ItemStack resolve(@NonNull NavigationSlotModel slot) {
		String value = slot.iconValue().trim();
		if (value.isEmpty()) return null;

		try {
			ItemStack stack = switch (slot.iconType()) {
				case VANILLA -> resolveVanilla(value);
				case SKYBLOCK -> resolveSkyBlock(value);
				case SKULL -> resolveSkull(value);
			};
			return stack == null || stack.isEmpty() ? null : stack;
		} catch (RuntimeException ex) {
			CaribouStonks.LOGGER.warn("[NavigationIconResolver] Unable to resolve icon {} '{}'", slot.iconType(), value, ex);
			return null;
		}
	}

	public static @NonNull ItemStack fallback() {
		return new ItemStack(Items.BARRIER);
	}

	private static @Nullable ItemStack resolveVanilla(String itemId) {
		return ItemUtil.getItemById(itemId).map(ItemStack::new).orElse(null);
	}

	public static @NonNull Set<String> skyBlockItemIds() {
		return CaribouStonks.skyBlock().getHypixelDataSource().getSkyBlockItemsIds();
	}

	private static @Nullable ItemStack resolveSkyBlock(String value) {
		// getItemStack ne renvoie jamais null (fallback BARRIER pour un id inconnu)
		// l'existence de l'id est donc vérifiée avant, sinon un id invalide serait vu comme valide
		String skyBlockItemId = value.toUpperCase(Locale.ENGLISH);
		if (!skyBlockItemIds().contains(skyBlockItemId)) return null;

		return CaribouStonks.skyBlock().getHypixelDataSource().getItemStack(skyBlockItemId);
	}

	private static @Nullable ItemStack resolveSkull(String textureB64) {
		if (!isValidSkullTexture(textureB64)) return null;
		return ItemUtil.createSkull(textureB64);
	}

	private static boolean isValidSkullTexture(String textureB64) {
		try {
			String json = new String(Base64.getDecoder().decode(textureB64), StandardCharsets.UTF_8);
			return json.contains("\"textures\"");
		} catch (Exception _) {
			return false;
		}
	}
}
