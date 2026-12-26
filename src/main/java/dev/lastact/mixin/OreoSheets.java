package dev.lastact.mixin;

import dev.lastact.OreoTextures;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableTexture.class)
abstract class OreoSheets {
    @Inject(method="method_65856",at=@At("TAIL"),remap=false)
    private void lastact$sheet(NativeImage image,CallbackInfo ci){
        OreoTextures.sheet((ReloadableTexture)(Object)this,image);
    }
}
