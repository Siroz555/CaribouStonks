package fr.siroz.cariboustonks.platform.mixin;

import com.mojang.authlib.GameProfile;
import fr.siroz.cariboustonks.events.ClientEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {

	public LocalPlayerMixin(ClientLevel level, GameProfile gameProfile) {
		super(level, gameProfile);
	}

	@Inject(method = "drop", at = @At("HEAD"), cancellable = true)
	public void cariboustonks$onDrop(boolean all, CallbackInfoReturnable<Boolean> cir) {
		if (!ClientEvents.ALLOW_DROP_ITEM_EVENT.invoker().allowDropItem(this.getInventory().getSelectedSlot(), this.getInventory().getSelectedItem())) {
			cir.setReturnValue(false);
		}
	}
}
