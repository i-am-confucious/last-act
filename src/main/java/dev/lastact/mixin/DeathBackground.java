package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
abstract class DeathBackground {
    // Ease away just the red wash. Vanilla retains all input, text and respawn timing.
    @Inject(method="method_25420",at=@At("HEAD"),cancellable=true,remap=false)
    private void lastact$deathTint(DrawContext ctx,int x,int y,float delta,CallbackInfo ci){
        if(!OreoCraft.showingDeath())return;
        float fade=1-OreoCraft.focusAmount();
        ctx.fillGradient(0,0,ctx.getScaledWindowWidth(),ctx.getScaledWindowHeight(),
            (Math.round(96*fade)<<24)|0x500000,(Math.round(160*fade)<<24)|0x803030);
        ci.cancel();
    }
}
