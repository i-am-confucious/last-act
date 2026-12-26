package dev.lastact;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import static java.lang.Math.*;

/** Keep gameplay feedback in the middle. Splashes and airborne cookies stay at the edges. */
final class OreoHud {
    private static final Identifier COOKIE=Identifier.of("lastact","hud/food_full");
    private static final int MILK=0xfffffbec, BLUE=0xff89d7ff, INK=0xff1b121d;
    private OreoHud(){}

    static void meter(DrawContext g,int x,int y,int n){
        int top=y-n-4,bottom=y+n+4;
        g.fill(x-6,top-1,x+6,bottom+1,INK);
        g.fill(x-7,top,x+7,bottom,INK);
        for(int i=0;i<2;i++){
            int v=i==0?top:bottom-3;
            g.fill(x-6,v,x+6,v+3,0xff543333);
            g.fill(x-5,v,x+5,v+1,0xff996049);
            for(int j=-5;j<=4;j+=3)g.fill(x+j,v+1,x+j+1,v+3,0xff312027);
        }
        if(n>0){
            g.fill(x-6,y-n,x+6,y+n,MILK);
            g.fill(x-6,y+n-1,x+6,y+n,0xffbcdffc);
            if(n==4){
                g.fill(x-4,y+n-1,x-2,y+n+2,MILK);
                g.fill(x+1,y+n-1,x+4,y+n+1,MILK);
            }
        }
        g.fill(x-7,y+10,x+7,y+14,0xc2181320);
        for(int i=0;i<4;i++)g.fill(x-5+3*i,y+11,x-3+3*i,y+13,i<n?n==4?0xffffcd64:BLUE:0xff635165);
    }
    static void orbit(DrawContext g,int x,int y,double time){
        for(int i=0;i<4;i++){
            double a=time*.86+i*PI/2;
            int u=x+(int)round(11*cos(a)),v=y+(int)round(11*sin(a));
            g.fill(u-1,v-1,u+2,v+2,0xb6241720);
            g.fill(u,v,u+1,v+1,i%2==0?MILK:BLUE);
        }
    }
    static void drips(DrawContext g,int w,int h,double t){
        int alpha=(int)(220*(1-Fx.smooth(.36,1,t)))<<24;
        for(int i=0;i<18;i++){
            int side=i%2;
            int x=(int)((.012+.032*(i/2))*w);
            if(side==1)x=w-x;
            int length=(int)((5+Fx.rand(82+i)*min(35,h*.12))*(.44+.56*Fx.smooth(0,.27,t)));
            int u=(int)(t*t*18);
            g.fill(x-3,u,x+3,u+length,alpha|0xa2d8ff);
            g.fill(x-2,u,x+3,u+length-1,alpha|0xfffaef);
            g.fill(x-1,u+length,x+2,u+length+2,alpha|0xeafaff);
            g.fill(x+4,u+length+4,x+6,u+length+6,alpha|0xffffff);
        }
    }
    private static void cookie(DrawContext g,int x,int y,int size){
        g.drawGuiTexture(RenderPipelines.GUI_TEXTURED,COOKIE,x-size/2,y-size/2,size,size);
    }
    static void dunk(DrawContext g,int w,int h,double time){
        for(int i=0;i<16;i++){
            double t=(time*(.16+Fx.rand(i)*.18)+i*.618)%1;
            int x=(int)(11+Fx.rand(41+i)*w*.082+6*sin(11*t+i));
            if(i%2==0)x=w-x;
            int y=(int)((h+24)*(1-t))-12;
            if(i%3==0)cookie(g,x,y,9);
            else{
                g.fill(x-2,y-2,x+2,y+2,0x699ce2ff);
                g.fill(x-2,y-2,x,y,0xeaffffff);
                g.fill(x+1,y+1,x+3,y+2,0xb2f7fbff);
            }
        }
    }
    static void wings(DrawContext g,int w,int h,double t){
        double flare=Fx.smooth(0,.20,t),out=Fx.smooth(.56,1,t);
        for(int sign=-1;sign<=1;sign+=2)for(int i=0;i<8;i++){
            double q=i/7.;
            int x=(int)(w*(.5+sign*(.46-.21*q*flare+.32*out)));
            int y=(int)(h*(.64-.37*q-.076*sin(q*PI)-.18*out-.13*flare));
            int r=(int)round((1-out)*(4+4*q)*OreoCraft.totemScale());
            if(r<1)continue;
            g.fill(x-r,y+1,x+r,y+3*r,BLUE);
            g.fill(x-r,y+1,x+r,y+2*r,MILK);
            cookie(g,x,y,2*r+1);
            g.fill(x-1,y-r-6,x+1,y-r-2,0xffffd263);
            g.fill(x-2,y-r-5,x+2,y-r-3,MILK);
        }
    }
}
