package fr.siroz.cariboustonks.platform.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import fr.siroz.cariboustonks.config.ConfigManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSignEditScreen.class)
public abstract class SignEditScreenMixin extends Screen {

	@Shadow
	public abstract void onClose();

	protected SignEditScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"))
	private void cariboustonks$onKeyPressedEvent(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (event.input() != InputConstants.KEY_NUMPADENTER) return;
		if (!ConfigManager.getConfig().vanilla.closeSignWithEnter) return;
		this.onClose();
	}
}
