package dev.lastact;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;

/** Offline regression tests. Only open saves created inside this test's own temporary directory. */
public final class GroveTests {
    private static void check(boolean pass,String why){
        if(!pass)throw new AssertionError(why);
    }
    private static void present(ZipFile pack,String name){
        var entry=pack.getEntry(name);
        check(entry!=null && entry.getSize()>0,name);
    }
    private static JsonObject data(ZipFile pack,String file) throws IOException{
        String path="data/lastact/"+file+".json";
        present(pack,path);
        try(var in=new InputStreamReader(pack.getInputStream(pack.getEntry(path)), StandardCharsets.UTF_8)){
            return JsonParser.parseReader(in).getAsJsonObject();
        }
    }
    private static void landmark(ZipFile pack,String name) throws IOException{
        String path="data/lastact/structure/landmarks/"+name+".nbt";
        present(pack,path);
        try(var in=pack.getInputStream(pack.getEntry(path))){
            var tag=NbtIo.readCompressed(in,NbtSizeTracker.of(8L*1024*1024));
            var states=tag.getListOrEmpty("palette");
            var blocks=tag.getListOrEmpty("blocks");
            check(blocks.size()>2000,name+" landmark detail");
            int roots=0,hearts=0;
            for(int i=0;i<blocks.size();i++){
                var b=blocks.getCompoundOrEmpty(i);
                String material=states.getCompoundOrEmpty(b.getInt("state").orElseThrow()).getString("Name").orElseThrow();
                if(material.equals("minecraft:jigsaw"))roots++;
                if(material.equals("minecraft:sea_lantern")){
                    hearts++;
                    if(name.equals("first_flower")){
                        var marker=tag.getListOrEmpty("entities").getCompoundOrEmpty(0);
                        check(marker.getListOrEmpty("blockPos").equals(b.getListOrEmpty("pos")),"flower marker position");
                        check(marker.getCompoundOrEmpty("nbt").getString("id","").equals("minecraft:marker"),"flower marker");
                    }
                }
            }
            check(roots==1 && hearts==1,name+" anchor and lantern");
        }
    }
    private static void lands(ZipFile pack) throws IOException{
        var source=data(pack,"worldgen/world_preset/oreo_grove").getAsJsonObject("dimensions")
                .getAsJsonObject("minecraft:overworld").getAsJsonObject("generator").getAsJsonObject("biome_source");
        check(source.get("type").getAsString().equals("minecraft:multi_noise"),"biome source");
        var biomes=new HashSet<String>();
        source.getAsJsonArray("biomes").forEach(b->biomes.add(b.getAsJsonObject().get("biome").getAsString()));
        var challenge=data(pack,"advancement/grove/eight_lands").getAsJsonObject("criteria");
        var structures=data(pack,"worldgen/structure_set/grove_landmarks").getAsJsonArray("structures");
        check(biomes.size()==8 && structures.size()==8 && challenge.size()==8,"eight lands");
        for(var row:structures){
            String name=row.getAsJsonObject().get("structure").getAsString().substring("lastact:".length());
            var structure=data(pack,"worldgen/structure/"+name);
            String biome=structure.get("biomes").getAsString();
            check(biomes.remove(biome),"landmark biome "+biome);
            String region=biome.substring("lastact:".length());
            data(pack,"worldgen/biome/"+region);
            check(challenge.has(region),"missing visit criterion "+region);
            data(pack,"advancement/grove/visit/"+region);
            data(pack,"advancement/grove/find/"+name);
            data(pack,"worldgen/template_pool/"+name);
            landmark(pack,name);
        }
        for(String f:new String[]{"pulse","signal","heartbeat","echo","final_echo","eight_lands"})
            present(pack,"data/lastact/function/grove/"+f+".mcfunction");
    }
    private static void validate(Path save) throws IOException{
        try(var data=new ZipFile(save.resolve("datapacks/"+GroveFiles.PACK).toFile());
            var skins=new ZipFile(save.resolve("resources.zip").toFile())){
            present(data,"pack.mcmeta");
            present(skins,"pack.mcmeta");
            String root="data/lastact/";
            lands(data);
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
        System.out.println("Grove passed independent saves, collision handling, 8 biomes, 8 landmarks, 6 giant plants and 3 portable skins.");
    }
}
