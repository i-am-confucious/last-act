package dev.lastact;

import java.util.UUID;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** One small, entity-owned cache for the body texture returned to the client renderer. */
public final class OreoPlayer {
    private static final AssetInfo.TextureAsset[] SUITS=new AssetInfo.TextureAsset[9];
    static {
        for(int i=0;i<SUITS.length;i++){
            String name=i==0?"oreo_suit":"oreo_suit_"+i;
            SUITS[i]=new AssetInfo.TextureAssetInfo(Identifier.of("lastact","entity/"+name));
        }
    }

    private SkinTextures source,dressed;
    private int variant;

    // Preserve explicit team colors. A player without one keeps a consistent flavor across respawns.
    static int palette(UUID id,Formatting color){
        return switch(color==null?Formatting.RESET:color){
            case RED,DARK_RED -> 1;
            case GREEN,DARK_GREEN -> 2;
            case BLUE,DARK_BLUE -> 3;
            case AQUA,DARK_AQUA -> 4;
            case GOLD,YELLOW -> 5;
            case LIGHT_PURPLE,DARK_PURPLE -> 6;
            case WHITE,GRAY -> 7;
            case BLACK,DARK_GRAY -> 8;
            default -> 1+(id.hashCode()&7);
        };
    }

    public SkinTextures dress(SkinTextures base,boolean local,UUID id,Formatting team){
        int selected=local?0:palette(id,team);
        // The initial fallback skin can be replaced by the real one while a player is in view.
        if(source!=base || variant!=selected){
            dressed=new SkinTextures(SUITS[selected],base.cape(),base.elytra(),PlayerSkinType.WIDE,base.secure());
            source=base;
            variant=selected;
        }
        return dressed;
    }
}
