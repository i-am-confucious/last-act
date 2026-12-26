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
            Files.writeString(path,"anchorSkin=kintsugi\nupdates=false\ncrystalPercent=65\nsound=false\n");
            Settings s=OreoCraft.settings=new Settings(path);
            check(s.oreoMode && s.oreos.size()==18 && !s.autoGG,"full cosmetic defaults, Auto GG opt-in");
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
        }finally{
            OreoCraft.settings=prev;
            Files.deleteIfExists(path);
        }

        var f=new Fx();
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
        System.out.println("All 18 Oreo switches, item and HUD routing, mode persistence, Auto GG opt-in and 968 effect frames passed.");
    }
}
