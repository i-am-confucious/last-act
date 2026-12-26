package dev.lastact;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Settings {
    private final Path path=FabricLoader.getInstance().getConfigDir().resolve("lastact.properties");
    private final Properties props=new Properties();
    int selected=0,menuKey=75;
    boolean shuffle=true,enabled=true,sound=true,updates=true,compact=false;
    boolean saved=true;

    Settings(){
        if(Files.isRegularFile(path)){
            try(var in=Files.newInputStream(path)){
                props.load(in);
                shuffle=flag("shuffle",true); enabled=flag("enabled",true);
                sound=flag("sound",true); updates=flag("updates",true); compact=flag("compact",false);
                selected=Math.clamp(Integer.parseInt(props.getProperty("selected","0")),0,Scenes.NAMES.length-1);
                menuKey=Math.clamp(Integer.parseInt(props.getProperty("menuKey","75")),32,348);
            }catch(IOException | IllegalArgumentException e){saved=false;}
        }else save();
    }
    private boolean flag(String name,boolean fallback){
        return Boolean.parseBoolean(props.getProperty(name,String.valueOf(fallback)));
    }
    void save(){
        props.setProperty("shuffle",String.valueOf(shuffle));
        props.setProperty("selected",String.valueOf(selected));
        props.setProperty("enabled",String.valueOf(enabled));
        props.setProperty("compact",String.valueOf(compact));
        props.setProperty("sound",String.valueOf(sound));
        props.setProperty("updates",String.valueOf(updates));
        props.setProperty("menuKey",String.valueOf(menuKey));
        try {
            Files.createDirectories(path.getParent());
            try(var out=Files.newOutputStream(path)){
                props.store(out,"Last Act | menuKey is a GLFW key code. 75 = K. Update changes take effect on launch.");
            }
            saved=true;
        }catch(IOException e){saved=false;}
    }
}
