package dev.lastact;

import static java.lang.Math.*;

/** Pixel shaders for block sprites. The installed pack supplies the silhouettes, animation and detail. */
final class OreoTerrain {
    private static final int SHELL=0x1e1220, COCOA=0x482938, TOAST=0xab7156,
        CREAM=0xfffae9, MILK=0xd2efff, SUGAR=0x87d6fd;
    private static final int[] DRIP={0,0,1,0,0,0,1,3,1,0,0,0,2,1,0,0};
    private static final int[] SWELL={0,0,1,1,1,1,1,0,0,0,-1,-1,-1,-1,-1,0};
    // One half of a tilted sandwich seal. The dark lip, frosting and scallops are distinct materials.
    private static final String[] SEAL={
        "        ",
        "     ###",
        "   ##+*+",
        "  #*..#.",
        " #+.#..*",
        " #.#..**",
        " #*..###",
        " #.#..**",
        " #+.##..",
        " i##.+*+",
        " iii####",
        " #iiiiii",
        "  #..iii",
        "   ##...",
        "     ###",
        "        "
    };
    private static final int[] PRESS=new int[256];
    static {
        // Read as relief, from -2 (pressed groove) to 3 (the four-point sugar jewel).
        for(int y=0;y<16;y++)for(int x=0;x<16;x++) {
            int a=abs(x*2-15), b=abs(y*2-15), r=a*a+b*b, h=0;
            if(r<=244) {
                if(r>=212)h=-2;
                else if(r>=164)h=((x+y)&1)==0?1:2;
                else if(r>=130)h=-1;
                else if(a+b<=2 || a==5 && b==1 || b==5 && a==1)h=3;
                else if(a+b<=8 || (a+b<=10 && min(a,b)==1))h=-2;
                else if(a>=5 && b>=5 && a<=7 && b<=7)h=a+b==14?1:2;
                else h=-1;
            }
            PRESS[16*y+x]=h;
        }
    }

    private enum Style {
        WATER,LAVA,PORTAL,FLAME,SCULK,LIGHT,
        SOIL,SIDE,TOP,LEAF,PLANT,LOG,RINGS,BOARDS,
        STONE,CHUNKS,SAND,SNOW,VELVET,END,OBSIDIAN,BEDROCK,
        GEM,INGOT,BRICK,FABRIC,FROST,CAKE,WIRES,BREAK,MACHINE,EXPLOSIVE,WORKSHOP
    }

    private static Style style(String s) {
        return switch(s) {
            case "water_still","water_flow","water_overlay" -> Style.WATER;
            case "lava_still","lava_flow","magma" -> Style.LAVA;
            case "nether_portal" -> Style.PORTAL;
            case "fire_0","fire_1","soul_fire_0","soul_fire_1","campfire_fire","soul_campfire_fire" -> Style.FLAME;
            case "sea_lantern","glowstone","shroomlight","beacon" -> Style.LIGHT;
            case "dirt","coarse_dirt","rooted_dirt","mud","clay","packed_mud","soul_soil","soul_sand" -> Style.SOIL;
            case "grass_block_side","grass_block_snow","mycelium_side","podzol_side","dirt_path_side",
                 "warped_nylium_side","crimson_nylium_side","sandstone","red_sandstone" -> Style.SIDE;
            case "grass_block_top","mycelium_top","podzol_top","dirt_path_top","warped_nylium","crimson_nylium",
                 "moss_block","pale_moss_block","moss_carpet","pale_moss_carpet" -> Style.TOP;
            case "gravel","sand","red_sand","sandstone_top","sandstone_bottom","red_sandstone_top","red_sandstone_bottom" -> Style.SAND;
            case "snow","powder_snow","calcite","bone_block_side","bone_block_top" -> Style.SNOW;
            case "end_stone" -> Style.END;
            case "netherrack","nether_wart_block","warped_wart_block" -> Style.VELVET;
            case "bedrock","reinforced_deepslate_side","reinforced_deepslate_top","reinforced_deepslate_bottom" -> Style.BEDROCK;
            case "obsidian","crying_obsidian","dragon_egg" -> Style.OBSIDIAN;
            case "cobblestone","mossy_cobblestone","cobbled_deepslate","blackstone","blackstone_top",
                 "dripstone_block","prismarine","dark_prismarine","sponge","wet_sponge","honeycomb_block" -> Style.CHUNKS;
            case "stone","granite","tuff","andesite","diorite","deepslate","deepslate_top","smooth_stone",
                 "smooth_basalt","basalt_side","basalt_top","purpur_block","quartz_block_top","quartz_block_bottom",
                 "quartz_block_side" -> Style.STONE;
            case "coal_block","diamond_block","emerald_block","iron_block","gold_block","redstone_block",
                 "lapis_block","amethyst_block","budding_amethyst","netherite_block","copper_block",
                 "ancient_debris_top","ancient_debris_side","slime_block","resin_block","heavy_core" -> Style.INGOT;
            case "glass","ice","blue_ice","packed_ice","tinted_glass" -> Style.FROST;
            case "tnt_side","tnt_top","tnt_bottom" -> Style.EXPLOSIVE;
            case "crimson_stem","warped_stem","stripped_crimson_stem","stripped_warped_stem",
                 "bamboo_block","stripped_bamboo_block","mushroom_stem","hay_block_side" -> Style.LOG;
            case "crimson_stem_top","warped_stem_top","stripped_crimson_stem_top","stripped_warped_stem_top",
                 "bamboo_block_top","stripped_bamboo_block_top","hay_block_top","jukebox_top" -> Style.RINGS;
            case "grass_block_side_overlay","vine","lily_pad","leaf_litter","glow_lichen","hanging_roots" -> Style.LEAF;
            case "bush","poppy","dandelion","cornflower","lily_of_the_valley","allium","azure_bluet","blue_orchid",
                 "oxeye_daisy","wither_rose","kelp","kelp_plant","cactus_top","cactus_side","sugar_cane","dead_bush",
                 "wildflowers","nether_sprouts","fern","torchflower","pink_petals","wildflowers_stem" -> Style.PLANT;
            default -> {
                if(s.endsWith("_ore") || s.equals("gilded_blackstone"))yield Style.GEM;
                if(s.startsWith("destroy_stage"))yield Style.BREAK;
                if(s.startsWith("redstone_dust") || s.startsWith("tripwire") || s.contains("rail"))yield Style.WIRES;
                if(s.startsWith("sculk"))yield Style.SCULK;
                if(s.startsWith("cake_"))yield Style.CAKE;
                if(s.endsWith("_log"))yield Style.LOG;
                if(s.endsWith("_log_top"))yield Style.RINGS;
                if(s.endsWith("_planks") || s.equals("bamboo_mosaic"))yield Style.BOARDS;
                if(s.endsWith("_leaves") || s.contains("vines") || s.contains("azalea"))yield Style.LEAF;
                if(s.contains("grass") || s.contains("sapling") || s.contains("fern") || s.contains("mushroom")
                  || s.contains("flower") || s.contains("petal") || s.contains("eyeblossom") || s.contains("dripleaf")
                  || s.contains("_tulip") || s.contains("_roots") || s.contains("coral") || s.contains("stage")
                  || s.contains("bush") || s.contains("fungus") || s.startsWith("lilac") || s.startsWith("peony"))yield Style.PLANT;
                if(s.contains("glass") || s.startsWith("frosted_ice"))yield Style.FROST;
                if(s.contains("furnace") || s.startsWith("smoker") || s.contains("bookshelf") ||
                    s.contains("_table") || s.startsWith("barrel") || s.contains("_door") ||
                    s.contains("beehive") || s.contains("piston") || s.contains("dispenser"))yield Style.WORKSHOP;
                if(s.contains("froglight"))yield Style.LIGHT;
                if(s.contains("wool") || s.contains("concrete") || s.endsWith("terracotta") || s.endsWith("shulker_box"))yield Style.FABRIC;
                if(s.contains("bricks") || s.endsWith("_tiles") || s.contains("cut_copper"))yield Style.BRICK;
                if(s.startsWith("polished_") || s.startsWith("raw_") || s.startsWith("suspicious_"))yield Style.CHUNKS;
                yield Style.MACHINE;
            }
        };
    }

    static void paint(String path,int[] argb,int width,int height) {
        if(width<=0 || height<=0 || (long)width*height>argb.length)return;
        int end=path.endsWith(".png")?path.length()-4:path.length();
        String name=path.substring(path.lastIndexOf('/')+1,end);
        if(name.startsWith("respawn_anchor"))return;
        var tile=new Tile(name);
        // Vanilla uses vertical square-frame strips. Flow sprites store two periods per frame.
        int side=height%width==0?width:height;
        int cells=name.endsWith("_flow")?32:16;
        for(int y=0;y<height;y++) {
            int phase=(y/side)*16/(height/side);
            int v=((y%side)*cells+cells/2)/side&15;
            for(int x=0;x<width;x++) {
                int index=y*width+x, original=argb[index], alpha=original&0xff000000;
                if(alpha==0)continue;
                int u=(x*cells+cells/2)/width&15;
                int rgb=tile.color(original&0xffffff,u,v,phase);
                argb[index]=alpha | (rgb&0xffffff);
            }
        }
    }

    private static final class Tile {
        final Style kind;
        final int seed, flavor;
        final boolean nether, coal, dark, soul, crying, rough, lavaRock, side;
        Tile(String s) {
            kind=style(s);
            seed=s.hashCode();
            nether=s.startsWith("nether_") || s.startsWith("gilded_");
            coal=s.contains("coal");
            soul=s.startsWith("soul");
            dark=s.contains("deepslate") || s.contains("blackstone") || s.contains("basalt") || s.contains("dark_");
            crying=s.startsWith("crying");
            rough=s.contains("mossy") || s.contains("glazed") || s.contains("cracked") || s.contains("suspicious");
            lavaRock=s.equals("magma");
            side=s.endsWith("_side");
            flavor=flavor(s);
        }

        int color(int c,int x,int y,int phase) {
            int r=c>>16,g=c>>8&255,b=c&255;
            int p=(r*3+g*6+b)/10;
            int spread=max(max(r,g),b)-min(min(r,g),b);
            int h=PRESS[16*y+x];
            int n=seed + x*73471+y*91291+x*y*377;
            n=(n^(n>>>8))*0x45d9f3b;
            int crumb=(n>>>26);
            int dx=min(x,15-x),dy=min(y,15-y),edge=min(dx,dy);
            int cocoa=mix(SHELL,TOAST,p*3/4+crumb-30);
            int froth=mix(0x98c5dd,CREAM,90+p/2+crumb);
            return switch(kind) {
                case WATER, LAVA -> {
                    int swirl=SWELL[phase+x/3&15];
                    int pattern=mini(x-4-swirl,y-5-SWELL[phase+4&15]);
                    if(lavaRock)yield p<68?mix(c,COCOA,124):mix(0xb5300e,0xffe26f,p+45);
                    if(kind==Style.WATER) {
                        int milk=mix(0x9bccdf,0xfffefa,4*(p-138)+swirl*15);
                        if(pattern!=0)yield mix(milk,pattern,146);
                        if(h==2 && p>175)yield CREAM;
                        if(((x+phase)&15)==12 && (y==12 || y==13))yield 0x73534e;
                        yield milk;
                    }
                    int heat=mix(0x901824,0xff870e,(p-76)*3);
                    heat=mix(heat,0xffed98,(p-152)*3);
                    yield pattern!=0?mix(heat,pattern,152):heat;
                }
                case PORTAL -> {
                    int icing=SWELL[phase+x+y&15];
                    int swirl=mix(0x300b4f,0xfb57fa,(b-135)*2+icing*20);
                    if(h==3)yield mix(0xace6ff,CREAM,b+icing*35);
                    yield h==2?mix(swirl,0xffc0ef,145):mix(swirl,0x271034,-h*55);
                }
                case FLAME -> {
                    int fire=soul?mix(0x0d4b81,0x61ffef,p+23):mix(0xbc3320,0xffa826,p+26);
                    yield mix(fire,CREAM,(p-137)*3);
                }
                case SCULK -> {
                    int base=spread>28 || p>95?mix(c,MILK,p/2+41):mix(c,0x271526,128);
                    yield h==2 && p>38?mix(base,SUGAR,115):base;
                }
                case LIGHT -> {
                    int base=mix(c,froth,70);
                    yield h==3?0xffffe7:mix(base,h<0?TOAST:CREAM,abs(h)*50);
                }
                case SIDE,SOIL -> {
                    if(kind==Style.SIDE && (y<3 || y<6 && (g>r || b>=r)))yield mix(c,CREAM,68);
                    int base=mix(c,cocoa,kind==Style.SIDE?197:156);
                    int band=y-7-(DRIP[x]>1?1:0);
                    if(band==0 || band==1)yield mix(froth,c,kind==Style.SIDE?26:70);
                    if(band==2 || band==-1)yield mix(base,SHELL,138);
                    if((y==4 || y==12) && (x&3)==1)yield mix(base,TOAST,143);
                    yield mix(base,h<0?SHELL:TOAST,abs(h)*17);
                }
                case TOP,SNOW,SAND,END -> {
                    int base=switch(kind) {
                        case SNOW -> mix(c,froth,132);
                        case SAND -> mix(c,0xffdfa6,89);
                        case END -> mix(c,0xffffdf,117);
                        default -> mix(c,0xaff2d9,103);
                    };
                    int chunk=mini(x-3-(seed>>>29),y-4-((seed>>>19)&7));
                    if(chunk!=0)yield mix(base,chunk,kind==Style.TOP?180:144);
                    if(crumb<3)yield mix(base,COCOA,150);
                    if(crumb>59 || (x==12 && y==10))yield CREAM;
                    yield mix(base,h<0?SHELL:CREAM,abs(h)*9);
                }
                case LEAF,PLANT -> {
                    int base=mix(c,p<110?COCOA:CREAM,spread>60?39:64);
                    if(crumb<=4 && p>65)yield mix(base,SHELL,176);
                    if(crumb>58 && p>135)yield mix(base,CREAM,190);
                    if(kind==Style.PLANT && spread>77 && r>g && (x+y)%3==0)yield mix(c,CREAM,144);
                    if(kind==Style.LEAF) {
                        int chunk=mini(x-5,y-8);
                        if(chunk!=0)yield mix(base,chunk,168);
                    }
                    yield base;
                }
                case LOG -> {
                    int base=mix(c,cocoa,128);
                    int braid=(x+y/3)&7;
                    if(braid==2)yield mix(base,CREAM,170);
                    if(braid==3)yield mix(base,SHELL,95);
                    yield mix(base,(x&1)==0?TOAST:SHELL,39);
                }
                case RINGS,STONE -> {
                    int base=mix(c,cocoa,kind==Style.RINGS?111:dark?143:140);
                    if(h==3)yield mix(base,froth,kind==Style.RINGS?223:112);
                    yield mix(base,h<0?SHELL:mix(c,CREAM,130),abs(h)*(kind==Style.RINGS?85:59));
                }
                case BOARDS,BRICK -> {
                    int base=mix(c,cocoa,kind==Style.BOARDS?103:83);
                    if(rough && spread>50)yield mix(c,base,54);
                    int row=y&3,pos=(x+(y>>2)*4)&7;
                    if(row==3)yield mix(base,CREAM,kind==Style.BOARDS?145:117);
                    if(pos==0 && kind==Style.BRICK)yield mix(base,CREAM,90);
                    if(row==1 && (pos==2 || pos==5))yield mix(base,SHELL,110);
                    yield row==0?mix(base,SHELL,61):base;
                }
                case CHUNKS,VELVET -> {
                    if(rough && spread>30)yield mix(c,CREAM,47);
                    int base=mix(c,kind==Style.VELVET?0x5b0e25:cocoa,108);
                    int threshold=kind==Style.VELVET || dark?43:97;
                    if(p<=threshold)yield mix(base,kind==Style.VELVET?0xfd8c47:froth,100);
                    if(kind==Style.VELVET) {
                        int chunk=mini(x-10,y-8);
                        if(chunk!=0)yield mix(base,chunk,185);
                    }
                    if(crumb<4)yield mix(base,SHELL,135);
                    if(crumb>60)yield mix(base,CREAM,116);
                    yield mix(base,h<0?SHELL:TOAST,abs(h)*20);
                }
                case BEDROCK,OBSIDIAN -> {
                    if(crying && b>108)yield mix(c,0xe961ff,119);
                    int jewel=kind==Style.BEDROCK?0xd4bdaf:crying?0xf38dff:0xa19aff;
                    int base=mix(c,kind==Style.BEDROCK?SHELL:0x240d2d,95);
                    if(dx==1 && dy==1)yield jewel;
                    if(kind==Style.OBSIDIAN)yield seal(base,dx,y,jewel,174);
                    if(h==3)yield mix(jewel,CREAM,75);
                    if(edge==0)yield mix(base,0x050315,145);
                    yield mix(base,h<0?0x090519:jewel,abs(h)*(kind==Style.BEDROCK?53:40));
                }
                case GEM -> {
                    boolean chip=coal?p<(dark?45:95):nether?g>67:spread>=15;
                    if(chip) {
                        int candy=mix(c,flavor,141);
                        if(g>r && flavor==0xff8445)candy=mix(c,0x40e5c5,115);
                        yield mix(candy,CREAM,coal?(p-42)*2:(p-126)*2);
                    }
                    int base=mix(c,cocoa,130);
                    if(h==3)yield mix(flavor,CREAM,51);
                    yield mix(base,h<0?SHELL:froth,abs(h)*41);
                }
                case INGOT,FABRIC -> {
                    int base=kind==Style.INGOT?mix(c,flavor,65):c;
                    int intensity=rough?29:kind==Style.INGOT?76:54;
                    if(edge==0)yield mix(base,x==0 || y==0?CREAM:SHELL,intensity+13);
                    if(kind==Style.INGOT)yield seal(base,dx,y,mix(flavor,CREAM,208),209);
                    if(h==3)yield mix(base,CREAM,intensity*3);
                    if(h==0)yield mix(base,SHELL,intensity);
                    yield mix(base,h<0?SHELL:CREAM,intensity*abs(h));
                }
                case FROST -> {
                    if(edge==0)yield mix(c,COCOA,58);
                    if(h==3)yield mix(c,MILK,93);
                    if(crumb<2)yield mix(c,COCOA,79);
                    yield mix(c,CREAM,32);
                }
                case CAKE -> {
                    if(p>168)yield crumb<9?COCOA:froth;
                    if(r>g*3)yield 0xdd3644;
                    yield y==12 || y==13?CREAM:cocoa;
                }
                case EXPLOSIVE -> {
                    if(side && y>=5 && y<=10)yield mix(c,p>98?CREAM:0x240e14,107);
                    if(side && (y==4 || y==11))yield mix(c,COCOA,140);
                    if(!side && h==3)yield CREAM;
                    yield mix(c,(x&3)==1?0xff5529:SHELL,(x&3)==0?171:78);
                }
                case WORKSHOP -> {
                    int base=mix(c,p<95?SHELL:p>180?CREAM:cocoa,spread>88?43:130);
                    if(spread>105)yield base;
                    if(y==0 || y==15)yield mix(base,SHELL,91);
                    if(y==1 || y<5 && y<=1+DRIP[x])yield mix(base,CREAM,151);
                    if(dx==1 && dy==2)yield mix(base,TOAST,184);
                    if(dy==1 && y>7)yield mix(base,TOAST,104);
                    if(y==13 && (x&3)==2)yield mix(base,CREAM,132);
                    yield base;
                }
                case WIRES -> mix(c,p>170?CREAM:COCOA,38);
                case BREAK -> mix(c,p>128?CREAM:SHELL,68);
                case MACHINE -> {
                    // Retain instrument faces, item silhouettes and powered/unpowered signals.
                    int coating=p>163?froth:p<71?SHELL:cocoa;
                    int base=mix(c,coating,spread>66?61:115);
                    if(edge==0 && (x==7 || x==8 || y==7 || y==8))yield mix(base,CREAM,104);
                    if(dx==1 && dy==1)yield mix(base,CREAM,135);
                    if(crumb==1 && p>134)yield mix(base,COCOA,69);
                    yield mix(base,h<0?SHELL:CREAM,min(48,abs(h)*19));
                }
            };
        }
    }

    private static int flavor(String s) {
        if(s.contains("diamond"))return 0x52f6f8;
        if(s.contains("emerald"))return 0x31eb83;
        if(s.contains("gold") || s.contains("gilded"))return 0xffc73e;
        if(s.contains("iron"))return 0xffc4a4;
        if(s.contains("redstone"))return 0xff2745;
        if(s.contains("lapis"))return 0x2979ff;
        if(s.contains("coal"))return 0x100b18;
        if(s.contains("amethyst"))return 0xc086ff;
        if(s.contains("copper"))return 0xff8445;
        if(s.contains("quartz"))return CREAM;
        if(s.contains("slime"))return 0x95f987;
        return TOAST;
    }

    private static int seal(int base,int dx,int y,int cream,int strength) {
        return switch(SEAL[y].charAt(dx)) {
            case '#' -> mix(base,0x140a1c,strength);
            case '.' -> mix(base,COCOA,strength-91);
            case '+' -> mix(base,cream,strength-113);
            case '*' -> mix(base,cream,strength-47);
            case 'i' -> mix(base,cream,strength+35);
            default -> base;
        };
    }

    /** A half-submerged miniature sandwich, including the row of filling on its side. */
    private static int mini(int x,int y) {
        if(abs(x)>2 || abs(y)>2)return 0;
        if(y==-2 || y==2)return abs(x)<2?(y<0?TOAST:SHELL):0;
        if(y==1)return x==2?COCOA:CREAM;
        if(y==-1 && abs(x)==1)return TOAST;
        return y==0 || abs(x)==2?SHELL:COCOA;
    }

    private static int mix(int a,int b,int t) {
        if(t<=0)return a;
        if(t>=255)return b;
        int q=256-t;
        int rb=((a&0xff00ff)*q+(b&0xff00ff)*t)>>>8&0xff00ff;
        return rb | (((a&0xff00)*q+(b&0xff00)*t)>>>8&0xff00);
    }
}
