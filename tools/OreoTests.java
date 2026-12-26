package dev.lastact;

import java.nio.file.Files;
import java.util.EnumSet;
import net.minecraft.util.Identifier;

final class OreoTests {
    private static void check(boolean ok,String error){
        if(!ok)throw new AssertionError(error);
    }
    static void run() throws Exception {
        var prev=OreoCraft.settings;
        var path=Files.createTempFile("lastact-mode",".properties");
        try{
            Files.writeString(path,"oreo.sky=false\noreo.charge=true\n");
            Settings subset=new Settings(path);
            check(!subset.oreos.contains(Oreo.SKY) && subset.oreos.contains(Oreo.CHARGE)
                    && subset.oreos.size()==Oreo.PER_PAGE-1,"keep a 1.5 custom subset");
            Files.writeString(path,"anchorSkin=kintsugi\nupdates=false\ncrystalPercent=65\nsound=false\n");
            Settings s=OreoCraft.settings=new Settings(path);
            check(s.oreoMode && s.oreos.size()==38 && !s.autoGG,"full cosmetic defaults, Auto GG opt-in");
            check(s.winMessage.equals("gg") && s.lossMessage.equals("gg") && s.totemPercent==100,"upgrade defaults");
            s.winMessage="gg 10/10 🍪"; s.lossMessage="well played!";
            for(int size:new int[]{0,1,37,99,100}){
                s.totemPercent=size;s.save();
                s=OreoCraft.settings=new Settings(path);
                check(s.totemPercent==size && OreoCraft.totemScale()==size/100f,"pop scale round trip");
                check(s.winMessage.equals("gg 10/10 🍪") && s.lossMessage.equals("well played!"),"custom replies");
                s.master=false;
                check(OreoCraft.totemScale()==1f,"pop size bypass");
                s.master=true;
            }
            OreoCraft.matchResult(null,null,true);
            check(OreoCraft.anchorSkin()==AnchorSkin.STUFFED,"mode overrides anchor texture");
            s.oreoMode=false;
            check(OreoCraft.updateOreo() && OreoCraft.anchorSkin()==AnchorSkin.KINTSUGI,"restore prior skin");
            check(!s.sound && s.crystalPercent==65 && !s.updates,"preserve prior settings");
            for(Oreo flag:Oreo.values())check(!flag.on(),"mode off");
            s.oreoMode=true;
            s.autoGG=true;
            for(Oreo selected:Oreo.values()){
                s.oreos.clear();
                s.oreos.add(selected);
                s.save();
                s=OreoCraft.settings=new Settings(path);
                check(s.autoGG && s.oreos.equals(EnumSet.of(selected)),"independent saved toggles");
                for(Oreo option:Oreo.values())check(option.on()==(option==selected),option.title);
                check(OreoCraft.oreo("crystals")==Oreo.CRYSTALS.on() && OreoCraft.oreo("sky")==Oreo.SKY.on(),"world toggles");
                for(String apple:new String[]{"golden_apple","enchanted_golden_apple"}){
                    var key=Identifier.ofVanilla(apple);
                    check((OreoArt.item(key)!=key)==Oreo.GOLD.on(),"golden apples");
                }
                var totem=Identifier.ofVanilla("totem_of_undying");
                check((OreoArt.item(totem)!=totem)==Oreo.CHARM.on(),"totem");
                var custom=Identifier.of("example","golden_apple");
                check(OreoArt.item(custom)==custom,"preserve custom model");
                for(String hud:new String[]{"food_full","food_half_hunger","hotbar","hotbar_selection","experience_bar_progress"}){
                    var id=Identifier.ofVanilla("hud/"+hud);
                    Oreo control=hud.startsWith("food_")?Oreo.FOOD:hud.startsWith("hotbar")?Oreo.HOTBAR:Oreo.XP;
                    check((OreoArt.hud(id)!=id)==control.on(),hud);
                }
                OreoCraft.setMaster(false);
                OreoCraft.matchResult(null,null,true);
                for(Oreo option:Oreo.values())check(!option.on(),"bypass");
                OreoCraft.setMaster(true);
                check(selected.on(),"restore");
            }
            s.oreos.clear();
            s.save();
            s=OreoCraft.settings=new Settings(path);
            check(s.oreos.isEmpty() && s.autoGG,"empty selection persists");
            check(OreoCraft.chooseAnchor(AnchorSkin.STUFFED) && s.anchor==AnchorSkin.KINTSUGI,"retain saved skin");
            check(OreoCraft.chooseAnchor(AnchorSkin.SAKURA) && !Oreo.ANCHOR.on(),"manual skin takes priority");
            Files.writeString(path,"winMessage=  /say nope\nlossMessage=    \ntotemPercent=-8\n");
            Settings invalid=new Settings(path);
            check(invalid.winMessage.isEmpty() && invalid.lossMessage.isEmpty() && invalid.totemPercent==0,"edited properties");
        }finally{
            OreoCraft.settings=prev;
            Files.deleteIfExists(path);
        }

        var f=new Fx();
        int[] red=OreoPalette.from(new int[]{0x0000ff00,0xffe42b13},-1,0);
        int[] blue=OreoPalette.from(new int[]{0xffeeeeee},0x1458ee,0);
        check((red[0]>>16)>130 && (blue[0]&255)>130,"visible pixels and block tint");
        check(java.util.Arrays.equals(red,OreoPalette.from(null,-1,0xe42b13)),"fallback color");
        for(boolean enemy:new boolean[]{true,false}){
            for(int frame=0;frame<=120;frame++){
                f.reset();
                OreoFragments.burst(f,frame/120.,138,enemy?blue:red,enemy);
                check(f.count<=(enemy?1248:312) && (frame!=120 || f.count==0),"burst budget and expiration");
                if(frame==0)check(f.count==38*(enemy?32:8),"sandwich count before the trails appear");
                for(int p=0;p<f.count*12;p++)check(Float.isFinite(f.xyz[p]),"finite fragment mesh");
            }
        }
        f.reset(); f.cookieColors=red;
        OreoBurst.draw(f,.46);
        check(java.util.Arrays.stream(f.colors,0,f.count).anyMatch(c->(c&0xffffff)==red[0]),"finisher uses victim colors");
        f.reset(); check(f.cookieColors==null,"no tint on the next preview");
        for(int frame=0;frame<=120;frame++){
            double t=frame/120.;
            f.reset();
            for(int n=1;n<=4;n++)OreoFx.charge(f,n,t);
            OreoFx.totem(f,t);
            OreoFx.finale(f,t);
            OreoFx.trail(f,t,233);
            OreoShow.explosion(f,t,817);
            check(f.count<5200 && (frame!=120 || f.count==0),"effects finish and stay bounded");
            for(int p=0;p<f.count*12;p++)check(Float.isFinite(f.xyz[p]),"finite mesh");
        }
        System.out.println("All 38 Oreo switches, item and HUD routing, saved replies, pop size and palette bursts passed.");
    }
}
