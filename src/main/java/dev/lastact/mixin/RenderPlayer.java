package dev.lastact.mixin;

import dev.lastact.CrystalOreo;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
abstract class RenderPlayer {
    @Inject(method="method_3950",at=@At("HEAD"),cancellable=true,remap=false)
    private void lastact$shouldRender(Entity entity,Frustum frustum,double x,double y,double z,
                                      CallbackInfoReturnable<Boolean> ci){
        if(CrystalOreo.replaced(entity)) ci.setReturnValue(false);
    }
}
