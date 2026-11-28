package fr.siroz.cariboustonks.platform.mixin;

import fr.siroz.cariboustonks.config.ConfigManager;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {

	@Inject(method = "extractPingIcon", at = @At("HEAD"), cancellable = true)
	private void cariboustonks$hidePingIcon(CallbackInfo ci) {
		if (ConfigManager.getConfig().vanilla.hidePingIcon) {
			ci.cancel();
		}
	}
}
