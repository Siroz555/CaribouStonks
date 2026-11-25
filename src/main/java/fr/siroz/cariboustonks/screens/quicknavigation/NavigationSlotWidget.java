package fr.siroz.cariboustonks.screens.quicknavigation;

import fr.siroz.cariboustonks.core.model.NavigationSlotModel;
import fr.siroz.cariboustonks.features.ui.navigation.NavigationTabs;
import java.time.Duration;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

final class NavigationSlotWidget extends AbstractWidget {
	private static final int ALPHA_EMPTY = 110;
	private static final int ALPHA_FILLED = 255;

	private final int index;
	private final IntConsumer onSelect;
	private boolean selected;
	private boolean empty = true;
	private @Nullable ItemStack icon;

	NavigationSlotWidget(int index, @NonNull IntConsumer onSelect) {
		super(0, 0, NavigationTabs.TAB_SIZE, NavigationTabs.TAB_SIZE, Component.empty());
		this.index = index;
		this.onSelect = onSelect;
	}

	void update(@NonNull NavigationSlotModel config, @Nullable ItemStack icon, boolean selected) {
		this.empty = config.isEmpty();
		this.icon = icon;
		this.selected = selected;

		String tooltip = config.name().isBlank() ? (empty ? "Empty slot" : "No name") : config.name();
		this.setTooltip(Tooltip.create(Component.literal(tooltip)));
		this.setTooltipDelay(Duration.ofMillis(100));
	}

	@Override
	public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int alpha = empty && !selected && !isHoveredOrFocused() ? ALPHA_EMPTY : ALPHA_FILLED;

		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, NavigationTabs.sprite(index, selected),
				this.getX(), this.getY(),
				this.width, this.height,
				ARGB.color(alpha, -1)
		);

		if (icon != null) {
			int offsetY = NavigationTabs.isTop(index) ? NavigationTabs.ICON_OFFSET_Y_TOP : NavigationTabs.ICON_OFFSET_Y_BOTTOM;
			graphics.item(icon, this.getX() + NavigationTabs.ICON_OFFSET_X, this.getY() + offsetY);
		}

		this.handleCursor(graphics);
	}

	@Override
	public void onClick(@NonNull MouseButtonEvent click, boolean doubled) {
		onSelect.accept(index);
	}

	@Override
	protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
	}
}
