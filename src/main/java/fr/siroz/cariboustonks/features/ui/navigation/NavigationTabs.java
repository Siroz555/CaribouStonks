package fr.siroz.cariboustonks.features.ui.navigation;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public final class NavigationTabs {
	public static final int TABS_PER_ROW = 7;
	public static final int SLOT_COUNT = TABS_PER_ROW * 2;
	public static final int TAB_SIZE = 26;
	public static final int TAB_SPACING = 25;
	public static final int ICON_OFFSET_X = 5;
	public static final int ICON_OFFSET_Y_TOP = 7;
	public static final int ICON_OFFSET_Y_BOTTOM = 2; // 3

	private static final Identifier[] UNSELECTED = createSprites("unselected");
	private static final Identifier[] SELECTED = createSprites("selected");

	private NavigationTabs() {
	}

	public static boolean isTop(int index) {
		return index < TABS_PER_ROW;
	}

	public static @NonNull Identifier sprite(int index, boolean selected) {
		return selected ? SELECTED[index] : UNSELECTED[index];
	}

	private static Identifier[] createSprites(String state) {
		Identifier[] sprites = new Identifier[SLOT_COUNT];
		for (int i = 0; i < sprites.length; i++) {
			String position = isTop(i) ? "top" : "bottom";
			int tabNumber = i % TABS_PER_ROW + 1;
			sprites[i] = Identifier.withDefaultNamespace(
					"container/creative_inventory/tab_" + position + "_" + state + "_" + tabNumber
			);
		}
		return sprites;
	}
}
