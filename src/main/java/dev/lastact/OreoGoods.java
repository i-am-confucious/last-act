package dev.lastact;

import static java.lang.Math.*;

/** Refinish the loaded item pixels in place. Alpha also defines the extruded 3D model. */
final class OreoGoods {
    private static final int ESPRESSO=0x231323, COCOA=0x573140, TOAST=0xb6724f,
            MILK=0xfff8e6, ICE=0xc1f2ff, BLUE=0x269ff7;

    private enum Kind {
        BLADE, TOOL, BOW, SHAFT, HELM, CHEST, LEGS, BOOTS, TACK,
        PEARL, EYE, CRYSTAL, BISCUIT, FOOD, EGG, BOTTLE, BUCKET,
        DIAL, DISC, DYE, GEM, BOOK, TRIM, WOOD, DROP
    }

    private static Kind kind(String name) {
        return switch(name) {
            case "ender_pearl" -> Kind.PEARL;
            case "ender_eye" -> Kind.EYE;
            case "end_crystal" -> Kind.CRYSTAL;
            case "cookie" -> Kind.BISCUIT;
            case "trident","mace","shears","brush","fishing_rod","fishing_rod_cast" -> Kind.TOOL;
            case "stick","blaze_rod","breeze_rod","arrow","spectral_arrow","tipped_arrow_base",
                 "carrot_on_a_stick","warped_fungus_on_a_stick","bone","spyglass" -> Kind.SHAFT;
            case "potion","splash_potion","lingering_potion","dragon_breath","ominous_bottle",
                 "experience_bottle","honey_bottle","glass_bottle" -> Kind.BOTTLE;
            case "apple","golden_apple","beef","chicken","porkchop","rabbit","mutton","salmon","cod",
                 "tropical_fish","pufferfish","rotten_flesh","pumpkin_pie","melon_slice","glistering_melon_slice",
                 "bread","carrot","golden_carrot","beetroot","potato","poisonous_potato","baked_potato",
                 "beetroot_soup","mushroom_stew","rabbit_stew","suspicious_stew","dried_kelp","chorus_fruit",
                 "sweet_berries","glow_berries","cake","honeycomb","spider_eye","fermented_spider_eye" -> Kind.FOOD;
            case "diamond","emerald","lapis_lazuli","heart_of_the_sea","amethyst_shard","echo_shard",
                 "prismarine_crystals","prismarine_shard","quartz","nether_star","ghast_tear","glowstone_dust",
                 "coal","charcoal","redstone","slime_ball","magma_cream","snowball","fire_charge","wind_charge" -> Kind.GEM;
            case "map","filled_map","paper","painting","name_tag" -> Kind.BOOK;
            case "tipped_arrow_head","filled_map_markings" -> Kind.DYE;
            case "elytra","elytra_broken","saddle" -> Kind.TACK;
            default -> {
                if(name.endsWith("_sword"))yield Kind.BLADE;
                if(name.endsWith("_axe") || name.endsWith("_pickaxe") || name.endsWith("_hoe")
                        || name.endsWith("_shovel") || name.contains("_spear"))yield Kind.TOOL;
                if(name.startsWith("bow") || name.startsWith("crossbow"))yield Kind.BOW;
                if(name.endsWith("_overlay"))yield Kind.DYE;
                if(name.endsWith("_helmet"))yield Kind.HELM;
                if(name.endsWith("_chestplate"))yield Kind.CHEST;
                if(name.endsWith("_leggings"))yield Kind.LEGS;
                if(name.endsWith("_boots"))yield Kind.BOOTS;
                if(name.endsWith("_armor") || name.endsWith("_harness"))yield Kind.TACK;
                if(name.endsWith("egg"))yield Kind.EGG;
                if(name.endsWith("bucket"))yield Kind.BUCKET;
                if(name.startsWith("cooked_"))yield Kind.FOOD;
                if(name.endsWith("_ingot") || name.endsWith("_nugget") || name.startsWith("raw_"))yield Kind.GEM;
                if(name.startsWith("clock_") || name.contains("compass_"))yield Kind.DIAL;
                if(name.startsWith("music_disc_"))yield Kind.DISC;
                if(name.endsWith("book") || name.endsWith("_banner_pattern"))yield Kind.BOOK;
                if(name.endsWith("_pottery_sherd") || name.endsWith("_smithing_template"))yield Kind.TRIM;
                if(name.endsWith("_sign") || name.endsWith("_door") || name.endsWith("_boat")
                        || name.endsWith("_raft") || name.endsWith("minecart"))yield Kind.WOOD;
                yield Kind.DROP;
            }
        };
    }

    static void paint(String path,int[] argb,int width,int height) {
        if(width<=0 || height<=0 || (long)width*height>argb.length)return;
        int end=path.endsWith(".png")?path.length()-4:path.length();
        String name=path.substring(path.lastIndexOf('/')+1,end);
        Kind kind=kind(name);
        int frame=height%width==0?width:height;
        int dx=max(1,width/16), step=max(1,frame/16), dy=step*width;
        boolean flipped=name.endsWith("_spear_in_hand");
        for(int j=0;j<height;j++) {
            int row=j%frame, y=(row*16+8)/frame;
            if(flipped)y=15-y;
            for(int i=0;i<width;i++) {
                int k=j*width+i,src=argb[k],alpha=src&0xff000000;
                if(alpha==0)continue;
                int x=(i*16+8)/width;
                // Only consult alpha in neighbouring pixels. It never changes, so
                // iteration order is unimportant and no second bitmap is needed.
                boolean light=i<dx || row<step
                        || argb[k-dx]>>>24==0 || argb[k-dy]>>>24==0;
                boolean edge=light || i+dx>=width || row+step>=frame
                        || argb[k+dx]>>>24==0 || argb[k+dy]>>>24==0;
                int rgb=color(kind,src&0xffffff,x,y,edge,light);
                argb[k]=alpha | rgb;
            }
        }
    }

    // Weight of b in sixteenths. The two separated colour channels fit into one multiply.
    private static int mix(int a,int b,int n) {
        int rb=((a&0xff00ff)*(16-n)+(b&0xff00ff)*n)>>4;
        int g=((a&0xff00)*(16-n)+(b&0xff00)*n)>>4;
        return rb&0xff00ff | g&0xff00;
    }

    private static int color(Kind kind,int src,int x,int y,boolean edge,boolean light) {
        int p=(3*(src>>16)+6*(src>>8&255)+(src&255))/10;
        int facet=(x*5+y*3+(x^y)*2)&7;
        int cocoa=mix(ESPRESSO,TOAST,min(13,(p>>5)+(facet<2?4:1)));
        int cream=mix(0xd7a981,MILK,min(16,6+(p>>4)));
        int iced=mix(src,p<72?ESPRESSO:p<146?COCOA:p>204?MILK:ICE,3);
        int rim=mix(src,light?COCOA:ESPRESSO,9);
        int t=x-y,s=x+y;
        int a=abs(2*x-15), b=abs(2*y-15);
        int r=a*a+b*b;
        switch(kind) {
            case BLADE, TOOL, SHAFT -> {
                // Wafer grip, spiralled cream binding, original ore along both cutting edges.
                boolean sword=kind==Kind.BLADE;
                if(sword && t>=-7 && t<=-3) {
                    int d=abs(t+5)+abs(s-15);
                    if(d<=2)return d==0?0xffffff:BLUE;
                    if(t==-5 || t==-6)return mix(src,cream,11);
                    return mix(src,cocoa,10);
                }
                if((kind==Kind.SHAFT || t<(sword?-7:2)) && abs(s-15)<=3) {
                    if((t&7)<2)return edge?mix(src,ICE,8):MILK;
                    if(t<=-10 && !edge)return BLUE;
                    return edge?rim:mix(src,cocoa,13);
                }
                if(edge)return mix(src,light?COCOA:ESPRESSO,6);
                if(sword ? s==15 : t==5 || t==6)return mix(src,MILK,11);
                if(!sword && t==4)return mix(src,COCOA,8);
                return t>=10?mix(src,ICE,5):iced;
            }
            case BOW -> {
                if(abs(t)<=2)return abs(t)==2?cocoa:cream;
                if(abs(t)==8)return mix(src,ICE,9);
                return edge?mix(src,COCOA,6):mix(src,cocoa,9);
            }
            case CHEST, HELM, LEGS, BOOTS, TACK -> {
                int stripe=switch(kind){case HELM,BOOTS->6;case LEGS->4;case TACK->9;default->11;};
                if(kind==Kind.CHEST) {
                    int badge=r;
                    if(badge<=36)return badge<8?ESPRESSO:badge<=18?MILK:cocoa;
                }
                if(edge)return mix(src,light?COCOA:ESPRESSO,5);
                if(y==stripe)return mix(src,MILK,13);
                if(abs(y-stripe)==1)return mix(src,cocoa,10);
                return iced;
            }
            case DIAL, DISC -> {
                // Keep moving hands and disc labels legible inside a fluted bezel.
                if(r<89)return mix(src,ICE,1);
                if(min(a,b)<=1)return edge?COCOA:cream;
                return edge?rim:mix(src,cocoa,(x+y)%2==0?5:10);
            }
            case CRYSTAL -> {
                int d=abs(x-8)+abs(y-7);
                if(d<=3)return d==3?ESPRESSO:y==7?0xffffff:d==2?0x9951d6:0xff89ed;
                if(edge)return mix(src,light?0x8bcaff:0x543750,7);
                if(y==8)return mix(src,ICE,10);
                return mix(src,facet<2?MILK:0xa87afd,4);
            }
            case PEARL, EYE -> {
                int d=(x-8)*(x-8)+(y-8)*(y-8);
                if(edge)return mix(src,ESPRESSO,8);
                if(d>=17 && d<=24)return (s&1)==0?mix(src,COCOA,10):mix(src,ESPRESSO,12);
                if(kind==Kind.PEARL && d<17) {
                    if(y==8 || y==9 && abs(x-8)<3)return mix(src,MILK,14);
                    return mix(src,cocoa,11);
                }
                if(kind==Kind.EYE && d<17)return mix(src,ICE,1);
                return mix(src,t==-1?MILK:0x28ffe0,t==-1?9:3);
            }
            case BISCUIT, FOOD, EGG -> {
                if(edge)return rim;
                if(kind==Kind.BISCUIT)return y==8 || y==9?cream:facet==0?ESPRESSO:cocoa;
                int seam=kind==Kind.EGG?11:10-(x-5)/4;
                if(y==seam)return mix(src,MILK,13);
                if(y>seam)return mix(src,cocoa,kind==Kind.EGG?7:12);
                if(y==seam-1)return mix(src,COCOA,8);
                return facet==1 && p>162?mix(src,MILK,6):iced;
            }
            case BOTTLE, BUCKET -> {
                if(kind==Kind.BOTTLE) {
                    if(y<7)return y==4?cream:mix(src,cocoa,9);
                    return edge?mix(src,light?ICE:COCOA,7):iced;
                }
                if(y<8)return iced;
                if(edge)return rim;
                if(y==10 || y==11)return cream;
                return mix(src,cocoa,11);
            }
            case DYE -> {
                // These sprites are multiplied by a player-selected or effect colour after sampling.
                return mix(src,y==9?MILK:p<110?COCOA:ICE,y==9?6:2);
            }
            case GEM -> {
                if(edge)return rim;
                if(s==16 || s==17 && facet<4)return mix(src,MILK,11);
                if(s==18)return mix(src,cocoa,10);
                return p>185?mix(src,ICE,5):iced;
            }
            case BOOK, TRIM -> {
                // Preserve the cutout in smithing templates and the marks on pottery.
                if(edge)return rim;
                if(kind==Kind.TRIM)return y==11?mix(src,MILK,9):iced;
                if(r<=33)return r<8?COCOA:r<20?cream:cocoa;
                if(y>=11)return mix(src,(y&1)==0?MILK:cocoa,7);
                return iced;
            }
            case WOOD, DROP -> {
                if(edge)return mix(src,light?COCOA:ESPRESSO,7);
                int line=kind==Kind.WOOD ? 10 : 9-(x-8)/5;
                if(y==line)return mix(src,MILK,11);
                if(abs(y-line)==1)return mix(src,cocoa,9);
                return p<90?mix(src,cocoa,5):iced;
            }
        }
        return iced;
    }
}
