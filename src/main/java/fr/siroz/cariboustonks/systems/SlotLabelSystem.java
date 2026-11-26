package fr.siroz.cariboustonks.systems;

import fr.siroz.cariboustonks.core.component.SlotLabelComponent;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.core.module.gui.SlotLabel;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public final class SlotLabelSystem extends SlotComponentSystem<SlotLabelComponent> {
	private static final Minecraft MINECRAFT = Minecraft.getInstance();
	private static final int SLOT_SIZE = 16;

	public SlotLabelSystem() {
		super(SlotLabelComponent.class);
	}

	@Override
	protected void onScreenChanged() {
		this.forEachComponent(SlotLabelComponent::reset);
	}

	public void drawLabel(@NonNull Surface surface, @NonNull GuiGraphicsExtractor graphics, int x, int y, @NonNull ItemStack stack, int slotIndex) {
		Entry<SlotLabelComponent>[] current = this.entries(surface);
		if (current.length == 0 || stack.isEmpty()) return;

		for (Entry<SlotLabelComponent> entry : current) {
			if (!entry.feature().isEnabled()) continue;

			try {
				SlotLabel label = entry.component().resolve(surface, stack, slotIndex);
				if (label != null) {
					render(graphics, label, x, y);
					return;
				}
			} catch (Throwable throwable) {
				this.reportCrash(entry, "drawLabel", throwable);
			}
		}
	}

	private void render(GuiGraphicsExtractor graphics, SlotLabel label, int x, int y) {
		Font font = MINECRAFT.font;
		int width = font.width(label.text());

		boolean right = label.position() == SlotLabel.Position.TOP_RIGHT
				|| label.position() == SlotLabel.Position.BOTTOM_RIGHT;
		boolean bottom = label.position() == SlotLabel.Position.BOTTOM_LEFT
				|| label.position() == SlotLabel.Position.BOTTOM_RIGHT;

		if (width <= SLOT_SIZE) {
			// Common, pas de matrix push/pop
			int textX = right ? x + SLOT_SIZE - width : x;
			int textY = bottom ? y + SLOT_SIZE - font.lineHeight + 2 : y;
			graphics.text(font, label.text(), textX, textY, Colors.WHITE_RGB, true);
			return;
		}

		// Trop large, c'est scale sous 16px (les alignements gauches/droites sont les mêmes).
		float scale = (float) SLOT_SIZE / width;
		float textY = bottom ? y + SLOT_SIZE - scale * (font.lineHeight - 2) : y;

		graphics.pose().pushMatrix();
		graphics.pose().translate(x, textY);
		graphics.pose().scale(scale, scale);
		graphics.text(font, label.text(), 0, 0, Colors.WHITE_RGB, true);
		graphics.pose().popMatrix();
	}
}
