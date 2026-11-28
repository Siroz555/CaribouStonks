package fr.siroz.cariboustonks.features.misc;

import fr.siroz.cariboustonks.core.component.TooltipAppenderComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.util.TimeUtil;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CalendarAndEventsDateFeature extends Feature {
	// Menu "Calendar and Events" et vue d'un mois du calendrier ("Autumn, Year 528")
	private static final Pattern TITLE_PATTERN = Pattern.compile("^(?:Calendar and Events|.+, Year \\d+)$");

	private static final String STARTS_IN = "Starts in:";
	private static final String TIMER_SUFFIX = " (";

	public CalendarAndEventsDateFeature(int priority) {
		this.addComponent(TooltipAppenderComponent.class, TooltipAppenderComponent.builder()
				.priority(priority)
				.trait(MatcherTrait.pattern(TITLE_PATTERN))
				.appender((slot, _, lines) -> {
					if (slot != null && !(slot.container instanceof Inventory)) {
						appendDates(lines);
					}
				})
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().misc.calendarAndEventsDateTooltip;
	}

	private static void appendDates(List<Component> lines) {
		// Index 0 = nom de l'item
		for (int i = 1; i < lines.size(); i++) {
			String text = lines.get(i).getString();
			if (!text.contains(STARTS_IN) && !text.contains(TIMER_SUFFIX)) continue;

			Duration remaining = TimeUtil.extractDuration(text);
			if (remaining.isZero()) continue;

			// +30s puis troncature à la minute, arrondi à la minute la plus proche.
			// Le timer du jeu n'est pas précis à la seconde
			Instant date = Instant.now().plus(remaining).plusSeconds(30).truncatedTo(ChronoUnit.MINUTES);

			lines.add(i + 1, Component.literal(TimeUtil.formatInstant(date, TimeUtil.DATE_TIME_FULL))
					.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
			i++; // Saute la ligne insérée
		}
	}
}
