package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import dev.lastact.OreoPlayer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Entity rendering and first-person arms share this getter. The player-list profile stays untouched. */
@Mixin(AbstractClientPlayerEntity.class)
abstract class OreoPlayerHook {
    @Unique private OreoPlayer lastact$wardrobe;

    @Inject(method="method_52814",at=@At("RETURN"),cancellable=true,remap=false)
    private void lastact$playerSuit(CallbackInfoReturnable<SkinTextures> ci){
        var player=(AbstractClientPlayerEntity)(Object)this;
        boolean local=player instanceof ClientPlayerEntity;
        if(!local && !(player instanceof OtherClientPlayerEntity))return;
        if(!OreoCraft.oreo(local?"suit":"players") || ci.getReturnValue()==null)return;
        var team=local?null:player.getScoreboardTeam();
        if(lastact$wardrobe==null)lastact$wardrobe=new OreoPlayer();
        ci.setReturnValue(lastact$wardrobe.dress(ci.getReturnValue(),local,player.getUuid(),
                team==null?null:team.getColor()));
    }
}
