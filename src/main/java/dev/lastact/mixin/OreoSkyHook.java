package dev.lastact.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.lastact.OreoCraft;
import dev.lastact.OreoSky;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
abstract class OreoSkyHook {
    @Shadow(remap=false) @Final private SpriteAtlasTexture field_63580;
    @Unique private OreoSky lastact$sky;

    // Prepare the texture before renderSun opens its RenderPass. No upload inside a pass.
    @Inject(method="method_62307",at=@At("HEAD"),require=0,remap=false)
    private void lastact$prepare(CallbackInfo ci) {
        if(!OreoCraft.oreo("sky")) {
            lastact$release();
            return;
        }
        if(lastact$sky==null)lastact$sky=new OreoSky();
        lastact$sky.prepare(field_63580);
    }

    @ModifyArg(method={"method_62303","method_62304"},at=@At(value="INVOKE",
        target="Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V",
        remap=false),index=0,require=0,remap=false)
    private RenderPipeline lastact$skyBlend(RenderPipeline original) {
        return lastact$sky!=null && lastact$sky.ready() ? OreoSky.PIPELINE : original;
    }

    @ModifyArg(method={"method_62303","method_62304"},at=@At(value="INVOKE",
        target="Lcom/mojang/blaze3d/systems/RenderPass;bindTexture(Ljava/lang/String;Lcom/mojang/blaze3d/textures/GpuTextureView;Lnet/minecraft/class_12137;)V",
        remap=false),index=1,require=0,remap=false)
    private GpuTextureView lastact$skyImage(GpuTextureView original) {
        return lastact$sky!=null && lastact$sky.ready() ? lastact$sky.view() : original;
    }

    @Inject(method="close",at=@At("HEAD"),remap=false)
    private void lastact$close(CallbackInfo ci) { lastact$release(); }

    @Unique private void lastact$release() {
        if(lastact$sky!=null)lastact$sky.close();
        lastact$sky=null;
    }
}
