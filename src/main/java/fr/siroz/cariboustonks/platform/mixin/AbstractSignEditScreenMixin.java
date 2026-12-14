package fr.siroz.cariboustonks.platform.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.config.ConfigManager;
import fr.siroz.cariboustonks.features.misc.SignCalculatorFeature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin extends Screen {

	@Shadow
	@Final
	private HeaderAndFooterLayout layout;

	@Shadow
	@Final
	private String[] messages;

	@Shadow
	public abstract void onClose();

	@Unique
	private static SignCalculatorFeature signCalculator;

	@Unique
	private static SignCalculatorFeature signCalculator() {
		if (signCalculator == null) signCalculator = CaribouStonks.features().getFeature(SignCalculatorFeature.class);
		return signCalculator;
	}

	protected AbstractSignEditScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"))
	private void cariboustonks$onKeyPressedEvent(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (event.input() == InputConstants.KEY_NUMPADENTER || event.input() == InputConstants.KEY_RETURN) { // 40
			if (ConfigManager.getConfig().vanilla.closeSignWithEnter) this.onClose();
		}
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void cariboustonks$onSignRender(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (signCalculator().canProcess(messages)) {
			signCalculator().renderCalculator(graphics, messages[0], graphics.guiWidth() / 2, this.layout.getHeaderHeight() + 4);
		}
	}

	@Inject(method = "onDone", at = @At("HEAD"))
	private void cariboustonks$replaceSignMessage(CallbackInfo ci) {
		if (signCalculator().canProcess(messages)) {
			boolean isPrice = messages[2].contains("price");
			String value = signCalculator().getOutput(isPrice);
			if (value.length() >= 15) {
				value = value.substring(0, 15);
			}
			messages[0] = value;
		}
	}
}
