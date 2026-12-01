package fr.siroz.cariboustonks.core.feature;

import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.annotation.Experimental;
import fr.siroz.cariboustonks.core.infrastructure.scheduler.TickScheduler;
import fr.siroz.cariboustonks.features.chat.ChatColorationFeature;
import fr.siroz.cariboustonks.features.chat.ChatPositionFeature;
import fr.siroz.cariboustonks.features.chat.CopyChatMessageFeature;
import fr.siroz.cariboustonks.features.combat.CocoonedWarningFeature;
import fr.siroz.cariboustonks.features.combat.LowHealthWarningFeature;
import fr.siroz.cariboustonks.features.combat.RagnarockAxeFeature;
import fr.siroz.cariboustonks.features.combat.SecondLifeFeature;
import fr.siroz.cariboustonks.features.combat.WitherShieldFeature;
import fr.siroz.cariboustonks.features.dungeon.SadanBossFeature;
import fr.siroz.cariboustonks.features.dungeon.ThornBossFeature;
import fr.siroz.cariboustonks.features.dungeon.WitherKingDragonFeature;
import fr.siroz.cariboustonks.features.events.hoppity.HoppityEggFinderFeature;
import fr.siroz.cariboustonks.features.events.hoppity.HoppityHuntFeature;
import fr.siroz.cariboustonks.features.fishing.BobberTimerFeature;
import fr.siroz.cariboustonks.features.fishing.FishCaughtFeature;
import fr.siroz.cariboustonks.features.fishing.HotspotFeature;
import fr.siroz.cariboustonks.features.fishing.HotspotRadarFeature;
import fr.siroz.cariboustonks.features.fishing.LotusAtollLilyPadFeature;
import fr.siroz.cariboustonks.features.fishing.LotusAtollWormholeFeature;
import fr.siroz.cariboustonks.features.fishing.RareSeaCreatureFeature;
import fr.siroz.cariboustonks.features.foraging.BreakTreeAnimationFeature;
import fr.siroz.cariboustonks.features.foraging.SafariFloorDropFeature;
import fr.siroz.cariboustonks.features.foraging.TreeOverlayFeature;
import fr.siroz.cariboustonks.features.garden.GreenhouseGrowthStageFeature;
import fr.siroz.cariboustonks.features.garden.MouseLockFeature;
import fr.siroz.cariboustonks.features.garden.pest.PestFinderFeature;
import fr.siroz.cariboustonks.features.garden.pest.PlotInfestedFeature;
import fr.siroz.cariboustonks.features.hunting.AttributeInfoTooltipFeature;
import fr.siroz.cariboustonks.features.hunting.HuntingBoxOverlayFeature;
import fr.siroz.cariboustonks.features.hunting.QuickFusionFeature;
import fr.siroz.cariboustonks.features.hunting.tracking.TrackingShardsFeature;
import fr.siroz.cariboustonks.features.keyshortcut.KeyShortcutFeature;
import fr.siroz.cariboustonks.features.mining.CorpseFinderFeature;
import fr.siroz.cariboustonks.features.misc.CalendarAndEventsDateFeature;
import fr.siroz.cariboustonks.features.misc.HexTooltipFeature;
import fr.siroz.cariboustonks.features.misc.HighlighterFeature;
import fr.siroz.cariboustonks.features.misc.ItemProtectionFeature;
import fr.siroz.cariboustonks.features.misc.ObtainedDateTooltipFeature;
import fr.siroz.cariboustonks.features.misc.PartyCommandFeature;
import fr.siroz.cariboustonks.features.misc.SearchBarCalculatorFeature;
import fr.siroz.cariboustonks.features.misc.ServerTrackerFeature;
import fr.siroz.cariboustonks.features.misc.AutoCompleteCommandsFeature;
import fr.siroz.cariboustonks.features.misc.SignCalculatorFeature;
import fr.siroz.cariboustonks.features.misc.SkillLevelFeature;
import fr.siroz.cariboustonks.features.misc.bestiary.BestiaryTrackerFeature;
import fr.siroz.cariboustonks.features.reminders.BoosterCookieReminderFeature;
import fr.siroz.cariboustonks.features.reminders.EnchantedCloakReminderFeature;
import fr.siroz.cariboustonks.features.reminders.ForgeReminderFeature;
import fr.siroz.cariboustonks.features.reminders.StonksAuctionReminderFeature;
import fr.siroz.cariboustonks.features.reminders.UbikCubeReminderFeature;
import fr.siroz.cariboustonks.features.slayers.HighlightSlayerMobFeature;
import fr.siroz.cariboustonks.features.slayers.SlayerCocoonedWarningFeature;
import fr.siroz.cariboustonks.features.slayers.SlayerStatsFeature;
import fr.siroz.cariboustonks.features.slayers.sven.SvenBossFeature;
import fr.siroz.cariboustonks.features.slayers.tarantula.TarantulaBossFeature;
import fr.siroz.cariboustonks.features.stonks.CopyLowestBinFeature;
import fr.siroz.cariboustonks.features.stonks.ItemValueViewerFeature;
import fr.siroz.cariboustonks.features.stonks.StonksCommandFeature;
import fr.siroz.cariboustonks.features.stonks.StonksFeature;
import fr.siroz.cariboustonks.features.stonks.bazaar.BazaarOrderTrackerFeature;
import fr.siroz.cariboustonks.features.stonks.tooltips.ItemValueTooltipFeature;
import fr.siroz.cariboustonks.features.stonks.tooltips.NpcSellPriceTooltipFeature;
import fr.siroz.cariboustonks.features.stonks.tooltips.auction.AuctionLowestBinTooltipFeature;
import fr.siroz.cariboustonks.features.stonks.tooltips.bazaar.BazaarPriceTooltipFeature;
import fr.siroz.cariboustonks.features.ui.AbiphoneFavoriteContactFeature;
import fr.siroz.cariboustonks.features.ui.ChatPromptFeature;
import fr.siroz.cariboustonks.features.ui.ColoredEnchantmentFeature;
import fr.siroz.cariboustonks.features.ui.ItemRarityBackgroundFeature;
import fr.siroz.cariboustonks.features.ui.PersonalCompactorFeature;
import fr.siroz.cariboustonks.features.ui.SacksOverlayFeature;
import fr.siroz.cariboustonks.features.ui.SelectedBaitHighlightFeature;
import fr.siroz.cariboustonks.features.ui.SelectedPetHighlightFeature;
import fr.siroz.cariboustonks.features.ui.StoragePreviewFeature;
import fr.siroz.cariboustonks.features.ui.TabListWidgetExtractorFeature;
import fr.siroz.cariboustonks.features.ui.deployable.DeployableFeature;
import fr.siroz.cariboustonks.features.ui.hud.DayHud;
import fr.siroz.cariboustonks.features.ui.hud.FpsHud;
import fr.siroz.cariboustonks.features.ui.hud.PingHud;
import fr.siroz.cariboustonks.features.ui.hud.TpsHud;
import fr.siroz.cariboustonks.features.ui.navigation.QuickNavigationFeature;
import fr.siroz.cariboustonks.features.ui.tracking.MobTrackingFeature;
import fr.siroz.cariboustonks.features.vanilla.HideStatusEffectsFeature;
import fr.siroz.cariboustonks.features.vanilla.MuteVanillaSoundFeature;
import fr.siroz.cariboustonks.features.vanilla.ScrollableTooltipFeature;
import fr.siroz.cariboustonks.features.vanilla.ZoomFeature;
import fr.siroz.cariboustonks.features.visuals.RareDropVisualEffectFeature;
import fr.siroz.cariboustonks.features.visuals.WaypointFeature;
import fr.siroz.cariboustonks.features.visuals.overlay.EtherWarpOverlayFeature;
import fr.siroz.cariboustonks.features.visuals.overlay.GyrokineticOverlayFeature;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.jspecify.annotations.NonNull;

public final class FeatureManager {

	private static final Map<Class<? extends Feature>, Feature> FEATURE_INSTANCES = new ConcurrentHashMap<>();

	public FeatureManager() {
		// Chat
		registerFeature(new ChatColorationFeature());
		registerFeature(new ChatPositionFeature());
		registerFeature(new CopyChatMessageFeature());
		// Combat
		registerFeature(new CocoonedWarningFeature());
		registerFeature(new LowHealthWarningFeature());
		registerFeature(new RagnarockAxeFeature());
		registerFeature(new SecondLifeFeature());
		registerFeature(new WitherShieldFeature());
		// Dungeons
		registerFeature(new ThornBossFeature());
		registerFeature(new SadanBossFeature());
		registerFeature(new WitherKingDragonFeature());
		// Events
		registerFeature(new HoppityEggFinderFeature());
		registerFeature(new HoppityHuntFeature());
		// Fishing
		registerFeature(new RareSeaCreatureFeature());
		registerFeature(new BobberTimerFeature());
		registerFeature(new FishCaughtFeature());
		registerFeature(new HotspotFeature());
		registerFeature(new HotspotRadarFeature());
		registerFeature(new LotusAtollLilyPadFeature());
		registerFeature(new LotusAtollWormholeFeature());
		// Foraging
		registerFeature(new BreakTreeAnimationFeature());
		registerFeature(new SafariFloorDropFeature());
		registerFeature(new TreeOverlayFeature());
		// Garden
		registerFeature(new PestFinderFeature());
		registerFeature(new PlotInfestedFeature());
		registerFeature(new GreenhouseGrowthStageFeature());
		registerFeature(new MouseLockFeature());
		// Hunting
		registerFeature(new TrackingShardsFeature());
		registerFeature(new AttributeInfoTooltipFeature(3));
		registerFeature(new HuntingBoxOverlayFeature());
		registerFeature(new QuickFusionFeature());
		// Mining
		registerFeature(new CorpseFinderFeature());
		// Item
		registerFeature(new ItemProtectionFeature());
		registerFeature(new ColoredEnchantmentFeature());
		// KeyShortcut
		registerFeature(new KeyShortcutFeature());
		// Reminders
		registerFeature(new BoosterCookieReminderFeature());
		registerFeature(new EnchantedCloakReminderFeature());
		registerFeature(new ForgeReminderFeature());
		registerFeature(new StonksAuctionReminderFeature());
		registerFeature(new UbikCubeReminderFeature());
		// Slayers
		registerFeature(new HighlightSlayerMobFeature());
		registerFeature(new SlayerCocoonedWarningFeature());
		registerFeature(new SlayerStatsFeature());
		// Slayers - Bosses
		registerFeature(new TarantulaBossFeature());
		registerFeature(new SvenBossFeature());
		// Stonks
		registerFeature(new ItemValueViewerFeature());
		registerFeature(new StonksCommandFeature());
		registerFeature(new StonksFeature());
		registerFeature(new NpcSellPriceTooltipFeature(6));
		registerFeature(new BazaarPriceTooltipFeature(1));
		registerFeature(new AuctionLowestBinTooltipFeature(2));
		registerFeature(new ItemValueTooltipFeature(4));
		registerFeature(new CopyLowestBinFeature());
		registerFeature(new BazaarOrderTrackerFeature());
		// UI
		registerFeature(new QuickNavigationFeature());
		registerFeature(new StoragePreviewFeature());
		registerFeature(new DeployableFeature());
		registerFeature(new MobTrackingFeature());
		registerFeature(new AbiphoneFavoriteContactFeature(0));
		registerFeature(new SacksOverlayFeature());
		registerFeature(new SelectedPetHighlightFeature());
		registerFeature(new TabListWidgetExtractorFeature());
		registerFeature(new ChatPromptFeature());
		registerFeature(new ItemRarityBackgroundFeature());
		registerFeature(new PersonalCompactorFeature());
		registerFeature(new SelectedBaitHighlightFeature());
		// UI - HUDs
		registerFeature(new FpsHud());
		registerFeature(new PingHud());
		registerFeature(new TpsHud());
		registerFeature(new DayHud());
		// Misc
		registerFeature(new BestiaryTrackerFeature());
		registerFeature(new HexTooltipFeature(5));
		registerFeature(new ObtainedDateTooltipFeature(55));
		registerFeature(new SkillLevelFeature(54));
		registerFeature(new CalendarAndEventsDateFeature(53));
		registerFeature(new AutoCompleteCommandsFeature());
		registerFeature(new ServerTrackerFeature());
		registerFeature(new HighlighterFeature());
		registerFeature(new PartyCommandFeature());
		registerFeature(new SearchBarCalculatorFeature());
		registerFeature(new SignCalculatorFeature());
		// Visuals
		registerFeature(new WaypointFeature());
		registerFeature(new RareDropVisualEffectFeature());
		registerFeature(new EtherWarpOverlayFeature());
		registerFeature(new GyrokineticOverlayFeature());
		// Vanilla
		registerFeature(new HideStatusEffectsFeature());
		registerFeature(new MuteVanillaSoundFeature());
		registerFeature(new ScrollableTooltipFeature());
		registerFeature(new ZoomFeature());

		// Après les enregistrements, initialise les dépendances
		postInitialize();
		// Enregistre les listeners
		registerListeners();
		CaribouStonks.LOGGER.info("{} features are now loaded and ready", FEATURE_INSTANCES.size());
	}

	@SuppressWarnings("unchecked")
	public <T extends Feature> T getFeature(@NonNull Class<T> featureClass) {
		return (T) FEATURE_INSTANCES.get(featureClass);
	}

	private void registerFeature(@NonNull Feature feature) {
		FEATURE_INSTANCES.put(feature.getClass(), feature);

		warnIfExperimental(feature);

		CaribouStonks.systems().handleFeatureRegistration(feature);
	}

	private void postInitialize() {
		for (Feature feature : FEATURE_INSTANCES.values()) {
			feature.postInitialize(this);
		}
	}

	private void registerListeners() {
		ClientTickEvents.END_CLIENT_TICK.register(_ -> {
			for (Feature feature : FEATURE_INSTANCES.values()) {
				feature.onClientTick();
			}
		});
		ClientPlayConnectionEvents.JOIN.register((_, _, _) -> {
			for (Feature feature : FEATURE_INSTANCES.values()) {
				feature.onClientJoinServer();
			}
		});
		TickScheduler.getInstance().runRepeating(() -> {
			for (Feature feature : FEATURE_INSTANCES.values()) {
				feature.onSecondPassed();
			}
		}, 1, TimeUnit.SECONDS);
	}

	private void warnIfExperimental(@NonNull Feature feature) {
		Experimental annotation = feature.getClass().getAnnotation(Experimental.class);

		Optional<String> experimental = annotation != null ? Optional.of(annotation.value()) : Optional.empty();
		experimental.ifPresent(s -> CaribouStonks.LOGGER.warn("[FeatureManager] {} is marked as Experimental {}",
				feature.getClass().getSimpleName(), "(" + s + ")"));
	}
}
