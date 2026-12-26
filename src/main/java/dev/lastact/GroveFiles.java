package dev.lastact;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Create an independent save. Never address a folder by a name from the user or a server. */
final class GroveFiles {
    static final String PACK="oreo-grove.zip";
    static final String SKINS="grove-animals.zip";
    static final String NAME="Oreo Grove";

    private static byte[] bundled(String name) throws IOException {
        try(InputStream in=GroveFiles.class.getResourceAsStream("/grove/"+name)){
            if(in==null)throw new IOException("Missing Grove pack "+name);
            return in.readAllBytes();
        }
    }
    static String create(Path saves) throws IOException {
        return create(saves,bundled(PACK),bundled(SKINS));
    }

    static String create(Path saves,byte[] data,byte[] skins) throws IOException {
        Files.createDirectories(saves);
        for(int n=1;n<=9999;n++){
            String name=n==1?NAME:NAME+" "+n;
            Path root=saves.resolve(name);
            try{
                Files.createDirectory(root);
            }catch(FileAlreadyExistsException taken){
                continue;
            }
            Path packs=root.resolve("datapacks");
            Path source=packs.resolve(PACK),assets=root.resolve("resources.zip");
            try{
                Files.createDirectory(packs);
                Files.write(source,data,StandardOpenOption.CREATE_NEW);
                Files.write(assets,skins,StandardOpenOption.CREATE_NEW);
                return name;
            }catch(IOException failure){
                // Only roll back our four newly created paths. Never traverse an existing save.
                for(Path entry:new Path[]{assets,source,packs,root}){
                    try{Files.deleteIfExists(entry);}catch(IOException ex){failure.addSuppressed(ex);}
                }
                throw failure;
            }
        }
        throw new IOException("No unused Oreo Grove world name");
    }

    private GroveFiles(){}
}
