package fr.siroz.cariboustonks.features.ui;

import fr.siroz.cariboustonks.core.component.SlotDecorationComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.util.ItemUtil;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.world.item.Items;

public class SelectedBaitHighlightFeature extends Feature {
	private static final Pattern TITLE_PATTERN = Pattern.compile("^(?:\\(\\d+/\\d+\\) )?Bait Sack");
	private static final Pattern SELECTED = Pattern.compile("Shift-Click to un-favor!", Pattern.CASE_INSENSITIVE);

	public SelectedBaitHighlightFeature() {
		this.addComponent(SlotDecorationComponent.class, SlotDecorationComponent.builder()
				.trait(MatcherTrait.pattern(TITLE_PATTERN))
				.surfaces(Surface.CONTAINER)
				.color((stack, _) -> {
					if (stack.is(Items.STAINED_GLASS_PANE.black())) return null;

					Matcher matcher = ItemUtil.getLoreLineIfMatch(stack, SELECTED);
					return matcher != null ? Colors.GREEN.withAlpha(0.75f) : null;
				})
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().uiAndVisuals.baitSackHighlighter;
	}
}
