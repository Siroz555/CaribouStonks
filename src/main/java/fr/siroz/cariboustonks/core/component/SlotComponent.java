package fr.siroz.cariboustonks.core.component;

import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * A {@code Component} that draws something on item slots, optionally restricted to some screens and surfaces.
 */
public sealed interface SlotComponent extends Component permits SlotDecorationComponent, SlotLabelComponent {

	@Nullable
	MatcherTrait getTrait();

	boolean supports(@NonNull Surface surface);
}
