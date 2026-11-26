package fr.siroz.cariboustonks.platform.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.events.ClientEvents;
import fr.siroz.cariboustonks.events.GuiEvents;
import fr.siroz.cariboustonks.systems.ContainerOverlaySystem;
import fr.siroz.cariboustonks.systems.SlotLabelSystem;
import fr.siroz.cariboustonks.systems.SlotDecorationSystem;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {

	@Shadow
	@Nullable
	protected Slot hoveredSlot;

	@Shadow
	@Final
	protected T menu;

	@Unique
	private final ContainerOverlaySystem overlayManager = CaribouStonks.systems().getSystem(ContainerOverlaySystem.class);

	@Unique
	private final SlotDecorationSystem slotDecorations = CaribouStonks.systems().getSystem(SlotDecorationSystem.class);

	@Unique
	private final SlotLabelSystem slotLabels = CaribouStonks.systems().getSystem(SlotLabelSystem.class);

	@Unique
	private Surface surfaceOf(Slot slot) {
		return this.minecraft.player != null && slot.container == this.minecraft.player.getInventory()
				? Surface.PLAYER_INVENTORY
				: Surface.CONTAINER;
	}

	protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}

	@SuppressWarnings("unchecked")
	@Inject(method = "extractTooltip", at = @At("HEAD"))
	private void cariboustonks$drawContainerOverlay(CallbackInfo ci, @Local(argsOnly = true, name = "graphics") GuiGraphicsExtractor graphics) {
		overlayManager.draw(graphics, (AbstractContainerScreen<ChestMenu>) (Object) this, this.menu.slots);
	}

	@Inject(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
	private void cariboustonks$decorateSlot(CallbackInfo ci, @Local(name = "graphics", argsOnly = true) GuiGraphicsExtractor graphics, @Local(name = "slot", argsOnly = true) Slot slot) {
		slotDecorations.decorate(surfaceOf(slot), graphics, slot.x, slot.y, slot.getItem(), slot.index);
	}

	@Inject(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
	private void cariboustonks$drawSlotLabel(CallbackInfo ci, @Local(name = "graphics", argsOnly = true) GuiGraphicsExtractor graphics, @Local(name = "slot", argsOnly = true) Slot slot) {
		slotLabels.drawLabel(surfaceOf(slot), graphics, slot.x, slot.y, slot.getItem(), slot.index);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"))
	private void cariboustonks$onKeyPressedEvent(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (this.minecraft.player == null) return;

		if (this.hoveredSlot != null && event.input() != 256 && !this.minecraft.options.keyInventory.matches(event)) {
			GuiEvents.SCREEN_KEY_PRESS_EVENT.invoker().onKeyPressed(this, event, this.hoveredSlot);
		}
	}

	@WrapOperation(method = "extractTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;Z)V"))
	private void cariboustonks$onExtractMouseOverTooltip(GuiGraphicsExtractor instance, Font font, List<Component> texts, Optional<TooltipComponent> optionalImage, int xo, int yo, @Nullable Identifier style, boolean extraSpaceAfterFirstLine, Operation<Void> original) {
		if (minecraft.player != null && hoveredSlot != null && hoveredSlot.container != minecraft.player.getInventory()) {
			if (!GuiEvents.MOUSE_OVER_TOOLTIP_EVENT.invoker().onMouseOverTooltip(instance, this, hoveredSlot.getContainerSlot(), xo, yo)) {
				return;
			}
		}
		original.call(instance, font, texts, optionalImage, xo, yo, style, extraSpaceAfterFirstLine);
	}

	@Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handleContainerInput(IIILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V"), cancellable = true)
	private void cariboustonks$onClickSlotEvent(@Nullable Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
		// Récupérer un item et essayer de drop en dehors de l'inventaire
		if (!ClientEvents.ALLOW_DROP_ITEM_IN_SCREEN_EVENT.invoker().allowDropItemInScreen(slotId, this.menu.getCarried())) {
			ci.cancel();
			return;
		}

		// SUr l'item sélectionné en utilisant la touche
		if (slot != null && containerInput == ContainerInput.THROW) {
			if (!ClientEvents.ALLOW_DROP_ITEM_IN_SCREEN_EVENT.invoker().allowDropItemInScreen(-555, slot.getItem())) {
				ci.cancel();
			}
		}
	}
}
