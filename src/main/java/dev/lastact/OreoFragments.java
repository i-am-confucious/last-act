package dev.lastact;

import static dev.lastact.Fx.*;
import static java.lang.Math.*;

/** A deterministic burst of colour-matched sandwich cookies. All times below are seconds. */
final class OreoFragments {
    private static final double A=.4142135623730951;
    private static final double[] X={-A,A,1,1,A,-A,-1,-1,-A}, Z={-1,-1,-A,A,1,1,A,-A,-1};

    static void burst(Fx f,double t,int seed,int[] palette,boolean enemy) {
        if(t>=1)return;
        int n=enemy?32:8;
        double duration=enemy?1.3:.65;
        // Briefly retain the body's outline, then release all of its pieces together.
        double time=max(0,t)*duration;
        double s=enemy && time<.09 ? time*time/.18 : enemy?time-.045:time;
        double floor=enemy?0:-.5, gravity=enemy?14:21;
        double phase=rand(seed)*Fx.TAU;
        int dark=palette[0],bright=palette[1],cream=palette[2];
        int crust=mix(dark,bright,.42),rim=mix(cream,bright,.22);
        for(int i=0;i<n;i++) {
            int k=seed+101+19*i;
            double shrink=1-smooth(.68+.14*rand(k),.9+.1*rand(k+1),t);
            if(shrink<=0)continue;
            double x,y,z;
            if(!enemy){
                // Each octant starts inside the broken block.
                x=(i&1)==0?-.22:.22;
                y=(i&2)==0?-.22:.22;
                z=(i&4)==0?-.22:.22;
            }else{
                if(i<6){ // head
                    x=(i%3-1)*.166;y=1.55+.20*(i/3);
                }else if(i<18){ // chest
                    x=(i%3-1)*.178; y=.815+.184*((i-6)/3);
                }else if(i<24){ // arms
                    x=(i%2==0?-1:1)*(.46-.018*((i-18)/2));y=.845+.22*((i-18)/2);
                }else{
                    x=(i%2==0?-.136:.136);y=.113+.18*((i-24)/2);
                }
                z=(rand(k+2)-.5)*.17;
            }

            double angle=enemy ? phase+i*2.39996323+(rand(k+3)-.5)*.38
                    : ((i&1)==0?PI:0)+((i&4)==0?-1:1)*((i&1)==0?-1:1)*(.31+.94*rand(k+3));
            double up=enemy ? .65+4.35*rand(k+4)+.28*(1.3-y) : .64+2.55*rand(k+4);
            double radius=(enemy?.091+.035*rand(k+5):.105+.05*rand(k+5))*shrink;
            double h=y-floor-radius*.438;
            double speed=sqrt(up*up+2*gravity*h);
            double hit=(up+speed)/gravity;
            double after=s-hit;
            if(after<0)y+=s*(up-.5*gravity*s);
            else {
                // Analytic impacts keep trajectories identical at every render rate.
                double bounce=speed*(.25+.15*rand(k+6)),age=after;
                for(int j=0;j<2 && age>2*bounce/gravity;j++){
                    age-=2*bounce/gravity;
                    bounce*=.36;
                }
                y=floor+radius*.438+max(0,age*(bounce-.5*gravity*age));
            }
            double settle=enemy?.29:.16;
            double travel=min(s,hit)+.42*min(settle,max(0,after));
            double distance=travel*(enemy?2.6+4.3*rand(k+7):1.2+2.6*rand(k+7))/(1+1.66*travel);
            double dx=cos(angle), dz=sin(angle);
            x+=dx*distance;
            z+=dz*distance;
            double tilt=(rand(k+8)-.5)*.74;
            double spin=(i%2==0?1:-1)*(enemy?5:8)*(1+1.8*rand(k+9));
            double end=rint((tilt+spin*(hit+settle))/PI)*PI;
            tilt+=s*spin;
            tilt+=(end-tilt)*smooth(0,settle,after);
            double clearance=radius*(1.083*abs(sin(tilt))+.438*abs(cos(tilt)));
            y=max(y,floor+clearance);
            f.push();
            f.move(x,y,z);
            f.ry(angle+.25*travel);
            f.rx(tilt);
            f.ry(i+7*travel);
            f.scale(radius);
            cookie(f,dark,bright,crust,cream,rim);
            f.pop();
            // A short tapered crumb trail, in world space, right at the fracture.
            if(t<.26 && distance>.03) {
                double length=min(distance,.25)*(1-smooth(.055,.26,t));
                double w=.11*length;
                double fall=length*(up-gravity*s)*.29;
                f.tri(x,y+w,z,x,y-w,z,x-dx*length,max(floor,y-fall),z-dz*length,i%3==0?bright:cream);
            }
        }
    }

    private static void cookie(Fx f,int dark,int bright,int crust,int cream,int rim){
        // One solid octagonal mesh. Shared boundaries avoid hidden inner faces.
        for(int i=0;i<8;i++){
            double a=X[i],b=Z[i],c=X[i+1],d=Z[i+1];
            int side=(i&1)==0?crust:dark;
            f.face(a,-.42,b,a,-.15,b,c,-.15,d,c,-.42,d,side);
            f.face(a,-.15,b,a,.15,b,c,.15,d,c,-.15,d,(i&1)==0?cream:rim);
            f.face(a,.15,b,a,.42,b,c,.42,d,c,.15,d,side);
        }
        // Three strips per cap and a small raised O on each face.
        for(int side=-1;side<=1;side+=2){
            double h=side*.42,o=side*.437;
            f.face(-A,h,side,A,h,side,1,h,side*A,-1,h,side*A,crust);
            f.face(-1,h,side*A,1,h,side*A,1,h,-side*A,-1,h,-side*A,dark);
            f.face(-1,h,-side*A,1,h,-side*A,A,h,-side,-A,h,-side,crust);
            for(int j=0;j<8;j+=2){
                int k=(j+2)&7;
                double u=X[j],v=-side*Z[j],x=X[k],z=-side*Z[k];
                f.face(.61*u,o,.61*v,.61*x,o,.61*z,.32*x,o,.32*z,.32*u,o,.32*v,bright);
            }
        }
    }
}
