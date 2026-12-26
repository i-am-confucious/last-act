package dev.lastact;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import dev.lastact.mixin.LayerFactory;
import dev.lastact.mixin.PipelineAccess;
import net.minecraft.client.render.*;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class Stage {
    private static final Fx F = new Fx();
    private static Identifier skin;
    // Use the game's position/color shader and world depth test. Opaque props write
    // depth before the sorted translucent pass so masks, jaws and glass overlap correctly.
    private static final RenderLayer SOLID=LayerFactory.lastact$of("lastact_solid",RenderSetup.builder(
        RenderPipeline.builder(PipelineAccess.lastact$positionColor())
            .withLocation(Identifier.of("lastact","pipeline/solid"))
            .withCull(false).withDepthWrite(true).build()).build());
    private static final RenderLayer SHADE=LayerFactory.lastact$of("lastact_shade",RenderSetup.builder(
        RenderPipeline.builder(PipelineAccess.lastact$positionColor())
            .withLocation(Identifier.of("lastact","pipeline/shade"))
            .withCull(false).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .build()).build());

    // Composite a soft vignette over the existing opaque world. The effect is drawn
    // afterwards using normal depth, so it stays bright and walls still occlude it.
    static void dim(VertexConsumerProvider.Immediate buffers,Quaternionf orientation,float amount){
        VertexConsumer v=buffers.getBuffer(SHADE);
        Vector3f p=new Vector3f();
        int inner=((int)(amount*92)<<24)|0x090a19, outer=((int)(amount*159)<<24)|0x050519;
        for(int i=0;i<32;i++){
            double a=i*Fx.TAU/32,b=(i+1)*Fx.TAU/32;
            float x=(float)Math.cos(a),y=(float)Math.sin(a),u=(float)Math.cos(b),w=(float)Math.sin(b);
            v.vertex(p.set(0,0,-2).rotate(orientation)).color(inner);
            v.vertex(p.set(2*x,2*y,-2).rotate(orientation)).color(outer);
            v.vertex(p.set(2*u,2*w,-2).rotate(orientation)).color(outer);
            v.vertex(p.set(0,0,-2).rotate(orientation)).color(inner);
            v.vertex(p.set(2*x,2*y,-2).rotate(orientation)).color(outer);
            v.vertex(p.set(24*x,24*y,-2).rotate(orientation)).color(outer);
            v.vertex(p.set(24*u,24*w,-2).rotate(orientation)).color(outer);
            v.vertex(p.set(2*u,2*w,-2).rotate(orientation)).color(outer);
        }
        buffers.draw(SHADE);
    }

    static void begin(){ F.reset(); skin=null; }
    static Fx effects(){return F;}
    static void draw(int id,double t,Vec3d origin,Vec3d camera,double yaw,double scale,SkinTextures localSkin){
        F.useSkin=localSkin!=null;
        if(localSkin!=null){
            skin=localSkin.body().texturePath();
            F.slim=localSkin.model()==PlayerSkinType.SLIM;
        }
        F.push();
        F.move(origin.x-camera.x,origin.y-camera.y,origin.z-camera.z);
        F.ry(yaw); F.scale(scale);
        // Keep props translucent in the last block before they pass the camera.
        double bodyY=Math.clamp(camera.y,origin.y,origin.y+2.4*scale);
        double distance=camera.distanceTo(new Vec3d(origin.x,bodyY,origin.z));
        F.fade(.10+.90*Fx.smooth(.35,1.80,distance));
        Scenes.draw(F,id,t);
        if(Oreo.FINALE.on() && t>=Scenes.IMPACT[id])
            OreoFx.finale(F,Fx.ramp(Scenes.IMPACT[id],1,t));
        F.pop();
    }
    static void flush(VertexConsumerProvider.Immediate buffers){
        submit(buffers,SOLID,true);
        if(skin!=null && !F.textured.isEmpty()){
            RenderLayer layer=RenderLayers.entityTranslucent(skin,false);
            emitSkin(F,buffers.getBuffer(layer));
            buffers.draw(layer);
        }
        submit(buffers,RenderLayers.debugQuads(),false);
    }
    // Use the client's current skin texture. The rest of each scene stays on the color-only layers.
    static void emitSkin(Fx f,VertexConsumer v){
        float[] p=f.xyz;
        for(int i=f.textured.nextSetBit(0);i>=0;i=f.textured.nextSetBit(i+1)){
            int k=i*12;
            float ax=p[k+3]-p[k],ay=p[k+4]-p[k+1],az=p[k+5]-p[k+2];
            float bx=p[k+9]-p[k],by=p[k+10]-p[k+1],bz=p[k+11]-p[k+2];
            float nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx;
            float length=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
            if(length<1e-10f)continue;
            for(int j=0;j<4;j++,k+=3){
                int uv=i*8+2*j;
                v.vertex(p[k],p[k+1],p[k+2],f.colors[i],f.uv[uv],f.uv[uv+1],
                        OverlayTexture.DEFAULT_UV,LightmapTextureManager.MAX_LIGHT_COORDINATE,nx/length,ny/length,nz/length);
            }
        }
    }
    private static void submit(VertexConsumerProvider.Immediate buffers,RenderLayer layer,boolean opaque){
        VertexConsumer v=null;
        for(int i=0;i<F.count;i++){
            if(F.textured.get(i))continue;
            int argb=F.colors[i];
            if(((argb>>>24)==255)!=opaque) continue;
            if(v==null)v=buffers.getBuffer(layer);
            for(int k=i*12,end=k+12;k<end;k+=3){
                v.vertex(F.xyz[k],F.xyz[k+1],F.xyz[k+2]).color(argb);
            }
        }
        if(v!=null)buffers.draw(layer);
    }
}
