package dev.lastact;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import static dev.lastact.Oreo.*;

/** CPU-only regression checks. Reads a local client JAR without extracting any game assets. */
public final class OreoWorldTests {
    private static final String ROOT="assets/minecraft/";
    private final EnumMap<Oreo,Integer> counts=new EnumMap<>(Oreo.class);
    private final Set<Integer> swords=new HashSet<>(),buttons=new HashSet<>(),hearts=new HashSet<>();
    private int pngs,blank,palettes,blocks,items,particles;
    private long pixels,transparent,partial,changed;

    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
    }

    private static void routes(Oreo group,String... names){
        for(String name:names){
            String path="textures/"+name+".png";
            check(OreoPaint.group(path)==group,"Wrong group for "+path);
        }
    }

    private static void atlas(String atlas,String id,String expected){
        String path=OreoPaint.sprite("textures/atlas/"+atlas+".png",id);
        check(path.equals("textures/"+expected+".png"),"Wrong atlas path for "+id+" -> "+path);
    }

    private static void routing(){
        routes(TERRAIN,"block/dirt","block/stone","block/obsidian");
        routes(PLANTS,"block/oak_leaves","block/grass_block_top");
        routes(LIQUIDS,"block/water_flow","block/lava_still");
        routes(ORES,"block/diamond_ore","block/iron_block");
        routes(TOOLS,"item/diamond_sword","item/iron_pickaxe","item/bow_pulling_2");
        routes(ITEMS,"item/bread","item/end_crystal","item/ender_pearl");
        routes(MOBS,"entity/creeper/creeper","entity/zombie/zombie");
        routes(ARMOR,"entity/equipment/humanoid/diamond","trims/entity/humanoid/coast");
        routes(PARTICLES,"particle/heart","particle/bubble");
        routes(WEATHER,"environment/rain","environment/snow");
        routes(GLINT,"misc/enchanted_glint_item");
        routes(MENUS,"gui/sprites/widget/button","gui/container/inventory");
        routes(STATUS,"gui/sprites/hud/heart/full","mob_effect/speed","map/decorations/target_point");
        routes(ART,"painting/kebab");
        routes(DECOR,"entity/chest/normal");
        routes(MAGIC,"block/nether_portal","entity/experience_orb");
        routes(null,"block/respawn_anchor_top","block/respawn_anchor_side4","item/golden_apple",
                "item/enchanted_golden_apple","item/totem_of_undying","entity/player/wide/steve",
                "entity/player/slim/alex","entity/end_crystal/end_crystal","environment/celestial/sun",
                "gui/sprites/hud/hotbar_selection","gui/sprites/hud/food_full","gui/sprites/hud/crosshair",
                "gui/sprites/hud/experience_bar_progress","font/ascii","misc/shadow","gui/title/minecraft");
        atlas("blocks","block/stone","block/stone");
        atlas("items","item/diamond_sword","item/diamond_sword");
        atlas("gui","hud/heart/full","gui/sprites/hud/heart/full");
        atlas("gui","mob_effect/speed","mob_effect/speed");
        atlas("particles","heart","particle/heart");
        atlas("paintings","kebab","painting/kebab");
        atlas("map_decorations","target_point","map/decorations/target_point");
        atlas("celestials","sun","environment/celestial/sun");
        check(OreoPaint.group(OreoPaint.sprite("gui.png","missingno"))==null,"Missing sprite painted");
        check(OreoPaint.group("textures/item/apple.png.mcmeta")==null,"Animation metadata painted");
    }

    private void verify(Oreo group,String path,BufferedImage image){
        int w=image.getWidth(),h=image.getHeight();
        int[] src=image.getRGB(0,0,w,h,null,0,w),out=src.clone(),repeat=src.clone();
        OreoPaint.paint(group,path,out,w,h);
        OreoPaint.paint(group,path,repeat,w,h);
        check(Arrays.equals(out,repeat),"Re-enabling produced different pixels for "+path);
        boolean visible=false,edited=false;
        for(int i=0;i<src.length;i++){
            int alpha=src[i]>>>24;
            if((out[i]>>>24)!=alpha)throw new AssertionError("Changed alpha in "+path+" at "+i%w+","+i/w);
            if(alpha==0){
                transparent++;
                if(src[i]!=out[i])throw new AssertionError("Wrote transparent RGB in "+path+" at "+i%w+","+i/w);
            }else{
                visible=true;
                if(alpha!=255)partial++;
                if(src[i]!=out[i]){changed++;edited=true;}
            }
        }
        pixels+=src.length;
        if(path.startsWith("textures/trims/color_palettes/")){
            check(!edited,"Changed a trim lookup table "+path);
            palettes++;
        }else if(!visible)blank++;
        else check(edited,"No effect on "+path);
        if(path.startsWith("textures/block/"))blocks++;
        if(path.startsWith("textures/item/"))items++;
        if(path.startsWith("textures/particle/"))particles++;
        counts.merge(group,1,Integer::sum);
        switch(path){
            case "textures/item/diamond_sword.png","textures/item/golden_sword.png",
                 "textures/item/iron_sword.png","textures/item/netherite_sword.png" -> swords.add(Arrays.hashCode(out));
            case "textures/gui/sprites/widget/button.png","textures/gui/sprites/widget/button_disabled.png",
                 "textures/gui/sprites/widget/button_highlighted.png" -> buttons.add(Arrays.hashCode(out));
            case "textures/gui/sprites/hud/heart/full.png","textures/gui/sprites/hud/heart/poisoned_full.png",
                 "textures/gui/sprites/hud/heart/absorbing_full.png","textures/gui/sprites/hud/heart/frozen_full.png"
                 -> hearts.add(Arrays.hashCode(out));
        }
    }

    private void run(Path client) throws Exception {
        routing();
        ImageIO.setUseCache(false);
        try(ZipFile jar=new ZipFile(client.toFile())){
            var entries=jar.entries();
            while(entries.hasMoreElements()){
                var entry=entries.nextElement();
                String key=entry.getName();
                if(!key.startsWith(ROOT+"textures/") || !key.endsWith(".png"))continue;
                pngs++;
                String path=key.substring(ROOT.length());
                Oreo group=OreoPaint.group(path);
                if(group==null)continue;
                try(var stream=jar.getInputStream(entry)){
                    var image=ImageIO.read(stream);
                    check(image!=null,"Failed to decode "+path);
                    verify(group,path,image);
                }catch(RuntimeException ex){
                    throw new AssertionError("Could not paint "+path,ex);
                }
            }
        }
        int total=counts.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("Oreo world textures "+total+"/"+pngs+" ("+blank+" blank, "+palettes+" trim palettes) "+counts);
        System.out.println("Pixels "+pixels+", fully transparent "+transparent+", partially opaque "+partial+", recolored "+changed);
        // The pinned 1.21.11 client has 1,111 block PNGs and 792 item PNGs. Eight
        // respawn anchors, the golden apple and the totem have dedicated renderers.
        check(pngs==3517 && blocks==1103 && items==790 && particles==254,"Unexpected 1.21.11 texture coverage");
        check(counts.size()==16,"Missing renderer family");
        check(transparent>0 && partial>0,"Missing transparency cases");
        check(swords.size()==4 && buttons.size()==3 && hearts.size()==4,"Indistinguishable materials or UI states");
    }

    public static void main(String[] args) throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("Pass the local Minecraft 1.21.11 client JAR");
        new OreoWorldTests().run(Path.of(args[0]));
    }
}
