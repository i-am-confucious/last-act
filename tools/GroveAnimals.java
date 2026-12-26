package dev.lastact;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/** Java 21, no source images. Run from the project directory to regenerate the Grove herd. */
public final class GroveAnimals {
    private static final Path OUT=Path.of("src/main/resources/assets/lastact/textures/entity/grove");
    private static final String KEY="0123456789wpyrabcdef";
    private static final int[] BAKERY={0x0b0a18,0x251424,0x38222a,0x52302f,0x754335,0x996044,
            0xcb8b5f,0xeac29b,0xffdeb1,0xffefd6,0xfffff6,0xff9487,0xffbd30,0xed6b23};
    private static final int[] MINT={0x103637,0x096860,0x08ac83,0x40de9f,0x93ffd0,0xd5fff1};
    private static final int[] BERRY={0x101738,0x202f78,0x1355ce,0x258fff,0x73daff,0xd8f7ff};
    private static final int[] JAM={0x521738,0x992040,0xde1a52,0xfe4464,0xff93a1,0xffdde0};
    private final int[] accent;
    private final BufferedImage skin;
    private final boolean[] occupied=new boolean[4096];

    private GroveAnimals(int[] accent,int h){
        this.accent=accent;
        skin=new BufferedImage(64,h,BufferedImage.TYPE_INT_ARGB);
    }
    @FunctionalInterface private interface Ink { char pixel(int x,int y); }
    private static Ink rows(String art){
        String[] rows=art.split(" ");
        return (x,y)->rows[y].charAt(x);
    }
    private static Ink solid(char c){return (x,y)->c;}
    private static char crumb(int x,int y,String shades){
        return shades.charAt(floorMod(x*23+y*19+x*y*7+(x^y)*3,shades.length()));
    }
    private static char wafer(int x,int y){return crumb(x,y,"2334253221343");}
    private static char milk(int x,int y){return crumb(x,y,"w99wwww89ww");}

    private void panel(int u,int v,int w,int h,Ink ink){
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int i=u+x+64*(v+y);
            if(occupied[i])throw new AssertionError("Overlapping faces at "+(u+x)+","+(v+y));
            occupied[i]=true;
            char pixel=ink.pixel(x,y);
            if(pixel=='.')continue;
            int k=KEY.indexOf(pixel);
            if(k<0)throw new AssertionError(pixel);
            int c=k<BAKERY.length?BAKERY[k]:accent[k-BAKERY.length];
            skin.setRGB(u+x,v+y,0xff000000|c);
        }
    }

    // ModelPart UVs. Side patterns are authored from the animal's right, rear to front.
    private void cube(int u,int v,int w,int h,int d,Ink front,Ink side,Ink back,Ink top,Ink bottom){
        panel(u,v+d,d,h,side);
        panel(u+d,v+d,w,h,front);
        panel(u+d+w,v+d,d,h,(x,y)->side.pixel(d-1-x,y));
        panel(u+2*d+w,v+d,w,h,back);
        panel(u+d,v,w,d,top);
        panel(u+d+w,v,w,d,bottom);
    }

    // The three temperate models pitch the torso +90 degrees. Its rear UV is the
    // horizontal back and the side UVs run from shoulder to rump down the sheet.
    private void torso(int u,int v,int w,int length,int depth,Ink flank,Ink spine,Ink front,Ink tail){
        cube(u,v,w,length,depth,(x,y)->crumb(x,y,"87798998"),(x,y)->flank.pixel(y,x),
                (x,y)->spine.pixel(w-x-1,y),front,tail);
    }
    private static final Ink SEAL=rows(
            "..3443.. .451135. 43199134 21911912 21911912 43188134 .321123. ..2332..");
    private static Ink stamp(int w,int length,Ink base){
        return (x,y)->{
            int i=x-(w-8)/2,j=y-(length-8)/2;
            if(i>=0 && i<8 && j>=0 && j<8){
                char c=SEAL.pixel(i,j);
                if(c!='.')return c;
            }
            return base.pixel(x,y);
        };
    }
    private void hoof(int height,String pattern){
        Ink side=rows(pattern);
        cube(0,16,4,height,4,side,side,side,solid('2'),rows("1221 2112 2112 1221"));
    }
    private void cow(){
        Ink cream=GroveAnimals::milk;
        cube(0,0,8,8,6,
                rows("544dfed4 3299we23 11w99w11 w0w99w0w e0w99w0e p998899p 99w88w99 89wwww98"),
                rows("434545 233132 998123 9ww910 www991 899wwp 349w99 233978"),
                cream,rows("ww989ww9 99344399 w342245w 45233244 434de453 544dfed4"),cream);
        cube(1,33,6,3,1,rows("fwwwwf e1ee1e cd99dc"),rows("f e c"),solid('a'),solid('f'),solid('b'));
        Ink horn=rows("9 e c");
        cube(22,0,1,3,1,horn,horn,horn,solid('w'),solid('b'));
        cube(52,0,4,6,1,rows("peep eppe eeee peep eppe peep"),solid('p'),cream,solid('e'),solid('e'));
        Ink flank=(x,y)->{
            if(y==0)return crumb(x,y,"ddefef");
            if(x>=5&&x<=12&&y>=1&&y<=8){
                char c=SEAL.pixel(x-5,y-1);
                if(c!='.')return c;
            }
            if(x<=2 && y>=4&&y<9-x || x>=15&&y<5+(x&1))return wafer(x,y);
            if(y==9||x==3&&y==2||x==14&&y==7)return 'd';
            return milk(x,y);
        };
        Ink coat=(x,y)->y<2||y>=16||x==0||x==11?crumb(x,y,"cddef"):
                x<3&&y<7||x>=8&&y>=10?wafer(x,y):milk(x,y);
        Ink tail=rows("defeeddefeed 89999cc99998 99349cc94399 93431de13439 92312de21329 99239cd93299 9899w34w9989 999984489999 89www99www98 ddeeeeeeeedd");
        Ink bib=rows("deffeedfeeef 93www9ww9w39 8399wwww9938 94999ww99w49 9859wwww9859 99389ww98399 89w2eeee2w98 99w9cyyc9w99 w9999rr9999w deffeedfeeef");
        torso(18,4,12,18,10,flank,coat,bib,tail);
        hoof(12,"3443 2323 9332 9939 w9ww 99w9 8www 4cdd cdde 4332 3223 2112");
    }
    private void pig(){
        Ink side=rows("decdefdc ccdcbcdd 34323243 28211211 9ww99www 99w9w99p 43524234 21232121");
        cube(0,0,8,8,8,
                rows("cddeffdc cbbddcbb 31199113 0w1991w0 0e9ww9e0 p99ww99p 34999943 23233232"),
                side,side,stamp(8,8,(x,y)->'d'),GroveAnimals::wafer);
        cube(16,16,4,3,1,rows("fwwf 0ee0 cddc"),rows("f d b"),solid('b'),solid('f'),solid('c'));
        Ink flank=(x,y)->switch(y){
            case 0 -> crumb(x,y,"decddcde");
            case 1 -> x%5==0?'c':crumb(x,y,"234545");
            case 2 -> x%5==0?'e':'2';
            case 3,4 -> milk(x,y);
            case 5 -> x%7==3||x%7==4?'8':'1';
            case 6 -> crumb(x,y,"454342");
            default -> crumb(x,y,"212123");
        };
        Ink ends=(x,y)->flank.pixel(x,y);
        Ink tail=rows("dcdfedcded 454ddedc43 123e21bc21 99weddeww9 w99www99w9 1218121121 4543434543 2221212122");
        torso(28,8,10,16,8,flank,stamp(10,16,(x,y)->crumb(x,y,"dddccdedeec")),ends,tail);
        hoof(6,"2322 9439 99ww edde cddc 2132");
    }
    private void chicken(){
        Ink cream=GroveAnimals::milk;
        cube(0,0,4,6,3,rows("cddc 0ww0 99ww 8998 4bc4 98e9"),
                rows("cde 934 9w0 99p 234 489"),cream,rows("9dd9 4cd4 cddc"),cream);
        cube(14,0,4,2,2,rows("y88y rryr"),rows("yy rr"),solid('r'),solid('y'),solid('r'));
        cube(14,4,2,2,2,rows("dc cb"),solid('b'),solid('c'),solid('d'),solid('a'));
        Ink breast=rows("eddcde 345453 211212 99ww99 342443 212321");
        torso(0,9,6,8,6,(x,y)->breast.pixel(x%6,y),
                rows("9deed9 943449 43dd34 42cc24 99ww99 234342 398893 cdcddc"),breast,breast);
        Ink rim=rows("d 3 w 2");
        cube(24,13,1,4,6,rim,rows("cdecdc 453434 99ww99 232323"),rim,cream,solid('1'));
        Ink toes=rows(".r. .y. .y. .r. yry");
        cube(26,0,3,5,3,toes,rows("... ... ... ... rry"),
                rows("... ... ... ... yry"),solid('r'),rows("ryr yyy yry"));
    }
    private void save(String name) throws Exception{
        ImageIO.write(skin,"png",OUT.resolve(name+".png").toFile());
    }

    public static void main(String[] args)throws Exception{
        Files.createDirectories(OUT);
        var cow=new GroveAnimals(MINT,64);cow.cow();cow.save("cow");
        var pig=new GroveAnimals(BERRY,64);pig.pig();pig.save("pig");
        var chicken=new GroveAnimals(JAM,32);chicken.chicken();chicken.save("chicken");
    }
}
