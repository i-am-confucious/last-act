package dev.lastact;

import static dev.lastact.Fx.*;
import static java.lang.Math.*;

/** World-space sweets. +Y is up, +Z faces the viewer. Each event supplies its own clock. */
final class OreoFx {
    private static final int DARK=0x201823, COCOA=0x392429, TOAST=0x805044;
    private static final int CREAM=0xfff1cc, MILK=0xfffdf4, ICE=0xbbeaff, BLUE=0x669bea;
    private static final int GOLD=0xffb636, HONEY=0xffdf7a;
    private static final double[] X=new double[17], Z=new double[17];
    static {
        for(int i=0;i<=16;i++){
            X[i]=cos(Fx.TAU*i/16);
            Z[i]=sin(Fx.TAU*i/16);
        }
    }
    private OreoFx(){}

    // Extrude a ribbed wafer profile around the local Y axis. A stride of two makes a pocket-size cookie.
    private static void band(Fx f,double r,double y,double radius,double height,int a,int b,int stride){
        for(int i=0;i<16;i+=stride){
            int j=i+stride;
            f.face(X[i]*r,y,Z[i]*r,X[j]*r,y,Z[j]*r,X[j]*radius,height,Z[j]*radius,
                    X[i]*radius,height,Z[i]*radius,(i&stride)==0?a:b);
        }
    }

    private static void biscuit(Fx f){
        band(f,1,-.38,1,-.145,DARK,COCOA,2);
        band(f,1,-.145,1,.145,MILK,CREAM,2);
        band(f,1,.145,1,.38,COCOA,0x532f2c,2);
        for(int s=-1;s<=1;s+=2){
            double y=.38*s;
            for(int i=2;i<12;i+=4){
                f.face(1,y,0,X[i],y,Z[i],X[i+2],y,Z[i+2],X[i+4],y,Z[i+4],COCOA);
            }
            for(int i=0;i<16;i+=4){
                f.tri(.76*X[i],y+.01*s,.76*Z[i],.76*X[i+4],y+.01*s,.76*Z[i+4],
                        .42*X[i+2],y+.08*s,.42*Z[i+2],TOAST);
            }
            y+=.035*s;
            f.face(-.34,y,0,0,y,-.25,.34,y,0,0,y,.25,0xb57e59);
        }
    }

    // A little folded four-point star reads as a flash, even at a few pixels across.
    private static void star(Fx f,double x,double y,double z,double r,int color){
        if(r<.001)return;
        for(int i=0;i<16;i+=4){
            double a=.23*r;
            f.face(x+r*X[i],y+1.36*r*Z[i],z,x+a*X[i+2],y+a*Z[i+2],z,
                    x,y,z+a,x+a*X[(i+14)&15],y+a*Z[(i+14)&15],z,i<8?MILK:color);
        }
    }

    static void charge(Fx f,int level,double t){
        if(t<0 || t>=1 || level<1 || level>4)return;
        double rise=smooth(0,.22,t),press=smooth(.18,.30,t)-smooth(.30,.46,t);
        double out=smooth(.74,1,t),a=(level-1+rise)/4;
        double radius=.244*(.63+.37*rise+.09*press)*(1-out);
        double filling=(.075+.307*a)*(1-.43*press);
        f.push();
        f.move(0,.204+.112*rise-.043*press+.029*sin(PI*t)-.105*out,0);
        f.scale(radius);
        f.rx(.56+.16*(1-rise)+.094*sin(8*t));
        f.ry((1-rise)*.54+.09*sin(6*t));
        // The lid springs up, compresses the filling, then seats on the new charge.
        double bulge=.955+.12*press;
        band(f,.94,-filling,bulge,0,0xcde7ff,ICE,1);
        band(f,bulge,0,.94,filling,MILK,CREAM,1);
        for(int sign=-1;sign<=1;sign+=2){
            double y=sign*filling,lid=y+sign*.205;
            band(f,.94,y,1,y+sign*.032,COCOA,TOAST,1);
            band(f,1,y+sign*.032,1,lid,DARK,0x54322e,1);
            band(f,1,lid,.87,lid+sign*.057,0x764835,0x573335,1);
            double top=lid+sign*.057;
            for(int i=0;i<16;i++)
                f.tri(0,top,0,.87*X[i],top,.87*Z[i],.87*X[i+1],top,.87*Z[i+1],COCOA);
            if(sign<0)continue;
            for(int i=0;i<16;i+=2){
                f.face(.78*X[i],top+.004,.78*Z[i],.58*X[i+1],top+.058,.58*Z[i+1],
                        .78*X[i+2],top+.004,.78*Z[i+2],.84*X[i+1],top+.028,.84*Z[i+1],TOAST);
            }
            band(f,.45,top,.39,top+.061,DARK,0x714335,1);
            band(f,.39,top+.061,.29,top+.061,level==4?HONEY:0xbf8458,TOAST,1);
            f.gem(0,top+.05,0,.215,.072,.215,level==4?HONEY:ICE);
        }
        // Four inset studs are readable from the side as well as from above.
        for(int i=0;i<4;i++){
            double x=(i-1.5)*.382,z=sqrt(bulge*bulge-x*x);
            double kick=i==level-1?press:0;
            f.gem(x,0,z,.163,.157+.06*kick,.076,DARK);
            int color=level==4?GOLD:0x42caff;
            if(i==level-1)color=mix(0x755448,color,rise);
            f.gem(x,0,z+.056,.104,.104+.052*kick,.05,i<level?color:0x755448);
        }
        f.pop();
        for(int i=0;i<level;i++){
            double u=ramp(.06+i*.085,.61+i*.085,t);
            star(f,(i%2==0?-1:1)*(.227+.044*u),.34+.294*u,.06-.068*i,
                    .037*sin(PI*u),level==4?GOLD:BLUE);
        }
        if(level!=4 || t<.26)return;
        // Pressure vents through the seam in a ring of milk droplets.
        for(int i=0;i<14;i++){
            double u=ramp(.26,.77+.15*rand(i+140),t),r=(.014+.023*rand(i+60))*(1-u);
            if(r<.001)continue;
            double angle=i*Fx.TAU/14,dist=.187+.113*(1-(1-u)*(1-u));
            double y=.267+u*(1.24+.26*rand(i+21)-1.53*u);
            if(y>2*r)f.gem(cos(angle)*dist,y,sin(angle)*dist,r,r*(1.16+abs(u-.5)),r,i%4==0?HONEY:MILK);
        }
    }

    // Each quill has a raised spine, an inset stripe and a bevel that catches light as the wing folds.
    private static void feather(Fx f,double x,double y,double z,double dx,double dy,double dz,
                                double width,double bend,boolean inner){
        f.push();
        f.move(x,y,z);
        double span=hypot(dx,dy),len=hypot(span,dz);
        f.rz(atan2(dy,dx));
        f.ry(-atan2(dz,span));
        double px=0,py=0,pw=.23*width;
        for(int j=1;j<=4;j++){
            double u=j*.25,qx=u*len,qy=bend*4*u*(1-u);
            double qw=width*(j==1?.97:j==2?.91:j==3?.57:0);
            int rim=inner?0x255aa2:0x1b1221;
            int top=inner?MILK:j==4?HONEY:TOAST;
            int bottom=inner?ICE:j==4?GOLD:COCOA;
            f.face(px,py-pw,0,qx,qy-qw,0,qx,qy-.70*qw,.28*qw,px,py-.70*pw,.28*pw,rim);
            f.face(px,py-.70*pw,.28*pw,qx,qy-.70*qw,.28*qw,qx,qy,.67*qw,px,py,.67*pw,bottom);
            f.face(px,py,.67*pw,qx,qy,.67*qw,qx,qy+.67*qw,.27*qw,px,py+.67*pw,.27*pw,top);
            f.face(px,py+.67*pw,.27*pw,qx,qy+.67*qw,.27*qw,qx,qy+qw,0,px,py+pw,0,
                    inner?BLUE:j==4?MILK:CREAM);
            px=qx; py=qy; pw=qw;
        }
        f.pop();
    }

    static void totem(Fx f,double t){
        if(t<0 || t>=1)return;
        double spread=smooth(0,.22,t),leave=smooth(.69,1,t);
        double beat=sin((t-.12)*PI*4.8)*(1-.56*t);
        f.push();
        f.fade(1-smooth(.78,1,t));
        for(int s=-1;s<=1;s+=2){
            f.push();
            f.scale(s,1,1);
            f.move(.14,1.19+.055*beat,-.26);
            f.ry(1.18*(1-spread)+.21*beat+.92*leave);
            f.scale((.35+.65*spread)*(1-.51*leave),(.4+.6*spread)*(1-.42*leave),1);
            // The leading edges lift first. The tips stay behind as the stroke reverses.
            for(int i=0;i<7;i++){
                double u=i/6.,x=.48-.44*u,y=.39-.47*u;
                double wave=sin(PI*(4.8*(t-.14)-.34*u))*(1-.47*t);
                double endX=1.46-.825*u*u+.044*wave;
                double endY=1.015-1.73*u+.147*wave;
                feather(f,x,y,-.045*u,endX-x,endY-y,-.14+.24*wave,.171-.031*u,-.154+.245*u,false);
            }
            for(int i=0;i<6;i++){
                double u=i*.2,x=.13-.096*u,y=.19-.21*u;
                double endX=.98-.54*u*u,endY=.85-1.29*u+.084*beat;
                feather(f,x,y,.115,endX-x,endY-y,.025-.095*u,.152-.05*u,-.096+.147*u,true);
            }
            // Gold piping links the shoulder clasp to the raised, feathered leading edge.
            f.rod(.066,.02,.19,.426,.53,.19,.043,GOLD);
            f.rod(.426,.53,.19,.909,.761+.058*beat,.16,.036,HONEY);
            f.push();
            f.move(.361,.267,.235);
            f.rx(1.23); f.ry(.4*beat);
            f.scale(.182);
            biscuit(f);
            f.gem(0,.446,0,.32,.178,.48,HONEY);
            f.pop();
            f.pop();
        }
        f.push();
        f.move(0,2.114+.073*spread+.043*beat+.09*leave,0);
        f.rx(.32+.095*sin(t*Fx.TAU));
        f.ry(t*3.8);
        f.scale((.34+.66*spread)*(1-.48*leave));
        // A hollow sandwich halo, its cream seam brighter than the wafers.
        f.ring(0,-.055,0,.359,.059,DARK);
        f.ring(0,0,0,.362,.058,MILK);
        f.ring(0,.055,0,.359,.059,0x583739);
        for(int i=0;i<16;i+=2)
            f.gem(.362*X[i],.091,.362*Z[i],.031,.041,.031,i%4==0?HONEY:CREAM);
        f.pop();
        for(int i=0;i<24;i++){
            double u=ramp(.012*(i%9),.58+.37*rand(740+i),t);
            double x=(i%2==0?1:-1)*(.43+(.71+.47*rand(365+i))*sqrt(u));
            double y=.79+.86*rand(250+i)+u*(1.73-.98*u);
            double r=(.032+.054*rand(130+i))*sin(PI*u);
            star(f,x,y,.29*sin(i*2.4+5*u),r,i%3==0?BLUE:GOLD);
        }
        star(f,0,2.453,0,.095*sin(PI*smooth(.04,.88,t)),GOLD);
        f.pop();
    }

    // The moving head and receding tail of a milk jet follow the same parabola.
    private static void jet(Fx f,int side,int i,double t){
        double head=min(1,t*1.78),tail=max(0,t*1.78-.58);
        if(head<=tail)return;
        double reach=1.15+.48*i,height=1.48-.34*i;
        double px=0,py=0,pz=0,pw=0,pa=0,pb=0;
        for(int n=0;n<=10;n++){
            double u=tail+(head-tail)*n/10;
            double x=side*(.702+reach*u),y=.114+4*height*u*(1-u);
            double z=(i-1)*(.14+.49*u)+.15*sin(u*4+i);
            double w=.098*(1-.17*i)*sin(PI*n/10)*(.74+.26*sin(18*u));
            double slope=4*height*(1-2*u),normal=w/hypot(reach,slope);
            double a=-side*slope*normal,b=reach*normal;
            if(n>0){
                f.face(px-pa,py-pb,pz,x-a,y-b,z,x,y,z+w,px,py,pz+pw,i==1?BLUE:ICE);
                f.face(px,py,pz+pw,x,y,z+w,x+a,y+b,z,px+pa,py+pb,pz,MILK);
                f.face(px+pa,py+pb,pz,x+a,y+b,z,x-a,y-b,z,px-pa,py-pb,pz,CREAM);
            }
            px=x; py=y; pz=z; pw=w; pa=a; pb=b;
        }
        double r=.069*(1-smooth(.41,.57,t));
        if(r>0)f.gem(px,py,pz,r,r*1.4,r,MILK);
    }

    // One scalloped milk crown at launch, another where the streams hit the ground.
    private static void splash(Fx f,int s,double x,double u,double height){
        if(u<0 || u>=1)return;
        double radius=.17+.28*(1-(1-u)*(1-u)),base=.067+.34*u;
        double lift=height*4*u*(1-u)*(1-.52*u);
        f.push();
        f.move(s*x,.028,.08);
        f.ry(s*(.31+.54*u));
        double prev=0;
        for(int i=0;i<=16;i++){
            double crest=lift*(i%2==0?.58+.49*rand((i&15)+900):.13+.12*rand(i+970));
            double a=X[i]*radius,b=Z[i]*radius;
            if(i>0){
                double c=X[i-1]*radius,d=Z[i-1]*radius;
                f.face(X[i-1]*base,0,Z[i-1]*base,X[i]*base,0,Z[i]*base,
                        .93*a,.65*crest,.93*b,.93*c,.65*prev,.93*d,i%3==0?ICE:0x89caff);
                f.face(.93*c,.65*prev,.93*d,.93*a,.65*crest,.93*b,
                        a,crest,b,c,prev,d,i%2==0?MILK:0xe3f6ff);
                if(i%2==0){
                    double r=.053*(1-u)*smooth(0,.12,u);
                    if(r>0)f.gem(a,crest,b,r,r*1.67,r,MILK);
                }
            }
            prev=crest;
        }
        f.pop();
    }

    static void finale(Fx f,double t){
        if(t<0 || t>=1)return;
        f.push();
        f.fade(1-smooth(.83,1,t));
        for(int s=-1;s<=1;s+=2){
            splash(f,s,1.055,t/.56,.66);
            splash(f,s,2.06,(t-.54)/.46,.47);
            for(int i=0;i<3;i++)jet(f,s,i,t+.017*s-.038*i);
            for(int i=0;i<5;i++){
                int seed=721+31*i+s;
                if(t<.024*i)continue;
                double u=ramp(.024*i,.74+.19*rand(seed),t);
                double r=(.128+.094*rand(seed+1))*(1-smooth(.76,1,u));
                if(r<.002)continue;
                double x=s*(.803+(.73+1.54*rand(seed+2))*u);
                double y=.247+(.96+1.53*rand(seed+3))*4*u*(1-u);
                double z=(i-2)*.22+.58*(rand(seed+4)-.5)*u;
                f.push(); f.move(x,y,z);
                f.ry((i+u)*1.83); f.rx(s*(.4+i+u*(6+7*rand(seed+5))));
                f.scale(r);
                biscuit(f);
                f.pop();
                star(f,x+s*r,y+r,z+.06,r*.58*(1-smooth(.13,.57,u)),GOLD);
            }
            for(int i=0;i<18;i++){
                int seed=847+23*i+s;
                if(t<.16*rand(seed))continue;
                double u=ramp(.16*rand(seed),.54+.32*rand(seed+1),t);
                double r=(.018+.046*rand(seed+2))*(1-u);
                if(r<.001)continue;
                double x=s*(.66+(1.1+1.47*rand(seed+3))*u);
                double y=.16+4*u*(1-u)*(.65+1.27*rand(seed+4));
                double z=(rand(seed+5)-.5)*(.28+1.82*u);
                f.push(); f.move(x,y,z);
                f.rz(-s*atan2(1.1,3.9*(1-2*u)));
                f.gem(0,0,0,r,r*(1.37+abs(1-2*u)),r,i%5==0?CREAM:MILK);
                f.pop();
            }
        }
        f.pop();
    }

    static void trail(Fx f,double t,int seed){
        if(t<0 || t>=1)return;
        int k=seed*37;
        double angle=Fx.TAU*rand(k),c=cos(angle),s=sin(angle);
        double u=min(t/.61,1),bounce=ramp(.61,.85,t);
        double hop=(.115+.119*rand(k+1))*4*u*(1-u)+.04*4*bounce*(1-bounce);
        double turns=2+rand(k+2),direction=seed%2==0?1:-1;
        double spin=direction*PI*(turns+3*t);
        double rest=direction*PI*rint(turns+3*.85);
        spin+=(rest-spin)*smooth(.61,.85,t);
        double size=(.047+.027*rand(k+3))*(1-smooth(.72,1,t));
        double contact=size*(abs(sin(spin))+.42*abs(cos(spin)));
        f.push();
        f.move(.22*c*t,.012+contact+hop,.22*s*t);
        f.ry(angle); f.rx(spin); f.ry(4*t);
        f.scale(size);
        biscuit(f);
        f.pop();
        for(int i=0;i<5;i++){
            double age=ramp(0,.47+.32*rand(k+i+7),t);
            if(age>=1)continue;
            double a=angle+i*2.4,dist=(.18+.15*rand(k+i+13))*age;
            double r=(.009+.014*rand(k+i+19))*(1-age);
            f.push();
            f.move(dist*cos(a),.036+(.074+.09*rand(k+i+25))*4*age*(1-age),dist*sin(a));
            f.rz(a+age*9); f.rx(11*age);
            f.box(0,0,0,1.21*r,2*r,1.7*r,i%2==0?CREAM:COCOA);
            f.pop();
        }
    }
}
