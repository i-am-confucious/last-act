package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
abstract class WindowFocus {
    @Inject(method="method_15995",at=@At("TAIL"),remap=false)
    private void lastact$windowFocus(boolean focused, CallbackInfo ci){
        OreoCraft.windowFocus(focused);
    }
}
