package fr.siroz.cariboustonks.platform.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.config.ConfigManager;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.systems.SlotDecorationSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {

	@Unique
	private SlotDecorationSystem slotDecorations;

	@Unique
	private SlotDecorationSystem slotDecorations() {
		if (slotDecorations == null) slotDecorations = CaribouStonks.systems().getSystem(SlotDecorationSystem.class);
		return slotDecorations;
	}

	@Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
	private static void cariboustonks$hideArmorOverlay(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows, int healthRowHeight, int xLeft, CallbackInfo ci) {
		if (ConfigManager.getConfig().vanilla.overlay.hideArmorOverlay) {
			ci.cancel();
		}
	}

	@Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
	private void cariboustonks$hideFoodOverlay(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
		if (ConfigManager.getConfig().vanilla.overlay.hideFoodOverlay) {
			ci.cancel();
		}
	}

	@Inject(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0))
	public void cariboustonks$extractHotBar(CallbackInfo ci, @Local(name = "graphics", argsOnly = true) GuiGraphicsExtractor graphics, @Local(name = "i") int index, @Local(name = "x") int x, @Local(name = "y") int y, @Local(name = "player") Player player) {
		slotDecorations().decorate(Surface.HOTBAR, graphics, x, y, player.getInventory().getNonEquipmentItems().get(index), index);
	}
}
