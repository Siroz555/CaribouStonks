package fr.siroz.cariboustonks.features.ui.navigation;

import com.google.common.reflect.TypeToken;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.component.CommandComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.infrastructure.json.JsonFileService;
import fr.siroz.cariboustonks.core.infrastructure.json.JsonProcessingException;
import fr.siroz.cariboustonks.core.model.NavigationSlotModel;
import fr.siroz.cariboustonks.events.EventHandler;
import fr.siroz.cariboustonks.platform.context.ClientContext;
import fr.siroz.cariboustonks.screens.quicknavigation.QuickNavigationScreen;
import fr.siroz.cariboustonks.util.DeveloperTools;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class QuickNavigationFeature extends Feature {
	private static final Path SLOTS_PATH = CaribouStonks.CONFIG_DIR.resolve("quick_navigation.json");

	private List<NavigationSlotModel> slots = NavigationDefaults.all();
	private List<NavigationButton> buttons = Collections.emptyList();
	private boolean buttonsStale = true; // éviter de rebuild des ItemStack coté rendu tt le temps

	public QuickNavigationFeature() {
		ScreenEvents.AFTER_INIT.register(this::onScreenAfterInit);
		ClientLifecycleEvents.CLIENT_STARTED.register(this::onClientStarted);

		this.addComponent(CommandComponent.class, CommandComponent.builder()
				.namespaced("quickNavigation", ctx -> {
					ctx.executes(ClientContext.openScreen(() -> QuickNavigationScreen.create(null)));
				})
				.build());
	}

	@Override
	public boolean isEnabled() {
		return this.skyBlock().location().onSkyBlock() && this.config().uiAndVisuals.quickNavigation.enabled;
	}

	@EventHandler(event = "ScreenEvents.AFTER_INIT")
	private void onScreenAfterInit(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
		if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) return;
		if (!isEnabled()) return;

		try {
			if (buttonsStale) rebuildButtons();
			Screens.getWidgets(containerScreen).addAll(buttons);
		} catch (Exception ex) {
			// Désactivé jusqu'à la prochaine sauvegarde depuis le Screen
			buttons = List.of();
			buttonsStale = false;
			CaribouStonks.LOGGER.error("[{}] Unable to add Navigation Buttons", getShortName(), ex);
		}
	}

	@EventHandler(event = "ClientLifecycleEvents.CLIENT_STARTED")
	private void onClientStarted(Minecraft client) {
		if (!Files.exists(SLOTS_PATH)) return; // premier start

		CompletableFuture.supplyAsync(this::readSlotsFile)
				.thenAccept(loaded -> client.execute(() -> applyLoadedSlots(loaded)))
				.exceptionally(ex -> {
					CaribouStonks.LOGGER.error("[{}] Unable to load slots", getShortName(), ex);
					return null;
				});
	}

	public @NonNull List<NavigationSlotModel> getSlotsSnapshot() {
		return slots;
	}

	public void updateSlots(@NonNull List<NavigationSlotModel> newSlots) {
		if (newSlots.size() != NavigationTabs.SLOT_COUNT) {
			CaribouStonks.LOGGER.error("[{}] Update slots failed. Expected {} slots but go {}", getShortName(), NavigationTabs.SLOT_COUNT, newSlots.size());
			return;
		}

		slots = List.copyOf(newSlots);
		buttonsStale = true;
	}

	public boolean saveSlots() {
		Map<Integer, NavigationSlotModel> slotsToSave = new TreeMap<>();
		for (int i = 0; i < slots.size(); i++) {
			if (!slots.get(i).isEmpty()) {
				slotsToSave.put(i, slots.get(i));
			}
		}

		try {
			JsonFileService.get().save(SLOTS_PATH, slotsToSave);

			if (DeveloperTools.isInDevelopment()) {
				CaribouStonks.LOGGER.info("[{}] Saved {} Navigation Slots", getShortName(), slotsToSave.size());
			}
			return true;
		} catch (JsonProcessingException ex) {
			CaribouStonks.LOGGER.error("[{}] Unable to save slots", getShortName(), ex);
			return false;
		}
	}

	private void rebuildButtons() {
		List<NavigationButton> rebuilt = new ArrayList<>(NavigationTabs.SLOT_COUNT);
		boolean hasUnresolvedIcon = false;

		for (int i = 0; i < slots.size(); i++) {
			NavigationSlotModel slot = slots.get(i);
			if (slot.isEmpty()) continue;

			try {
				ItemStack icon = NavigationIconResolver.resolve(slot);
				if (icon == null) {
					// Un con SkyBlock peut être non résolvable
					// c'est retry à la prochaine ouverture d'un inventaire au lieu de figer le fallback.
					hasUnresolvedIcon |= !slot.iconValue().isBlank();
					icon = NavigationIconResolver.fallback();
				}
				rebuilt.add(new NavigationButton(i, slot.command(), icon, slot.name()));
			} catch (Exception ex) {
				if (DeveloperTools.isInDevelopment()) {
					CaribouStonks.LOGGER.error("[{}] Unable to create button for slot {}", getShortName(), i, ex);
				}
			}
		}

		buttons = List.copyOf(rebuilt);
		buttonsStale = hasUnresolvedIcon;

		if (DeveloperTools.isInDevelopment()) {
			CaribouStonks.LOGGER.info("[{}] Rebuild completed for {} buttons. (Stale: {})", getShortName(), rebuilt.size(), hasUnresolvedIcon);
		}
	}

	private @Nullable Map<Integer, NavigationSlotModel> readSlotsFile() {
		try {
			Type mapType = new TypeToken<Map<Integer, NavigationSlotModel>>() {}.getType();
			return JsonFileService.get().loadMap(SLOTS_PATH, mapType);
		} catch (JsonProcessingException ex) {
			CaribouStonks.LOGGER.error("[{}] Unable to load slots", getShortName(), ex);
			return null;
		}
	}

	private void applyLoadedSlots(@Nullable Map<Integer, NavigationSlotModel> loaded) {
		if (loaded == null) return; // fail = default

		NavigationSlotModel[] restored = new NavigationSlotModel[NavigationTabs.SLOT_COUNT];
		Arrays.fill(restored, NavigationSlotModel.EMPTY);

		for (Map.Entry<Integer, NavigationSlotModel> entry : loaded.entrySet()) {
			Integer index = entry.getKey();
			if (index != null && index >= 0 && index < restored.length && entry.getValue() != null) {
				restored[index] = entry.getValue();
			}
		}

		slots = List.of(restored);
		buttonsStale = true;
	}
}
