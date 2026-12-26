package dev.lastact;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** Offline regression tests. Only open saves created inside this test's own temporary directory. */
public final class GroveTests {
    private static void check(boolean pass,String why){
        if(!pass)throw new AssertionError(why);
    }
    private static void present(ZipFile pack,String name){
        var entry=pack.getEntry(name);
        check(entry!=null && entry.getSize()>0,name);
    }
    private static void validate(Path save) throws IOException{
        try(var data=new ZipFile(save.resolve("datapacks/"+GroveFiles.PACK).toFile());
            var skins=new ZipFile(save.resolve("resources.zip").toFile())){
            present(data,"pack.mcmeta");
            present(skins,"pack.mcmeta");
            String root="data/lastact/";
            for(String type:new String[]{"world_preset","biome"})
                present(data,root+"worldgen/"+type+"/oreo_grove.json");
            for(String type:new String[]{"structure","template_pool","structure_set"})
                present(data,root+"worldgen/"+type+"/cookie_canopy.json");
            check(data.stream().filter(e->e.getName().startsWith(root+"structure/grove/") &&
                    e.getName().endsWith(".nbt") && e.getSize()>2000).count()==6,"giant plants");
            present(data,root+"advancement/grove/arrival.json");
            present(data,root+"function/grove/arrival.mcfunction");
            for(String animal:new String[]{"cow","pig","chicken"}){
                present(data,root+animal+"_variant/grove.json");
                present(data,"data/minecraft/tags/item/"+animal+"_food.json");
                present(data,root+"advancement/grove/feed_"+animal+".json");
                present(data,root+"function/grove/feed_"+animal+".mcfunction");
                String path="assets/lastact/textures/entity/grove/"+animal+".png";
                present(skins,path);
                try(var in=skins.getInputStream(skins.getEntry(path))){
                    var png=ImageIO.read(in);
                    check(png.getWidth()==64 && png.getHeight()==(animal.equals("chicken")?32:64),"animal UVs");
                }
            }
        }
    }
    public static void main(String[] args) throws Exception{
        Path build=Path.of(args[0]);
        byte[] data=Files.readAllBytes(build.resolve(GroveFiles.PACK));
        byte[] skins=Files.readAllBytes(build.resolve(GroveFiles.SKINS));
        Path saves=Files.createTempDirectory(build,"grove-tests-");
        try{
            Path first=saves.resolve(GroveFiles.create(saves,data,skins));
            check(first.equals(saves.resolve(GroveFiles.NAME)),"first save name");
            validate(first);
            var sentinel=Files.writeString(first.resolve("level.dat"),"existing player world");
            var pack=first.resolve("datapacks/"+GroveFiles.PACK);
            Path next=saves.resolve(GroveFiles.create(saves,data,skins));
            check(!first.equals(next) && Files.readString(sentinel).equals("existing player world")
                    && Arrays.equals(data,Files.readAllBytes(pack)),"existing world preserved");
            validate(next);
        }finally{
            try(var files=Files.walk(saves)){
                for(Path p:files.sorted(java.util.Comparator.reverseOrder()).toList())Files.delete(p);
            }
        }
        System.out.println("Grove passed independent save creation, collision handling, 6 templates and 3 portable skins.");
    }
}
