package dev.lastact.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gl.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderPipelines.class)
public interface PipelineAccess {
    @Accessor(value="field_56860",remap=false)
    static RenderPipeline.Snippet lastact$positionColor(){throw new AssertionError();}
}
