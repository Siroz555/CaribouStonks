package fr.siroz.cariboustonks.core.module.gui;

/**
 * Where an item is being drawn
 */
public enum Surface {
	/**
	 * Slots in the open container
	 */
	CONTAINER,
	/**
	 * Slots in the player's inventory displayed on a screen
	 */
	PLAYER_INVENTORY,
	/**
	 * Hotbar HUD
	 */
	HOTBAR,
	/**
	 * Special case between features
	 */
	PREVIEW
}
