package dev.lastact;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import dev.lastact.mixin.SpritePixels;
import net.minecraft.client.texture.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Patch just the eight stitched anchor tiles, including their filtering borders, on the render thread. */
public final class AnchorAtlas {
    private static final String[] FACES={"bottom","top_off","top","side0","side1","side2","side3","side4"};
    private static SpriteAtlasTexture atlas;
    private static GpuTexture texture;
    private static Slot[] slots;
    private static Images original,overlay;

    private AnchorAtlas(){}

    /** Give the GUI item cache a distinct key for each applied style. */
    public static Object itemKey(){return overlay==null?null:overlay.skin;}

    @SuppressWarnings("deprecation") // The same texture ID used by AtlasManager in 1.21.11.
    public static void created(SpriteAtlasTexture source,SpriteLoader.StitchResult stitch){
        if(!SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE.equals(source.getId()))return;
        clear(atlas);
        atlas=source;
        try {
            texture=source.getGlTexture();
            require(texture.getFormat()==TextureFormat.RGBA8 && texture.getDepthOrLayers()==1
                    && (texture.usage()&GpuTexture.USAGE_COPY_DST)!=0 && !texture.isClosed());
            require(stitch.width()==texture.getWidth(0) && stitch.height()==texture.getHeight(0)
                    && stitch.mipLevel()+1==texture.getMipLevels());
            var found=new Slot[FACES.length];
            for(int i=0;i<FACES.length;i++)found[i]=slot(stitch,FACES[i]);
            slots=found;
            apply(OreoCraft.anchorSkin());
        }catch(RuntimeException e){
            // A pack or renderer can omit, redirect or resize a tile. Leave the entire anchor alone.
            slots=null;
            if(OreoCraft.anchorSkin()!=AnchorSkin.ORIGINAL)warn(e);
        }
    }

    public static void clear(SpriteAtlasTexture source){
        if(source!=atlas)return;
        if(overlay!=null)overlay.close();
        if(original!=null)original.close();
        overlay=original=null;
        slots=null;
        texture=null;
        atlas=null;
    }

    static boolean apply(AnchorSkin skin){
        if(atlas==null || (skin==AnchorSkin.ORIGINAL && original==null))return true;
        if(slots==null || !RenderSystem.isOnRenderThread())return false;
        Images next=null;
        try {
            if(texture.isClosed() || atlas.getGlTexture()!=texture)return false;
            if(overlay!=null && overlay.skin==skin)return true;
            // Prepare all eight faces before writing the first pixel. Never sample our own overlay.
            if(original==null)original=Images.prepare(AnchorSkin.ORIGINAL);
            next=skin==AnchorSkin.ORIGINAL?original:Images.prepare(skin);
            next.upload(false);
        }catch(RuntimeException e){
            warn(e);
            if(next!=null){
                if(next!=original)next.close();
                try { (overlay!=null?overlay:original).upload(false); }
                catch(RuntimeException rollback){ warn(rollback); }
            }
            return false;
        }
        if(overlay!=null)overlay.close();
        if(next==original){
            original.close();
            overlay=original=null;
        }else overlay=next;
        return true;
    }

    public static void afterAnimations(SpriteAtlasTexture source){
        if(source!=atlas || overlay==null)return;
        // Vanilla animates the charged top on the GPU. Its own animation clock keeps running.
        try { overlay.upload(true); }
        catch(RuntimeException e){
            warn(e);
            if(!apply(AnchorSkin.ORIGINAL))clear(source);
        }
    }

    private record Slot(String face,SpriteContents contents,int x,int y,int size,int pad){}

    private static Slot slot(SpriteLoader.StitchResult stitch,String face){
        Identifier id=Identifier.ofVanilla("block/respawn_anchor_"+face);
        Sprite s=stitch.sprites().get(id);
        require(s!=null && s!=stitch.missing() && atlas.getSprite(id)==s
                && id.equals(s.getContents().getId()) && atlas.getId().equals(s.getAtlasId()));
        int x=s.getX(),y=s.getY(),size=s.getContents().getWidth();
        int pad=Math.round(s.getMinU()*stitch.width())-x;
        require(size==s.getContents().getHeight() && valid(size,pad,texture.getMipLevels()));
        int extent=size+2*pad;
        int align=1<<stitch.mipLevel();
        require(x>=0 && y>=0 && x<=stitch.width()-extent && y<=stitch.height()-extent
                && x%align==0 && y%align==0);
        // Sprite coordinates include padding. UVs delimit only the image inside the slot.
        require(s.getMinU()==(x+pad)/(float)stitch.width() && s.getMinV()==(y+pad)/(float)stitch.height()
                && s.getMaxU()==(x+pad+size)/(float)stitch.width()
                && s.getMaxV()==(y+pad+size)/(float)stitch.height());
        for(var entry:stitch.sprites().entrySet()){
            if(id.equals(entry.getKey()))continue;
            Sprite other=entry.getValue();
            int ox=other.getX(),oy=other.getY();
            if(ox>=x+extent || oy>=y+extent)continue;
            int border=Math.round(other.getMinU()*stitch.width())-ox;
            require(ox+other.getContents().getWidth()+2*border<=x
                    || oy+other.getContents().getHeight()+2*border<=y);
        }
        return new Slot(face,s.getContents(),x,y,size,pad);
    }

    private static boolean valid(int size,int pad,int levels){
        return size>=16 && size<=256 && Integer.bitCount(size)==1 && pad>=0 && pad<=256
                && levels>=1 && levels<=9 && (size>>(levels-1))>0 && pad%(1<<(levels-1))==0;
    }

    // Same four-pixel sRGB blend used by vanilla for opaque images. Filter before clamping the edges.
    static int[][] paddedMips(int[] argb16,int size,int padding,int levels){
        require(argb16.length==256 && valid(size,padding,levels));
        int[][] result=new int[levels][];
        int[] pixels=new int[size*size];
        for(int y=0;y<size;y++)for(int x=0;x<size;x++)
            pixels[y*size+x]=argb16[(y*16/size)*16+x*16/size];
        for(int m=0;m<levels;m++){
            result[m]=padded(pixels,size,padding>>m);
            if(m+1==levels)break;
            int half=size/2;
            int[] down=new int[half*half];
            for(int y=0;y<half;y++)for(int x=0;x<half;x++){
                int p=2*(y*size+x);
                down[y*half+x]=ColorHelper.interpolate(pixels[p],pixels[p+1],pixels[p+size],pixels[p+size+1]);
            }
            size=half;
            pixels=down;
        }
        return result;
    }

    private static int[] padded(int[] pixels,int size,int pad){
        if(pad==0)return pixels;
        int width=size+2*pad;
        int[] out=new int[width*width];
        for(int y=0;y<width;y++){
            int from=Math.clamp(y-pad,0,size-1)*size,to=y*width;
            Arrays.fill(out,to,to+pad,pixels[from]);
            System.arraycopy(pixels,from,out,to+pad,size);
            Arrays.fill(out,to+pad+size,to+width,pixels[from+size-1]);
        }
        return out;
    }

    private static int[][] packMips(Slot slot){
        SpriteContents contents=slot.contents;
        NativeImage[] images=((SpritePixels)(Object)contents).lastact$levels();
        int levels=texture.getMipLevels();
        require(images!=null && images.length>=levels);
        // Use the pack's first listed frame until the next vanilla animation tick.
        int frame=contents.isAnimated()?contents.getDistinctFrameCount().findFirst().orElse(-1):0;
        int[][] result=new int[levels][];
        for(int m=0;m<levels;m++){
            NativeImage image=images[m];
            int size=slot.size>>m;
            require(image!=null && image.imageId()!=0 && image.getFormat()==NativeImage.Format.RGBA
                    && image.getWidth()%size==0 && image.getHeight()%size==0);
            int columns=image.getWidth()/size,rows=image.getHeight()/size;
            require(frame>=0 && columns>0 && frame/columns<rows);
            int sx=(frame%columns)*size,sy=(frame/columns)*size;
            int[] pixels=new int[size*size];
            for(int y=0;y<size;y++)for(int x=0;x<size;x++)pixels[y*size+x]=image.getColorArgb(sx+x,sy+y);
            result[m]=padded(pixels,size,slot.pad>>m);
        }
        return result;
    }

    private record Patch(int mip,int x,int y,NativeImage image){}

    private static final class Images implements AutoCloseable {
        final AnchorSkin skin;
        final List<Patch> all=new ArrayList<>(),animated=new ArrayList<>();
        Images(AnchorSkin skin){this.skin=skin;}

        static Images prepare(AnchorSkin skin){
            Images set=new Images(skin);
            try {
                for(Slot slot:slots){
                    int[][] data=skin==AnchorSkin.ORIGINAL?packMips(slot)
                            :paddedMips(skin.pixels(slot.face),slot.size,slot.pad,texture.getMipLevels());
                    for(int m=0;m<data.length;m++){
                        int x=slot.x>>m,y=slot.y>>m,side=(slot.size+2*slot.pad)>>m;
                        require(x+side<=texture.getWidth(m) && y+side<=texture.getHeight(m));
                        NativeImage image=new NativeImage(side,side,false);
                        var patch=new Patch(m,x,y,image);
                        set.all.add(patch);
                        if(slot.contents.isAnimated())set.animated.add(patch);
                        for(int i=0;i<data[m].length;i++)image.setColorArgb(i%side,i/side,data[m][i]);
                    }
                }
                return set;
            }catch(RuntimeException | Error e){
                set.close();
                throw e;
            }
        }

        void upload(boolean animationOnly){
            List<Patch> patches=animationOnly?animated:all;
            if(patches.isEmpty())return;
            var encoder=RenderSystem.getDevice().createCommandEncoder();
            for(Patch p:patches)encoder.writeToTexture(texture,p.image,p.mip,0,p.x,p.y,
                    p.image.getWidth(),p.image.getHeight(),0,0);
        }

        @Override public void close(){
            for(Patch patch:all)patch.image.close();
        }
    }

    private static void require(boolean ok){
        if(!ok)throw new IllegalArgumentException("Unsupported respawn anchor atlas layout");
    }
    private static void warn(RuntimeException e){
        System.err.println("[OreoCraft] Anchor overlay unavailable. "+e);
    }
}
