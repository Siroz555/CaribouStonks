package fr.siroz.cariboustonks.platform.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.events.GuiEvents;
import fr.siroz.cariboustonks.platform.mixin.accessors.GuiGraphicsExtractorAccessor;
import fr.siroz.cariboustonks.systems.SlotDecorationSystem;
import fr.siroz.cariboustonks.systems.SlotLabelSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

	@Shadow
	@Final
	protected Minecraft minecraft;

	@Shadow
	@Final
	private Slot slot;

	@Nullable
	@Unique
	private static SlotDecorationSystem slotDecorations;

	@Nullable
	@Unique
	private static SlotLabelSystem slotLabels;

	@Unique
	private static SlotDecorationSystem slotDecorations() {
		if (slotDecorations == null) slotDecorations = CaribouStonks.systems().getSystem(SlotDecorationSystem.class);
		return slotDecorations;
	}

	@Unique
	private static SlotLabelSystem slotLabels() {
		if (slotLabels == null) slotLabels = CaribouStonks.systems().getSystem(SlotLabelSystem.class);
		return slotLabels;
	}

	@Unique
	private Surface surfaceOf(Slot slot) {
		return this.minecraft.player != null && slot.container == this.minecraft.player.getInventory()
				? Surface.PLAYER_INVENTORY
				: Surface.CONTAINER;
	}

	@Inject(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
	private void cariboustonks$decorateSlot(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(name = "itemX") int itemX, @Local(name = "itemY") int itemY) {
		slotDecorations().decorate(surfaceOf(slot), graphics, itemX, itemY, slot.getItem(), slot.index);
	}

	@Inject(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
	private void cariboustonks$drawSlotLabel(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(name = "itemX") int itemX, @Local(name = "itemY") int itemY) {
		slotLabels().drawLabel(surfaceOf(slot), graphics, itemX, itemY, slot.getItem(), slot.index);
	}

	@Inject(method = "extractTooltipForNextRenderPass", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractWidget;extractTooltipForNextRenderPass(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.AFTER))
	private void cariboustonks$onMouseOverTooltipEvent(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.minecraft.player == null || this.minecraft.gui.screen() == null) return;
		if (!slot.hasItem() || slot.container == this.minecraft.player.getInventory()) return;

		int containerSlot = slot.getContainerSlot();
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();

		GuiGraphicsExtractorAccessor accessor = (GuiGraphicsExtractorAccessor) graphics;
		Runnable vanillaTooltip = accessor.cariboustonks$getDeferredTooltip();

		// extractDeferredElements(), après nextStratum(), au-dessus de tout, comme le tooltip vanilla
		accessor.cariboustonks$setDeferredTooltip(() -> {
			boolean showVanillaTooltip = GuiEvents.MOUSE_OVER_TOOLTIP_EVENT.invoker()
					.onMouseOverTooltip(graphics, this.minecraft.gui.screen(), containerSlot, mouseX, mouseY);
			if (showVanillaTooltip && vanillaTooltip != null) {
				vanillaTooltip.run();
			}
		});
	}
}
