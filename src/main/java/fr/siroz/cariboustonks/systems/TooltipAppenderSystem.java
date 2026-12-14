package fr.siroz.cariboustonks.systems;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.component.TooltipAppenderComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.mod.crash.CrashType;
import fr.siroz.cariboustonks.core.system.System;
import fr.siroz.cariboustonks.events.EventHandler;
import fr.siroz.cariboustonks.platform.context.ClientContext;
import fr.siroz.cariboustonks.platform.mixin.accessors.AbstractContainerScreenAccessor;
import fr.siroz.cariboustonks.util.DeveloperTools;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public final class TooltipAppenderSystem implements System {

	private final Map<Feature, TooltipAppenderComponent> components = new LinkedHashMap<>();
	private final List<TooltipAppenderComponent> currentComponents = new ArrayList<>();

	public TooltipAppenderSystem() {
		ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> this.onTooltipCallback(stack, lines));
		ScreenEvents.AFTER_INIT.register((_, screen, _, _) -> this.onAfterInit(screen));
	}

	@Override
	public void register(@NonNull Feature feature) {
		Optional<TooltipAppenderComponent> appenderOpt = feature.getComponent(TooltipAppenderComponent.class);
		if (appenderOpt.isEmpty()) return;

		components.put(feature, appenderOpt.get());

		if (DeveloperTools.isInDevelopment()) {
			CaribouStonks.LOGGER.info("[TooltipAppenderSystem] Registered tooltip appender from feature: {}", feature.getShortName());
		}
	}

	@EventHandler(event = "ItemTooltipCallback.EVENT")
	private void onTooltipCallback(ItemStack stack, List<Component> lines) {
		if (ClientContext.getScreen() instanceof AbstractContainerScreen<?> containerScreen) {
			var slotWidget = ((AbstractContainerScreenAccessor) containerScreen).getSlotWidget();
			if (slotWidget != null) appendToTooltip(slotWidget.slot(), stack, lines);
		} else {
			appendToTooltip(null, stack, lines);
		}
	}

	@EventHandler(event = "ScreenEvents.AFTER_INIT")
	private void onAfterInit(Screen screen) {
		currentComponents.clear();

		for (Map.Entry<Feature, TooltipAppenderComponent> appender : components.entrySet()) {
			if (appender.getKey().isEnabled()) {
				if (appender.getValue().getTrait().matches(screen, 0)) {
					currentComponents.add(appender.getValue());
				}
			}
		}

		currentComponents.sort(Comparator.comparingInt(TooltipAppenderComponent::getPriority));

		ScreenEvents.remove(screen).register(_ -> currentComponents.clear());
	}

	private void appendToTooltip(Slot focusedSlot, ItemStack stack, List<Component> lines) {
		if (!CaribouStonks.skyBlock().location().onSkyBlock()) return;
		if (currentComponents.isEmpty()) return;

		for (TooltipAppenderComponent component : currentComponents) {
			try {
				component.appendToTooltip(focusedSlot, stack, lines);
			} catch (Throwable throwable) {
				CaribouStonks.mod().getCrashManager().reportCrash(CrashType.CONTAINER,
						component.getClass().getSimpleName(),
						component.getClass().getName(),
						"appendToTooltip", throwable
				);
			}
		}
	}
}
