package fr.siroz.cariboustonks.features.ui.navigation;

import fr.siroz.cariboustonks.core.module.cooldown.Cooldown;
import fr.siroz.cariboustonks.platform.context.ClientContext;
import fr.siroz.cariboustonks.platform.context.PlayerContext;
import fr.siroz.cariboustonks.platform.mixin.accessors.AbstractContainerScreenAccessor;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

final class NavigationButton extends AbstractWidget {
	private static final int INVENTORY_REFERENCE_WIDTH = 176;
	private static final long FADE_IN_MS = 400;

	private final int index;
	private final @Nullable String command;
	private final @Nullable ItemStack icon;
	private final Cooldown clickCooldown = Cooldown.of(750, TimeUnit.MILLISECONDS);

	public NavigationButton(int index, @Nullable String command, @Nullable ItemStack icon, @Nullable String tooltip) {
		super(0, 0, NavigationTabs.TAB_SIZE, NavigationTabs.TAB_SIZE, Component.empty());
		this.index = index;
		this.command = command;
		this.icon = icon;
		if (tooltip != null && !tooltip.isEmpty()) {
			this.setTooltip(Tooltip.create(Component.literal(tooltip)));
			this.setTooltipDelay(Duration.ofMillis(100));
		}
	}

	@Override
	public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		updatePosition();

		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, NavigationTabs.sprite(index, false),
				this.getX(), this.getY(),
				this.width, this.height,
				ARGB.color(currentAlpha(), -1)
		);

		int iconOffsetY = NavigationTabs.isTop(index) ? NavigationTabs.ICON_OFFSET_Y_TOP : NavigationTabs.ICON_OFFSET_Y_BOTTOM;
		if (icon != null) {
			graphics.item(icon, this.getX() + NavigationTabs.ICON_OFFSET_X, this.getY() + iconOffsetY);
		}

		this.handleCursor(graphics);
	}

	@Override
	protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
	}

	@Override
	public void onClick(@NonNull MouseButtonEvent click, boolean doubled) {
		if (!clickCooldown.test()) return;

		if (command != null && !command.isEmpty()) {
			PlayerContext.sendCommandToServer(command, true);
		}
	}

	private int currentAlpha() {
		// 0 - 255 sur FADE_IN_MS après un click
		long elapsed = Math.min(clickCooldown.elapsed(), FADE_IN_MS);
		return (int) (elapsed * 255 / FADE_IN_MS);
	}

	private void updatePosition() {
		// Déjà dans un AbstractContainerScreen via le ScreenEvents.AFTER_INIT
		// mais il faut le recup pour accessor
		if (ClientContext.getScreen() instanceof AbstractContainerScreen<?> containerScreen) {
			AbstractContainerScreenAccessor screenAccessor = (AbstractContainerScreenAccessor) containerScreen;
			int x = screenAccessor.getX();
			int y = screenAccessor.getY();
			int height = screenAccessor.getImageHeight();
			int width = screenAccessor.getImageWidth();
			if (containerScreen instanceof ContainerScreen) height--;
			this.setX(x + index % NavigationTabs.TABS_PER_ROW * NavigationTabs.TAB_SPACING + width / 2 - INVENTORY_REFERENCE_WIDTH / 2);
			this.setY(NavigationTabs.isTop(index) ? y - NavigationTabs.TAB_SPACING : y + height - 1);
		}
	}
}
