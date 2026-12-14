package fr.siroz.cariboustonks.platform.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fr.siroz.cariboustonks.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {

	@WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/EffectsInInventory;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
	private boolean cariboustonks$stopRenderingStatusEffects(EffectsInInventory instance, GuiGraphicsExtractor graphics) {
		return !(ConfigManager.getConfig().vanilla.overlay.hideStatusEffectsOverlay);
	}

	@ModifyReturnValue(method = "showsActiveEffects", at = @At("RETURN"))
	private boolean cariboustonks$markStatusEffectsHidden(boolean original) {
		return original && !ConfigManager.getConfig().vanilla.overlay.hideStatusEffectsOverlay;
	}
}
