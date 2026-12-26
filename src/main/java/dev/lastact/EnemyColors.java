package dev.lastact;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.SheepEntityRenderState;
import net.minecraft.client.render.entity.state.TropicalFishEntityRenderState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/** Snapshot the visible body once at impact. No entity or skin references follow the burst. */
final class EnemyColors {
    private record Skin(Identifier texture,int tint){}

    static int[] forEntity(MinecraftClient mc,LivingEntity victim){
        int fallback=0x398beb, tint=-1;
        int[] pixels=null;
        if(mc!=null && victim!=null && RenderSystem.isOnRenderThread()){
            try{
                fallback=fallback(victim);
                Skin skin=skin(mc,victim);
                if(skin!=null){
                    tint=skin.tint();
                    if(tint!=-1)fallback=tint&0xffffff;
                    pixels=OreoTextures.entityPixels(mc.getTextureManager().getTexture(skin.texture()));
                }
            }catch(RuntimeException ignored){
                // A renderer may be unavailable between worlds or use a custom GPU-only skin.
            }
        }
        return OreoPalette.from(pixels,tint,fallback);
    }

    @SuppressWarnings("unchecked")
    private static Skin skin(MinecraftClient mc,LivingEntity victim){
        // This getter includes the local suit and the per-player team/UUID suit override.
        if(victim instanceof AbstractClientPlayerEntity player)
            return new Skin(player.getSkin().body().texturePath(),-1);
        if(victim.getType()==EntityType.ENDER_DRAGON)
            return new Skin(Identifier.ofVanilla("textures/entity/enderdragon/dragon.png"),-1);
        var renderer=mc.getEntityRenderDispatcher().getRenderer(victim);
        if(!(renderer instanceof LivingEntityRenderer<?,?,?> living))return null;
        // The dispatcher selected this renderer for this victim. Preserve its state type when sampling.
        return mob((LivingEntityRenderer<LivingEntity,?,?>)living,victim);
    }

    private static <S extends LivingEntityRenderState> Skin mob(LivingEntityRenderer<LivingEntity,S,?> renderer,
                                                               LivingEntity victim){
        S state=renderer.createRenderState();
        renderer.updateRenderState(victim,state,1f);
        if(state instanceof SheepEntityRenderState sheep && !sheep.sheared)
            return new Skin(Identifier.ofVanilla("textures/entity/sheep/sheep_wool.png"),sheep.getRgbColor());
        int tint=state instanceof TropicalFishEntityRenderState fish?fish.baseColor:-1;
        return new Skin(renderer.getTexture(state),tint);
    }

    private static int fallback(LivingEntity victim){
        var team=victim.getScoreboardTeam();
        Integer color=team==null?null:team.getColor().getColorValue();
        if(color!=null)return color;
        return switch(EntityType.getId(victim.getType()).getPath()){
            case "zombie","zombie_villager","creeper","slime","bogged" -> 0x68b54d;
            case "drowned","guardian","warden","glow_squid" -> 0x21a7ac;
            case "enderman","endermite","ender_dragon","shulker","witch" -> 0xaf68df;
            case "magma_cube","blaze","strider","ghast" -> 0xf47b32;
            case "pig","piglin","piglin_brute","zombified_piglin","axolotl" -> 0xe991a1;
            case "skeleton","wolf","iron_golem","sheep","snow_golem","chicken" -> 0xbecce2;
            case "spider","cave_spider","wither","wither_skeleton" -> 0x67465d;
            default -> 0x398beb;
        };
    }
}
