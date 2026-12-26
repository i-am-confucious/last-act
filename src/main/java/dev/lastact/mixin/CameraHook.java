package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class CameraHook {
    @Inject(method="method_76295",at=@At("TAIL"),remap=false)
    private void lastact$frame(RenderTickCounter counter,CallbackInfo ci){
        OreoCraft.frameCamera();
    }

    @Inject(method="method_3196",at=@At("RETURN"),remap=false,cancellable=true)
    private void lastact$fieldOfView(Camera camera,float partial,boolean world,CallbackInfoReturnable<Float> ci){
        float strength=OreoCraft.focusAmount();
        if(world && strength>0){
            float normal=ci.getReturnValue();
            float widen=OreoCraft.showingDeath()?Math.max(0,74-normal):Math.clamp(115-normal,0f,7f);
            ci.setReturnValue(normal+widen*strength);
        }
    }

    @Inject(method="method_3198",at=@At("HEAD"),cancellable=true,remap=false)
    private void lastact$steadyDeathView(MatrixStack matrices,float partial,CallbackInfo ci){
        if(OreoCraft.showingDeath())ci.cancel();
    }

    // Apply the same shift to the world and culling projections. Keep the buttons where they are.
    @Inject(method="method_22973",at=@At("RETURN"),remap=false)
    private void lastact$frameBesideControls(float fov,CallbackInfoReturnable<Matrix4f> ci){
        float shift=OreoCraft.deathShift();
        if(shift!=0){
            Matrix4f m=ci.getReturnValue();
            m.m20(m.m20()+shift);
        }
    }
}
