package dev.lastact;

import java.nio.file.*;
import java.util.*;

final class AnchorTests {
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
    }
    private static void settings() throws Exception {
        var previous=OreoCraft.settings;
        var file=Files.createTempFile("oreocraft-anchors",".properties");
        try {
            Files.writeString(file,"master=true\nupdates=false\ncrystalPercent=45\nrotation=3,5,25\n");
            OreoCraft.settings=new Settings(file);
            check(OreoCraft.anchorSkin()==AnchorSkin.STUFFED,"full Oreo Mode by default");
            for(var skin:AnchorSkin.values()){
                if(skin==AnchorSkin.STUFFED)continue;
                check(OreoCraft.chooseAnchor(skin),"select");
                check(OreoCraft.anchorSkin()==skin,"menu choice");
                OreoCraft.setMaster(false);
                check(OreoCraft.anchorSkin()==AnchorSkin.ORIGINAL && !OreoCraft.chooseAnchor(skin),"bypass");
                OreoCraft.settings=new Settings(file);
                check(OreoCraft.settings.anchor==skin && !OreoCraft.settings.master,"remember choice");
                OreoCraft.setMaster(true);
                check(OreoCraft.anchorSkin()==skin && OreoCraft.settings.crystalPercent==45
                       && OreoCraft.settings.rotation.equals(Rotation.parse("3,5,25")),"restore");
            }
            Files.writeString(file,"anchorSkin=invalid\n");
            check(new Settings(file).anchor==AnchorSkin.ORIGINAL,"unknown skin");
        }finally{
            OreoCraft.settings=previous;
            Files.deleteIfExists(file);
        }
    }
    private static void mips(int[] face){
        for(int size:new int[]{16,32,64})for(int pad:new int[]{0,16}){
            var levels=AnchorAtlas.paddedMips(face,size,pad,5);
            for(int m=0;m<levels.length;m++){
                int border=pad>>m,width=size>>m,side=width+2*border;
                int[] pixels=levels[m];
                check(pixels.length==side*side,"mip extent");
                for(int y=0;y<side;y++)for(int x=0;x<side;x++){
                    int i=Math.clamp(x-border,0,width-1),j=Math.clamp(y-border,0,width-1);
                    int actual=pixels[x+y*side];
                    check(actual==pixels[border+i+(j+border)*side],"filtering border");
                    if(m==0)check(actual==face[(j*16/width)*16+i*16/width],"unfiltered base");
                    check((actual>>>24)==255,"solid mip");
                }
            }
        }
    }
    static void run() throws Exception {
        settings();
        Set<Integer> unique=new HashSet<>();
        Set<Integer> icons=new HashSet<>();
        for(var skin:AnchorSkin.values()){
            if(skin==AnchorSkin.ORIGINAL)continue;
            for(String name:List.of("bottom","top","top_off","side0","side1","side2","side3","side4")){
                int[] face=skin.pixels(name);
                check(face.length==256 && unique.add(Arrays.hashCode(face)),"distinct tile "+name);
                mips(face);
            }
            int[] uncharged=skin.pixels("side0");
            for(int charge=0;charge<=4;charge++){
                int lit=0;
                int[] pixels=skin.pixels("side"+charge);
                for(int i=0;i<256;i++)if(pixels[i]!=uncharged[i])lit++;
                if(skin==AnchorSkin.STUFFED)check(lit>=charge*32 && lit<=charge*38,"cream per charge");
                else check(lit==charge*4,"one illuminated 2 by 2 mark per charge");
                int[] icon=AnchorIcons.cube(skin,charge);
                check(icons.add(Arrays.hashCode(icon)) && icon[0]==0 && icon[32+32*64]!=0,"preview");
            }
        }
        check(icons.size()==35 && unique.size()==56,"complete set");
        System.out.println("7 anchor styles, 35 preview states, 56 textures, mip borders, persistence and bypass passed.");
    }
}
