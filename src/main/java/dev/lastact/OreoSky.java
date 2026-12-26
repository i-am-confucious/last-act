package dev.lastact;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;
import net.minecraft.world.MoonPhase;
import org.slf4j.LoggerFactory;

/** An alternate celestial atlas. Existing vertex buffers still select the correct phase. */
public final class OreoSky implements AutoCloseable {
    // The stock additive blend would wash out the cocoa against the daytime sky.
    public static final RenderPipeline PIPELINE=RenderPipeline.builder()
        .withLocation(Identifier.of("lastact","pipeline/cookie_sky"))
        .withUniform("DynamicTransforms",UniformType.UNIFORM_BUFFER)
        .withUniform("Projection",UniformType.UNIFORM_BUFFER)
        .withVertexShader("core/position_tex").withFragmentShader("core/position_tex")
        .withSampler("Sampler0").withBlend(BlendFunction.TRANSLUCENT).withDepthWrite(false)
        .withVertexFormat(VertexFormats.POSITION_TEXTURE,VertexFormat.DrawMode.QUADS).build();
    private GpuTexture source;
    private NativeImageBackedTexture replacement;

    public boolean ready() { return replacement!=null; }
    public GpuTextureView view() { return replacement.getGlTextureView(); }

    static NativeImage load(String name) throws IOException {
        try(var stream=OreoSky.class.getResourceAsStream("/assets/lastact/textures/"+name+".png")) {
            if(stream==null)throw new IOException("Missing texture "+name);
            return NativeImage.read(stream);
        }
    }

    public void prepare(SpriteAtlasTexture atlas) {
        var current=atlas.getGlTexture();
        if(source==current)return;
        close();
        source=current;
        int w=current.getWidth(0),h=current.getHeight(0);
        int scale=Math.min(4,2048/Math.max(w,h));
        if(scale<1)return;
        try(var art=load("sky")) {
            var image=new NativeImage(w*scale,h*scale,true);
            try {
                place(image,art,atlas,"sun",0);
                for(var phase:MoonPhase.values())
                    place(image,art,atlas,"moon/"+phase.asString(),phase.getIndex()+1);
                replacement=new NativeImageBackedTexture(()->"OreoCraft sky",image);
            } finally {
                if(replacement==null)image.close();
            }
        } catch(IOException | RuntimeException ex) {
            LoggerFactory.getLogger("OreoCraft").warn("Using the original sun and moon",ex);
        }
    }

    private static void place(NativeImage out,NativeImage art,SpriteAtlasTexture atlas,String name,int slot) {
        Sprite sprite=atlas.getSprite(Identifier.ofVanilla(name));
        if(sprite==atlas.getMissingSprite())throw new IllegalStateException("Missing "+name);
        int x=Math.round(sprite.getMinU()*out.getWidth()), y=Math.round(sprite.getMinV()*out.getHeight());
        int w=Math.round(sprite.getMaxU()*out.getWidth())-x, h=Math.round(sprite.getMaxV()*out.getHeight())-y;
        int size=art.getWidth()/3, u=slot%3*size, v=slot/3*size;
        if(w<=0 || h<=0 || x<0 || y<0 || x+w>out.getWidth() || y+h>out.getHeight())
            throw new IllegalStateException("Bad sky sprite bounds for "+name);
        for(int j=0;j<h;j++)for(int i=0;i<w;i++)
            out.setColorArgb(x+i,y+j,art.getColorArgb(u+i*size/w,v+j*size/h));
    }

    @Override public void close() {
        if(replacement!=null)replacement.close();
        replacement=null;
        source=null;
    }
}
