package dev.lastact.mixin;

import dev.lastact.CrystalOreo;
import net.minecraft.client.render.*;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class RenderWorld {
    // The main pass calls renderBlockDamage every frame, just ahead of its buffer flush.
    @Inject(method="method_62206",at=@At("TAIL"),remap=false)
    private void lastact$renderBlockDamage(MatrixStack matrices,VertexConsumerProvider.Immediate buffers,
                                           WorldRenderState state,CallbackInfo ci) {
        CrystalOreo.render(buffers,state.cameraRenderState.pos);
    }
}
