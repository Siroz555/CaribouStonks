package fr.siroz.cariboustonks.platform.rendering.world.state;

import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4fc;

public record TextRenderState(
		FormattedCharSequence text,
		Matrix4fc matrix,
		float offsetX,
		float offsetY
) {
}
