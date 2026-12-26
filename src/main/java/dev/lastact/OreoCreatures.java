package dev.lastact;

/** Refinish the pack's existing fur, armor and baked trims. No change to coverage or visibility. */
final class OreoCreatures {
    private static final int DARK=0x1b1022, WAFER=0x422635, TOAST=0x966149, CRUMB=0xd5976d,
        CREAM=0xfff9e9, ICE=0xb5e6ff, SKY=0x4fc6ff, ROYAL=0x1554ca, INK=0x11245f;
    private static final int[] ICING={0,1,0,0,2,0,0,0,1,0,0,0,0,0,1,0};
    // Lit scalloped rim, pressed center and a double layer of filling.
    private static final String[] COOKIE={
        "  ####  ",
        " #+**+# ",
        "#*.++.*#",
        "#.+..+.#",
        "##*++*##",
        "i######i",
        "#iMMMMi#",
        " ###### "
    };

    private enum Finish { COAT, PLATE, WINGS, TACK, TRIM, GLOW, DYE, DETAIL }

    static void paint(String path,int[] argb,int w,int h) {
        if(w<=0 || h<=0 || (long)w*h>argb.length)return;
        String s=path;
        if(s.startsWith("minecraft:"))s=s.substring(10);
        if(s.startsWith("textures/"))s=s.substring(9);
        if(s.endsWith(".png"))s=s.substring(0,s.length()-4);
        boolean trim=s.startsWith("trims/");
        if(s.startsWith("entity/"))s=s.substring(7);
        if(s.startsWith("player/") || s.startsWith("trims/color_palettes/"))return;
        int slash=s.indexOf('/');
        String family=slash<0?s:s.substring(0,slash);
        Finish finish;
        if(trim)finish=Finish.TRIM;
        else if(s.endsWith("_eyes") || s.contains("pulsating") || s.endsWith("_heart")
                || s.contains("bioluminescent") || s.endsWith("_armor"))finish=Finish.GLOW;
        else if(s.endsWith("_collar") || s.contains("sheep_wool") || s.contains("fish/tropical")
                || s.endsWith("/armadillo_scute_overlay"))finish=Finish.DYE;
        else if(s.startsWith("equipment/humanoid"))finish=Finish.PLATE;
        else if(s.startsWith("equipment/wings/"))finish=Finish.WINGS;
        else if(family.equals("equipment"))finish=Finish.TACK;
        else if(s.contains("crackiness") || s.contains("_markings_") || s.contains("profession")
                || s.contains("/type/") || s.endsWith("_overlay"))finish=Finish.DETAIL;
        else finish=Finish.COAT;

        // Use model texels even on high-resolution packs. A chest seal stays eight model pixels wide.
        int width=switch(family) {
            case "allay","bat","fish","parrot" -> 32;
            case "fox","frog" -> 48;
            case "iron_golem","bear","camel","hoglin","warden","turtle" -> 128;
            case "sniffer" -> 192;
            case "enderdragon" -> 256;
            case "ghast","llama","nautilus" -> s.endsWith("baby") || s.endsWith("/spit")?64:128;
            case "breeze" -> s.endsWith("wind")?128:32;
            case "illager" -> s.contains("/vex")?32:s.endsWith("ravager")?128:64;
            case "equipment" -> s.contains("ghast") || s.contains("llama") || s.contains("nautilus")
                || s.contains("camel")?128:64;
            default -> 64;
        };
        boolean leather=s.endsWith("/leather");
        boolean leggings=s.contains("humanoid_leggings/");
        boolean suit=finish==Finish.COAT && switch(family) {
            case "zombie","skeleton","creeper","piglin","illager","villager","zombie_villager",
                 "witch","wandering_trader" -> width==64 && !s.endsWith("_fangs");
            default -> false;
        };
        boolean cap=suit || family.equals("enderman") || family.equals("iron_golem")
            || family.equals("blaze") || family.equals("wither");
        for(int i=0;i<w*h;i++) {
            int pixel=argb[i], a=pixel&0xff000000;
            if(a==0)continue;
            int rgb=pixel&0xffffff, r=rgb>>16, g=rgb>>8&255, b=rgb&255;
            int light=(54*r+183*g+19*b)>>8;
            int x=(i%w)*width/w, y=(i/w)*width/w;
            int foil=blue(light), cookie=cocoa(light);
            int c=switch(finish) {
                case TRIM -> mix(rgb,light<80?WAFER:light<155?SKY:CREAM,((x+y)&7)==0?82:38);
                case GLOW -> mix(rgb,light<65?INK:light<145?SKY:CREAM,64);
                case DYE -> mix(rgb,((x+2*y)&7)==0?WAFER:light<110?0x6c5262:CREAM,50);
                case DETAIL -> mix(rgb,light<88?cookie:light<170?foil:CREAM,80);
                case PLATE -> armor(rgb,foil,cookie,x,y,leggings);
                case WINGS -> wing(rgb,foil,cookie,x,y);
                case TACK -> {
                    int line=(x+y*2)&15;
                    yield mix(rgb,line<2?cookie:line==2?CREAM:foil,line<3?154:78);
                }
                case COAT -> {
                    int coat=fur(rgb,light,x,y,foil,cookie);
                    if(cap && x<32 && y<16)yield head(rgb,light,x,y,foil,cookie,coat);
                    if(suit && y>=20 && y<32 && x<56) {
                        if(y==29 || y==30)yield mix(rgb,y==29?CREAM:cookie,176);
                        if(y==21 && (x<16 || x>=40))yield mix(rgb,ICE,152);
                        yield mix(rgb,foil,x>=16 && x<40?189:119);
                    }
                    yield coat;
                }
            };
            // Minecraft multiplies leather by the selected dye after sampling this texture.
            if(leather)c=mix(rgb,c,112);
            argb[i]=a|c;
        }
        if((finish==Finish.PLATE && !leggings) || suit) {
            seal(argb,w,h,width,20,21,0);
            seal(argb,w,h,width,32,21,0);
        } else if(finish==Finish.WINGS) {
            seal(argb,w,h,width,25,6,0);
            seal(argb,w,h,width,37,6,0);
        } else if(finish==Finish.COAT || finish==Finish.TACK) {
            // The sides of most quadrupeds are rotated oppositely in the skin UV layout.
            switch(family) {
                case "enderman" -> seal(argb,w,h,width,36,21,0);
                case "iron_golem" -> seal(argb,w,h,width,16,53,0);
                case "spider" -> seal(argb,w,h,width,35,24,0);
                case "cow" -> flanks(argb,w,h,width,19,41,19);
                case "pig" -> flanks(argb,w,h,width,28,46,20);
                case "panda" -> flanks(argb,w,h,width,3,35,47);
                case "horse","equipment" -> {
                    if(family.equals("horse") || s.startsWith("equipment/horse_body/")) {
                        seal(argb,w,h,width,7,55,0);
                        seal(argb,w,h,width,39,55,0);
                    }
                }
            }
        }
    }

    private static int head(int rgb,int l,int x,int y,int foil,int cookie,int coat) {
        if(y<8)return mix(rgb,((x^y)&3)==0?cookie:foil,167);
        if(y==8)return mix(rgb,foil,192);
        if(y==9 || y<=9+ICING[x&15] && (x<8 || x>=16))return mix(rgb,y==9?CREAM:ICE,184);
        // Keep each pack's expression, pupils, angry eyes and mouth intact.
        if(x>=8 && x<16) {
            if(l<46)return mix(rgb,DARK,88);
            if(l>192)return mix(rgb,CREAM,160);
            return mix(rgb,coat,156);
        }
        return y==10?mix(rgb,WAFER,155):coat;
    }

    private static int fur(int rgb,int l,int x,int y,int foil,int cookie) {
        if(l<26)return mix(rgb,DARK,108);
        if(l>210)return mix(rgb,CREAM,145);
        // A broad, curved foil stripe with a milk seam and embossed chocolate grain.
        int band=(y+((x&15)<8?x&7:7-(x&7))/3)&15;
        if(band==5 || band==13)return mix(rgb,l<78?WAFER:ICE,110);
        if(band<5 || band==14)return mix(rgb,foil,145);
        if(l>174)return mix(rgb,CREAM,144);
        int grain=(x*11+y*5+x*y)&15;
        return mix(rgb,grain==1?TOAST:grain==4?DARK:cookie,143);
    }

    private static int armor(int rgb,int foil,int cookie,int x,int y,boolean leggings) {
        if(y>=8 && y<16 && x<32) {
            if(y==8 || y==11)return mix(rgb,cookie,182);
            if(y==10)return mix(rgb,CREAM,175);
            if(y==9)return mix(rgb,(x&3)==1?CRUMB:WAFER,150);
            if((x&7)==0 || (x&7)==7)return mix(rgb,foil,170);
        }
        if(y>=20 && y<32) {
            boolean belt=x>=16 && x<40;
            int seam=belt?(leggings?20:29):leggings?25:22;
            if(y==seam)return mix(rgb,CREAM,190);
            if(y==seam+1 || y==seam-1)return mix(rgb,cookie,173);
            if(y==31 || y==20 || (x&3)==0)return mix(rgb,foil,145);
        }
        return mix(rgb,foil,45);
    }

    private static int wing(int rgb,int foil,int cookie,int x,int y) {
        int u=(x-22)%12, d=y-(u<6?u:12-u);
        if(u<2 || y<4 || y>19)return mix(rgb,cookie,210);
        if(d==12 || d==16)return mix(rgb,CREAM,221);
        return mix(rgb,d>12?cookie:foil,202);
    }

    private static void flanks(int[] p,int w,int h,int width,int left,int right,int y) {
        seal(p,w,h,width,left,y,-1);
        seal(p,w,h,width,right,y,1);
    }

    private static void seal(int[] p,int w,int h,int width,int left,int top,int turn) {
        for(int v=top*w/width;v<Math.min(h,(top+8)*w/width);v++)
            for(int u=left*w/width;u<Math.min(w,(left+8)*w/width);u++) {
                int i=v*w+u, a=p[i]&0xff000000;
                if(a==0)continue;
                int x=u*width/w-left,y=v*width/w-top;
                if(x<0 || y<0)continue;
                char mark=turn==0?COOKIE[y].charAt(x):turn>0?COOKIE[7-x].charAt(y):COOKIE[x].charAt(7-y);
                int color=switch(mark) {
                    case '#' -> DARK;
                    case '+' -> TOAST;
                    case '*' -> CRUMB;
                    case '.' -> WAFER;
                    case 'i' -> ICE;
                    case 'M' -> CREAM;
                    default -> -1;
                };
                if(color>=0)p[i]=a|mix(p[i],color,222);
            }
    }

    private static int blue(int l) {
        return l<128?mix(INK,ROYAL,l*2):mix(ROYAL,SKY,(l-128)*2);
    }
    private static int cocoa(int l) {
        return l<128?mix(DARK,WAFER,l*2):mix(WAFER,TOAST,(l-128)*2);
    }
    private static int mix(int a,int b,int t) {
        int rb=((a&0xff00ff)*(256-t)+(b&0xff00ff)*t)>>>8;
        int g=((a&0x00ff00)*(256-t)+(b&0x00ff00)*t)>>>8;
        return (rb&0xff00ff)|(g&0xff00);
    }
}
