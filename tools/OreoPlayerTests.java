package dev.lastact;

import java.util.UUID;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Synthetic skin metadata only. No profile, network, texture manager or GPU required. */
public final class OreoPlayerTests {
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
    }

    public static void run(){
        UUID id=new UUID(1234,5678);
        var body=new AssetInfo.TextureAssetInfo(Identifier.of("test","body"));
        var cape=new AssetInfo.TextureAssetInfo(Identifier.of("test","cape"));
        var wings=new AssetInfo.TextureAssetInfo(Identifier.of("test","wings"));
        var base=new SkinTextures(body,cape,wings,PlayerSkinType.SLIM,true);
        var wearer=new OreoPlayer();
        var local=wearer.dress(base,true,id,Formatting.RED);
        check(local.body().texturePath().toString().equals("lastact:textures/entity/oreo_suit.png"),"local suit");
        check(local.model()==PlayerSkinType.WIDE && local.secure(),"wide layout and original security flag");
        check(local.cape()==cape && local.elytra()==wings,"cape and wings retained");
        check(local==wearer.dress(base,true,id,null),"reuse per-player result");
        Formatting[][] colors={
                {Formatting.RED,Formatting.DARK_RED}, {Formatting.GREEN,Formatting.DARK_GREEN},
                {Formatting.BLUE,Formatting.DARK_BLUE}, {Formatting.AQUA,Formatting.DARK_AQUA},
                {Formatting.YELLOW,Formatting.GOLD}, {Formatting.LIGHT_PURPLE,Formatting.DARK_PURPLE},
                {Formatting.WHITE,Formatting.GRAY}, {Formatting.BLACK,Formatting.DARK_GRAY}
        };
        for(int i=0;i<colors.length;i++){
            for(Formatting team:colors[i]){
                var skin=wearer.dress(base,false,id,team);
                String expected="lastact:textures/entity/oreo_suit_"+(i+1)+".png";
                check(skin.body().texturePath().toString().equals(expected),"team palette "+team.getName());
                check(skin.cape()==cape && skin.elytra()==wings,"team change retains layers");
            }
        }
        int seen=0;
        for(int i=0;i<64;i++){
            UUID other=new UUID(19,i);
            int n=OreoPlayer.palette(other,null);
            check(n>=1 && n<=8 && n==OreoPlayer.palette(other,Formatting.RESET),"stable unteamed palette");
            seen|=1<<(n-1);
        }
        check(seen==255,"all remote variants available");
        var fresh=wearer.dress(new SkinTextures(body,null,null,PlayerSkinType.WIDE,false),false,id,Formatting.BLACK);
        check(!fresh.secure() && fresh.cape()==null && fresh.elytra()==null,"late skin change invalidates old layers");
        check(base.body()==body && base.model()==PlayerSkinType.SLIM,"original skin unchanged");
        System.out.println("Local suit, 16 team colors, stable variants, skin refresh and original layers passed.");
    }
}
