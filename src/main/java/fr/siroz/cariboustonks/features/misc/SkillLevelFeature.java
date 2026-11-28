package fr.siroz.cariboustonks.features.misc;

import fr.siroz.cariboustonks.core.component.SlotLabelComponent;
import fr.siroz.cariboustonks.core.component.TooltipAppenderComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.SlotLabel;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.core.skyblock.SkillLevelCalculator;
import fr.siroz.cariboustonks.core.skyblock.SkillLevelCalculator.SkillLevel;
import fr.siroz.cariboustonks.util.ItemUtil;
import fr.siroz.cariboustonks.util.StringUtil;
import java.util.List;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

public class SkillLevelFeature extends Feature {
	private static final Pattern TITLE_PATTERN = Pattern.compile("^Your Skills");
	private static final MatcherTrait TRAIT = MatcherTrait.pattern(TITLE_PATTERN);

	private static final String MAX_LEVEL_LINE = "Max Skill level reached!";
	// Nombre de lignes check après "MAX_LEVEL_LINE" pour la ligne de barre (XP total)
	private static final int MAX_LINES_AFTER_MAX_LEVEL = 3;
	private static final Pattern TOTAL_XP_PATTERN = Pattern.compile("\\d+(?:\\.\\d+)?");
	private static final int PROGRESS_BAR_LENGTH = 20;

	private static final int NO_LEVEL = Colors.RED_RGB;
	private static final int PROGRESS_LEVEL = Colors.YELLOW_RGB;
	private static final int MAX_LEVEL = Colors.GOLD_RGB;

	// Skills qui utilisent la table XP standard (1-60 + overflow)
	private static final Set<String> OVERFLOW_SKILLS = Set.of(
			"Combat", "Farming", "Mining", "Fishing", "Foraging", "Enchanting", "Alchemy",
			"Carpentry", "Taming"
	);

	public SkillLevelFeature(int priority) {
		this.addComponent(SlotLabelComponent.class, SlotLabelComponent.builder()
				.trait(TRAIT)
				.surfaces(Surface.CONTAINER)
				.provider(this::labelFor)
				.build());
		this.addComponent(TooltipAppenderComponent.class, TooltipAppenderComponent.builder()
				.trait(TRAIT)
				.priority(priority)
				.appender((_, itemStack, lines) -> {
					SkillLevel skillLevel = readSkillLevel(itemStack, itemStack.getHoverName().getString());
					if (skillLevel != null) {
						appendOverflowTooltip(skillLevel, lines);
					}
				})
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().misc.moreSkillLevelInfo;
	}

	private @Nullable SlotLabel labelFor(ItemStack stack, int slotIndex) {
		int row = slotIndex / 9;
		if (row < 1 || row > 4) return null; // Bordure et boutons
		if (stack.getItem() == Items.STAINED_GLASS_PANE.black()) return null;

		String name = stack.getHoverName().getString();
		if (name.equals("Dungeoneering")) return null;

		int lastSpace = name.lastIndexOf(' ');
		if (lastSpace == -1) {
			return SlotLabel.of(Component.literal("0").withColor(NO_LEVEL), SlotLabel.Position.BOTTOM_LEFT);
		}

		// Uniquement > au niveau max, pour voir le total XP
		SkillLevel skillLevel = readSkillLevel(stack, name);
		if (skillLevel != null) {
			return SlotLabel.of(String.valueOf(skillLevel.level()), MAX_LEVEL, SlotLabel.Position.BOTTOM_LEFT);
		}

		int level = StringUtil.parseRomanNumeral(name.substring(lastSpace + 1));
		int color = ItemUtil.getLoreLineIf(stack, s -> s.contains(MAX_LEVEL_LINE)) != null ? MAX_LEVEL : PROGRESS_LEVEL;

		return SlotLabel.of(String.valueOf(level), color, SlotLabel.Position.BOTTOM_LEFT);
	}

	/**
	 * Calcule le niveau réel d'un skill uniquement s'il est au niveau max,
	 * car c'est le seul cas où le menu affiche son XP totale.
	 *
	 * @return {@code null} skill unsupported, no max level, ou le check du lore fail
	 */
	private static @Nullable SkillLevel readSkillLevel(ItemStack stack, String hoverName) {
		int firstSpace = hoverName.indexOf(' ');
		String skillName = firstSpace == -1 ? hoverName : hoverName.substring(0, firstSpace);
		if (!OVERFLOW_SKILLS.contains(skillName)) return null;

		OptionalLong totalXp = readTotalXp(ItemUtil.getLore(stack));
		if (totalXp.isEmpty()) return null;

		return SkillLevelCalculator.fromTotalXp(totalXp.getAsLong());
	}

	private static OptionalLong readTotalXp(List<Component> lore) {
		int maxLine = -1;
		for (int i = 0; i < lore.size(); i++) {
			if (lore.get(i).getString().contains(MAX_LEVEL_LINE)) {
				maxLine = i;
				break;
			}
		}
		if (maxLine == -1) return OptionalLong.empty();

		int end = Math.min(lore.size(), maxLine + 1 + MAX_LINES_AFTER_MAX_LEVEL);
		for (int i = maxLine + 1; i < end; i++) {
			String line = lore.get(i).getString().strip();
			String xp = line.substring(line.lastIndexOf(' ') + 1).replace(",", "");
			if (!TOTAL_XP_PATTERN.matcher(xp).matches()) continue; // Pas la ligne de barre
			// XP totale est affichée avec une décimale ("975,745,601.2"), la partie entière est conservé
			return OptionalLong.of((long) Double.parseDouble(xp));
		}

		return OptionalLong.empty();
	}

	private static void appendOverflowTooltip(SkillLevel skillLevel, List<Component> lines) {
		lines.add(Component.empty());
		lines.add(Component.empty()
				.append(Component.literal("Level: ").withColor(Colors.GRAY_RGB))
				.append(Component.literal(String.valueOf(skillLevel.level())).withColor(MAX_LEVEL)));
		lines.add(Component.empty()
				.append(Component.literal("Progress to Level " + (skillLevel.level() + 1) + ": ").withColor(Colors.GRAY_RGB))
				.append(Component.literal(String.format(Locale.ENGLISH, "%.1f%%", skillLevel.progress() * 100)).withColor(Colors.YELLOW_RGB)));
		lines.add(Component.empty()
				.append(progressBar(skillLevel.progress()))
				.append(Component.literal(" " + formatXp(skillLevel.xpIntoLevel())).withColor(Colors.YELLOW_RGB))
				.append(Component.literal("/").withColor(Colors.GOLD_RGB))
				.append(Component.literal(formatXp(skillLevel.xpForNextLevel())).withColor(Colors.YELLOW_RGB)));
	}

	private static MutableComponent progressBar(double progress) {
		int filled = (int) Math.round(Math.clamp(progress, 0.0, 1.0) * PROGRESS_BAR_LENGTH);
		return Component.empty()
				.append(barSegment(filled, Colors.GREEN_RGB))
				.append(barSegment(PROGRESS_BAR_LENGTH - filled, Colors.WHITE_RGB));
	}

	private static MutableComponent barSegment(int length, int color) {
		return Component.literal(" ".repeat(length))
				.withColor(color)
				.withStyle(style -> style.withStrikethrough(true));
	}

	private static String formatXp(long xp) {
		return String.format(Locale.ENGLISH, "%,d", xp);
	}
}
