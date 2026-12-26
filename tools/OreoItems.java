package dev.lastact;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** Run from the mod directory. Optionally pass a PNG path for a size comparison. */
public final class OreoItems {
    private static final Path OUT=Path.of("src/main/resources/assets/lastact/textures/item");
    private static final int[] GOLD={
        0x44182a,0x792721,0xb24a14,0xe17b0c,0xfaa40e,
        0xffcc1c,0xffe357,0xfffa95,0xffffe8
    };
    private static final int[] VANILLA={0x8d5543,0xe7a963,0xffdf9b,0xfff7d8,0xffffff};
    private static final int[] MAGIC={0x502193,0x923cf4,0xbb55ff,0xe47aff,0xfbc6ff};

    // Orthographic view of a gilded wafer casting. The stamp is drawn in its own plane.
    private static int stamp(double u,double v) {
        double r=hypot(u,v), a=atan2(v,u);
        double light=-u*.75-v*.65;
        if(r>.87) {
            if(cos(a*24)>.70)return light>0?5:2;
            return light>.70?8:light>.05?7:light>-.44?5:4;
        }
        if(r>.79)return light>0?3:2;
        double o=pow(pow(abs(u/.348),2.5)+pow(abs(v/.513),2.5),.4);
        if(o<.54)return light>0?1:2;
        if(o<=1)return light>0?8:7;
        if(o<1.25)return light>0?3:2;
        if(r>.52 && r<.74 && cos(a*12+PI)>.51)return light>0?3:2;
        return light>.1?6:5;
    }

    private static int cookiePixel(int x,int y,boolean magic) {
        double dx=x-13.25, dy=y-10.18;
        double u=(dx*.91-dy*.415)/14.22, v=dx*.415+dy*.91;
        if(abs(u)>1)return 0;
        double edge=8.65*sqrt(1-u*u), z=v-edge;
        if(v < -edge || z>11.65)return 0;
        if(z<=0)return GOLD[stamp(u,v/8.65)];
        if(z>=2.95 && z<7.45) {
            // The cream is inset from the scalloped edge of the metal.
            double filling=v-8.65*sqrt(max(0,.87-u*u));
            if(abs(u)>.933 || filling>9.7)return GOLD[2];
            int[] palette=magic?MAGIC:VANILLA;
            int c=z<3.75?1:z<4.35?2:abs(u)>.77?2:u>.4?3:u<-.66?3:4;
            return palette[c];
        }
        double depth=z<2.95?z:z-7.45;
        int shine=abs(u+.42)<.13 ? 2 : u<.20 ? 1 : 0;
        boolean groove=cos(asin(u)*26)<-.3;
        if(depth<1)return GOLD[(z<2.95 ? 2 : 5)+shine];
        if(depth>3.6)return GOLD[1];
        return GOLD[(groove?2:4)+shine];
    }

    private static BufferedImage cookie(boolean magic) {
        BufferedImage b=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<32;y++) for(int x=0;x<32;x++) {
            int c=cookiePixel(x,y,magic);
            if(c==0)continue;
            if(x==0||y==0||x==31||y==31 || cookiePixel(x-1,y,magic)==0 ||
                    cookiePixel(x+1,y,magic)==0 || cookiePixel(x,y+1,magic)==0 ||
                    cookiePixel(x,y-1,magic)==0)c=GOLD[0];
            b.setRGB(x,y,0xff000000|c);
        }
        return b;
    }

    // Half of the guardian, from the end of the wing to the centerline.
    private static final String[] GUARDIAN={
            "............3333",
            "..........357888",
            ".........58.....",
            ".........3787555",
            "...........23344",
            "............0000",
            "...........0cbab",
            "00........0babcb",
            "850......0bcaaa5",
            "0760....0baabcba",
            "05870...0cbbaaaa",
            ".458870.0ba999aa",
            ".03888700a9d8ee9",
            "057238880a9eeed9",
            ".57883880a9ddd99",
            ".03578880bbaaaaa",
            "..0038780678bcaa",
            "..05638800ab8888",
            "...05788070ababa",
            "....035807000000",
            ".....05754688d8e",
            "......0325874eee",
            ".......004634ded",
            "........03245a9d",
            ".........0077533",
            "..........055688",
            "..........035566",
            "..........047544",
            "..........075500",
            "..........08730.",
            "..........05520.",
            "..........0000.."
    };

    private static BufferedImage guardian() {
        BufferedImage b=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        int[] palette={0x1c111c,0x6a2720,0xd36312,0xe98918,0xffaf0a,0xffdb33,
                0xffed8c,0xfff4ae,0xfffff4,0x151826,0x40202b,0x723d30,0xae6b44,0x04a876,0x6bffba};
        for(int y=0;y<32;y++)for(int x=0;x<32;x++) {
            char ch=GUARDIAN[y].charAt(min(x,31-x));
            if(ch!='.')b.setRGB(x,y,0xff000000|palette[Character.digit(ch,16)]);
        }
        return b;
    }

    public static void main(String[] args) throws IOException {
        Files.createDirectories(OUT);
        BufferedImage[] images={cookie(false),cookie(true),guardian()};
        String[] names={"golden_oreo","enchanted_oreo","cookie_totem"};
        for(int i=0;i<images.length;i++)ImageIO.write(images[i],"png",OUT.resolve(names[i]+".png").toFile());
        if(args.length>0) {
            BufferedImage b=new BufferedImage(900,432,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=b.createGraphics();
            g.setColor(new Color(0x192642));
            g.fillRect(0,0,900,432);
            g.setColor(new Color(0x989898));
            g.fillRect(0,300,900,132);
            for(int i=0;i<images.length;i++) {
                int x=300*i;
                g.drawImage(images[i],x+22,22,256,256,null);
                g.drawImage(images[i],x+34,318,96,96,null);
                g.drawImage(images[i],x+163,342,48,48,null);
                g.drawImage(images[i],x+225,350,32,32,null);
                g.drawImage(images[i],x+270,358,16,16,null);
            }
            g.dispose();
            ImageIO.write(b,"png",Path.of(args[0]).toFile());
        }
    }
}
