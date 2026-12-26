package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import dev.lastact.OreoShow;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fabric intermediary method names. Run after vanilla has moved the event to the client thread. */
@Mixin(ClientPlayNetworkHandler.class)
abstract class PlayListener {
    @Inject(method="method_11124",at=@At("TAIL"),remap=false)
    private void lastact$blast(ExplosionS2CPacket packet,CallbackInfo ci){
        OreoShow.blast(packet.center());
    }
    @Inject(method="method_49034",at=@At("TAIL"),remap=false)
    private void lastact$onEntityDamage(EntityDamageS2CPacket packet,CallbackInfo ci){
        OreoCraft.damage(packet);
    }
    @Inject(method="method_11148",at=@At("TAIL"),remap=false)
    private void lastact$onEntityStatus(EntityStatusS2CPacket packet,CallbackInfo ci){
        OreoCraft.status(packet);
    }
    @Inject(method="method_43596",at=@At("TAIL"),remap=false)
    private void lastact$onGameMessage(GameMessageS2CPacket packet,CallbackInfo ci){
        if(packet.overlay())return;
        OreoCraft.message(packet.content());
        OreoCraft.matchResult((ClientPlayNetworkHandler)(Object)this,packet.content(),false);
    }
    @Inject(method="method_34083",at=@At("TAIL"),remap=false)
    private void lastact$onTitle(TitleS2CPacket packet,CallbackInfo ci){
        OreoCraft.matchResult((ClientPlayNetworkHandler)(Object)this,packet.text(),true);
    }
}
