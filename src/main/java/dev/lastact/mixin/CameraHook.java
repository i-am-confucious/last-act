package dev.lastact.mixin;

import dev.lastact.CrystalOreo;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class CameraHook {
    @Inject(method="method_76295",at=@At("TAIL"),remap=false)
    private void lastact$frame(RenderTickCounter counter,CallbackInfo ci){
        CrystalOreo.frameCamera();
    }

    @Inject(method="method_3196",at=@At("RETURN"),remap=false,cancellable=true)
    private void lastact$fieldOfView(Camera camera,float partial,boolean world,CallbackInfoReturnable<Float> ci){
        float strength=CrystalOreo.focusAmount();
        if(world && strength>0){
            float normal=ci.getReturnValue();
            ci.setReturnValue(normal+Math.clamp(115-normal,0f,7f)*strength);
        }
    }
}
