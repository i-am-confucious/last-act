package dev.lastact;

import static java.lang.Math.*;
import static dev.lastact.Fx.*;

/** The avatar breaks directly into spinning sandwich cookies. All motion uses one clock. */
final class OreoBurst {
    static final double BREAK=.18;
    static final int COOKIES=56;
    private static final int CREAM=0xfff6d9, DARK=0x211820, LIGHT=0x604135;
    private static final double G=12.7;
    private static final int SIDES=10;
    private static final double[] X=new double[SIDES+1], Z=new double[SIDES+1];

    static {
        for(int i=0;i<=SIDES;i++){
            X[i]=cos(i*Fx.TAU/SIDES);
            Z[i]=sin(i*Fx.TAU/SIDES);
        }
    }
    static void draw(Fx f,double t){
        if(t<BREAK){
            double wind=smooth(.05,.155,t),snap=smooth(.155,BREAK,t);
            double squeeze=wind-snap;
            f.push();
            f.scale(1+.17*squeeze,1-.14*squeeze,1+.12*squeeze);
            f.figure(mix(0x55aaff,CREAM,wind));
            f.pop();
            return;
        }
        double seconds=(t-BREAK)*2.20;
        for(int i=0;i<COOKIES;i++)piece(f,i,seconds);
        crumbs(f,seconds);
    }

    private static void piece(Fx f,int i,double s){
        // Start at the head, arms, torso and legs. The first cookie frame still has a silhouette.
        int key=301+13*i;
        double x0,y0;
        if(i<16){
            x0=(i%4-1.5)*.128; y0=1.404+.125*(i/4);
        }else if(i<32){
            x0=(i%4-1.5)*.14; y0=.80+.154*((i-16)/4);
        }else if(i<40){
            x0=(i%2==0?1:-1)*.42; y0=.73+.17*((i-32)/2);
        }else{
            x0=(i%4-1.5)*.14; y0=.124+.178*((i-40)/4);
        }
        double z0=(rand(key)-.5)*.33;
        double radius=.077+.063*rand(key+1);
        double phi=i*2.39996323+.29*(rand(key+2)-.5);
        double distance=(.95+3.52*rand(key+3))*(1-exp(-2.85*s));
        double x=x0+distance*cos(phi), z=z0+.76*distance*sin(phi);
        double up=1.05+5.85*rand(key+4)+.50*(1-y0);
        double floor=.48*radius;
        double speed=sqrt(up*up+2*G*(y0-floor));
        double first=(up+speed)/G;
        double bounce=speed*(.34+.14*rand(key+5));
        double age=s-first;
        double y=y0+s*(up-.5*G*s);
        if(age>=0){
            // Solve each contact analytically so the trajectory is the same at any frame rate.
            for(int n=0;n<3 && age>2*bounce/G;n++){
                age-=2*bounce/G;
                bounce*=.42;
            }
            y=floor+max(0,age*(bounce-.5*G*age));
        }
        double rest=smooth(first,first+.33,s);
        double spin=(rand(key+6)*.72-.36)+(s*(5+11*rand(key+7)))*(i%2==0?1:-1);
        // Ease into a fixed final orientation instead of snapping to a new face mid-bounce.
        double finish=rand(key+6)*.72-.36+(first+.33)*(5+11*rand(key+7))*(i%2==0?1:-1);
        double flat=rint(finish/PI)*PI;
        double tilt=spin+(flat-spin)*rest;
        double shrink=1-smooth(1.30+.18*rand(key+8),1.56+.21*rand(key+9),s);
        if(shrink<=0)return;
        double size=radius*shrink;
        double contact=size*(abs(sin(tilt))+.405*abs(cos(tilt)));
        f.push();
        f.move(x,max(y,contact),z);
        f.ry(phi+.36*sin(6*s+i));
        f.rx(tilt);
        f.ry(2.0*phi+min(s,first+.3)*6);
        f.scale(size);
        cookie(f);
        f.pop();
    }

    static void cookie(Fx f){
        // Alternating bevels on the dark wafers, a bright cream seam and a stamped center.
        int[] colors=f.cookieColors;
        int dark=colors==null?DARK:colors[0],light=colors==null?LIGHT:colors[1],cream=colors==null?CREAM:colors[2];
        for(int i=0;i<SIDES;i++){
            double a=X[i],b=Z[i],c=X[i+1],d=Z[i+1];
            int side=i%2==0?0x211b24:0x442d2a;
            if(colors!=null)side=i%2==0?dark:mix(dark,light,.62);
            f.face(a,-.385,b,c,-.385,d,c,-.14,d,a,-.14,b,side);
            f.face(a,-.14,b,c,-.14,d,c,.14,d,a,.14,b,i%3==0?mix(cream,0x87c4ff,.3):cream);
            f.face(a,.14,b,c,.14,d,c,.385,d,a,.385,b,side);
        }
        for(int sign=-1;sign<=1;sign+=2){
            double h=sign*.385;
            int wafer=sign>0?(colors==null?0x392529:mix(dark,light,.32)):dark;
            for(int j=1;j<=7;j+=2){
                f.face(X[0],h,Z[0],X[j],h,Z[j],X[j+1],h,Z[j+1],X[j+2],h,Z[j+2],wafer);
            }
            for(int k=0;k<4;k++){
                double a=X[k*2],b=Z[k*2],c=X[k*2+2],d=Z[k*2+2];
                f.tri(.82*a,h,b*.82,.82*c,h,.82*d,.38*(a+c),h+sign*.064,.38*(b+d),light);
            }
            double cap=h+sign*.016;
            f.face(-.31,cap,0,0,cap,-.23,.31,cap,0,0,cap,.23,colors==null?0x856155:mix(light,cream,.34));
        }
    }

    private static void crumbs(Fx f,double s){
        double flash=1-smooth(.035,.31,s);
        if(flash>0){
            // A few short, tapered cream streaks read against a bright sky or a dark arena.
            for(int i=0;i<16;i++){
                double a=Fx.TAU*i/16+rand(i+210)*.19, x=cos(a),y=sin(a);
                double r=.20+4.1*s, end=r+(.29+.64*rand(i+320))*flash;
                double w=.055*flash;
                f.tri(r*x-y*w,1.03+r*y+x*w,-.12,r*x+y*w,1.03+r*y-x*w,-.12,
                      end*x,1.03+end*y,-.17,i%3==0?0x83dbff:CREAM);
            }
        }
        if(s>=.86)return;
        for(int i=0;i<62;i++){
            int k=1320+i*5;
            double a=2.4*i,dist=(1.2+5.8*rand(k))*s;
            double y=.24+1.44*rand(k+1)+s*(rand(k+2)*6.1-9.7*s);
            double r=(.013+.038*rand(k+3))*(1-smooth(.25,.86,s));
            if(y<r)continue;
            f.push();
            f.move(dist*cos(a),y,.65*dist*sin(a));
            f.rz(a+11*s); f.rx(i-14*s);
            f.box(0,0,0,1.45*r,2.6*r,1.5*r,i%3==0?DARK:CREAM);
            f.pop();
        }
    }
}
