package fr.siroz.cariboustonks.platform.rendering;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import fr.siroz.cariboustonks.CaribouStonks;
import fr.siroz.cariboustonks.core.mod.integration.IrisIntegration;
import java.util.Optional;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;

public final class CaribouRenderPipelines {

	private CaribouRenderPipelines() {
	}

	public static void bootstrap() {
		IrisIntegration.assignPipelines();
	}

	// ---------- Snippets ----------

	private static final RenderPipeline.Snippet TEXTURE_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexShader("core/position_tex_color")
			.withFragmentShader("core/position_tex_color")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withCull(false)
			.buildSnippet();

	private static final RenderPipeline.Snippet OIT_TEXTURE_SNIPPET = RenderPipeline.builder()
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexShader("core/position_tex_color")
			.withFragmentShader("core/position_tex_color")
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withCull(false)
			.buildSnippet();

	// ---------- Oit Pipeline Sets ----------

	public static final OitPipelineSet OIT_BEAM = RenderPipelines.register(
			OitPipelineSet.builder("oit_beams", RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
					.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
					.withCull(false)).build()
	);

	public static final OitPipelineSet OIT_LINES_STRIP = RenderPipelines.register(
			OitPipelineSet.builder("oit_lines_strip", RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
					.withPrimitiveTopology(PrimitiveTopology.DEBUG_LINE_STRIP)
					.withCull(false)).build()
	);

	public static final OitPipelineSet OIT_CIRCLE = RenderPipelines.register(
			OitPipelineSet.builder("oit_circles", RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
					.withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
					.withCull(false)).build()
	);

	public static final OitPipelineSet OIT_TEXTURE = RenderPipelines.register(
			OitPipelineSet.builder("oit_textures", RenderPipeline.builder(OIT_TEXTURE_SNIPPET)).build()
	);

	// ---------- Pipelines ----------

	public static final RenderPipeline BEAM = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/beam"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			.withCull(false)
			.build()
	);

	public static final RenderPipeline BEAM_THROUGH_BLOCKS = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/beam_through_blocks"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withDepthStencilState(Optional.empty())
			.withCull(false)
			.build()
	);

	public static final RenderPipeline FILLED_THROUGH_BLOCKS = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/filled_box_through_blocks"))
			.withDepthStencilState(Optional.empty())
			.build()
	);

	public static final RenderPipeline LINE_STRIP = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/line_strip"))
			.withPrimitiveTopology(PrimitiveTopology.DEBUG_LINE_STRIP)
			.build()
	);

	public static final RenderPipeline LINES_THROUGH_BLOCKS = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/lines_through_blocks"))
			.withColorTargetState(ColorTargetState.DEFAULT)
			.withDepthStencilState(Optional.empty())
			.build()
	);

	public static final RenderPipeline CIRCLE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/circles"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
			.withCull(false)
			.build()
	);

	public static final RenderPipeline CIRCLE_THROUGH_BLOCKS = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/circles_through_blocks"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
			.withDepthStencilState(Optional.empty())
			.withCull(false)
			.build()
	);

	public static final RenderPipeline QUADS_THROUGH_BLOCKS = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/quads_through_blocks"))
			.withDepthStencilState(Optional.empty())
			.withCull(false)
			.build()
	);

	public static final RenderPipeline TEXTURE = RenderPipelines.register(RenderPipeline.builder(TEXTURE_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/textures"))
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			.build()
	);

	public static final RenderPipeline TEXTURE_THROUGH_BLOCKS = RenderPipelines.register(RenderPipeline.builder(TEXTURE_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/textures_through_blocks"))
			.withDepthStencilState(Optional.empty())
			.build()
	);

	public static final RenderPipeline GUI_QUADS = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(CaribouStonks.identifier("pipeline/gui_quads"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withDepthStencilState(Optional.empty())
			.build()
	);
}
