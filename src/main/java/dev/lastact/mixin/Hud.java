package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import dev.lastact.OreoArt;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class Hud {
    @ModifyArg(method={"method_1759","method_58477"},at=@At(value="INVOKE",
        target="Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V"),
        index=1,remap=false,require=0)
    private Identifier lastact$cookieBar(Identifier id){return OreoArt.hud(id);}

    @Inject(method="method_55805",at=@At("TAIL"),remap=false)
    private void lastact$updateIndicator(DrawContext ctx,RenderTickCounter counter,CallbackInfo ci){
        OreoCraft.indicator(ctx);
    }

    // An offset view is not the player's actual aim. Restore the crosshair on release.
    @Inject(method="method_1736",at=@At("HEAD"),cancellable=true,remap=false)
    private void lastact$crosshair(DrawContext ctx,RenderTickCounter counter,CallbackInfo ci){
        if(OreoCraft.focusAmount()>.02)ci.cancel();
    }
}
