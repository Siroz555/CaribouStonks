package fr.siroz.cariboustonks.features.ui;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.component.SlotDecorationComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.infrastructure.scheduler.TickScheduler;
import fr.siroz.cariboustonks.core.module.color.Color;
import fr.siroz.cariboustonks.core.skyblock.Rarity;
import fr.siroz.cariboustonks.core.skyblock.item.SkyBlockItems;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class ItemRarityBackgroundFeature extends Feature {
	private static final Identifier SPRITE_ID = CaribouStonks.identifier("item_background");

	private final Reference2ReferenceMap<ItemStack, Rarity> cache = new Reference2ReferenceOpenHashMap<>();
	private final int[] colors = new int[Rarity.values().length];
	private final Supplier<TextureAtlasSprite> sprite;

	private float colorsOpacity = -1f;

	public ItemRarityBackgroundFeature() {
		this.sprite = () -> MINECRAFT.getAtlasManager().getAtlasOrThrow(AtlasIds.GUI).getSprite(SPRITE_ID);

		TickScheduler.getInstance().runRepeating(this.cache::clear, 5, TimeUnit.SECONDS);

		this.addComponent(SlotDecorationComponent.class, SlotDecorationComponent.builder()
				.decorator((graphics, x, y, stack, _, _) -> {
					float opacity = this.config().uiAndVisuals.itemRarityBackground.opacity;
					if (opacity <= 0f) return; // Inutile de chercher la rareté ou de dessiner
					if (opacity != colorsOpacity) this.refreshColors(opacity);

					Rarity rarity = this.getRarity(stack);
					if (rarity != Rarity.UNKNOWN) {
						graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
								sprite.get(),
								x, y, 16, 16,
								colors[rarity.ordinal()]
						);
					}
				})
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().uiAndVisuals.itemRarityBackground.enabled;
	}

	private Rarity getRarity(ItemStack stack) {
		Rarity rarity = cache.get(stack);
		if (rarity == null) {
			rarity = SkyBlockItems.getRarity(stack);
			cache.put(stack, rarity);
		}
		return rarity;
	}

	private void refreshColors(float opacity) {
		colorsOpacity = opacity;
		for (Rarity rarity : Rarity.values()) {
			if (rarity != Rarity.UNKNOWN) {
				colors[rarity.ordinal()] = Color.fromTextColor(rarity.getColor()).withAlpha(opacity).asInt();
			}
		}
	}
}
