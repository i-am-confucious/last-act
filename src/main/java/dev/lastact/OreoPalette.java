package dev.lastact;

import dev.lastact.mixin.SpritePixels;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import static dev.lastact.Fx.mix;
import static java.lang.Math.*;

/** Pick a coherent hue instead of washing a multi-colour skin to grey. Only sample at impact. */
final class OreoPalette {
    private OreoPalette(){}

    static int[] block(MinecraftClient mc,BlockPos pos,BlockState state){
        int fallback=0x63453a;
        try{
            int charges=OreoShow.charge(state);
            AnchorSkin anchor=OreoCraft.anchorSkin();
            if(charges>=0 && anchor!=AnchorSkin.ORIGINAL)
                return from(anchor.pixels("side"+charges),-1,fallback);
            int map=state.getMapColor(mc.world,pos).color;
            if(map!=0)fallback=map;
            int tint=mc.getBlockColors().getColor(state,mc.world,pos,0);
            var sprite=mc.getBlockRenderManager().getModels().getModelParticleSprite(state).getContents();
            var id=sprite.getId();
            if(!id.getPath().equals("missingno")){
                var image=((SpritePixels)(Object)sprite).lastact$levels()[0];
                int w=image.getWidth(),h=image.getHeight();
                if(image.imageId()!=0 && (long)w*h<=65536){
                    int[] pixels=image.copyPixelsArgb();
                    String path="textures/"+id.getPath()+".png";
                    var group=OreoPaint.group(path);
                    if(id.getNamespace().equals("minecraft") && group!=null && group.on())
                        OreoPaint.paint(group,path,pixels,w,h);
                    return from(pixels,tint,fallback);
                }
            }
            if(tint!=-1)fallback=tint;
        }catch(RuntimeException ignored){
            // An unusual model or a discarded pack image may not have accessible pixels.
        }
        return from(null,-1,fallback);
    }

    // Twelve hue bins and a separate neutral group for white, black and grey materials.
    static int[] from(int[] pixels,int tint,int fallback){
        int[] weight=new int[13],red=new int[13],green=new int[13],blue=new int[13];
        int best=12;
        if(pixels!=null){
            int step=max(1,(pixels.length+4095)/4096);
            for(int i=0;i<pixels.length;i+=step){
                int c=pixels[i],a=c>>>24;
                if(a<12)continue;
                int r=(c>>>16&255)*(tint>>>16&255)/255;
                int g=(c>>>8&255)*(tint>>>8&255)/255;
                int b=(c&255)*(tint&255)/255;
                int hi=max(r,max(g,b)),chroma=hi-min(r,min(g,b));
                int bin=12;
                if(chroma>=26){
                    double hue=hi==r?(g-b)/(double)chroma:hi==g?2+(b-r)/(double)chroma:4+(r-g)/(double)chroma;
                    bin=(int)round(12+2*hue)%12;
                }
                int votes=1+(a*(18+chroma*2))/256;
                weight[bin]+=votes;
                red[bin]+=r*votes;green[bin]+=g*votes;blue[bin]+=b*votes;
                if(weight[bin]>weight[best])best=bin;
            }
        }
        int n=weight[best];
        int base=n==0?fallback&0xffffff:(red[best]/n<<16)|(green[best]/n<<8)|blue[best]/n;
        int secondary=-1;
        for(int i=0;i<12;i++)if(i!=best && weight[i]>n/4 && (secondary<0 || weight[i]>weight[secondary]))secondary=i;
        int accent=base;
        if(secondary>=0){
            int m=weight[secondary];
            accent=(red[secondary]/m<<16)|(green[secondary]/m<<8)|blue[secondary]/m;
        }
        return new int[]{mix(base,0x110815,.29),mix(base,0xfff6db,.24),mix(accent,0xfffbee,.76)};
    }
}
