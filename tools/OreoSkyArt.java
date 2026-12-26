import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/**
 * Run from the project root with java tools/OreoSkyArt.java.
 * Generates both texture sheets from a shared embossed cookie relief. No downloaded art.
 */
public final class OreoSkyArt {
    static final int SIZE=128;
    static final double TAU=2*PI;
    static final Path DIR=Path.of("src/main/resources/assets/lastact/textures");
    static int rgb(int color) { return 0xff000000|color; }
    static double unit(double x) { return max(0,min(1,x)); }
    static int mix(int a,int b,double t) {
        t=unit(t);
        int color=0;
        for(int i=0;i<24;i+=8)color|=(int)round(((a>>i)&255)*(1-t)+((b>>i)&255)*t)<<i;
        return rgb(color);
    }
    static double noise(double x,double y) {
        double t=sin(floor(x)*123.08+floor(y)*981.74)*13578.514;
        return t-floor(t)-.5;
    }
    static double band(double d,double width) { return unit(width+.5-abs(d)); }

    // Raised eight-petal stamp, a fluted edge and a central four-point diamond.
    static double relief(double x,double y) {
        double r=hypot(x,y),a=atan2(y,x);
        if(r>41)return 2*band(r-45,2.3)*(.7+.3*cos(a*44)) + band(r-42,.8);
        if(r>37)return 1.6*band(r-39,1.25);
        double d=IEEEremainder(a,TAU/8);
        double u=cos(d)*r-28,v=sin(d)*r;
        double petal=min(hypot(u*.65,v),hypot(u,v*.67));
        double s=2*band(petal-3.3,1.1)+1.5*band(petal,1.2);
        double rivet=hypot(r-34,34*(abs(d)-PI/8));
        s+=2.3*band(rivet,2);
        s+=2.1*band(r-17,1.2);
        s+=2.5*band(sqrt(abs(x))+sqrt(abs(y))-3.42,.35);
        return s;
    }

    static int wafer(double x,double y,boolean gold) {
        double r=hypot(x,y),a=atan2(y,x);
        double h=relief(x,y);
        double edge=relief(x+.76,y+.84)-relief(x-.76,y-.84);
        double shade=.36 + h*.13 + edge*.24 - (x+y)*.0026;
        shade+=noise(x,y)*.14 + noise(x*.47,y*.47)*.09;
        if(r>46.75+.48*cos(44*a))shade=.095+noise(x,y)*.07;
        if(gold) {
            if(sqrt(abs(x))+sqrt(abs(y))<3.08)return rgb(0xffffce);
            return shade<.52 ? mix(0x7b2817,0xf3972c,shade/.52) : mix(0xf3972c,0xfff8ad,(shade-.52)/.48);
        }
        if(sqrt(abs(x))+sqrt(abs(y))<3.08)return mix(0x23e3f8,0xfffdf0,.69-.035*(x+y));
        return shade<.59 ? mix(0x0d0614,0x5b3641,shade/.59) : mix(0x5b3641,0xc28069,(shade-.59)/.53);
    }

    static int sun(double x,double y) {
        double r=hypot(x,y),a=atan2(y,x);
        if(r<46)return wafer(x*1.03,y*1.03,true);
        if(r<47.8)return rgb(0xfffcd4);
        double d=IEEEremainder(a,TAU/20);
        double length=57+4*cos(10*a);
        if(r>49 && r<length-abs(d)*85)
            return mix(0xffba35,0xffffed,(r-49)/8+(.3*(d<0?1:0)));
        if(abs(d)>.125 && r>49 && r<52)return rgb(0xffebb3);
        double glow=unit((63-r)/16);
        int alpha=(int)(196*glow*glow);
        return alpha==0?0:alpha<<24 | 0xffdb57;
    }

    // A crescent is cut out of all three layers. A bumpy bite edge reveals the cream.
    static double bite(double x,double y,int phase) {
        if(phase==0)return 100;
        int step=min(phase,8-phase);
        double bx=step==1?78:step==2?49:step==3?22:0;
        double dx=(phase<5?x:-x)-bx, dy=y+8;
        return hypot(dx,dy)-(step==4?72:53) - 3.6*cos(17*atan2(dy,dx));
    }

    static int moon(double x,double y,int phase) {
        double px=x+.14*y, py=y-.14*x;
        // Ray march the thickness too so the cut surfaces meet even at crescent tips.
        for(int depth=0;depth<=20;depth++) {
            double v=(py+10-depth)/.79;
            double r=hypot(px,v);
            double cut=bite(px,v,phase);
            if(r>48 || cut<=0)continue;
            if(depth>=5 && depth<=13)
                return mix(0x7ecbea,0xfffdea,1-.005*px+noise(x,y)*.13-abs(depth-9)*.09);
            if(depth>0)return mix(0x171126,0x8b5461,.52+noise(px,py)*.26+.28*cos(px*2.6)-px*.005);
            if(cut<1.3 || r>47)return rgb(0x9eefff);
            if(cut<4)return mix(0x462637,0xa26758,noise(x,y)+.42);
            return wafer(px,v,false);
        }
        // Small flying crumb cluster marks the bitten side, including the new moon.
        for(int n=0;n<11;n++) {
            double k=phase==0?48:phase==4?6:44-8*min(phase,8-phase);
            double dx=abs((phase<5?px:-px)-k-16*noise(n,2)-12*cos(n*6.8));
            double dy=abs(py-48*noise(n,4)-14*sin(n*4.3));
            if(max(dx,dy)<1.7+noise(n,12)*2 && dx+dy<3.3)
                return rgb(n%3==0?0xf7fdff:n%3==1?0x986477:0x6dccff);
        }
        for(int n=0;n<6;n++) {
            double angle=TAU*(n+.47)/6;
            double dx=abs(x-55*cos(angle)),dy=abs(y-54*sin(angle));
            double length=n%2==1?4:6;
            if(dx+dy<length && dx*dy<1.9)return rgb(n%2==0?0x88ecff:0xfff6d4);
        }
        double glow=unit((61-hypot(px,py*1.05))/19)*unit((bite(px,py,phase)+12)/20);
        int alpha=(int)(123*glow*glow);
        return alpha==0?0:alpha<<24 | 0x29aafc;
    }

    static int crystal(int i,int j) {
        if(j<128 && i<256) {
            int x=i%128;
            double y=j/4-15.5;
            if(abs(x/4-15.5)>round(sqrt(256-y*y)))return 0;
            return wafer((x-63.5)*.745,(j-63.5)*.745,false);
        }
        if(j>=36*4 && j<52*4) {
            double grooves=(i/3)%2==0?.15:0;
            return mix(0x190b1a,0x794454,.31+grooves+noise(i,j)*.25+noise(i/4,j/4)*.19);
        }
        if(j>=54*4 && j<70*4)return mix(0x93dae8,0xfffff6,.84+noise(i,j)*.23);
        if(j>=74*4 && j<90*4)return rgb(i<32*4?0x34efff:i<64*4?0xfffee9:0x368dff);
        return 0;
    }

    public static void main(String[] args) throws Exception {
        var sheet=new BufferedImage(SIZE*3,SIZE*3,BufferedImage.TYPE_INT_ARGB);
        var crystal=new BufferedImage(384,384,BufferedImage.TYPE_INT_ARGB);
        int[] area=new int[9];
        for(int y=0;y<SIZE*3;y++)for(int x=0;x<SIZE*3;x++) {
            int slot=x/SIZE+3*(y/SIZE);
            double u=x%SIZE-63.5,v=y%SIZE-63.5;
            sheet.setRGB(x,y,slot==0?sun(u,v):moon(u,v,slot-1));
            if(sheet.getRGB(x,y)>>>24==255)area[slot]++;
            crystal.setRGB(x,y,crystal(x,y));
        }
        for(int i=1;i<=8;i++) {
            int next=i==8?1:i+1;
            if(i<5?area[i]<=area[next]:area[i]>=area[next])
                throw new AssertionError("Moon phases out of order at "+i);
        }
        Files.createDirectories(DIR);
        ImageIO.write(sheet,"png",DIR.resolve("sky.png").toFile());
        ImageIO.write(crystal,"png",DIR.resolve("crystal.png").toFile());
    }
}
