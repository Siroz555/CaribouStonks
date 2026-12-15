package fr.siroz.cariboustonks.platform.mixin;

//import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//import com.mojang.blaze3d.pipeline.RenderPipeline;
//import fr.siroz.cariboustonks.config.ConfigManager;
//import fr.siroz.cariboustonks.platform.rendering.CaribouRenderPipelines;
//import net.minecraft.client.renderer.pipeline.RenderPipelines;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;

//@Mixin(RenderPipelines.class)
@Deprecated
public abstract class RenderPipelinesMixin {

//	@ModifyReturnValue(method = "beaconBeam", at = @At("RETURN"))
//	private static RenderPipeline cariboustonks$beaconBeamNoDepthTest(RenderPipeline original, RenderPipelines.BeaconBeamParameters params) {
//		if (ConfigManager.getConfig().vanilla.beaconBeamWithNoDepthTest && params.translucent() && params.oitStage() == null) {
//			return CaribouRenderPipelines.BEACON_BEAM_TRANSLUCENT_NO_DEPTH_TEST;
//		}
//		return original;
//	}
}
