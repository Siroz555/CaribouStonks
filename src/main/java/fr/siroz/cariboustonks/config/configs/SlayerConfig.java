package fr.siroz.cariboustonks.config.configs;

import dev.isxander.yacl3.config.v2.api.SerialEntry;
import fr.siroz.cariboustonks.core.module.color.Colors;
import fr.siroz.cariboustonks.core.module.hud.HudAnchor;
import fr.siroz.cariboustonks.core.module.hud.HudConfig;
import java.awt.Color;

public class SlayerConfig {

	@SerialEntry
	public StatsHud statsHud = new StatsHud();

	@SerialEntry
	public boolean slayerBossCocoonedWarning = false;

	@SerialEntry
	public boolean bossSpawnAlert = false;

	@SerialEntry
	public boolean minibossSpawnAlert = false;

	@SerialEntry
	public boolean highlightBoss = false;

	@SerialEntry
	public Color highlightBossColor = Colors.RED.toAwtColor();

	@SerialEntry
	public boolean highlightMiniboss = false;

	@SerialEntry
	public Color highlightMinibossColor = Colors.RED.toAwtColor();

	@SerialEntry
	public boolean showStatsBreakdown = false;

	@SerialEntry
	public boolean showStatsInChat = false;

	@SerialEntry
	public TarantulaBoss tarantulaBoss = new TarantulaBoss();

	@SerialEntry
	public SvenBoss svenBoss = new SvenBoss();

	public static class StatsHud implements HudConfig {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public int x = 250;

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

	public static class TarantulaBoss {

		@SerialEntry
		public boolean highlightBossEggs = true;

		@SerialEntry
		public Color highlightBossEggsColor = Colors.DARK_PURPLE.toAwtColor();

		@SerialEntry
		public boolean showCursorLineToBossEggs = false;
	}

	public static class SvenBoss {

		@SerialEntry
		public boolean alphaChiefSolver = false;

		@SerialEntry
		public Color alphaChiefSolverColor = Colors.GREEN.toAwtColor();
	}
}
