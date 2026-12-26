package dev.lastact;

import static dev.lastact.Fx.*;
import static dev.lastact.Fx.TAU;
import static java.lang.Math.*;

/** Slapstick finales. Each prop and its impact share the same normalized clock. */
final class Wild {
    private static final int ICE = 0xd4fffd, MINT = 0x5afada, NAVY = 0x223258;
    private static final int GOLD = 0xffb429, LEMON = 0xffef84, INK = 0x231932;
    private static final int RED = 0xfa2536, WINE = 0x980e31, MILK = 0xfff6e4;
    private static final int GUM = 0xff519d, ROSE = 0xffb7e3;

    static void draw(Fx f, int id, double t) {
        switch (id) {
            case 0 -> abduction(f, t);
            case 1 -> uppercut(f, t);
            case 2 -> mimic(f, t);
            case 3 -> gum(f, t);
            case 4 -> train(f, t);
        }
    }

    private static double out(double u) {
        return 1 - (1-u)*(1-u);
    }

    // A three-dimensional comic sparkle with a bright inset core.
    private static void glint(Fx f, double x, double y, double z, double r, int color) {
        if (r < .001) return;
        f.gem(x,y,z, r,.22*r,.21*r,color);
        f.gem(x,y,z, .23*r,1.3*r,.21*r,color);
        f.gem(x,y,z+.08*r, .31*r,.35*r,.24*r,0xffffff);
    }

    /** Open-ended faceted frustum. The two ring radii vary independently. */
    private static void skirt(Fx f, double low, double high, double a, double b, int tone, int n) {
        for (int i=0; i<n; i++) {
            double u=TAU*i/n, v=TAU*(i+1)/n;
            double x=cos(u), z=sin(u), xx=cos(v), zz=sin(v);
            int c=mix(tone,INK,.11+.11*cos(u+.4));
            f.tri(x*a,low,z*a, x*b,high,z*b, xx*a,low,zz*a,c);
            f.tri(xx*a,low,zz*a, x*b,high,z*b, xx*b,high,zz*b,c);
        }
    }

    private static void abduction(Fx f, double t) {
        double arrive = 1-smooth(.01,.235,t);
        double lock = smooth(.19,.28,t), lift = smooth(.295,.685,t);
        double recoil = sin(PI*ramp(.655,.785,t));
        double launch = ramp(.785,.995,t);
        double h = 2.94 + .08*sin(22*t) + .95*arrive - .33*recoil + 1.9*launch*launch;
        double x = -2.3*arrive*arrive + 3.9*launch*launch;
        double hullScale = (1-.88*arrive)*(1-.87*launch);
        double capture = smooth(.44,.68,t);
        if (capture < 1) {
            f.push();
            f.move(.075*sin(30*t)*lock*(1-lift), lift*(h-.29), 0);
            f.ry(14*lift);
            f.rz(.12*sin(32*t)*lock);
            f.scale(1-capture, (1-capture)*(1+.27*sin(PI*lift)), 1-capture);
            f.figure(mix(ICE,0xb1ff4b,lock));
            f.pop();
        }

        // Striped tractor field, separate moving hoops and square light motes.
        double field=lock*(1-smooth(.64,.75,t));
        if (field > 0) {
            double tip=h-.29, bottom=tip*(1-field)+.045;
            f.push();
            f.move(x,0,0);
            f.ring(0,bottom,0,.85*field,.043,MINT);
            for(int i=0;i<3;i++){
                double q=(t*3+i/3.)%1;
                f.ring(0,bottom+(tip-bottom)*q,0,(.85-.49*q)*field,.012+.013*sin(PI*q),i==1 ? ICE: MINT);
            }
            for(int i=0;i<15;i++){
                double q=(4*t+rand(i+33))%1,a=TAU*i/15+4*t,r=(.82-.5*q)*field;
                f.gem(cos(a)*r,bottom+(tip-bottom)*q,sin(a)*r,.032,.11,.032,ICE);
            }
            f.fade(.18*field);
            skirt(f,bottom,tip,.87*field,.38*field,0x38ffae,16);
            f.pop();
        }

        f.push();
        f.move(x,h,0);
        f.rz(-.49*arrive+.38*launch+.055*sin(15*t));
        f.rx(-.1);
        f.fade((1-arrive)*(1-smooth(.89,.985,t)));
        f.scale(hullScale);
        f.push();
        f.ry(15*t+10*launch);
        skirt(f,-.24,-.05,.41,1.13,NAVY,16);
        skirt(f,-.05,.025,1.13,1.13,0x7e94cb,16);
        skirt(f,.025,.24,1.13,.51,0xb3c9fa,16);
        f.cyl(0,.24,0,.53,.08,NAVY);
        f.cyl(0,-.255,0,.44,.09,0x3c578f);
        f.cyl(0,-.32,0,.325,.05,mix(MINT,0xffffff,field));
        f.ring(0,-.056,0,1.12,.025,MINT);
        for(int i=0;i<12;i++){
            double a=TAU*i/12;
            f.gem(1.14*cos(a),.008,1.14*sin(a),.085,.062,.085,(i%3==0)?0xff58ac:ICE);
        }
        f.pop();
        // Little lime pilot with twin radio antennae and a periscope seat.
        f.push();
        f.ry(.33*sin(17*t));
        f.move(0,.47+.036*sin(27*t),0);
        f.ball(0,0,0,.294,0x99fe67);
        for(int s=-1;s<=1;s+=2) {
            f.gem(.14*s,.028,.25,.094,.121,.057,INK);
            f.gem(.14*s-.022,.067,.297,.023,.026,.02,ICE);
            f.rod(.11*s,.20,0,.18*s,.34,0,.012,0x9aff7e);
            f.gem(.18*s,.36,0,.047,.05,.047,0xff548a);
        }
        f.box(0,-.099,.27,.092,.026,.02,INK);
        f.pop();
        f.pop();
        if(t>.77) {
            double q=ramp(.77,1,t);
            for(int i=0;i<13;i++) {
                double a=TAU*i/13, r=.42+.86*out(q);
                glint(f,r*cos(a)+q,2.91+r*sin(a)*.5+.3*q,.44*sin(3*a),(.16+.11*rand(77+i))*(1-q),i%2==0?MINT:ICE);
            }
        }
    }

    private static void uppercut(Fx f, double t) {
        double wind=smooth(0,.155,t);
        double shot=out(ramp(.246,.39,t));
        double retract=smooth(.44,.701,t);
        double force=shot*(1-retract);
        double shrink=smooth(.695,.86,t);
        double arc=ramp(.28,.83,t);
        if(arc<1) {
            f.push();
            f.move(1.9*arc,.94+4.61*arc-1.6*arc*arc,0);
            f.rz(-arc*11+.08*wind);
            f.scale(1-.976*arc);
            f.move(0,-.94,0);
            f.figure(mix(LEMON,MILK,ramp(.27,.3,t)));
            f.pop();
        }
        if(shrink<1) {
            f.push();
            f.move(-1.55,.04,0);
            f.scale((.2+.8*wind)*(1-shrink));
            f.box(0,.164,0,.93,.31,.84,INK);
            f.box(0,.215,0,.96,.18,.88,WINE);
            f.box(0,.338,0,.81,.10,.75,GOLD);
            for (int i=0;i<4;i++) f.box(-.32+i*.212,.22,.448,.075,.13,.033,LEMON);
            f.move(0,.33,0);
            f.rz(-.69+.09*sin(20*t)*(1-force));
            double height=.14+.09*(1-wind)+2.20*force;
            for(int i=0;i<36;i++){
                double a=TAU*i/9,b=TAU*(i+1)/9;
                f.rod(.196*cos(a),height*i/36,.196*sin(a),
                      .196*cos(b),height*(i+1)/36,.196*sin(b),.041,sin(a)>0?ICE:0x8394bd);
            }
            f.move(0,height,0);
            f.ry(.36);
            f.scale(1+.18*sin(PI*force),1-.14*sin(PI*force),1);
            f.cyl(0,.09,0,.33,.24,WINE);
            f.cyl(0,.09,0,.345,.145,MILK);
            f.box(0,.09,.351,.135,.089,.045,INK);
            f.box(0,.09,.377,.083,.038,.01,GOLD);
            // Oversize glove with cuff, thumb and three overlapping knuckles.
            f.box(0,.446,0,.734,.48,.60,WINE);
            f.ball(0,.606,0,.45,RED);
            for(int i=-1;i<=1;i++) f.ball(.236*i,.76-.025*abs(i),-.021,.235,i==1?0xe5183a:RED);
            f.ball(.34,.43,.18,.213,0xe21c3a);
            f.ball(.29,.51,.26,.172,0xff4550);
            f.gem(-.134,.755,.394,.146,.068,.045,0xff9282);
            f.pop();
        }
        double burst=ramp(.28,.615,t);
        if(burst>0 && burst<1){
            f.push();
            f.move(-.07,1.49,.42);
            f.rz(.51);
            f.scale(1,.77,1);
            double r=out(burst);
            for(int i=0;i<16;i++){
                double a=TAU*i/16, len=(i%2==0?1.64:1.10)*r;
                double width=.162*(1-burst);
                f.tri(.55*r*cos(a-width),.55*r*sin(a-width),0,
                      .55*r*cos(a+width),.55*r*sin(a+width),0,
                      len*cos(a),len*sin(a),.15,i%2==0?GOLD:LEMON);
            }
            f.pop();
        }
        if(t>.28){
            double q=ramp(.28,.87,t);
            for(int i=0;i<8;i++){
                double a=TAU*i/8+q,r=.8+1.15*out(q);
                glint(f,r*cos(a),1.64+r*.68*sin(a)+q*(1-q),.62*sin(3*a),.24*sin(PI*q),i%2==0?GOLD:MILK);
            }
            glint(f,1.88,3.95,0,.47*sin(PI*ramp(.768,1,t)),LEMON);
        }
    }

    private static void mimic(Fx f, double t) {
        double rise=out(ramp(0,.18,t));
        double bite=smooth(.394,.50,t);
        double swallow=ramp(.235,.49,t);
        double gulp=sin(PI*ramp(.5,.693,t));
        double hop=sin(PI*ramp(.629,.847,t));
        double exit=smooth(.842,.995,t);
        if(swallow<1) {
            f.push();
            f.move(0,.46*rise+.58*sin(PI*swallow),0);
            f.rz(.186*sin(32*t)*rise);
            f.ry(5*swallow);
            f.scale(1-.82*swallow*swallow,1-swallow*swallow,1-.82*swallow*swallow);
            f.figure(LEMON);
            f.pop();
        }
        if (rise < .001 || exit >= .999) return;
        f.push();
        f.move(0,.038+.4*hop,0);
        f.rz(-.23*hop+.085*sin(69*t)*gulp);
        f.ry(-.12+.44*hop);
        f.scale((.34+.66*rise)*(1-exit));
        f.scale(1+.24*gulp, rise*(1-.29*gulp+.09*hop),1+.18*gulp);
        f.box(0,.36,0,1.89,.72,1.29,INK);
        f.box(0,.352,0,1.92,.554,1.32,0x7040ac);
        for(int i=0;i<3;i++) f.box(0,.162+.191*i,.672,1.82,.153,.028,0xb360cb);
        f.box(0,.082,0,1.98,.12,1.37,GOLD);
        f.box(0,.685,0,1.99,.105,1.40,GOLD);
        f.box(0,.748,0,1.77,.069,1.19,0x4b143c);
        f.box(0,.795,.15,1.08,.063,.81,0xf04271);
        for(int s=-1;s<=1;s+=2){
            f.box(s*.812,.38,0,.144,.56,1.41,GOLD);
            for(int i=0;i<2;i++) f.gem(s*.812,.215+.3*i,.717,.052,.052,.031,LEMON);
        }
        teeth(f,1,.75,.509,bite);
        f.push();
        f.move(0,.756,-.632);
        f.rx(-(1.52+.12*sin(20*t))*(1-bite)-.215*hop);
        f.move(0,0,.632);
        f.box(0,.23,0,1.91,.41,1.32,0x7c37a5);
        f.box(0,.474,0,1.69,.136,1.1,0xac54c3);
        f.box(0,.035,0,1.99,.11,1.39,GOLD);
        f.box(0,-.028,0,1.80,.038,1.27,0x501135);
        for(int s=-1;s<=1;s+=2){
            f.box(.81*s,.243,0,.134,.459,1.39,GOLD);
            f.box(.81*s,.469,0,.131,.165,1.14,LEMON);
            // Glowering eyes inside the lid change to a satisfied squint outside.
            f.push();
            f.move(.38*s,-.062,-.243);
            f.ry(.35*s);
            f.gem(0,0,0,.25,.046,.153,LEMON);
            f.gem(0,-.045,0,.045,.024,.14,INK);
            f.pop();
            f.push();
            f.move(.415*s,.26,.686);
            f.rz(.21*s);
            f.box(0,0,0,.31,.18-.116*gulp,.054,INK);
            f.box(0,.022,0,.219,.095-.069*gulp,.072,LEMON);
            f.pop();
        }
        f.box(0,.035,.737,.283,.337,.106,GOLD);
        f.box(0,.042,.799,.082,.161,.027,INK);
        teeth(f,-1,0,.567,bite);
        f.pop();
        f.pop();
        if(t>.49){
            double q=ramp(.49,.935,t);
            for(int i=0;i<15;i++){
                double a=TAU*i/15,r=.56+out(q)*(1.42+rand(i+314)*.48);
                double x=cos(a)*r, y=.77+q*(6+rand(i+66)*3)-8.1*q*q, z=sin(a)*r;
                double size=(1-smooth(.64,1,q))*.14;
                if(y<.05 || size<=0) continue;
                if(i%3==0) glint(f,x,y,z,.24*(1-q),MILK);
                else {
                    f.push();
                    f.move(x,y,z);
                    f.rx(12*q+i*1.7);
                    f.ry(i+7*q);
                    f.cyl(0,0,0,size,size*.42,GOLD);
                    f.cyl(0,0,0,size*.63,size*.5,LEMON);
                    f.pop();
                }
            }
        }
    }

    private static void teeth(Fx f,int dir,double y,double z,double bite){
        for(int i=-3;i<=3;i++) {
            double h=(.284+.097*abs(i%2))*(1-.95*bite);
            double x=i*.241;
            f.gem(x,y+dir*.19*h,z,.122,h*.81,.111,abs(i)==3?LEMON:MILK);
        }
        for(int s=-1;s<=1;s+=2) {
            for(int i=0;i<4;i++)f.gem(.82*s,y,-.456+.23*i,.096,.243*(1-.94*bite),.111,MILK);
        }
    }

    private static void gum(Fx f,double t) {
        double inflate=out(ramp(.012,.34,t)), loft=smooth(.15,.64,t);
        double x=.21*sin(t*14)*loft, y=.93+1.28*loft;
        double r=(1.03+.068*sin(32*t)+.178*smooth(.54,.64,t))*inflate;
        if(t<.64) {
            f.push();
            f.move(x,y,0);
            f.ry(10*loft);
            f.rz(.26*sin(16*t)*inflate+loft*PI);
            f.scale(1-.3*inflate-.7*smooth(.566,.64,t));
            f.move(0,-.91,0);
            f.figure(0xffeaa3);
            f.pop();
            if (r < .001) return;
            f.push();
            f.move(x,y,0);
            f.scale(r);
            f.scale(1+.035*sin(24*t),1-.07*sin(24*t),1+.035*sin(24*t));
            // Reflective shell. Highlights sit just above the translucent film.
            f.push();
            f.rz(-.61);
            f.rx(PI/2);
            f.ring(0,0,0,1,.047,GUM);
            f.ring(0,.16,0,.985,.016,ROSE);
            f.pop();
            f.push();
            f.rz(.76);
            f.move(0,.72,.714);
            f.rx(-.745);
            f.box(-.096,0,0,.36,.107,.048,MILK);
            f.gem(.21,0,0,.082,.066,.052,MILK);
            f.pop();
            glint(f,.71,-.43,.618,.19,MILK);
            f.fade(.27);
            f.ball(0,0,0,1,GUM);
            f.pop();
            for(int i=0;i<7;i++) {
                double q=(t*2.6+rand(i+75))%1;
                double a=i*TAU/7+t,radius=1.25+.35*q;
                double s=(.09+.078*rand(i+331))*sin(PI*q)*inflate;
                double px=cos(a)*radius,pz=sin(a)*radius;
                f.ball(px,.18+2.67*q,pz,s,i%2==0?GUM:ROSE);
                f.gem(px-s*.38,.18+2.67*q+s*.39,pz+s*.74,s*.22,s*.21,s*.14,MILK);
            }
        } else {
            double q=ramp(.64,1,t);
            double cx=.21*sin(.64*14),cy=2.21;
            if(q<.33) {
                f.push();
                f.move(cx,cy,0);
                f.rx(PI/2);
                f.ring(0,0,0,1.01+q*3,.16*(1-q/.33),ROSE);
                f.pop();
            }
            for(int i=0;i<29;i++) {
                double a=i*2.4,b=1-2*(i+.5)/29,j=sqrt(1-b*b);
                double r1=.96+out(q)*(1+rand(42+i)*1.28);
                double px=cx+r1*cos(a)*j, py=cy+r1*b-2.26*q*q, pz=r1*sin(a)*j;
                double size=(.058+.128*rand(i+234))*(1-smooth(.47,1,q));
                if(size<.002)continue;
                int color=i%3==1?ROSE:i%3==2?GUM:0xff7baf;
                if(i%4==0) {
                    if(py>.1) glint(f,px,py,pz,size*1.74,0xfffbea);
                    continue;
                }
                if(py<size) {
                    f.push();
                    f.move(px,.046,pz);
                    f.scale(1.61,.3,1.61);
                    f.ball(0,0,0,size,color);
                    f.pop();
                } else {
                    f.ball(px,py,pz,size,color);
                    f.gem(px-size*.38,py+size*.41,pz+size*.79,size*.25,size*.20,size*.17,MILK);
                    if(q<.485) {
                        double tail=(1-q/.485)*.56;
                        f.rod(px,py,pz,px-tail*cos(a)*j,py-tail*b,pz-tail*sin(a)*j,size*.44,color);
                    }
                }
            }
        }
    }

    private static void train(Fx f,double t) {
        // The rails assemble from the left and disassemble behind the engine.
        f.push();
        f.ry(-.29);
        double x=9.65*(t-.41)-1.13;
        for(int i=0;i<15;i++) {
            double px=(i-7)*.343;
            double s=smooth(0,.087,t-.013*i)*(1-smooth(.59,.74,t-.014*i));
            if(s<.002)continue;
            f.box(px,.066,0,.183*s,.107,1.41*s,0xa35139);
            for(int k=-1;k<=1;k+=2)f.box(px,.141,k*.476*s,.35*s,.084,.089,0xa8b5d0);
        }
        double hit=ramp(.41,.84,t);
        if(hit<1) {
            f.push();
            f.move(3.6*hit,.94+6.9*hit-4.4*hit*hit,.17*hit);
            f.rz(-.077*sin(t*34)-hit*10);
            f.scale(1-.92*hit*hit);
            f.move(0,-.94,0);
            f.figure(LEMON);
            f.pop();
        }
        double scale=smooth(.087,.277,t)*(1-smooth(.73,.899,t));
        if(scale>.001) {
            f.push();
            f.move(x,.18,0);
            f.scale(scale);
            f.move(0,.025*sin(91*t),0);
            f.box(-.06,.492,0,2.28,.195,1.06,RED);
            f.box(-.06,.593,0,2.17,.089,.99,MILK);
            f.box(-.66,1.069,0,.879,.884,.97,WINE);
            f.box(-.66,1.16,0,.641,.48,1.006,MINT);
            f.box(-.66,1.16,0,.089,.511,1.04,RED);
            f.box(-.66,1.56,0,1.082,.136,1.14,INK);
            f.box(-.66,1.625,0,1.047,.061,1.112,GOLD);
            f.push();
            f.rz(-PI/2);
            f.cyl(-.939,.313,0,.391,1.157,NAVY);
            f.cyl(-.939,.881,0,.412,.182,INK);
            f.cyl(-.939,.977,0,.343,.044,0x684060);
            f.cyl(-.939,1.018,0,.225,.099,GOLD);
            f.cyl(-.939,1.073,0,.177,.04,0xffffb9);
            for(int j=0;j<3;j++)f.cyl(-.939,.081+.286*j,0,.402,.055,GOLD);
            f.pop();
            f.cyl(.53,1.459,0,.157,.35,INK);
            f.cyl(.53,1.659,0,.232,.116,INK);
            f.cyl(.53,1.614,0,.237,.052,RED);
            f.cyl(.016,1.353,0,.132,.166,GOLD);
            f.ball(.014,1.435,0,.128,LEMON);
            for(int j=-2;j<=2;j++){
                f.rod(1,.548,j*.22,1.31,.102,j*.236,.042,RED);
            }
            f.box(1.313,.095,0,.115,.081,1.08,WINE);
            for(int k=-1;k<=1;k+=2) {
                f.push();
                f.move(0,.27,k*.491);
                f.rx(k*PI/2);
                double phase=-x/.27;
                for(int j=0;j<3;j++){
                    double px=-.823+j*.721;
                    f.cyl(px,0,0,.27,.139,INK);
                    f.cyl(px,.074,0,.212,.029,RED);
                    f.cyl(px,.092,0,.084,.03,GOLD);
                }
                f.box(-.102+.141*cos(phase),.131,-k*.141*sin(phase),1.574,.047,.081,0xa9bdda);
                f.pop();
            }
            f.pop();
        }
        for(int i=0;i<9;i++) {
            double q=(t*2.8+i/9.)%1;
            double emitted=t-q/2.8;
            if(emitted<.193||emitted>.786)continue;
            double s=(.1+.26*q)*smooth(.19,.306,emitted)*(1-smooth(.46,1,q));
            if(s>.004)f.ball(x+.53-3.72*q,1.89+q*1.71,.092*sin(i*11),s,i%3==0?0x8d91b1:0xe5ecff);
        }
        if(hit>0 && hit<1) {
            for(int i=0;i<11;i++) {
                double a=TAU*i/11, r=1.54*out(hit);
                double y=.94+sin(a)*r+1.11*hit;
                glint(f,.1+r*cos(a)+hit*1.56,y,.62+.51*sin(a*3),(.14+.151*rand(i+124))*(1-hit),i%2==0?LEMON:MILK);
            }
        }
        f.pop();
    }
}
