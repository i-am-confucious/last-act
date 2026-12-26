package dev.lastact.mixin;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SpriteContents.class)
public interface SpritePixels {
    // These images belong to the active pack. Only read them while the atlas is live.
    @Accessor(value="field_40540",remap=false)
    NativeImage[] lastact$levels();
}
