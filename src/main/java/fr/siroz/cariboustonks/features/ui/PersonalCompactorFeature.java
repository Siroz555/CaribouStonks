package fr.siroz.cariboustonks.features.ui;

import fr.siroz.cariboustonks.core.component.SlotDecorationComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.module.color.Color;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.util.ItemUtil;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

public class PersonalCompactorFeature extends Feature {
	private static final Pattern TITLE_PATTERN = Pattern.compile("^(?:\\(\\d+/\\d+\\) )?Personal (?:\\w+ )?Compactor.*");
	private static final Pattern ENABLED_PATTERN = Pattern.compile("\\bENABLED\\b"); // borné au cas ou
	private static final Pattern DISABLED_PATTERN = Pattern.compile("\\bDISABLED\\b"); // pareil

	public PersonalCompactorFeature() {
		this.addComponent(SlotDecorationComponent.class, SlotDecorationComponent.builder()
				.trait(MatcherTrait.pattern(TITLE_PATTERN))
				.surfaces(Surface.CONTAINER)
				.color((stack, _) -> this.highlight(stack))
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().uiAndVisuals.personalCompactorHighlighter;
	}

	@Nullable
	private Color highlight(ItemStack itemStack) {
		if (itemStack == null || itemStack.is(Items.STAINED_GLASS_PANE.black())) return null;

		List<Component> lore = ItemUtil.getLore(itemStack);
		if (lore.isEmpty()) return null;

		String concatenatedLore = ItemUtil.concatenateLore(lore);
		if (ENABLED_PATTERN.matcher(concatenatedLore).find()) return Colors.GREEN.withAlpha(0.5f);
		if (DISABLED_PATTERN.matcher(concatenatedLore).find()) return Colors.RED.withAlpha(0.5f);
		return null;
	}
}
