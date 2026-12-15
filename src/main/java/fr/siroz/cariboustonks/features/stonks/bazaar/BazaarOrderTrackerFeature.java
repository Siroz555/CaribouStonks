package fr.siroz.cariboustonks.features.stonks.bazaar;

import fr.siroz.cariboustonks.core.component.SlotLabelComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.SlotLabel;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.util.ItemUtil;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class BazaarOrderTrackerFeature extends Feature {
	private static final Pattern TITLE_PATTERN = Pattern.compile("(?:Co-op|Your) Bazaar Orders");
	private static final MatcherTrait TRAIT = MatcherTrait.pattern(TITLE_PATTERN);

	private static final Pattern FILLED_PATTERN = Pattern.compile("Filled: \\S+ \\(?([\\d.]+)%\\)?!?");
	private static final Pattern CLAIM_PATTERN = Pattern.compile("^(?:Shift )?(?:Left-click|Click) to claim");

	private static final String EXPIRING_PREFIX = "Expires in";
	private static final String FILLED_PREFIX = "Filled:";
	private static final String EXPIRED = "Expired!";

	private static final SlotLabel LABEL_EXPIRED = icon("✖", Colors.RED_RGB);
	private static final SlotLabel LABEL_EXPIRING = icon("⌛", Colors.GOLD_RGB);
	private static final SlotLabel LABEL_PARTIAL = icon("%", Colors.YELLOW_RGB);
	private static final SlotLabel LABEL_DONE = icon("✔", Colors.GREEN_RGB);

	public BazaarOrderTrackerFeature() {
		this.addComponent(SlotLabelComponent.class, SlotLabelComponent.builder()
				.trait(TRAIT)
				.surfaces(Surface.CONTAINER)
				.provider(this::labelFor)
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().general.stonks.bazaarOrderTracker;
	}

	private @Nullable SlotLabel labelFor(ItemStack stack, int slotIndex) {
		if (slotIndex < 10) return null; // Ligne du haut
		int column = slotIndex % 9;
		if (column == 0 || column == 8) return null; // Colonnes gauche/droite

		List<Component> lines = ItemUtil.getLore(stack);
		if (lines.isEmpty()) return null;

		double filled = -1;
		boolean expired = false;
		boolean expiring = false;
		boolean claimable = false;

		for (Component line : lines) {
			String text = line.getString();

			if (text.startsWith(FILLED_PREFIX)) {
				Matcher filledMatcher = FILLED_PATTERN.matcher(text);
				if (filledMatcher.find()) {
					try {
						filled = Double.parseDouble(filledMatcher.group(1));
					} catch (NumberFormatException _) {
					}
				}
			} else if (text.equals(EXPIRED)) {
				expired = true;
			} else if (text.startsWith(EXPIRING_PREFIX)) {
				expiring = true;
			} else if (CLAIM_PATTERN.matcher(text).find()) {
				claimable = true;
			}
		}

		// Priorité = rempli + à réclamer > expiré > expirant
		if (filled >= 0 && claimable) {
			return filled >= 100 ? LABEL_DONE : LABEL_PARTIAL;
		}
		if (expired) return LABEL_EXPIRED;
		if (expiring) return LABEL_EXPIRING;

		return null;
	}

	private static SlotLabel icon(String symbol, int color) {
		return SlotLabel.of(Component.literal(symbol).withColor(color).withStyle(ChatFormatting.BOLD), SlotLabel.Position.TOP_LEFT);
	}
}
