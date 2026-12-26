package dev.lastact;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import dev.lastact.mixin.OreoAnimations;
import dev.lastact.mixin.OreoAtlasAccess;
import dev.lastact.mixin.SpritePixels;
import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.client.texture.*;
import net.minecraft.util.math.ColorHelper;

/**
 * The pack owns the original mip chain. Paint a separate copy directly into its exact
 * atlas slot or frame texture. Nothing is written to resource packs, worlds or profiles.
 * All callbacks, including toggles, run on the render thread.
 */
public final class OreoTextures {
    private OreoTextures(){}
    private static final Map<SpriteAtlasTexture,List<Tile>> atlases=new IdentityHashMap<>();
    private static final Map<SpriteContents,WeakReference<SpriteContents.Animator>> animations=new WeakHashMap<>();
    private static final Map<GpuTexture,Sheet> sheets=new WeakHashMap<>();
    private static Object key;
    private static int errors;
    private record Inventory(int mask){}
    public static Object itemKey(){return key;}

    public static void animated(SpriteContents contents,SpriteContents.Animator animator){
        animations.put(contents,new WeakReference<>(animator));
    }
    public static void clear(SpriteAtlasTexture atlas){atlases.remove(atlas);}

    public static void mount(SpriteAtlasTexture atlas,SpriteLoader.StitchResult stitch){
        if(!atlas.getId().getNamespace().equals("minecraft"))return;
        var texture=atlas.getGlTexture();
        if(!valid(texture) || texture.getWidth(0)!=stitch.width() || texture.getHeight(0)!=stitch.height())return;
        String name=atlas.getId().getPath();
        List<Tile> tiles=new ArrayList<>();
        for(Sprite sprite:stitch.sprites().values()){
            var data=sprite.getContents();
            if(sprite==stitch.missing() || !data.getId().getNamespace().equals("minecraft")
                    || !sprite.getAtlasId().equals(atlas.getId()))continue;
            String path=OreoPaint.sprite(name,data.getId().getPath());
            Oreo group=OreoPaint.group(path);
            if(group==null)continue;
            try{
                var frames=animations.remove(data);
                var animation=frames==null?null:frames.get();
                if(data.isAnimated() && animation==null)continue;
                var original=((SpritePixels)(Object)data).lastact$levels();
                if(!supported(original[0]) || original.length!=texture.getMipLevels())continue;
                var tile=new Tile(group,path,sprite,original,animation,stitch.width());
                if(tile.fits(texture))tiles.add(tile);
            }catch(RuntimeException ex){warn(ex);}
        }
        if(tiles.isEmpty())return;
        atlases.put(atlas,tiles);
        sync(atlas,tiles);
    }

    // A standalone sheet is released by Minecraft immediately after load. Keep a
    // bounded CPU backup for as long as the owning GPU texture is live.
    private static final int MAX_PIXELS=12*1024*1024;
    private static int used;
    public static void sheet(ReloadableTexture source,NativeImage pixels){
        if(!supported(pixels))return;
        String path=source.getId().getPath();
        boolean vanilla=source.getId().getNamespace().equals("minecraft");
        boolean suit=source.getId().getNamespace().equals("lastact") && path.startsWith("textures/entity/oreo_suit");
        if(!vanilla && !suit)return;
        Oreo effect=vanilla?OreoPaint.group(path):null;
        // Packaged suits and default player skins only supply burst colors. Never paint them.
        if(effect==null && !suit && !path.startsWith("textures/entity/player/"))return;
        GpuTexture tex=source.getGlTexture();
        if(!valid(tex) || tex.getMipLevels()!=1 || tex.getWidth(0)!=pixels.getWidth()
                || tex.getHeight(0)!=pixels.getHeight())return;
        int size=pixels.getWidth()*pixels.getHeight();
        if(used+size>MAX_PIXELS){
            prune();
            if(used+size>MAX_PIXELS)return;
        }
        Sheet sheet=new Sheet(effect,path,pixels.copyPixelsArgb());
        sheets.put(tex,sheet);
        used+=size;
        sheet.sync(tex);
    }

    // Read-only input to the palette picker. Dynamic profile skins stay owned by the client.
    static int[] entityPixels(AbstractTexture texture){
        if(texture instanceof NativeImageBackedTexture dynamic){
            var image=dynamic.getImage();
            return supported(image) && (long)image.getWidth()*image.getHeight()<=65536?image.copyPixelsArgb():null;
        }
        var gpu=texture.getGlTexture();
        if(gpu==null || gpu.isClosed())return null;
        Sheet sheet=sheets.get(gpu);
        if(sheet==null)return null;
        if(!sheet.applied)return sheet.original;
        if(sheet.largeSample!=null)return sheet.largeSample;
        if(sheet.original.length>65536)return null;
        int[] pixels=sheet.original.clone();
        OreoPaint.paint(sheet.group,sheet.path,pixels,gpu.getWidth(0),gpu.getHeight(0));
        return pixels;
    }
    private static void prune(){
        sheets.keySet().removeIf(GpuTexture::isClosed);
        used=0;
        for(Sheet s:sheets.values())used+=s.original.length;
    }
    private static boolean valid(GpuTexture tex){
        return tex!=null && !tex.isClosed() && (tex.usage()&GpuTexture.USAGE_COPY_DST)!=0
                && tex.getFormat()==TextureFormat.RGBA8 && tex.getDepthOrLayers()==1;
    }
    private static boolean supported(NativeImage image){
        return image!=null && image.imageId()!=0 && image.getFormat()==NativeImage.Format.RGBA
                && (long)image.getWidth()*image.getHeight()<=1024*1024;
    }
    private static void warn(RuntimeException ex){
        if(errors++<3)System.err.println("[OreoCraft] Could not apply a themed texture. "+ex);
    }
    static void refresh(){
        int mask=0;
        for(Oreo e:Oreo.values())if(e.ordinal()>=Oreo.PER_PAGE && e.on())mask|=1<<(e.ordinal()-Oreo.PER_PAGE);
        key=mask==0?null:new Inventory(mask);
        if(atlases.isEmpty() && sheets.isEmpty())return;
        if(!RenderSystem.isOnRenderThread())return;
        prune();
        sheets.forEach((gpu,s)->s.sync(gpu));
        atlases.forEach(OreoTextures::sync);
    }
    private static void sync(SpriteAtlasTexture atlas,List<Tile> tiles){
        var gpu=atlas.getGlTexture();
        if(!valid(gpu))return;
        boolean animated=false;
        CommandEncoder encoder=null;
        for(Tile tile:tiles){
            boolean enable=tile.group.on();
            if(enable==tile.applied)continue;
            try{
                if(encoder==null)encoder=RenderSystem.getDevice().createCommandEncoder();
                tile.write(encoder,gpu,enable);
                tile.applied=enable;
                animated|=tile.animation!=null;
            }catch(RuntimeException ex){
                warn(ex);
                if(encoder!=null)try{
                    tile.write(encoder,gpu,false);
                    tile.applied=false;
                    animated|=tile.animation!=null;
                }catch(RuntimeException rollback){warn(rollback);}
            }
        }
        if(animated)((OreoAtlasAccess)(Object)atlas).lastact$uploadAnimations();
    }
    private static final class Sheet {
        final Oreo group;
        final String path;
        final int[] original;
        int[] largeSample;
        boolean applied;
        Sheet(Oreo group,String path,int[] original){this.group=group;this.path=path;this.original=original;}
        void sync(GpuTexture tex){
            if(group==null)return;
            boolean enable=group.on();
            if(applied==enable)return;
            int w=tex.getWidth(0),h=tex.getHeight(0);
            try(var temp=new NativeImage(w,h,false)){
                int[] px=enable?original.clone():original;
                if(enable)OreoPaint.paint(group,path,px,w,h);
                fill(temp,px,w,h,0);
                RenderSystem.getDevice().createCommandEncoder().writeToTexture(tex,temp);
                applied=enable;
                largeSample=null;
                // Keep only the palette picker's samples for HD creatures instead of repainting them on a hit.
                if(enable && px.length>65536 && path.startsWith("textures/entity/")){
                    int stride=(px.length+4095)/4096;
                    largeSample=new int[(px.length+stride-1)/stride];
                    for(int i=0;i<largeSample.length;i++)largeSample[i]=px[i*stride];
                }
            }catch(RuntimeException ex){warn(ex);}
        }
    }
    private static final class Tile {
        final Oreo group;
        final String path;
        final Sprite sprite;
        final NativeImage[] original;
        final OreoAnimations animation;
        final int x,y,w,h,pad;
        boolean applied;

        Tile(Oreo group,String path,Sprite sprite,NativeImage[] original,SpriteContents.Animator animation,int width){
            this.group=group;this.path=path;this.sprite=sprite;this.original=original;
            this.animation=(OreoAnimations)(Object)animation;
            x=sprite.getX();y=sprite.getY();
            w=sprite.getContents().getWidth();h=sprite.getContents().getHeight();
            pad=Math.round(sprite.getMinU()*width)-x;
        }
        boolean fits(GpuTexture gpu){
            int width=gpu.getWidth(0),height=gpu.getHeight(0);
            int align=1<<(original.length-1);
            if(pad<0 || pad>256 || x<0 || y<0 || x+w+2*pad>width || y+h+2*pad>height
                    || ((x|y|pad|w|h)%align)!=0 || sprite.getMinU()!=(x+pad)/(float)width
                    || sprite.getMaxU()!=(x+pad+w)/(float)width || sprite.getMinV()!=(y+pad)/(float)height
                    || sprite.getMaxV()!=(y+pad+h)/(float)height)return false;
            int sw=original[0].getWidth(),sh=original[0].getHeight();
            if(sw%w!=0 || sh%h!=0)return false;
            for(int m=0;m<original.length;m++)if(!supported(original[m]) || original[m].getWidth()!=sw>>m
                    || original[m].getHeight()!=sh>>m)return false;
            if(animation==null)return sw==w && sh==h;
            for(var entry:animation.lastact$frames().int2ObjectEntrySet()){
                GpuTexture frame=entry.getValue().texture();
                if(!valid(frame) || frame.getWidth(0)!=w || frame.getHeight(0)!=h
                    || frame.getMipLevels()<original.length || entry.getIntKey()<0 || entry.getIntKey()>=(sw/w)*(sh/h))return false;
            }
            return true;
        }
        void write(CommandEncoder encoder,GpuTexture gpu,boolean enabled){
            int sw=original[0].getWidth(),sh=original[0].getHeight(),cols=sw/w;
            int[] pixels=null;
            if(enabled){
                pixels=original[0].copyPixelsArgb();
                OreoPaint.paint(group,path,pixels,sw,sh);
            }
            for(int m=0;m<original.length;m++){
                int width=sw>>m,height=sh>>m,b=animation==null?pad>>m:0;
                if(!enabled)pixels=original[m].copyPixelsArgb();
                else if(m>0)pixels=down(pixels,width,height,original[m]);
                try(var temp=new NativeImage(width+2*b,height+2*b,false)){
                    fill(temp,pixels,width,height,b);
                    if(animation==null){
                        encoder.writeToTexture(gpu,temp,m,0,x>>m,y>>m,temp.getWidth(),temp.getHeight(),0,0);
                    }else for(var entry:animation.lastact$frames().int2ObjectEntrySet()){
                        int index=entry.getIntKey();
                        encoder.writeToTexture(entry.getValue().texture(),temp,m,0,0,0,w>>m,h>>m,
                                (index%cols)*(w>>m),(index/cols)*(h>>m));
                    }
                }
            }
            if(animation!=null)animation.lastact$dirty(true);
        }
    }
    private static int[] down(int[] prev,int w,int h,NativeImage mip){
        int[] next=new int[w*h];
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int i=4*y*w+2*x;
            int color=ColorHelper.interpolate(prev[i],prev[i+1],prev[i+2*w],prev[i+2*w+1]);
            next[y*w+x]=(color&0xffffff)|(mip.getColorArgb(x,y)&0xff000000);
        }
        return next;
    }
    private static void fill(NativeImage out,int[] argb,int w,int h,int pad){
        for(int y=0;y<h+2*pad;y++){
            int row=Math.clamp(y-pad,0,h-1)*w;
            for(int x=0;x<w+2*pad;x++)out.setColorArgb(x,y,argb[row+Math.clamp(x-pad,0,w-1)]);
        }
    }
}
