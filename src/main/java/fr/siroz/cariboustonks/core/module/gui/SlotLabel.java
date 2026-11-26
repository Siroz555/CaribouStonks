package fr.siroz.cariboustonks.core.module.gui;

import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

/**
 * A short text displayed in a corner of an item slot
 */
public record SlotLabel(@NonNull Component text, @NonNull Position position) {

	public enum Position {
		TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
	}

	@NonNull
	public static SlotLabel of(@NonNull Component text, @NonNull Position position) {
		return new SlotLabel(text, position);
	}

	@NonNull
	public static SlotLabel of(@NonNull String text, int color, @NonNull Position position) {
		return new SlotLabel(Component.literal(text).withColor(color), position);
	}
}
