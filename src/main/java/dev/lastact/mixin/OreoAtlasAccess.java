package dev.lastact.mixin;

import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SpriteAtlasTexture.class)
public interface OreoAtlasAccess {
    @Invoker(value="method_76669",remap=false)
    void lastact$uploadAnimations();
}
