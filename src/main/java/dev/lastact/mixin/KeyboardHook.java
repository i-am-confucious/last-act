package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
abstract class KeyboardHook {
    @Inject(method="method_1466",at=@At("HEAD"),cancellable=true,remap=false)
    private void lastact$onKey(long window,int action,KeyInput input,CallbackInfo ci){
        if(action==1 && OreoCraft.key(window,input.key(),input.modifiers())) ci.cancel();
    }
}
