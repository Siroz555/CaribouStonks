package fr.siroz.cariboustonks.screens.quicknavigation;

import fr.siroz.cariboustonks.core.module.color.Color;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.features.ui.navigation.NavigationIconResolver;
import fr.siroz.cariboustonks.core.model.NavigationSlotModel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

final class ItemSuggestionsWidget extends AbstractWidget {
	static final int ROW_HEIGHT = 18;
	static final int MAX_ROWS = 6; // 8

	private static final String DEFAULT_NAMESPACE_PREFIX = "minecraft:";
	private static final int HIGHLIGHT_COLOR = Color.fromInt(0x50FFFFFF).asInt();

	private final Font font;
	private final Consumer<String> onPick;
	private List<Suggestion> suggestions = List.of();
	private int highlighted;

	ItemSuggestionsWidget(@NonNull Font font, @NonNull Consumer<String> onPick) {
		super(0, 0, 0, 0, Component.empty());
		this.font = font;
		this.onPick = onPick;
		this.visible = false;
	}

	boolean hasSuggestions() {
		return !suggestions.isEmpty();
	}

	void clear() {
		suggestions = List.of();
		highlighted = 0;
		this.height = 0;
	}

	/**
	 * Recalcule les suggestions pour la saisie en cours.
	 * Les ids dont la clé commence par la saisie passent avant ceux qui la contiennent.
	 */
	void setQuery(@NonNull String rawQuery, int maxRows, @NonNull SuggestionSource source) {
		String query = rawQuery.trim().toLowerCase(Locale.ROOT);
		if (query.startsWith(DEFAULT_NAMESPACE_PREFIX)) {
			query = query.substring(DEFAULT_NAMESPACE_PREFIX.length());
		}
		if (query.isEmpty()) {
			clear();
			return;
		}

		List<SuggestionSource.Candidate> prefixMatches = new ArrayList<>();
		List<SuggestionSource.Candidate> partialMatches = new ArrayList<>();
		for (SuggestionSource.Candidate candidate : source.candidates()) {
			if (candidate.key().startsWith(query)) {
				prefixMatches.add(candidate);
			} else if (candidate.key().contains(query)) {
				partialMatches.add(candidate);
			}
		}
		prefixMatches.sort(Comparator.comparingInt(candidate -> candidate.key().length()));

		List<SuggestionSource.Candidate> matches = Stream.concat(prefixMatches.stream(), partialMatches.stream())
				.limit(maxRows)
				.toList();

		// Inutile de proposer ce qui est déjà saisi
		if (matches.size() == 1 && matches.getFirst().key().equals(query)) {
			clear();
			return;
		}

		List<Suggestion> result = new ArrayList<>(matches.size());
		for (SuggestionSource.Candidate candidate : matches) {
			NavigationSlotModel probe = new NavigationSlotModel("", "", source.type(), candidate.id());
			ItemStack icon = NavigationIconResolver.resolve(probe);
			result.add(new Suggestion(candidate.id(), icon != null ? icon : NavigationIconResolver.fallback()));
		}

		suggestions = List.copyOf(result);
		highlighted = 0;
		this.height = suggestions.size() * ROW_HEIGHT;
	}

	void moveHighlight(int delta) {
		if (!suggestions.isEmpty()) {
			highlighted = Math.floorMod(highlighted + delta, suggestions.size());
		}
	}

	boolean pickHighlighted() {
		if (suggestions.isEmpty()) return false;
		onPick.accept(suggestions.get(highlighted).id());
		return true;
	}

	@Override
	public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics) {
		if (suggestions.isEmpty()) return;

		graphics.nextStratum(); // passe au-dessus, merci NeoForge

		int x = this.getX();
		int y = this.getY();
		graphics.fill(x - 1, y - 1, x + this.width + 1, y + this.height + 1, Colors.GRAY_RGB);
		graphics.fill(x, y, x + this.width, y + this.height, Colors.DARK_GRAY_RGB);

		for (int i = 0; i < suggestions.size(); i++) {
			Suggestion suggestion = suggestions.get(i);
			int rowY = y + i * ROW_HEIGHT;
			int mouseX = graphics.mouseX();
			int mouseY = graphics.mouseY();

			boolean hovered = mouseX >= x && mouseX < x + this.width && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
			if (hovered || i == highlighted) {
				graphics.fill(x, rowY, x + this.width, rowY + ROW_HEIGHT, HIGHLIGHT_COLOR);
			}

			graphics.item(suggestion.stack(), x + 2, rowY + 1);
			String label = font.plainSubstrByWidth(suggestion.id(), this.width - 26);
			graphics.text(font, label, x + 22, rowY + 5, Colors.WHITE.asInt());
		}
	}

	@Override
	public void onClick(@NonNull MouseButtonEvent click, boolean doubled) {
		int row = (int) ((click.y() - this.getY()) / ROW_HEIGHT);
		if (row >= 0 && row < suggestions.size()) {
			highlighted = row;
			pickHighlighted();
		}
	}

	@Override
	protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
	}

	private record Suggestion(String id, ItemStack stack) {
	}
}
