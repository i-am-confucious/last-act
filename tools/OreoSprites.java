package dev.lastact;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Run from the mod directory with Java 21. The optional argument is a preview PNG path. */
public final class OreoSprites {
    private static final Path OUT = Path.of("src/main/resources/assets/lastact/textures/gui/sprites/hud");
    private static final int INK = 0xff090e20, BLUE = 0xff165094, SKY = 0xff389bea,
            FOAM = 0xffa9eaff, COCOA = 0xff35202b, MILK = 0xfffff6db;

    private static BufferedImage image(int w, int h) {
        return new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
    }

    private static void save(String name,BufferedImage sprite) throws IOException {
        ImageIO.write(sprite,"png",OUT.resolve(name+".png").toFile());
    }

    private static BufferedImage tray(int slots) {
        int w = 20*slots+2;
        BufferedImage b = image(w,22);
        for(int x=0;x<w;x++) for(int y=0;y<22;y++) {
            int dx = Math.min(x,w-1-x), dy = Math.min(y,21-y);
            if(dx+dy<2) continue;
            int u = (x+19)%20;
            int rim = Math.min(u,19-u);
            int c;
            if(dx==0 || dy==0 || dx+dy==2) c=INK;
            else if(dy==1) {
                // Polished blue rails, with a fleck of light at each join.
                c = switch(u) {
                    case 0,19 -> 0xff122b55;
                    case 1,18 -> BLUE;
                    case 2 -> y==1 ? MILK : SKY;
                    case 3 -> y==1 ? FOAM : SKY;
                    case 4,5,7 -> y==1 ? 0xff66c8ff : 0xff217bc9;
                    default -> y==1 ? SKY : BLUE;
                };
            } else if(dy==2) {
                c = rim==0 ? 0xffba8156 : rim==1 ? COCOA : rim==2 ? 0xff193856
                        : y==2 ? 0xff132449 : 0xff2161a8;
            } else if(rim<2) {
                // A ridged sandwich wafer shared by adjacent slots.
                c = switch(u) {
                    case 0 -> switch(y) {
                        case 10,11 -> MILK;
                        case 3,6,8,13,16,18 -> 0xff925d46;
                        case 9,12 -> COCOA;
                        default -> 0xff583138;
                    };
                    case 19 -> switch(y) {
                        case 10 -> MILK;
                        case 11 -> 0xffd5a87f;
                        case 4,7,14,17 -> 0xff754135;
                        default -> COCOA;
                    };
                    case 1 -> y==10 ? 0xffb99877 : 0xff161224;
                    default -> y==10 ? 0xffb99877 : y==11 ? 0xff946549 : 0xff161224;
                };
            } else {
                // x=3..18, y=3..18 are free of decoration behind item icons.
                c=0xb9091634;
            }
            b.setRGB(x,y,c);
        }
        return b;
    }

    private static BufferedImage offhand(boolean left) {
        BufferedImage b=image(29,24), slot=tray(1);
        for(int x=0;x<22;x++) for(int y=0;y<22;y++) b.setRGB(x+(left?0:7),y+1,slot.getRGB(x,y));
        // Small dipped end tab in the seven-pixel space between the trays.
        String[] tab = {"###....","bss#...","wmbs#..","wmbs#..","bbs#...","###...."};
        for(int y=0;y<tab.length;y++) for(int x=0;x<7;x++) {
            int c=switch(tab[y].charAt(x)) {
                case '#' -> INK;
                case 'b' -> BLUE;
                case 's' -> SKY;
                case 'w' -> MILK;
                case 'm' -> 0xffdcb489;
                default -> 0;
            };
            b.setRGB(left?22+x:6-x,9+y,c);
        }
        return b;
    }

    private static BufferedImage selection() {
        BufferedImage b=image(24,23);
        for(int x=0;x<24;x++) for(int y=0;y<23;y++) {
            int dx=Math.min(x,23-x), dy=Math.min(y,22-y);
            if(dx+dy<3 || (dx>=4 && y>=4 && y<=19)) continue;
            int rim=Math.min(dx,dy);
            int t=Math.max(dx,dy);
            int c=switch(rim) {
                case 0 -> t<7 ? 0xff139bfe : 0xff064788;
                case 1 -> t<6 ? 0xffffffff : 0xff72efff;
                case 2 -> 0xffffffff;
                default -> t<6 ? 0xff6cefff : 0xff158de9;
            };
            if(dx+dy==3) c=0xff0e78d1;
            if(dx+dy==4) c=0xffbaf9ff;
            if((dx==0 && dy==4)||(dy==0 && dx==4)) c=0xffffffff;
            if(y==22 && dx>=6) c=0xff1ebafa;
            b.setRGB(x,y,c);
        }
        return b;
    }

    private static final String[] COOKIE={
            "..00000..",
            ".0675550.",
            "064232310",
            "021111120",
            "058998850",
            "038888830",
            "013232310",
            ".0111120.",
            "..00000.."
    };
    // Ink, wafer, grooves, embossing, shine, blue rim, glint, sparkle, cream, white.
    private static final int[] FULL={
            0x0b0b19,0x301929,0x543132,0x915542,0xd78d58,
            0x2f94f4,0x78dafa,0xfbfeff,0xfff4d5,0xffffff
    }, EMPTY={
            0x090a14,0x1a2032,0x161929,0x202436,0x272d3b,
            0x3e4a63,0x495372,0x536081,0x303a51,0x343f57
    }, HUNGRY={
            0x07170d,0x18341a,0x3b5a19,0x6e9825,0xa8bd39,
            0x90cb16,0xc7fa2e,0xfbffc2,0xb9ff36,0xe2ff88
    }, HUNGRY_EMPTY={
            0x091008,0x1c2617,0x182115,0x2a321e,0x354321,
            0x536936,0x617e39,0x749046,0x3c5220,0x47612b
    };

    private static BufferedImage cookie(int amount,boolean hunger) {
        BufferedImage b=image(9,9);
        for(int y=0;y<9;y++) for(int x=0;x<9;x++) {
            char p=COOKIE[y].charAt(x);
            if(p=='.') continue;
            boolean lit=amount==2 || (amount==1 && x<=4);
            int[] palette = hunger ? (lit?HUNGRY:HUNGRY_EMPTY) : (lit?FULL:EMPTY);
            b.setRGB(x,y,0xff000000 | palette[p-'0']);
        }
        return b;
    }

    private static BufferedImage experience(boolean poured) {
        BufferedImage b=image(182,5);
        for(int x=0;x<182;x++) for(int y=0;y<5;y++) {
            int dx=Math.min(x,181-x), tick=(x+9)%10;
            if(dx==0 && (y==0 || y==4)) continue;
            int c;
            if(dx==0) c=INK;
            else if(y==0) c=switch(tick) {
                case 0,9 -> 0xff251620;
                case 2,5 -> 0xff8b5746;
                default -> 0xff532f33;
            };
            else if(y==4) c=tick==2 || tick==5 ? 0xff492631 : 0xff211320;
            else if(tick==0) c=poured ? (y==2?0xff6ac4ff:0xff217ebe) : INK;
            else if(!poured) c=y==3 ? 0xff21365c : 0xff111930;
            else {
                int ripple=(x+3*x/17)%13;
                c=switch(y) {
                    case 1 -> ripple<4 ? 0xffffffff : 0xffb9ebff;
                    case 2 -> ripple==4 ? 0xffe1faff : 0xfffffff8;
                    default -> ripple>=6 && ripple<=9 ? 0xff9de8ff : 0xff49baff;
                };
            }
            b.setRGB(x,y,c);
        }
        return b;
    }

    public static void main(String[] args) throws IOException {
        Files.createDirectories(OUT);
        save("hotbar",tray(9));
        save("hotbar_selection",selection());
        save("hotbar_offhand_left",offhand(true));
        save("hotbar_offhand_right",offhand(false));
        String[] names={"food_empty","food_half","food_full"};
        for(int i=0;i<3;i++) {
            save(names[i],cookie(i,false));
            save(names[i]+"_hunger",cookie(i,true));
        }
        save("experience_bar_background",experience(false));
        save("experience_bar_progress",experience(true));
        if(args.length>0) preview(Path.of(args[0]));
    }

    // Reproduce the game's item, selection, hunger and XP offsets at 4x scale.
    private static void preview(Path path) throws IOException {
        BufferedImage b=image(252,112);
        Graphics2D g=b.createGraphics();
        for(int i=0;i<2;i++) {
            int y=i*56, bar=y+30;
            g.setColor(new java.awt.Color(i==0 ? 0x485660 : 0x899eb7));
            g.fillRect(0,y,252,56);
            g.drawImage(tray(9),35,bar,null);
            g.drawImage(offhand(i==0),i==0?6:217,bar-1,null);
            g.drawImage(selection(),34+(i==0?40:160),bar-1,null);
            for(int n=0;n<10;n++) g.drawImage(cookie(n<6?2:n==6?1:0,i==1),208-n*8,bar-17,null);
            g.drawImage(experience(false),35,bar-7,null);
            int w=i==0?117:56;
            g.drawImage(experience(true),35,bar-7,35+w,bar-2,0,0,w,5,null);
        }
        g.dispose();
        BufferedImage large=image(b.getWidth()*4,b.getHeight()*4);
        g=large.createGraphics();
        g.drawImage(b,0,0,large.getWidth(),large.getHeight(),null);
        g.dispose();
        ImageIO.write(large,"png",path.toFile());
    }
}
