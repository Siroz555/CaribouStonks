package fr.siroz.cariboustonks.features.misc;

import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.util.Calculator;
import fr.siroz.cariboustonks.util.StonksUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class SignCalculatorFeature extends Feature {
	private static final String INPUT_SIGN_MARKER = "^^^^^^^^^^^^^^^";
	private static final String BESTIARY_SIGN_MARKER = "^^^^^^";
	private static final String BAZAAR_FLIP_MARKER = "^^Flipping^^";
	private static final String SET_NAME_PROMPT = "Enter name";

	private String lastInput = "";
	private double output = -1;
	private Component error = null;

	public SignCalculatorFeature() {
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().misc.signCalculator;
	}

	public boolean canProcess(String[] lines) {
		if (!isEnabled()) return false;

		String marker = lines[1];
		String prompt = lines[2];

		return switch (marker) {
			case INPUT_SIGN_MARKER -> !isSearchPrompt(prompt);
			case BESTIARY_SIGN_MARKER -> !isBestiarySearchPrompt(prompt) && !isSetNamePrompt(prompt);
			case BAZAAR_FLIP_MARKER -> true;
			default -> false;
		};
	}

	public void renderCalculator(GuiGraphicsExtractor graphics, @NonNull String message, int renderX, int renderY) {
		try {
			if (message.startsWith("=")) message = message.substring(1);
			calculate(message);
			render(graphics, message, renderX, renderY);
		} catch (Exception _) {
		}
	}

	public String getOutput(boolean isPrice) {
		if (output == -1) return lastInput;
		if (isPrice) return String.valueOf(Math.round(output * 100d) / 100d); // Decimal et avec exponents
		return Long.toString(Math.round(output));
	}

	private boolean isSearchPrompt(@NonNull String prompt) {
		return prompt.endsWith("your") || prompt.endsWith("query"); // Pour INPUT_SIGN_MARKER (/recipes, /shards)
	}

	private boolean isBestiarySearchPrompt(@NonNull String prompt) {
		return prompt.endsWith("your"); // Pour ESTIARY_SIGN_MARKER (/be)
	}

	private boolean isSetNamePrompt(@NonNull String prompt) {
		return prompt.equals(SET_NAME_PROMPT);
	}

	private void render(GuiGraphicsExtractor graphics, String input, int renderX, int renderY) {
		Component text = output == -1
				? error != null ? error : Component.literal("...").withStyle(ChatFormatting.RED)
				: Component.literal(input + " = " + StonksUtil.DOUBLE_NUMBERS.format(output)).withStyle(ChatFormatting.GREEN);

		graphics.centeredText(MINECRAFT.font, text, renderX, renderY, Colors.WHITE_RGB);
	}

	private void calculate(String message) {
		if (message == null) return;
		if (message.equals(lastInput)) return;
		lastInput = message;

		try {
			output = Calculator.calculate(message);
			error = null;
		} catch (Exception ex) {
			output = -1;
			String detail = ex.getMessage() != null ? ex.getMessage() : "...";
			error = Component.literal(detail).withStyle(ChatFormatting.GOLD);
		}
	}
}
