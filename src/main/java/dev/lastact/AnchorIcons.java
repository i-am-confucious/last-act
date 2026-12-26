package dev.lastact;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;

/** One small sheet shared by the picker. Each view uses the same art as the placed block. */
final class AnchorIcons {
    private static final Identifier ID=Identifier.of("lastact","anchor_previews");
    static final int SIZE=64;
    private static final int WIDTH=(AnchorSkin.values().length-1)*SIZE, HEIGHT=5*SIZE;
    private static TextureManager registered;

    static void prepare(TextureManager textures){
        if(registered==textures)return;
        var image=new NativeImage(WIDTH,HEIGHT,true);
        for(var skin:AnchorSkin.values()){
            if(skin==AnchorSkin.ORIGINAL)continue;
            for(int charge=0;charge<=4;charge++){
                int[] pixels=cube(skin,charge);
                for(int i=0;i<pixels.length;i++)
                    image.setColorArgb((skin.ordinal()-1)*SIZE+i%SIZE,charge*SIZE+i/SIZE,pixels[i]);
            }
        }
        textures.registerTexture(ID,new NativeImageBackedTexture(()->"OreoCraft anchors",image));
        registered=textures;
    }

    static int[] cube(AnchorSkin skin,int charge){
        int[] top=skin.pixels(charge==0?"top_off":"top"),side=skin.pixels("side"+charge);
        int[] pixels=new int[SIZE*SIZE];
        // Two horizontal pixels and one vertical per texel produce a crisp 2:1 projection.
        for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++){
            int dx=x-32;
            int bevel=(x<32?31-x:dx)/2;
            int row=y-(32-bevel);
            if(y<bevel || row>=32)continue;
            int color;
            if(row<0){
                int u=Math.clamp((2*y+dx+1)/4,0,15);
                int v=Math.clamp((2*y-dx)/4,0,15);
                color=top[u+16*v];
            }else{
                color=side[x%32/2+(row/2)*16];
                if(x>=32)color=0xff000000|((color&0x00fcfcfc)>>>2)*3;
            }
            pixels[x+y*SIZE]=color;
        }
        return pixels;
    }

    static void draw(DrawContext g,AnchorSkin skin,int charge,int x,int y){
        g.drawTexture(RenderPipelines.GUI_TEXTURED,ID,x,y,(skin.ordinal()-1)*SIZE,charge*SIZE,SIZE,SIZE,WIDTH,HEIGHT);
    }
}
