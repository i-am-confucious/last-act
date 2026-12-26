package dev.lastact.mixin;

import dev.lastact.OreoArt;
import net.minecraft.client.gui.hud.bar.ExperienceBar;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ExperienceBar.class)
abstract class MilkBar {
    @ModifyArg(method="method_70865",at=@At(value="INVOKE",
        target="Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V"),
        index=1,remap=false,require=0)
    private Identifier lastact$milkRim(Identifier id){return OreoArt.hud(id);}

    @ModifyArg(method="method_70865",at=@At(value="INVOKE",
        target="Lnet/minecraft/class_332;method_70846(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIIIIIII)V"),
        index=1,remap=false,require=0)
    private Identifier lastact$milkLevel(Identifier id){return OreoArt.hud(id);}
}
