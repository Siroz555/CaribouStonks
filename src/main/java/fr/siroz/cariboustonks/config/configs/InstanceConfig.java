package fr.siroz.cariboustonks.config.configs;

import dev.isxander.yacl3.config.v2.api.SerialEntry;

public class InstanceConfig {

	@SerialEntry
	public TheCatacombs theCatacombs = new TheCatacombs();

	public static class TheCatacombs {

		@SerialEntry
		public boolean bossThornSpiritBearTimers = false;

		@SerialEntry
		public boolean bossSadanTerracottaTimers = false;

		@SerialEntry
		public WitherKing witherKing = new WitherKing();

		public static class WitherKing {

			@SerialEntry
			public boolean showSpawnMessage = false;

			@SerialEntry
			public boolean showSpawnTitle = false;

			@SerialEntry
			public boolean showSpawnTime = false;

			@SerialEntry
			public boolean showDragBoundingBox = false;

			@SerialEntry
			public boolean showDragTargetLine = false;

			@SerialEntry
			public boolean showLastBreathTarget = false;
		}
	}
}
