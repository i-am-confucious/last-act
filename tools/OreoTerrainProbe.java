package dev.lastact;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** Offline check against a local 1.21.11 client JAR. Any optional contact sheet is for private inspection. */
public final class OreoTerrainProbe {
    static final String SAMPLES="""
        grass_block_top grass_block_side dirt stone cobblestone deepslate bedrock obsidian crying_obsidian
        oak_log oak_log_top oak_planks oak_leaves spruce_planks cherry_leaves oak_sapling short_grass poppy
        sand sandstone snow gravel moss_block mycelium_side podzol_top end_stone end_stone_bricks
        netherrack warped_nylium soul_sand glowstone nether_bricks magma water_still lava_still nether_portal
        iron_ore gold_ore copper_ore lapis_ore diamond_ore redstone_ore emerald_ore coal_ore deepslate_coal_ore
        diamond_block gold_block netherite_block amethyst_block red_wool blue_concrete glass blue_ice prismarine
        crafting_table_top furnace_front_on tnt_side bookshelf redstone_lamp_on piston_side cake_side sculk fire_0
        """;
    static final String DIR="assets/minecraft/textures/block/";
    public static void main(String[] args)throws Exception {
        var preview=new BufferedImage(9*148,7*158,BufferedImage.TYPE_INT_ARGB);
        var g=preview.createGraphics();
        g.setColor(new Color(0x24222c));
        g.fillRect(0,0,preview.getWidth(),preview.getHeight());
        g.setFont(new Font("SansSerif",Font.PLAIN,12));
        var keys=Arrays.asList(SAMPLES.strip().split("\\s+"));
        int total=0,strips=0,frames=0,pixels=0;
        long nanos=0;
        try(var jar=new ZipFile(args[0])) {
            var it=jar.entries();
            while(it.hasMoreElements()) {
                var entry=it.nextElement();
                if(!entry.getName().startsWith(DIR) || !entry.getName().endsWith(".png"))continue;
                String name=entry.getName().substring(DIR.length(),entry.getName().length()-4);
                BufferedImage src;
                try(var in=jar.getInputStream(entry)){src=ImageIO.read(in);}
                int w=src.getWidth(),h=src.getHeight();
                int[] before=src.getRGB(0,0,w,h,null,0,w),out=before.clone();
                long start=System.nanoTime();
                OreoTerrain.paint("textures/block/"+name+".png",out,w,h);
                nanos+=System.nanoTime()-start;
                if(name.startsWith("respawn_anchor")) {
                    if(!Arrays.equals(out,before))throw new AssertionError("anchor "+name);
                    continue;
                }
                if(Arrays.equals(out,before) && Arrays.stream(before).anyMatch(c->c>>>24!=0))
                    throw new AssertionError("Visible sprite unchanged "+name);
                for(int i=0;i<out.length;i++)
                    if((out[i]>>>24)!=(before[i]>>>24))throw new AssertionError("alpha mismatch "+name);
                total++;pixels+=out.length;
                if(h>w) {
                    strips++;frames+=h/w;
                    var old=new HashSet<Integer>();
                    var next=new HashSet<Integer>();
                    for(int off=0;off<out.length;off+=w*w) {
                        old.add(Arrays.hashCode(Arrays.copyOfRange(before,off,off+w*w)));
                        next.add(Arrays.hashCode(Arrays.copyOfRange(out,off,off+w*w)));
                    }
                    if(old.size()>next.size())throw new AssertionError("Collapsed frames "+name);
                }
                int index=keys.indexOf(name);
                if(args.length<2 || index<0)continue;
                int x=index%9*148+10,y=index/9*158+7;
                var image=new BufferedImage(w,w,BufferedImage.TYPE_INT_ARGB);
                image.setRGB(0,0,w,w,out,0,w);
                g.drawImage(image,x,y,128,128,null);
                g.setColor(Color.WHITE);
                g.drawString(name,x,y+144);
            }
        }
        g.dispose();
        if(args.length>1)ImageIO.write(preview,"png",new File(args[1]));
        System.out.printf("%d textures, %d strips, %d frames, %d pixels, %.1f ms%n",total,strips,frames,pixels,nanos/1e6);
    }
}
