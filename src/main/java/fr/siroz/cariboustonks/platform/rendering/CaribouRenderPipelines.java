package fr.siroz.cariboustonks.platform.rendering;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.mod.integration.IrisIntegration;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.RenderPipelines.DebugPrimitiveParameters;
import net.minecraft.client.renderer.pipeline.RenderPipelines.LinesParameters;
import net.minecraft.client.renderer.pipeline.variant.DebugPrimitiveRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import org.jspecify.annotations.Nullable;

public final class CaribouRenderPipelines {

	// SIROZ-NOTE :: 26.4 - OK, mais a voir le reste pour confirmer,
	//  car je pense que c'est possible de simplifié/améliorer a la place de Function,
	//  mais c'est comme en 1.21 ou on avait ce principe, mais coté static brut sans le coté Fabric

	private CaribouRenderPipelines() {
	}

	public static void bootstrap() {
		IrisIntegration.assignPipelines();
	}

	// ---------- Snippets ----------

	private static final RenderPipeline.Snippet MATRICES_FOG_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.FOG)
			.buildSnippet();

	private static final RenderPipeline.Snippet POSITION_COLOR_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withVertexShader("core/position_color")
			.withFragmentShader("core/position_color")
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withCull(false)
			.buildSnippet();

	private static final RenderPipeline.Snippet LINES_SNIPPET = RenderPipeline.builder(MATRICES_FOG_SNIPPET)
			.withVertexShader("core/rendertype_lines")
			.withFragmentShader("core/rendertype_lines")
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
			.withPrimitiveTopology(PrimitiveTopology.LINES)
			.withCull(false)
			.buildSnippet();

	private static final RenderPipeline.Snippet TEXTURE_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexShader("core/position_tex_color")
			.withFragmentShader("core/position_tex_color")
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withCull(false)
			.buildSnippet();

	private static final ColorTargetState TRANSLUCENT = new ColorTargetState(BlendFunction.TRANSLUCENT);

	// ---------- Pipelines Vanilla ----------

	public static final Function<@Nullable OitStage, RenderPipeline> QUADS = stage -> RenderPipelines.debugPrimitive(
			new DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.QUADS, stage)
	);

	public static final Function<@Nullable OitStage, RenderPipeline> LINES = stage -> RenderPipelines.lines(
			new LinesParameters(stage == null ? LineRenderPipelineVariant.SOLID : LineRenderPipelineVariant.TRANSLUCENT_NO_DEPTH_WRITE, stage)
	);

	// ---------- Pipelines ----------

	public static final Function<@Nullable OitStage, RenderPipeline> BEAM
			= provider("beam", POSITION_COLOR_SNIPPET, PrimitiveTopology.TRIANGLES, false, TRANSLUCENT);

	public static final Function<@Nullable OitStage, RenderPipeline> BEAM_THROUGH_BLOCKS
			= provider("beam_through_blocks", POSITION_COLOR_SNIPPET, PrimitiveTopology.TRIANGLES, true, TRANSLUCENT);

	public static final Function<@Nullable OitStage, RenderPipeline> QUADS_THROUGH_BLOCKS
			= provider("quads_through_blocks", POSITION_COLOR_SNIPPET, PrimitiveTopology.QUADS, true, TRANSLUCENT);

	public static final Function<@Nullable OitStage, RenderPipeline> LINE_STRIP
			= provider("line_strip", POSITION_COLOR_SNIPPET, PrimitiveTopology.DEBUG_LINE_STRIP, false, TRANSLUCENT);

	public static final Function<@Nullable OitStage, RenderPipeline> LINES_THROUGH_BLOCKS
			= provider("lines_through_blocks", LINES_SNIPPET, PrimitiveTopology.LINES, true, ColorTargetState.DEFAULT);

	public static final Function<@Nullable OitStage, RenderPipeline> CIRCLE
			= provider("circles", POSITION_COLOR_SNIPPET, PrimitiveTopology.TRIANGLE_STRIP, false, TRANSLUCENT);

	public static final Function<@Nullable OitStage, RenderPipeline> CIRCLE_THROUGH_BLOCKS
			= provider("circles_through_blocks", POSITION_COLOR_SNIPPET, PrimitiveTopology.TRIANGLE_STRIP, true, TRANSLUCENT);

	public static final Function<@Nullable OitStage, RenderPipeline> TEXTURE
			= provider("textures", TEXTURE_SNIPPET, PrimitiveTopology.QUADS, false, TRANSLUCENT);

	public static final Function<@Nullable OitStage, RenderPipeline> TEXTURE_THROUGH_BLOCKS
			= provider("textures_through_blocks", TEXTURE_SNIPPET, PrimitiveTopology.QUADS, true, TRANSLUCENT);

	public static final GuiPipeline GUI_QUADS = GuiPipeline.of(() -> RenderPipeline.builder(POSITION_COLOR_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/gui_quads"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withColorTargetState(TRANSLUCENT)
			.build());

	@Deprecated
	public static final RenderPipeline BEACON_BEAM_TRANSLUCENT_NO_DEPTH_TEST = RenderPipeline.builder(MATRICES_FOG_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/beacon_beam_translucent_no_depth_test"))
			.withVertexShader("core/rendertype_beacon_beam")
			.withFragmentShader("core/rendertype_beacon_beam")
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexBinding(0, DefaultVertexFormat.BLOCK)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withColorTargetState(TRANSLUCENT)
			.withDepthStencilState(Optional.empty())
			.build();

	private static Function<@Nullable OitStage, RenderPipeline> provider(
			String name,
			RenderPipeline.Snippet snippet,
			PrimitiveTopology topology,
			boolean throughBlocks,
			ColorTargetState nonOitColor
	) {
		// Créer un provider OitStage > RenderPipeline.
		// Le pipeline est construit une seule fois par étape, servi ensuite par le cache de dynamicPipeline
		String id = "cariboustonks:" + name;
		Function<@Nullable OitStage, RenderPipeline> factory = stage -> build(name, snippet, topology, throughBlocks, nonOitColor, stage);
		return stage -> RenderPipelines.dynamicPipeline(stage, id, factory);
	}

	private static RenderPipeline build(
			String name,
			RenderPipeline.Snippet snippet,
			PrimitiveTopology topology,
			boolean throughBlocks,
			ColorTargetState nonOitColor,
			@Nullable OitStage stage
	) {
		RenderPipeline.Builder builder = RenderPipeline.builder(snippet).withPrimitiveTopology(topology);

		if (stage == null) {
			builder.withColorTargetState(nonOitColor)
					.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
		} else {
			// Le snippet OIT définit ses propres ColorTargetState / DepthStencilState
			builder.withSnippet(oitSnippet(stage));
		}

		if (throughBlocks) {
			// Après le snippet OIT, sinon réactive le test de profondeur
			builder.withDepthStencilState(Optional.empty());
		}

		String prefix = stage == null ? "" : "oit_" + stage.name().toLowerCase(Locale.ENGLISH) + "_";
		return builder.withLocation(CaribouStonks.identifier("pipeline/" + prefix + name)).build();
	}

	private static RenderPipeline.Snippet oitSnippet(OitStage stage) {
		return switch (stage) {
			case DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
			case TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
			case ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET;
		};
	}
}
