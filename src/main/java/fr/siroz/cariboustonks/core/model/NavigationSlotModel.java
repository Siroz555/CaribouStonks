package fr.siroz.cariboustonks.core.model;

import fr.siroz.cariboustonks.features.ui.navigation.NavigationIconType;
import org.jspecify.annotations.NonNull;

/**
 * Configuration d'un des 14 boutons de navigation.
 *
 * @param name      name
 * @param command   command
 * @param iconType  icon type (origine)
 * @param iconValue icon value (selon le type)
 */
public record NavigationSlotModel(
		@NonNull String name,
		@NonNull String command,
		@NonNull NavigationIconType iconType,
		@NonNull String iconValue
) {

	public static final NavigationSlotModel EMPTY = new NavigationSlotModel("", "", NavigationIconType.VANILLA, "");

	// SIROZ-NOTE :: a faire de partout
	// Normalisé - constructeur canonique utilisé par Gson donc anti corruption
	@SuppressWarnings("ALL")
	public NavigationSlotModel {
		name = name == null ? "" : name;
		command = command == null ? "" : command;
		iconType = iconType == null ? NavigationIconType.VANILLA : iconType;
		iconValue = iconValue == null ? "" : iconValue;
	}

	public boolean isEmpty() {
		return name.isBlank() && command.isBlank() && iconValue.isBlank();
	}

	public NavigationSlotModel withName(@NonNull String newName) {
		return new NavigationSlotModel(newName, command, iconType, iconValue);
	}

	public NavigationSlotModel withCommand(@NonNull String newCommand) {
		return new NavigationSlotModel(name, newCommand, iconType, iconValue);
	}

	public NavigationSlotModel withIcon(@NonNull NavigationIconType newType, @NonNull String newValue) {
		return new NavigationSlotModel(name, command, newType, newValue);
	}
}
