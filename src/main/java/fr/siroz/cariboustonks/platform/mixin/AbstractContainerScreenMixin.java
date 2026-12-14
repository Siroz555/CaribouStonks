package fr.siroz.cariboustonks.platform.mixin;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.events.ClientEvents;
import fr.siroz.cariboustonks.events.GuiEvents;
import fr.siroz.cariboustonks.systems.ContainerOverlaySystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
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
	@Final
	protected T menu;

	@Shadow
	protected abstract @Nullable SlotWidget getHoveredSlot();

	@Unique
	private final ContainerOverlaySystem overlayManager = CaribouStonks.systems().getSystem(ContainerOverlaySystem.class);

	protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}

	@SuppressWarnings("unchecked")
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void cariboustonks$drawContainerOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		overlayManager.draw(graphics, (AbstractContainerScreen<ChestMenu>) (Object) this, this.menu.slots);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"))
	private void cariboustonks$onKeyPressedEvent(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (this.minecraft.player == null) return;

		SlotWidget slotWidget = this.getHoveredSlot();
		if (slotWidget != null && event.input() != 256 && !this.minecraft.options.keyInventory.matches(event)) {
			GuiEvents.SCREEN_KEY_PRESS_EVENT.invoker().onKeyPressed(this, event, slotWidget.slot());
		}
	}

	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handleContainerInput(IIILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V"), cancellable = true)
	private void cariboustonks$onClickSlotEvent(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
		// Récupérer un item et essayer de drop en dehors de l'inventaire
		if (!ClientEvents.ALLOW_DROP_ITEM_IN_SCREEN_EVENT.invoker().allowDropItemInScreen(slotId, this.menu.getCarried())) {
			ci.cancel();
			return;
		}

		// SUr l'item sélectionné en utilisant la touche
		if (slotWidget != null && containerInput == ContainerInput.THROW) {
			if (!ClientEvents.ALLOW_DROP_ITEM_IN_SCREEN_EVENT.invoker().allowDropItemInScreen(-555, slotWidget.slot().getItem())) {
				ci.cancel();
			}
		}
	}
}
