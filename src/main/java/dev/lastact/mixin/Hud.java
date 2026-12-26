package dev.lastact.mixin;

import dev.lastact.CrystalOreo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class Hud {
    @Inject(method="method_55805",at=@At("TAIL"),remap=false)
    private void lastact$updateIndicator(DrawContext ctx,RenderTickCounter counter,CallbackInfo ci){
        CrystalOreo.indicator(ctx);
    }

    // An offset view is not the player's actual aim. Restore the crosshair on release.
    @Inject(method="method_1736",at=@At("HEAD"),cancellable=true,remap=false)
    private void lastact$crosshair(DrawContext ctx,RenderTickCounter counter,CallbackInfo ci){
        if(CrystalOreo.focusAmount()>.02)ci.cancel();
    }
}
