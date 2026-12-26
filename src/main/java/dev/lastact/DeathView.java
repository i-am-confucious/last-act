package dev.lastact;

import dev.lastact.mixin.CameraAccess;
import java.lang.ref.WeakReference;
import net.minecraft.util.math.Vec3d;
import static java.lang.Math.*;

/** A single camera move anchored to the spot where the local player fell. */
final class DeathView {
    /** A respawn replaces the player object, even if the numeric entity ID stays the same. */
    static final class Session {
        private WeakReference<Object> player=new WeakReference<>(null);
        private WeakReference<Object> screen=new WeakReference<>(null);

        boolean owns(Object who){return who!=null && player.get()==who;}
        boolean enter(Object who,Object deathScreen){
            if(who==null || deathScreen==null || owns(who) || screen.get()==deathScreen)return false;
            player=new WeakReference<>(who);
            screen=new WeakReference<>(deathScreen);
            return true;
        }
        boolean current(Object who,Object deathScreen){
            return deathScreen!=null && screen.get()==deathScreen && owns(who);
        }
    }
    static final double LEAD=.56;
    private static final int[] ANGLES={0,55,-55,110,-110,180};
    private final Vec3d pivot;
    final float yaw,pitch,distance;

    private DeathView(Vec3d pivot,float yaw,float pitch,float distance){
        this.pivot=pivot;
        this.yaw=yaw;
        this.pitch=pitch;
        this.distance=distance;
    }
    // Choose a clear direction once, so movement in the arena can't flip the shot.
    static DeathView choose(CameraAccess camera,Vec3d feet,float initialYaw,double scale){
        Vec3d pivot=feet.add(0,1.36*scale,0);
        camera.lastact$setPos(pivot);
        float target=(float)(4.25*scale);
        float best=0,yaw=initialYaw,pitch=11;
        outer: for(float tilt:new float[]{11,35}){
            for(int angle:ANGLES){
                camera.lastact$setRotation(initialYaw+angle,tilt);
                float room=camera.lastact$clipToSpace(target);
                if(room>best){
                    best=room;
                    yaw=initialYaw+angle;
                    pitch=tilt;
                }
                if(best>=target*.94)break outer;
            }
        }
        return new DeathView(pivot,yaw,pitch,best);
    }
    double facing(){return toRadians(180-yaw);}
    static double weight(double seconds,double length){
        return Fx.smooth(0,LEAD,seconds)*(1-Fx.smooth(LEAD+length-.26,LEAD+length,seconds));
    }
    static float shift(int width,int height){
        // The death buttons are 200 GUI pixels wide. Frame the actor in the open space on the left.
        return (float)clamp(min(.5+100.0/max(width,1),(222+.34*height)/max(width,1)),0,.82);
    }
    void frame(CameraAccess camera,Vec3d vanillaPos,float vanillaYaw,float vanillaPitch,float strength){
        camera.lastact$setPos(vanillaPos.lerp(pivot,strength));
        camera.lastact$setRotation(yaw,pitch);
        float pullback=camera.lastact$clipToSpace(distance*strength);
        camera.lastact$moveBy(-pullback,0,0);
        camera.lastact$setRotation((float)(vanillaYaw+Focus.wrap(yaw-vanillaYaw)*strength),
                vanillaPitch+(pitch-vanillaPitch)*strength);
    }
}
