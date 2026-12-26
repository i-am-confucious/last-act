package dev.lastact;

import static java.lang.Math.*;
import static dev.lastact.Oreo.*;
import static dev.lastact.Fx.mix;

/** Map atlas-local sprite names back to their texture families. Never touch profile data or fonts. */
final class OreoPaint {
    private OreoPaint(){}
    private static final int DARK=0x241221, HONEY=0xeb9a4f, CREAM=0xfff8db, BLUE=0x0868c8, ICE=0x96e5ff;
    static String sprite(String atlas,String name){
        if(name.equals("missingno"))return "";
        String prefix=switch(atlas.substring(atlas.lastIndexOf('/')+1)){
            case "gui.png" -> name.startsWith("mob_effect/")?"":"gui/sprites/";
            case "particles.png" -> "particle/";
            case "paintings.png" -> "painting/";
            case "map_decorations.png" -> "map/decorations/";
            case "celestials.png" -> "environment/celestial/";
            case "armor_trims.png" -> name.startsWith("trims/")?"":"trims/";
            default -> "";
        };
        return "textures/"+prefix+name+".png";
    }

    private static boolean any(String name,String... fragments){
        for(String part:fragments)if(name.contains(part))return true;
        return false;
    }
    static Oreo group(String path){
        if(!path.startsWith("textures/") || !path.endsWith(".png"))return null;
        String s=path.substring(9,path.length()-4);
        if(s.startsWith("block/")){
            if(s.startsWith("block/respawn_anchor"))return null;
            if(any(s,"water_","lava_","magma","_ice","/ice","snow","frosted"))return LIQUIDS;
            if(any(s,"_ore","ancient_debris","emerald_block","amethyst","diamond_block","coal_block","gold_block",
                    "copper_block","iron_block","lapis_block","netherite_block","redstone_block"))return ORES;
            if(any(s,"portal","fire_","sculk","beacon","soul_","end_gateway"))return MAGIC;
            if(any(s,"sapling","leaves","grass","fern","petal","root","crop","_stage","vine","flower","rose","bush",
                    "orchid","fungus","moss","sprout","tulip","blossom","poppy","lily","kelp","melon","pumpkin",
                    "mushroom","coral","cactus","bamboo","oak","cherry","birch","jungle","spruce","acacia","mangrove",
                    "planks","log_","_log","wood","_stem","_wart","azalea","dandelion","seagrass","sugar_cane"))return PLANTS;
            return TERRAIN;
        }
        if(s.startsWith("item/")){
            if(s.equals("item/golden_apple") || s.equals("item/enchanted_golden_apple") || s.equals("item/totem_of_undying"))return null;
            return any(s,"sword","_axe","pickaxe","hoe","shovel","shield","bow","mace","spear","trident","rod","flint_and_steel",
                    "shears","arrow","brush","spyglass","carrot_on_a_stick")?TOOLS:ITEMS;
        }
        if(s.startsWith("trims/") || s.startsWith("entity/equipment/"))return ARMOR;
        if(s.startsWith("entity/")){
            if(s.startsWith("entity/player/") || s.startsWith("entity/end_crystal/end_crystal"))return null;
            if(any(s,"/shield","/chest","/shulker/","/banner","/signs","/bed/","/boat","/minecart","/decorated_pot",
                    "/conduit","/bell","/enchanting_table","/armorstand"))return DECOR;
            if(any(s,"beam","/experience_orb","/projectiles","/fishing_hook","/end_portal","/trident_riptide","/lead_knot"))return MAGIC;
            return MOBS;
        }
        if(s.startsWith("particle/"))return PARTICLES;
        if(s.startsWith("painting/"))return ART;
        if(s.startsWith("environment/celestial/"))return s.endsWith("end_flash")?MAGIC:null;
        if(s.startsWith("environment/"))return WEATHER;
        if(s.startsWith("misc/enchanted_glint_"))return GLINT;
        if(s.startsWith("misc/"))return any(s,"unknown_","shadow","vignette")?null:MAGIC;
        if(s.startsWith("map/") || s.startsWith("mob_effect/") || s.startsWith("gui/sprites/boss_bar/"))return STATUS;
        if(s.startsWith("gui/sprites/hud/")){
            if(any(s,"/hotbar","/food_","/experience_bar_","/crosshair"))return null;
            return STATUS;
        }
        if(s.startsWith("gui/")){
            if(s.startsWith("gui/title/") && !s.contains("/background/"))return null;
            return MENUS;
        }
        return null;
    }
    static void paint(Oreo group,String path,int[] pixels,int w,int h){
        if(path.startsWith("textures/block/")){OreoTerrain.paint(path,pixels,w,h);return;}
        if(group==MOBS || group==ARMOR){OreoCreatures.paint(path,pixels,w,h);return;}
        if(group==ITEMS || group==TOOLS){OreoGoods.paint(path,pixels,w,h);return;}
        if(group==ART){painting(path.hashCode(),pixels,w,h);return;}
        if(group==PARTICLES){particle(path,pixels,w,h);return;}
        boolean glint=group==GLINT,button=path.contains("widget/button");
        boolean container=path.contains("/container/") || path.contains("/book") || path.contains("recipe_book/");
        boolean selected=path.contains("highlighted"),disabled=path.contains("disabled");
        boolean heart=path.contains("/heart/"),rain=path.endsWith("/rain.png");
        boolean snow=path.endsWith("/snow.png"),end=path.endsWith("/end_sky.png");
        int seed=path.hashCode();
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int i=x+y*w,base=pixels[i],alpha=base&0xff000000;
            if(alpha==0)continue;
            int v=light(base),u=x&15,t=y&15,biscuit=wafer(u,t,v);
            int rgb;
            if(glint){
                int shade=(x+y*3)&31;
                rgb=mix(0x0552f0,shade<5?CREAM:ICE,(v/255.)*(shade<7?.98:.68));
                rgb=mix(0x071435,rgb,.20+.80*v/255.);
            }else if(group==MENUS){
                int edge=min(min(x,w-x-1),min(y,h-y-1));
                if(button){
                    rgb=disabled?mix(0x14131f,0x473642,v/255.):edge==0?DARK:
                        edge==1?(selected?0xffcf63:ICE):edge==2?CREAM:
                        mix(selected?0x0085db:0x183675,selected?0x2eafff:BLUE,v/300.);
                    if(edge>=3 && min(x,w-x-1)<9)rgb=mix(rgb,biscuit,.54);
                }else if(container){
                    // Container labels are printed in dark ink. Preserve pale writing surfaces.
                    rgb=v>167?mix(0xe0c9b5,CREAM,(v-167)/88.):v>107?mix(0x405375,0x849dbe,(v-107)/60.):
                            mix(0x180f19,0x644232,v/108.);
                    if(v>166 && v<218 && y%16<2)rgb=mix(rgb,0xffedc2,.42);
                    rgb=mix(rgb,base,.24);
                }else{
                    rgb=mix(blue(v),base,.34);
                    if(w>=32 && h>=32)rgb=mix(rgb,biscuit,.12);
                    if(w>=128 && h>=128 && u>=3 && u<=12 && t>=3 && t<=12 && (x/16+3*(y/16))%13==0)
                        rgb=mix(rgb,disc(u,t),.5);
                }
            }else if(group==STATUS){
                // Keep damage, absorption, poison, cooldown and status colors identifiable.
                rgb=mix(base,heart?(v>175?CREAM:v<50?DARK:0xbd281c):blue(v),heart?.19:.29);
                if(heart && v>75 && y==h/2)rgb=mix(base,CREAM,.48);
                else if(w>=12 && v>75 && y%8==4)rgb=mix(rgb,CREAM,.23);
            }else if(group==DECOR){
                rgb=mix(biscuit,base,.39);
                if(abs(u-8)+abs(t-8)<6)rgb=mix(rgb,disc(u,t),.48);
            }else if(rain){
                rgb=mix(0x78c6fe,CREAM,.52+.48*v/255.);
            }else if(snow || end){
                rgb=mix(base,end?mix(0x1e1630,0x613631,v/255.):ICE,.5);
                if(snow || ((x/16+2*(y/16))%5==0))rgb=mix(rgb,disc(u,t),.82);
            }else if(group==WEATHER){
                rgb=mix(base,CREAM,.53);
            }else{
                rgb=mix(base,(u+t)%7<2?CREAM:blue(v),.44);
                if((x+2*y)%11==3)rgb=mix(rgb,HONEY,.35);
            }
            pixels[i]=alpha|(rgb&0xffffff);
        }
    }
    private static int light(int c){return ((c>>16&255)*3+(c>>8&255)*6+(c&255))/10;}
    private static int blue(int v){
        return v<144?mix(0x0a132b,BLUE,v/144.):mix(BLUE,0xf1fbff,(v-144)/111.);
    }
    private static int wafer(int u,int v,int light){
        if(v>=6 && v<=9)return mix(0xc2a693,CREAM,light/232.+(v==6?.22:0));
        return mix(0x1c1020,0xa96b4b,light/330.+((3*u+v)%5<2?.11:0));
    }
    private static int disc(int u,int v){
        int a=abs(2*u-15),b=abs(2*v-15),r=a*a+b*b;
        if(r>204)return DARK;
        if(r>=155)return ((u+v)&1)==0?0x794634:0x975e42;
        if(r>=100 || a+b<4)return 0x291520;
        if(a+b<=6)return CREAM;
        return min(a,b)<=1?0xa57552:0x502d29;
    }
    private static void particle(String path,int[] px,int w,int h){
        boolean drop=any(path,"bubble","splash","drip","smoke","gust");
        boolean special=any(path,"heart","flame","note","damage","crit","sweep","angry","spell","effect");
        int seed=path.hashCode()&7;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int i=x+y*w,c=px[i];
            if((c>>>24)==0)continue;
            int u=x*16/w,v=y*16/h;
            int slope=seed<4?seed-2:6-seed;
            int line=v+(u-8)*slope/6;
            int rgb=drop?mix(ICE,CREAM,light(c)/255.):line>=6 && line<10?CREAM:disc(u,v);
            if(special)rgb=mix(c,rgb,.48);
            else rgb=mix(rgb,c,.17);
            px[i]=(c&0xff000000)|rgb;
        }
    }
    private static void painting(int seed,int[] pixels,int w,int h){
        int sky=switch(seed&3){case 0->0x18295b;case 1->0x542458;case 2->0x0d536a;default->0x72394b;};
        int size=max(8,min(w,h)*3/4),x0=(w-size)/2,y0=(h-size)/2;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int i=y*w+x,alpha=pixels[i]&0xff000000;
            if(alpha==0)continue;
            int u=(x-x0)*16/size,v=(y-y0)*16/size;
            int dx=2*u-15,dy=2*v-15;
            int color=mix(0x090c28,sky,y/(double)h);
            if(Fx.rand(seed+i*13)<.06)color=ICE;
            if(abs(2*v+u/2-22)<2)color=(u&3)==2?ICE:CREAM;
            if(dx*dx+dy*dy<=215)color=disc(u,v);
            if((seed&1)!=0 && dx*dx+(dy-4)*(dy-4)<=210 && dy>=0)
                color=dy>9?0x442523:dy>=5?CREAM:disc(u,v);
            if(x==0 || y==0 || x==w-1 || y==h-1)color=wafer(x&15,y&15,145);
            pixels[i]=alpha|color;
        }
    }
}
