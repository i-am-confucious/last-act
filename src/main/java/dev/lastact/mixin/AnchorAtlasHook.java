package dev.lastact.mixin;

import dev.lastact.AnchorAtlas;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteAtlasTexture.class)
abstract class AnchorAtlasHook {
    @Inject(method="method_45848",at=@At("TAIL"),remap=false)
    private void lastact$created(SpriteLoader.StitchResult result,CallbackInfo ci){
        AnchorAtlas.created((SpriteAtlasTexture)(Object)this,result);
    }

    @Inject(method="method_4612",at=@At("TAIL"),remap=false)
    private void lastact$afterAnimations(CallbackInfo ci){
        AnchorAtlas.afterAnimations((SpriteAtlasTexture)(Object)this);
    }

    @Inject(method={"method_4601","close"},at=@At("HEAD"),remap=false)
    private void lastact$releaseAtlas(CallbackInfo ci){
        AnchorAtlas.clear((SpriteAtlasTexture)(Object)this);
    }
}
