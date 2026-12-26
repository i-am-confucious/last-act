package dev.lastact;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.slf4j.LoggerFactory;

/** Three separate cookie layers with two independently rotating crystal cages. */
public final class OreoSkyCrystal extends EndCrystalEntityModel {
    private static final Identifier ID=Identifier.of("lastact","textures/crystal.png");
    private static TextureManager owner;
    private static OreoSkyCrystal model;
    public final RenderLayer layer=RenderLayers.entityCutoutNoCull(ID);
    public final EndCrystalEntityModel pedestal=new EndCrystalEntityModel(getTexturedModelData().createModel());
    private final ModelPart ice=outerGlass.getChild("ice"), stars=outerGlass.getChild("stars");

    public static OreoSkyCrystal get() {
        var textures=MinecraftClient.getInstance().getTextureManager();
        if(owner!=textures) {
            owner=textures;
            model=null;
            try {
                var next=new OreoSkyCrystal();
                var texture=new NativeImageBackedTexture(()->"OreoCraft crystal",OreoSky.load("crystal"));
                textures.registerTexture(ID,texture);
                model=next;
            } catch(IOException | RuntimeException ex) {
                LoggerFactory.getLogger("OreoCraft").warn("Using original end crystals",ex);
            }
        }
        return model;
    }

    private OreoSkyCrystal() {
        super(build());
        pedestal.outerGlass.visible=false;
    }

    @Override public void setAngles(EndCrystalEntityRenderState state) {
        super.setAngles(state); // Vanilla bob and the same outerGlass size control as the stock model.
        float time=state.age;
        outerGlass.setAngles(0,0,0);
        innerGlass.setAngles(0,0,0);
        cube.setAngles(.33f,time*.044f,.24f*(float)Math.sin(time*.066f));
        ice.setAngles(.39f,time*.06f,.7854f);
        stars.setAngles(-.59f,-time*.048f,time*.034f);
    }

    private static ModelPart build() {
        var root=new ModelData().getRoot();
        root.addChild("base",ModelPartBuilder.create(),ModelTransform.NONE);
        var outer=root.addChild("outer_glass",ModelPartBuilder.create(),ModelTransform.origin(0,24,0));
        var inner=outer.addChild("inner_glass",ModelPartBuilder.create(),ModelTransform.NONE);
        var cookie=ModelPartBuilder.create();
        // Edge strips follow the same 32-step circular outline as the two embossed faces.
        for(int y=-16;y<16;) {
            int r=radius(y), end=y+1;
            while(end<16 && radius(end)==r)end++;
            var edges=EnumSet.of(Direction.EAST,Direction.WEST);
            if(y<0)edges.add(Direction.DOWN);
            if(end>0)edges.add(Direction.UP);
            cookie.uv(0,36).cuboid(-r,y,-7.5f,r*2,end-y,5,edges)
                  .uv(0,54).cuboid(-r,y,-2.5f,r*2,end-y,5,edges)
                  .uv(0,36).cuboid(-r,y,2.5f,r*2,end-y,5,edges);
            y=end;
        }
        cookie.uv(0,0).cuboid(-16,-16,-7.5f,32,32,0,Set.of(Direction.NORTH))
              .uv(0,0).cuboid(-16,-16,7.5f,32,32,0,Set.of(Direction.SOUTH));
        inner.addChild("cube",cookie,ModelTransform.NONE.withScale(.25f));
        outer.addChild("ice",frame(4.7f,.19f,0),ModelTransform.NONE);
        outer.addChild("stars",frame(5.35f,.125f,64),ModelTransform.NONE);
        return root.createPart(96,96);
    }

    private static int radius(int y) { return (int)Math.round(Math.sqrt(256-(y+.5)*(y+.5))); }

    private static ModelPartBuilder frame(float r,float w,int color) {
        var part=ModelPartBuilder.create();
        for(int i=-1;i<=1;i+=2) {
            part.uv(color,74).cuboid(-r,i*r-w/2,-w/2,2*r,w,w)
                .uv(color,74).cuboid(i*r-w/2,-r,-w/2,w,2*r,w);
            for(int j=-1;j<=1;j+=2) {
                float x=i*r,y=j*r;
                part.uv(0,74).cuboid(x-.36f,y-.36f,-.36f,.72f,.72f,.72f)
                    .uv(32,74).cuboid(x-.175f,y-.175f,-.43f,.35f,.35f,.86f)
                    .uv(32,74).cuboid(x-.53f,y-.12f,-.12f,1.06f,.24f,.24f)
                    .uv(32,74).cuboid(x-.12f,y-.53f,-.12f,.24f,1.06f,.24f);
            }
        }
        return part;
    }
}
