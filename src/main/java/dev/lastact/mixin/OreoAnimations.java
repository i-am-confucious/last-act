package dev.lastact.mixin;

import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SpriteContents.Animator.class)
public interface OreoAnimations {
    @Accessor(value="field_64239",remap=false)
    Int2ObjectMap<GpuTextureView> lastact$frames();
    @Accessor(value="field_64241",remap=false)
    void lastact$dirty(boolean dirty);
}
