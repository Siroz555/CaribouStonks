package fr.siroz.cariboustonks.screens.quicknavigation;

import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.features.ui.navigation.NavigationIconResolver;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

final class ItemPreviewWidget extends AbstractWidget {
	static final int SIZE = 44;
	private static final float ITEM_SCALE = 2f;
	private static final int ITEM_SIZE = (int) (16 * ITEM_SCALE);

	private final ItemStack missing = NavigationIconResolver.fallback();
	private @Nullable ItemStack resolved;
	private boolean blank = true;

	ItemPreviewWidget() {
		super(0, 0, SIZE, SIZE, Component.empty());
		this.active = false;
	}

	void update(@Nullable ItemStack resolved, boolean blank) {
		this.resolved = resolved;
		this.blank = blank;
	}

	@Override
	public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int x = this.getX();
		int y = this.getY();

		int frame = blank ? Colors.GRAY_RGB : (resolved != null ? Colors.GREEN_RGB : Colors.RED_RGB);
		graphics.fill(x, y, x + SIZE, y + SIZE, frame);
		graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0xFF202020); // mc

		ItemStack stack = resolved != null ? resolved : (blank ? null : missing);
		if (stack == null) return;

		// Ce n'est pas terrible, en peu pixelisé, mais ça passe
		int offset = (SIZE - ITEM_SIZE) / 2;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + offset, y + offset);
		graphics.pose().scale(ITEM_SCALE, ITEM_SCALE);
		graphics.item(stack, 0, 0);
		graphics.pose().popMatrix();
	}

	@Override
	protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
	}
}
