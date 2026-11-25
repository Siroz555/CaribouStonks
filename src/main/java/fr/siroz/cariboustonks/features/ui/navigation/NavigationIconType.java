package fr.siroz.cariboustonks.features.ui.navigation;

public enum NavigationIconType {
	VANILLA("Vanilla Item", "minecraft:bone"),
	SKYBLOCK("SkyBlock Item", "HYPERION"),
	SKULL("Custom Skull", "Base64 texture");

	private final String label;
	private final String hint;

	NavigationIconType(String label, String hint) {
		this.label = label;
		this.hint = hint;
	}

	public String label() {
		return label;
	}

	public String hint() {
		return hint;
	}
}
