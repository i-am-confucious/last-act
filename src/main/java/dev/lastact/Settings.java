package dev.lastact;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import java.util.BitSet;
import java.util.EnumSet;
import net.fabricmc.loader.api.FabricLoader;

final class Settings {
    private final Path path;
    private final Properties props=new Properties();
    private final boolean existing;
    int selected=0,menuKey=75;
    BitSet rotation=Rotation.all();
    AnchorSkin anchor=AnchorSkin.ORIGINAL;
    boolean oreoMode=true;
    boolean autoGG=false;
    String winMessage="gg",lossMessage="gg";
    int totemPercent=100;
    final EnumSet<Oreo> oreos=EnumSet.allOf(Oreo.class);
    int crystalPercent=100, lengthPercent=Scenes.DEFAULT_LENGTH;
    boolean master=true,focus=true,myDeath=true;
    boolean shuffle=true,enabled=true,sound=true,updates=true,compact=false;
    boolean saved=true;

    Settings(){
        this(FabricLoader.getInstance().getConfigDir().resolve("lastact.properties"));
    }
    Settings(Path path){
        this.path=path;
        existing=Files.isRegularFile(path);
        if(existing){
            try(var in=Files.newInputStream(path)){
                props.load(in);
                master=flag("master",true);
                oreoMode=flag("oreoMode",true);
                autoGG=flag("autoGG",false);
                winMessage=chat("winMessage");
                lossMessage=chat("lossMessage");
                totemPercent=number("totemPercent",100,0,100);
                // A 1.5 custom subset (including Clear all) stays a subset after upgrading.
                boolean custom=props.stringPropertyNames().stream()
                    .anyMatch(k->k.startsWith("oreo.") && !flag(k,true));
                for(Oreo effect:Oreo.values())
                    if(!flag("oreo."+effect.key,!custom || effect.ordinal()<Oreo.PER_PAGE))oreos.remove(effect);
                anchor=AnchorSkin.parse(props.getProperty("anchorSkin"));
                myDeath=flag("myDeath",true);
                shuffle=flag("shuffle",true); enabled=flag("enabled",true);
                sound=flag("sound",true); updates=flag("updates",true); compact=flag("compact",false);
                focus=flag("focus",true);
                rotation=Rotation.parse(props.getProperty("rotation","all"));
                crystalPercent=number("crystalPercent",100,25,200);
                lengthPercent=number("lengthPercent",Scenes.DEFAULT_LENGTH,100,200);
                selected=number("selected",0,0,Scenes.NAMES.length-1);
                menuKey=number("menuKey",75,32,348);
            }catch(IOException | IllegalArgumentException e){saved=false;}
        }else save();
    }
    boolean changedVersion(String version){
        if(!saved || version.equals(props.getProperty("lastVersion")))return false;
        props.setProperty("lastVersion",version);
        save();
        return existing;
    }
    private int number(String name,int fallback,int min,int max){
        try{return Math.clamp(Integer.parseInt(props.getProperty(name,"")),min,max);}
        catch(NumberFormatException ignored){return fallback;}
    }
    private boolean flag(String name,boolean fallback){
        return Boolean.parseBoolean(props.getProperty(name,String.valueOf(fallback)));
    }
    private String chat(String name){
        String message=AutoGG.clean(props.getProperty(name,"gg"));
        return message==null?"":message;
    }
    void save(){
        props.setProperty("anchorSkin",anchor.key);
        props.setProperty("oreoMode",String.valueOf(oreoMode));
        props.setProperty("autoGG",String.valueOf(autoGG));
        props.setProperty("winMessage",winMessage);
        props.setProperty("lossMessage",lossMessage);
        props.setProperty("totemPercent",String.valueOf(totemPercent));
        for(Oreo effect:Oreo.values())props.setProperty("oreo."+effect.key,String.valueOf(oreos.contains(effect)));
        props.setProperty("master",String.valueOf(master));
        props.setProperty("myDeath",String.valueOf(myDeath));
        props.setProperty("shuffle",String.valueOf(shuffle));
        props.setProperty("rotation",Rotation.encode(rotation));
        props.setProperty("selected",String.valueOf(selected));
        props.setProperty("enabled",String.valueOf(enabled));
        props.setProperty("focus",String.valueOf(focus));
        props.setProperty("crystalPercent",String.valueOf(crystalPercent));
        props.setProperty("lengthPercent",String.valueOf(lengthPercent));
        props.setProperty("compact",String.valueOf(compact));
        props.setProperty("sound",String.valueOf(sound));
        props.setProperty("updates",String.valueOf(updates));
        props.setProperty("menuKey",String.valueOf(menuKey));
        try {
            Files.createDirectories(path.getParent());
            try(var out=Files.newOutputStream(path)){
                props.store(out,"OreoCraft | menuKey uses GLFW key codes. 75 = K. Rotation is all or comma-separated zero-based scene IDs.");
            }
            saved=true;
        }catch(IOException e){saved=false;}
    }
}
