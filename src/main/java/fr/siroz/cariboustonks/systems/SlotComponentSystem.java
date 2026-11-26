package fr.siroz.cariboustonks.systems;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.component.SlotComponent;
import fr.siroz.cariboustonks.core.feature.Feature;
import fr.siroz.cariboustonks.core.mod.crash.CrashType;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import fr.siroz.cariboustonks.core.system.System;
import fr.siroz.cariboustonks.events.EventHandler;
import fr.siroz.cariboustonks.util.DeveloperTools;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Common base for systems that draw on item slots.
 * <p>
 * The matching work is done outside the render loop. When a feature is registered and when a screen opens,
 * the entries are resolved per {@link Surface}. At render time, subclasses only iterate an already-filtered array.
 */
public abstract class SlotComponentSystem<C extends SlotComponent> implements System {
	private static final Surface[] SURFACES = Surface.values(); // cloné / appels
	private static final Entry<?>[] NONE = new Entry<?>[0];

	protected record Entry<T extends SlotComponent>(Feature feature, T component, @Nullable MatcherTrait trait) {
	}

	private final Class<C> componentType;
	private final List<Entry<C>> entries = new ArrayList<>();
	private Entry<C>[][] active; // Index = Surface.ordinal
	private @Nullable Screen currentScreen;

	protected SlotComponentSystem(@NonNull Class<C> componentType) {
		this.componentType = componentType;
		this.rebuild(null);
		ScreenEvents.BEFORE_INIT.register(this::onScreenBeforeInit);
	}

	@Override
	public final void register(@NonNull Feature feature) {
		Optional<C> opt = feature.getComponent(componentType);
		if (opt.isEmpty()) return;

		C component = opt.get();
		entries.add(new Entry<>(feature, component, component.getTrait()));
		rebuild(null);

		if (DeveloperTools.isInDevelopment()) {
			CaribouStonks.LOGGER.info("[{}] Registered {} from feature: {}", getClass().getSimpleName(), componentType.getSimpleName(), feature.getShortName());
		}
	}

	@EventHandler(event = "ScreenEvents.BEFORE_INIT")
	private void onScreenBeforeInit(Minecraft _client, Screen screen, int _scaledWidth, int _scaledHeight) {
		ContainerScreen skyBlockContainer = CaribouStonks.skyBlock().location().onSkyBlock()
				&& screen instanceof ContainerScreen containerScreen ? containerScreen : null;
		rebuild(skyBlockContainer);

		// BEFORE_INIT est rappelé au resize, 1 register / écran
		if (currentScreen != screen) {
			currentScreen = screen;
			onScreenChanged();

			ScreenEvents.remove(screen).register(_ -> {
				// Si un nouvel écran a déjà pris la place, pas touche
				if (currentScreen == screen) {
					currentScreen = null;
					rebuild(null);
					onScreenChanged();
				}
			});
		}
	}

	protected abstract void onScreenChanged();

	/**
	 * Les entries a run pour la Surface, dans l'ordre du register. Jamais null
	 */
	protected final Entry<C>[] entries(@NonNull Surface surface) {
		return active[surface.ordinal()];
	}

	protected final void forEachComponent(@NonNull Consumer<? super C> action) {
		for (Entry<C> entry : entries) {
			action.accept(entry.component());
		}
	}

	protected final void reportCrash(@NonNull Entry<C> entry, @NonNull String phase, @NonNull Throwable throwable) {
		CaribouStonks.mod().getCrashManager().reportCrash(CrashType.CONTAINER,
				entry.feature().getClass().getSimpleName(),
				entry.feature().getClass().getName(),
				phase, throwable
		);
	}

	@SuppressWarnings("unchecked")
	private void rebuild(@Nullable ContainerScreen screen) {
		int slotCount = screen != null ? screen.getMenu().slots.size() : 0;

		// Si screen est null hors d'un ContainerScreen, les components avec trait sont donc exclus.
		// Qu'une seule fois par entry
		boolean[] visible = new boolean[entries.size()];
		for (int i = 0; i < visible.length; i++) {
			MatcherTrait trait = entries.get(i).trait();
			visible[i] = trait == null || (screen != null && trait.matches(screen, slotCount));
		}

		Entry<C>[][] result = (Entry<C>[][]) new Entry<?>[SURFACES.length][];
		for (Surface surface : SURFACES) {
			List<Entry<C>> matching = new ArrayList<>();
			for (int i = 0; i < visible.length; i++) {
				Entry<C> entry = entries.get(i);
				if (visible[i] && entry.component().supports(surface)) {
					matching.add(entry);
				}
			}
			result[surface.ordinal()] = matching.isEmpty()
					? (Entry<C>[]) NONE
					: matching.toArray((Entry<C>[]) NONE);
		}

		active = result;
	}
}
