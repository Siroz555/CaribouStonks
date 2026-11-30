package fr.siroz.cariboustonks.config.configs;

import dev.isxander.yacl3.config.v2.api.SerialEntry;
import fr.siroz.cariboustonks.core.module.hud.HudAnchor;
import fr.siroz.cariboustonks.core.module.hud.HudConfig;
import fr.siroz.cariboustonks.core.module.waypoint.Waypoint;
import fr.siroz.cariboustonks.core.skyblock.data.hypixel.bazaar.BazaarPriceType;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.awt.Color;

public class UIAndVisualsConfig {

	@SerialEntry
	public boolean highlightSelectedPet = false;

	@SerialEntry
	public boolean abiphoneFavoriteContacts = true;

	@SerialEntry
	public boolean rareDropVisualEffect = true;

	@SerialEntry
	public boolean storagePreview = false;

	@SerialEntry
	public boolean personalCompactorHighlighter = false;

	@SerialEntry
	public boolean baitSackHighlighter = false;

	@SerialEntry
	public QuickNavigation quickNavigation = new QuickNavigation();

	@SerialEntry
	public ChatPrompt chatPrompt = new ChatPrompt();

	@SerialEntry
	public ItemRarityBackground itemRarityBackground = new ItemRarityBackground();

	@SerialEntry
	public Deployables deployables = new Deployables();

	@SerialEntry
	public MobTracking mobTracking = new MobTracking();

	@SerialEntry
	public TabListWidget tabListWidget = new TabListWidget();

	@SerialEntry
	public SacksOverlay sacksOverlay = new SacksOverlay();

	@SerialEntry
	public ObjectOpenHashSet<String> favoriteAbiphoneContacts = new ObjectOpenHashSet<>();

	@SerialEntry
	public ColoredEnchantment coloredEnchantment = new ColoredEnchantment();

	@SerialEntry
	public SharedPositionWaypoint sharedPositionWaypoint = new SharedPositionWaypoint();

	@SerialEntry
	public Overlay overlay = new Overlay();

	@SerialEntry
	public PingHud pingHud = new PingHud();

	@SerialEntry
	public FPSHud fpsHud = new FPSHud();

	@SerialEntry
	public TpsHud tpsHud = new TpsHud();

	@SerialEntry
	public DayHud dayHud = new DayHud();

	public static class QuickNavigation {

		@SerialEntry
		public boolean enabled = false;
	}

	public static class ChatPrompt {

		@SerialEntry
		public boolean clickAnywhereOnScreenToAcceptPrompt = false;
	}

	public static class ItemRarityBackground {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public float opacity = 0.5f;
	}

	public static class Deployables {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public boolean detectPowerOrbs = true;

		@SerialEntry
		public boolean detectFlares = false;

		@SerialEntry
		public boolean detectPersonals = false;

		@SerialEntry
		public DeployableHud hud = new DeployableHud();

		public static class DeployableHud implements HudConfig {

			@SerialEntry
			public boolean showHud = true;

			@SerialEntry
			public int x = 150;

			@SerialEntry
			public int y = 15;

			@SerialEntry
			public float scale = 1f;

			@SerialEntry
			public HudAnchor anchor = HudAnchor.TOP_LEFT;

			@Override
			public int x() {
				return this.x;
			}

			@Override
			public void setX(int x) {
				this.x = x;
			}

			@Override
			public int y() {
				return this.y;
			}

			@Override
			public void setY(int y) {
				this.y = y;
			}

			@Override
			public float scale() {
				return this.scale;
			}

			@Override
			public void setScale(float scale) {
				this.scale = scale;
			}

			@Override
			public HudAnchor anchor() {
				return anchor;
			}

			@Override
			public void setAnchor(HudAnchor anchor) {
				this.anchor = anchor;
			}

			@Override
			public boolean shouldRender() {
				return this.showHud;
			}
		}
	}

	public static class MobTracking {

		@SerialEntry
		public boolean tracking = true;

		@SerialEntry
		public boolean showInBossBar = true;

		@SerialEntry
		public boolean enableSlayer = true;

		@SerialEntry
		public String spawnMessage = "§bNearby!";

		@SerialEntry
		public boolean playSoundWhenSpawn = true;

		@SerialEntry
		public Color highlightColor = Color.WHITE;

		@SerialEntry
		public TrackingHud hud = new TrackingHud();

		public static class TrackingHud implements HudConfig {

			@SerialEntry
			public boolean showInHud = false;

			@SerialEntry
			public int x = 125;

			@SerialEntry
			public int y = 25;

			@SerialEntry
			public float scale = 1f;

			@SerialEntry
			public HudAnchor anchor = HudAnchor.TOP_LEFT;

			@Override
			public int x() {
				return this.x;
			}

			@Override
			public void setX(int x) {
				this.x = x;
			}

			@Override
			public int y() {
				return this.y;
			}

			@Override
			public void setY(int y) {
				this.y = y;
			}

			@Override
			public float scale() {
				return this.scale;
			}

			@Override
			public void setScale(float scale) {
				this.scale = scale;
			}

			@Override
			public HudAnchor anchor() {
				return anchor;
			}

			@Override
			public void setAnchor(HudAnchor anchor) {
				this.anchor = anchor;
			}

			@Override
			public boolean shouldRender() {
				return this.showInHud;
			}
		}
	}

	public static class TabListWidget {

		@SerialEntry
		public HudPositioner hud = new HudPositioner();

		@SerialEntry
		public String customWidgets = "";

		@SerialEntry
		public boolean pickaxeAbility = true;

		@SerialEntry
		public boolean bestiary = false;

		@SerialEntry
		public boolean slayer = false;

		@SerialEntry
		public boolean pet = false;

		@SerialEntry
		public boolean pity = false;

		@SerialEntry
		public boolean commissions = false;

		public static class HudPositioner implements HudConfig {

			@SerialEntry
			public boolean enabled = false;

			@SerialEntry
			public int x = 10;

			@SerialEntry
			public int y = 50;

			@SerialEntry
			public float scale = 1f;

			@SerialEntry
			public HudAnchor anchor = HudAnchor.TOP_LEFT;

			@Override
			public int x() {
				return this.x;
			}

			@Override
			public void setX(int x) {
				this.x = x;
			}

			@Override
			public int y() {
				return this.y;
			}

			@Override
			public void setY(int y) {
				this.y = y;
			}

			@Override
			public float scale() {
				return this.scale;
			}

			@Override
			public void setScale(float scale) {
				this.scale = scale;
			}

			@Override
			public HudAnchor anchor() {
				return anchor;
			}

			@Override
			public void setAnchor(HudAnchor anchor) {
				this.anchor = anchor;
			}

			@Override
			public boolean shouldRender() {
				return this.enabled;
			}
		}
	}

	public static class SacksOverlay {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public int listSize = 15;

		@SerialEntry
		public BazaarPriceType priceType = BazaarPriceType.BUY;

		@SerialEntry
		public float scale = 1f;
	}

	public static class Overlay {

		@SerialEntry
		public boolean gyrokineticWand = false;

		@SerialEntry
		public boolean etherWarp = false;

		@SerialEntry
		public boolean etherWarpZoom = false;

		@SerialEntry
		public boolean etherWarpSubtitle = false;
	}

	public static class ColoredEnchantment {

		@SerialEntry
		public boolean showMaxEnchants = false;

		@SerialEntry
		public boolean maxEnchantsRainbow = false;

		@SerialEntry
		public Color maxEnchantsColor = Color.RED;

		@SerialEntry
		public boolean showGoodEnchants = false;

		@SerialEntry
		public Color goodEnchantsColor = Color.ORANGE;
	}

	public static class SharedPositionWaypoint {

		@SerialEntry
		public boolean enabled = true;

		@SerialEntry
		public int showTime = 15;

		@SerialEntry
		public Waypoint.Type type = Waypoint.Type.WAYPOINT;

		@SerialEntry
		public boolean rainbow = false;

		@SerialEntry
		public Color color = Color.RED;

		@SerialEntry
		public boolean shareWithArea = false;
	}

	public static class PingHud implements HudConfig {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public int x = 58;

		@SerialEntry
		public int y = 8;

		@SerialEntry
		public float scale = 1f;

		@SerialEntry
		public HudAnchor anchor = HudAnchor.TOP_LEFT;

		@Override
		public int x() {
			return this.x;
		}

		@Override
		public void setX(int x) {
			this.x = x;
		}

		@Override
		public int y() {
			return this.y;
		}

		@Override
		public void setY(int y) {
			this.y = y;
		}

		@Override
		public float scale() {
			return this.scale;
		}

		@Override
		public void setScale(float scale) {
			this.scale = scale;
		}

		@Override
		public HudAnchor anchor() {
			return anchor;
		}

		@Override
		public void setAnchor(HudAnchor anchor) {
			this.anchor = anchor;
		}

		@Override
		public boolean shouldRender() {
			return this.enabled;
		}
	}

	public static class FPSHud implements HudConfig {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public int x = 6;

		@SerialEntry
		public int y = 64;

		@SerialEntry
		public float scale = 1f;

		@SerialEntry
		public HudAnchor anchor = HudAnchor.TOP_LEFT;

		@Override
		public int x() {
			return this.x;
		}

		@Override
		public void setX(int x) {
			this.x = x;
		}

		@Override
		public int y() {
			return this.y;
		}

		@Override
		public void setY(int y) {
			this.y = y;
		}

		@Override
		public float scale() {
			return this.scale;
		}

		@Override
		public void setScale(float scale) {
			this.scale = scale;
		}

		@Override
		public HudAnchor anchor() {
			return anchor;
		}

		@Override
		public void setAnchor(HudAnchor anchor) {
			this.anchor = anchor;
		}

		@Override
		public boolean shouldRender() {
			return this.enabled;
		}
	}

	public static class TpsHud implements HudConfig {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public int x = 6;

		@SerialEntry
		public int y = 8;

		@SerialEntry
		public float scale = 1f;

		@SerialEntry
		public HudAnchor anchor = HudAnchor.TOP_LEFT;

		@Override
		public int x() {
			return this.x;
		}

		@Override
		public void setX(int x) {
			this.x = x;
		}

		@Override
		public int y() {
			return this.y;
		}

		@Override
		public void setY(int y) {
			this.y = y;
		}

		@Override
		public float scale() {
			return this.scale;
		}

		@Override
		public void setScale(float scale) {
			this.scale = scale;
		}

		@Override
		public HudAnchor anchor() {
			return anchor;
		}

		@Override
		public void setAnchor(HudAnchor anchor) {
			this.anchor = anchor;
		}

		@Override
		public boolean shouldRender() {
			return this.enabled;
		}
	}

	public static class DayHud implements HudConfig {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public int x = 20;

		@SerialEntry
		public int y = 64;

		@SerialEntry
		public float scale = 1f;

		@SerialEntry
		public HudAnchor anchor = HudAnchor.TOP_LEFT;

		@Override
		public int x() {
			return this.x;
		}

		@Override
		public void setX(int x) {
			this.x = x;
		}

		@Override
		public int y() {
			return this.y;
		}

		@Override
		public void setY(int y) {
			this.y = y;
		}

		@Override
		public float scale() {
			return this.scale;
		}

		@Override
		public void setScale(float scale) {
			this.scale = scale;
		}

		@Override
		public HudAnchor anchor() {
			return anchor;
		}

		@Override
		public void setAnchor(HudAnchor anchor) {
			this.anchor = anchor;
		}

		@Override
		public boolean shouldRender() {
			return this.enabled;
		}
	}
}
