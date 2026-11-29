package fr.siroz.cariboustonks.features.reminders;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.component.ContainerOverlayComponent;
import fr.siroz.cariboustonks.core.component.ReminderComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.model.TimedObjectModel;
import fr.siroz.cariboustonks.core.module.gui.ColorHighlight;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.reminder.ReminderDisplay;
import fr.siroz.cariboustonks.core.skyblock.IslandType;
import fr.siroz.cariboustonks.platform.context.PlayerContext;
import fr.siroz.cariboustonks.systems.ReminderSystem;
import fr.siroz.cariboustonks.util.ItemUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.time.Instant;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

public final class StonksAuctionReminderFeature extends Feature {
	private static final Pattern TITLE_PATTERN = Pattern.compile("^Stonks Auction$");

	private static final Pattern NEXT_AUCTION_PATTERN = Pattern.compile("Auction ends in\\s*(?:(\\d+)\\s*h)?\\s*(?:(\\d+)\\s*m)?\\s*(?:(\\d+)\\s*s)?");
	private static final int BID_SLOT = 11;
	private static final String REMINDER_TYPE = "NEXT_STONKS_AUCTION";
	private static final ItemStackTemplate ICON = new ItemStackTemplate(Items.PAPER);
	private static final long ALERT_LEAD_SECONDS = 120L; // 2min, ça va c'est correct
	private static final long ALERT_ROUNDING_TOLERANCE_SECONDS = 10L;

	public StonksAuctionReminderFeature() {
		this.addComponent(ReminderComponent.class, ReminderComponent.builder(REMINDER_TYPE)
				.display(getReminderDisplay())
				.onExpire(this::onReminderExpire)
				.build());

		this.addComponent(ContainerOverlayComponent.class, ContainerOverlayComponent.builder()
				.trait(MatcherTrait.pattern(TITLE_PATTERN))
				.content(this::contentAnalyzer)
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().island() == IslandType.HUB
				&& this.config().general.reminders.stonksAuction;
	}

	private @NonNull List<ColorHighlight> contentAnalyzer(@NonNull Int2ObjectMap<ItemStack> slots) {
		String bidItem = ItemUtil.getConcatenatedLore(slots.get(BID_SLOT));
		Matcher bidItemMatcher = NEXT_AUCTION_PATTERN.matcher(bidItem);
		if (bidItemMatcher.find()) {
			String hoursStr = bidItemMatcher.group(1);
			String minutesStr = bidItemMatcher.group(2);
			String secondsStr = bidItemMatcher.group(3);

			if (hoursStr == null && minutesStr == null && secondsStr == null) {
				return List.of();
			}

			long totalSeconds = 0L;
			if (hoursStr != null) totalSeconds += Long.parseLong(hoursStr) * 3600L;
			if (minutesStr != null) totalSeconds += Long.parseLong(minutesStr) * 60L;
			if (secondsStr != null) totalSeconds += Long.parseLong(secondsStr);

			if (totalSeconds <= ALERT_LEAD_SECONDS + ALERT_ROUNDING_TOLERANCE_SECONDS) {
				return List.of();
			}

			Instant alertAt = Instant.now().plusSeconds(totalSeconds - ALERT_LEAD_SECONDS);

			TimedObjectModel timedObject = new TimedObjectModel(
					"stonksauctions::next",
					"empty",
					alertAt,
					REMINDER_TYPE);

			CaribouStonks.systems()
					.getSystem(ReminderSystem.class)
					.addTimedObject(timedObject, true);
		}

		return List.of();
	}

	private @NonNull ReminderDisplay getReminderDisplay() {
		return ReminderDisplay.of(
				Component.literal("Stonks Auction").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD, ChatFormatting.UNDERLINE),
				Component.literal("Diaz Stonks Auction").withStyle(ChatFormatting.DARK_PURPLE),
				ICON
		);
	}

	private void onReminderExpire(@NonNull TimedObjectModel timedObject) {
		MutableComponent message = Component.empty()
				.append(Component.literal("[Stonks Auction] ").withStyle(ChatFormatting.LIGHT_PURPLE))
				.append(Component.literal("Diaz Stonks Auction Ends Soon!").withStyle(ChatFormatting.DARK_PURPLE))
				.append(Component.literal(" CLICK").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
				.withStyle(style -> style
						.withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to Warp stonks").withStyle(ChatFormatting.YELLOW)))
						.withClickEvent(new ClickEvent.RunCommand("/warp stonks")));
		MutableComponent notification = Component.empty()
				.append(Component.literal("Stonks Auction").withStyle(ChatFormatting.LIGHT_PURPLE))
				.append(Component.literal("\n"))
				.append(Component.literal("Diaz Stonks Auction Ends Soon!").withStyle(ChatFormatting.DARK_PURPLE));

		PlayerContext.sendMessageWithPrefix(message);
		PlayerContext.showNotification(notification, ICON.create());
		if (this.config().general.reminders.playSound) {
			PlayerContext.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1f, 1f);
		}
	}
}
