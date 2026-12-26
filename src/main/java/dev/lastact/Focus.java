package dev.lastact;

import static java.lang.Math.*;

/** One short framing move, independent of the player's actual look vector. */
final class Focus {
    static final double LEAD=.42;
    static final double RETURN=.42;
    record Frame(float yaw,float pitch,float pullback){}

    static double weight(double elapsed,double length){
        return Fx.smooth(0,LEAD,elapsed)*(1-Fx.smooth(length+LEAD-RETURN,length+LEAD,elapsed));
    }
    static double wrap(double angle){
        return angle-360*floor((angle+180)/360);
    }
    static boolean moved(float initialYaw,float initialPitch,float yaw,float pitch){
        // Ignore tiny residual motion at the end of the killing swing.
        return hypot(wrap(yaw-initialYaw),pitch-initialPitch)>1.5;
    }
    static Frame compose(double x,double y,double z,float normalYaw,float normalPitch,
                         double strength,double scale){
        double planar=hypot(x,z);
        double yaw=planar<.04?normalYaw:toDegrees(atan2(-x,z));
        double pitch=-toDegrees(atan2(y,max(.04,planar)));
        // Back up further in a point-blank fight. The camera's own collision test
        // limits the move when the player has a wall at their back.
        double retreat=clamp(3.75*scale-hypot(planar,y),.42,2.85);
        return new Frame((float)(normalYaw+wrap(yaw-normalYaw)*strength),
                         (float)(normalPitch+(pitch-normalPitch)*strength),
                         (float)(retreat*strength));
    }
}
