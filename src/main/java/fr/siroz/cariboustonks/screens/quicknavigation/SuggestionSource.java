package fr.siroz.cariboustonks.screens.quicknavigation;

import fr.siroz.cariboustonks.features.ui.navigation.NavigationIconType;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

record SuggestionSource(@NonNull NavigationIconType type, @NonNull List<Candidate> candidates) {

	record Candidate(String id, String key) {
	}

	static @NonNull SuggestionSource vanilla() {
		return VanillaHolder.INSTANCE;
	}

	static @NonNull SuggestionSource skyBlock(@NonNull Collection<String> skyBlockItemIds) {
		List<Candidate> candidates = skyBlockItemIds.stream()
				.sorted()
				.map(id -> new Candidate(id, id.toLowerCase(Locale.ENGLISH)))
				.toList();
		return new SuggestionSource(NavigationIconType.SKYBLOCK, candidates);
	}

	private static final class VanillaHolder {
		private static final SuggestionSource INSTANCE = new SuggestionSource(
				NavigationIconType.VANILLA,
				BuiltInRegistries.ITEM.keySet().stream()
						.filter(id -> !id.getPath().equals("air"))
						.sorted()
						.map(VanillaHolder::toCandidate)
						.toList()
		);

		private static Candidate toCandidate(Identifier id) {
			return new Candidate(id.toString(), id.getPath());
		}
	}
}
