package dev.lastact.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dev.lastact.OreoTextures;
import net.minecraft.client.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
abstract class OreoFrames {
    @Inject(method="method_45818",at=@At("RETURN"),remap=false)
    private void lastact$link(GpuBufferSlice slice,int level,CallbackInfoReturnable<SpriteContents.Animator> ci){
        if(ci.getReturnValue()!=null)OreoTextures.animated((SpriteContents)(Object)this,ci.getReturnValue());
    }
}
