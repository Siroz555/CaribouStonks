package fr.siroz.cariboustonks.platform.mixin.accessors;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

	@Accessor("leftPos")
	int getX();

	@Accessor("topPos")
	int getY();

	@Invoker("getHoveredSlot")
	@Nullable SlotWidget getSlotWidget();

	@Accessor("imageHeight")
	int getImageHeight();

	@Accessor("imageWidth")
	int getImageWidth();
}
