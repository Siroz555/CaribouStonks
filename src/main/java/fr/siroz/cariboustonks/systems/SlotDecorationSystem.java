package fr.siroz.cariboustonks.systems;

import fr.siroz.cariboustonks.core.component.SlotDecorationComponent;
import fr.siroz.cariboustonks.core.component.SlotDecorationComponent.ColorPainter;
import fr.siroz.cariboustonks.core.component.SlotDecorationComponent.SlotDecorator;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public final class SlotDecorationSystem extends SlotComponentSystem<SlotDecorationComponent> {
	private static final int SLOT_SIZE = 16;

	public SlotDecorationSystem() {
		super(SlotDecorationComponent.class);
	}

	@Override
	protected void onScreenChanged() {
		this.forEachComponent(SlotDecorationComponent::reset);
	}

	public void decorate(@NonNull Surface surface, @NonNull GuiGraphicsExtractor graphics, int x, int y, @NonNull ItemStack stack, int slotIndex) {
		Entry<SlotDecorationComponent>[] current = entries(surface);
		if (current.length == 0 || stack.isEmpty()) return;

		for (Entry<SlotDecorationComponent> entry : current) {
			if (!entry.feature().isEnabled()) continue;

			try {
				draw(entry.component(), surface, graphics, x, y, stack, slotIndex);
			} catch (Throwable throwable) {
				reportCrash(entry, "decorateSlot", throwable);
			}
		}
	}

	private void draw(SlotDecorationComponent component, Surface surface, GuiGraphicsExtractor graphics, int x, int y, ItemStack stack, int slotIndex) {
		SlotDecorator decorator = component.decorator();
		if (decorator != null) { // free mode
			decorator.decorate(graphics, x, y, stack, surface, slotIndex);
			return;
		}

		int argb = component.resolveColor(surface, stack, slotIndex);
		if (argb == 0) return;

		ColorPainter painter = component.painter();
		if (painter != null) {
			painter.paint(graphics, x, y, argb);
		} else {
			graphics.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, argb);
		}
	}
}
