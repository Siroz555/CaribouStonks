package fr.siroz.cariboustonks.config.configs;

import dev.isxander.yacl3.config.v2.api.SerialEntry;

public class VanillaConfig {

	@SerialEntry
	public boolean hideWorldLoadingScreen = false;

	@SerialEntry
	public boolean hideTutorialsToast = true;

	@SerialEntry
	public boolean stopCursorResetPosition = false;

	@SerialEntry
	public boolean displayOwnNametagUsername = false;

	@SerialEntry
	public boolean uninterruptedMusic = false;

	@SerialEntry
	public boolean beaconBeamWithNoDepthTest = false;

	@SerialEntry
	public boolean hidePingIcon = false;

	@SerialEntry
	public boolean closeSignWithEnter = false;

	@SerialEntry
	public Overlay overlay = new Overlay();

	@SerialEntry
	public Zoom zoom = new Zoom();

	@SerialEntry
	public ScrollableTooltip scrollableTooltip = new ScrollableTooltip();

	@SerialEntry
	public Mob mob = new Mob();

	@SerialEntry
	public ItemModelCustomization itemModelCustomization = new ItemModelCustomization();

	@SerialEntry
	public Sound sound = new Sound();

	public static class Overlay {

		@SerialEntry
		public boolean hideFireOverlay = false;

		@SerialEntry
		public boolean hideArmorOverlay = false;

		@SerialEntry
		public boolean hideFoodOverlay = false;

		@SerialEntry
		public boolean hideStatusEffectsOverlay = false;
	}

	public static class Zoom {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public boolean mouseScrolling = false;
	}

	public static class ScrollableTooltip {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public boolean reverseScroll = false;

		@SerialEntry
		public boolean startOnTop = false;
	}

	public static class ItemModelCustomization {

		@SerialEntry
		public boolean enabled = false;

		@SerialEntry
		public int swingDuration = 6; // Entity->FLAG_GLOWING (protected)

		@SerialEntry
		public boolean ignoreMiningEffects = false;

		@SerialEntry
		public CustomHand mainHand = new CustomHand();

		@SerialEntry
		public CustomHand offHand = new CustomHand();

		public static class CustomHand {

			@SerialEntry
			public float scale = 1f;

			@SerialEntry
			public float x = 0f;

			@SerialEntry
			public float y = 0f;

			@SerialEntry
			public float z = 0f;

			@SerialEntry
			public float xRotation = 0f;

			@SerialEntry
			public float yRotation = 0f;

			@SerialEntry
			public float zRotation = 0f;

			public CustomHand copyFrom(CustomHand other) {
				this.x = other.x;
				this.y = other.y;
				this.z = other.z;
				this.scale = other.scale;
				this.xRotation = other.xRotation;
				this.yRotation = other.yRotation;
				this.zRotation = other.zRotation;
				return this;
			}
		}
	}

	public static class Sound {

		@SerialEntry
		public boolean muteLightning = false;

		@SerialEntry
		public boolean mutePlayerFall = false;

		@SerialEntry
		public boolean muteEnderman = false;

		@SerialEntry
		public boolean mutePhantom = false;
	}

	public static class Mob {

		@SerialEntry
		public boolean hideFireOnEntities = false;
	}
}
