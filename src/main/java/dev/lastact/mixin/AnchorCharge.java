package dev.lastact.mixin;

import dev.lastact.OreoShow;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
abstract class AnchorCharge {
    // Only replace the debris emitted by the break event. Mining, drops and sound stay vanilla.
    @Inject(method="method_31595",at=@At("HEAD"),cancellable=true,remap=false)
    private void lastact$break(BlockPos pos,BlockState state,CallbackInfo ci){
        if(OreoShow.broken((ClientWorld)(Object)this,pos,state))ci.cancel();
    }

    // Fires for a changed state, including locally predicted charges and server corrections.
    @Inject(method="method_16109",at=@At("TAIL"),remap=false)
    private void lastact$charge(BlockPos pos,BlockState oldState,BlockState newState,CallbackInfo ci){
        OreoShow.changed((ClientWorld)(Object)this,pos,oldState,newState);
    }
}
