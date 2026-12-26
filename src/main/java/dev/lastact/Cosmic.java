package dev.lastact;

import static java.lang.Math.*;
import static dev.lastact.Fx.*;
import static dev.lastact.Fx.TAU;

/** All coordinates are local to the impact. Timelines are fractions of one act. */
final class Cosmic {
    private static final int WHITE = 0xfffdf4;
    private static final int[] PRISM = {
        0xff4478, 0xff873e, 0xffde45, 0x62ffad,
        0x2cdffd, 0x477aff, 0xad56ff, 0xff64e8
    };

    static void draw(Fx f, int id, double t) {
        switch (id) {
            case 5 -> horizon(f, t);
            case 6 -> judgement(f, t);
            case 7 -> rift(f, t);
            case 8 -> prism(f, t);
            case 9 -> leviathan(f, t);
        }
    }

    // Thin, tapered stars keep the brightest accents legible in daylight.
    private static void glint(Fx f, double x, double y, double z, double r, int c) {
        if (r < .003) return;
        for (int i = -1; i <= 1; i += 2) {
            f.tri(x-r*.13,y,z, x+r*.13,y,z, x,y+i*r,z,c);
            f.tri(x,y-r*.13,z, x,y+r*.13,z, x+i*r*.72,y,z,c);
        }
    }

    // An annular band in the XY plane. Rotation of the parent controls its tilt.
    private static void band(Fx f, double radius, double width, int c) {
        double in = max(0, radius-width);
        for (int i=0; i<32; ++i) {
            double a=i*TAU/32, b=(i+1)*TAU/32;
            double u=cos(a), v=sin(a), x=cos(b), y=sin(b);
            f.tri(in*u,in*v,0, radius*u,radius*v,0, radius*x,radius*y,0,c);
            if (in>0) f.tri(in*u,in*v,0, in*x,in*y,0, radius*x,radius*y,0,c);
        }
    }

    private static void horizon(Fx f, double t) {
        double pull=smooth(.13,.60,t), draw=smooth(0,.21,t), end=smooth(.65,.745,t);
        double y=2.05+.31*draw-.48*end;
        if (t<.59) {
            // First stretch the upper body toward the lens, then pull the feet in.
            double feet=y*smooth(.245,.59,t);
            double w=(1-pull)*(1-.45*sin(PI*pull));
            f.push();
            f.move(0,feet,0);
            f.ry(8*pull*pull);
            f.scale(w, (1+.63*smooth(.195,.39,t))*(1-smooth(.245,.59,t)), w);
            f.figure(mix(0xc9faff,0xff5a82,pull));
            f.pop();
        }
        if (t<.745) {
            f.push();
            f.move(0,y,0);
            f.scale((.014+.986*draw)*(1-end)*(1+.033*sin(52*t)));
            f.rz(.19+.21*sin(6*t));
            // Lensed corona behind a black core, with two counterwound hot streams.
            f.push(); f.move(0,0,-.08);
            band(f,.76,.06,0xff6847);
            band(f,.705,.705,0xffdb8b);
            band(f,.84,.014,0xeca1ff);
            f.pop();
            f.ball(0,0,0,.685,0x070018);
            f.push(); f.move(0,0,.545);
            band(f,.544,.544,0x070018);
            f.pop();
            f.push();
            f.rx(.20+.10*sin(13*t));
            for (int j=0;j<3;j++) {
                for (int i=0;i<26;i++) {
                    double a=TAU*i/26+(.96-.22*j)*15*t, b=a+TAU/26;
                    double r=.70+j*.29+.125*sin(a+4*t), R=.70+j*.29+.125*sin(b+4*t);
                    double width=(.24-.055*j)*(.77+.21*sin(3*a+5*t));
                    int col=mix(j==0?0xff7034:0x8e33f7,j==2?0xff8b65:0xfff9b6,.5+.5*cos(a*2+j+.5));
                    f.tri(r*cos(a),0,r*sin(a), R*cos(b),0,R*sin(b), (R+width)*cos(b),0,(R+width)*sin(b),col);
                    f.tri(r*cos(a),0,r*sin(a), (r+width)*cos(a),0,(r+width)*sin(a), (R+width)*cos(b),0,(R+width)*sin(b),col);
                }
            }
            for (int i=0;i<23;i++) {
                double u=(rand(770+i)+1.7*t)%1;
                double r=2.37-1.76*u, a=13*t+19*i+u*u*3;
                double b=a-.17, h=(rand(i*7+94)-.5)*(1-u)*2.4;
                int col=i%2==0?0xffce84:0xb19fff;
                f.rod(r*cos(a),h,r*sin(a), (r+.06)*cos(b),h*1.07,(r+.06)*sin(b),.018*sin(u*PI),col);
            }
            f.pop();
            f.pop();
        }
        if (t>.705) {
            double p=ramp(.705,1,t), burst=1-pow(1-p,4);
            f.push(); f.move(0,1.87,.05); f.rz(-.25);
            glint(f,0,0,0,2.8*sin(PI*burst),WHITE);
            band(f,2.4*burst,.065*(1-p),0xffc26e);
            for (int i=0;i<22;i++) {
                double a=TAU*i/22, r=(.68+1.4*rand(i+197))*burst;
                double h=(.62+rand(i+33))*(1-p);
                f.push(); f.rz(a); f.move(0,r,.25*cos(i));
                f.gem(0,0,0,.055*h,.41*h,.06*h,i%2==0?0xff753c:0xc598ff);
                f.pop();
            }
            f.pop();
        }
    }

    private static void judgement(Fx f, double t) {
        double unfurl=smooth(0,.27,t), close=smooth(.71,.99,t);
        double strike=smooth(.412,.46,t), burn=smooth(.44,.59,t);
        double span=unfurl*(1-close), eyeY=2.66+.23*unfurl+.27*close;
        if (t<.59) {
            f.push();
            f.move(0,.32*unfurl+burn,0); f.ry(.35*unfurl);
            f.scale(1-burn); f.figure(mix(0xffdb79,WHITE,strike)); f.pop();
        }
        if (span>0) {
            f.push(); f.move(0,eyeY,-.15);
            f.scale(span);
            for (int side=-1;side<=1;side+=2) {
                for (int j=-1;j<=1;j++) {
                    f.push();
                    f.scale(side,1,1); f.move(.42,0,-.22-.13*abs(j));
                    f.rz(j*(.62+.14*strike)+.1*sin(11*t+j)+.6*(1-unfurl));
                    f.ry(.12*sin(9*t+j)-.11);
                    f.scale(j==0?1.06:.89);
                    // Layer the pinions in fans so the tip of each casts a gold edge.
                    for (int i=0;i<7;i++) {
                        double v=i/6.0, x=1.86-.26*v-.48*v*v;
                        double y=.46-.87*v+.085*sin(10*t+2*v+j), z=.05*v;
                        double u=.43-.14*v, h=.18-.43*v;
                        f.tri(0,0,z, u,h+.17,z, x,y,z,0xfec458);
                        f.tri(0,0,z, u,h-.17,z, x,y,z,i%2==0?0xffeac0:0xffcf74);
                        f.tri(.09,-.02,z+.01, u,h+.12,z+.01, x,y,z+.01,WHITE);
                        f.tri(.09,-.02,z+.01, u,h-.09,z+.01, x,y,z+.01,0xfff7e1);
                    }
                    f.pop();
                }
            }
            f.push(); f.rz(t*2);
            band(f,.925,.035,0xffd044);
            band(f,1.012,.012,WHITE);
            for (int i=0;i<12;i++) {
                f.rz(TAU/12);
                f.gem(0,.93,0,.055,i%3==0?.25:.116,.05,0xffe589);
            }
            f.pop();
            f.move(0,0,.19);
            double lid=.038+.962*smooth(.10,.35,t)*(1-smooth(.69,.87,t));
            f.scale(1,lid,1);
            for (int side=-1;side<=1;side+=2) {
                for (int i=0;i<14;i++) {
                    double a=i/7.0-1,b=(i+1)/7.0-1;
                    double va=side*.493*(1-a*a), vb=side*.493*(1-b*b);
                    f.tri(0,0,0, .914*a,va,0, .914*b,vb,0,0x341947);
                    f.tri(0,0,.018, .812*a,va*.834,.018, .812*b,vb*.834,.018,0xfffbe3);
                }
            }
            f.move(.18*sin(19*t)*(1-smooth(.22,.37,t)),0,.065);
            band(f,.373,.373,0xffac17);
            f.move(0,0,.015);
            band(f,.288,.06,0xffef85);
            f.gem(0,0,.019,.141,.34,.077,0x291238);
            glint(f,-.115,.125,.114,.142,WHITE);
            f.pop();
        }
        if (t>.41 && t<.74) {
            double w=strike*(1-smooth(.53,.74,t));
            double height=(eyeY-.29)*strike;
            f.box(0,eyeY-.29-height*.5,.31,.35*w,height,.29*w,WHITE);
            for (int i=0;i<9;i++) {
                double a=TAU*i/9+t*12, r=(i%2==0?.67:.42)*w;
                f.gem(r*cos(a),eyeY-.33-height*.5,r*sin(a),.052*w,height*.56,.052*w,0xffc532);
            }
            glint(f,0,.11,.49,w*1.56,WHITE);
        }
        double dais=unfurl*(1-smooth(.53,.92,t));
        if (dais>0) {
            f.push(); f.move(0,.066,0); f.ry(-3*t); f.rx(PI/2);
            band(f,1.15*dais,.045*dais,0xffe059);
            for (int i=0;i<8;i++) {
                f.rz(TAU/8);
                f.tri(-.165*dais,.965*dais,0, 0,1.47*dais,0, .165*dais,.965*dais,0,WHITE);
            }
            f.pop();
        }
        if (t>.45) {
            double u=ramp(.45,1,t);
            for (int i=0;i<27;i++) {
                double a=TAU*i/27+t, r=(.39+rand(712+i))*sqrt(u);
                glint(f,r*cos(a),.11+u*(1.28+2.57*rand(987+i)),r*sin(a),(.04+.16*rand(i+145))*(1-u),0xffed82);
            }
        }
    }

    private static void rift(Fx f, double t) {
        double cut=smooth(.245,.46,t), split=smooth(.25,.67,t);
        double swallow=smooth(.60,.81,t), open=cut*(1-smooth(.675,.812,t));
        if (open>.0001) {
            f.push(); f.move(0,1.51,-.03);
            f.scale(open,.45+.55*cut,1);
            // The aperture is pointed at both ends. Stars are placed inside its boundary.
            for (int side=-1;side<=1;side+=2) {
                for (int i=0;i<14;i++) {
                    double a=i/7.0-1, b=(i+1)/7.0-1;
                    double x=side*(1-a*a)*(.8+.14*rand(72+i));
                    double X=side*(1-b*b)*(.8+.14*rand(73+i));
                    f.tri(0,0,-.05, x,1.59*a,-.05, X,1.59*b,-.05,i%2==0?0x150e38:0x211045);
                    f.rod(x,1.59*a,0, X,1.59*b,0,.022,side>0?0xff5996:0x50ebff);
                    f.tri(x,1.59*a,.01, X,1.59*b,.01, X*1.19,1.59*b+.12,.01,side>0?0xffb8d4:0xd5fdff);
                }
            }
            for (int i=0;i<42;i++) {
                double v=2*rand(812+i)-1, x=1.44*(rand(951+i)-.5)*(1-v*v);
                glint(f,x,1.5*v,.012,.016+.041*abs(sin(i+8*t)),0xbebcff);
            }
            f.rz(.66); f.scale(.6,1,1);
            for (int k=0;k<3;k++) {
                double rot=k*TAU/3+9*t;
                for (int i=0;i<19;i++) {
                    double r=i/21.0, R=(i+1)/21.0, a=rot+r*5, b=rot+R*5;
                    double d=.15*(1-r)+.018;
                    int color=mix(0xffefd5, k==0?0x8434ff:k==1?0x3acdfb:0xff4289,r);
                    f.tri(r*cos(a),r*sin(a),.04, R*cos(b),R*sin(b),.04, (r+d)*cos(a),(r+d)*sin(a),.04,color);
                    f.tri(R*cos(b),R*sin(b),.04, (R+d)*cos(b),(R+d)*sin(b),.04, (r+d)*cos(a),(r+d)*sin(a),.04,color);
                }
            }
            glint(f,0,0,.065,.37,WHITE);
            f.pop();
        }
        if (t<.81) {
            for (int side=-1;side<=1;side+=2) {
                f.push();
                f.move(side*(.94*cut+.43*split)*(1-swallow),.93+.44*split+.29*side*cut,.19*side*split);
                f.rz(-side*(.34*split+1.35*swallow)); f.ry(side*(.31*split+2*swallow));
                f.scale(1-swallow); f.move(0,-.93,0);
                f.half(side, mix(0xe4e3ff,side<0?0x6ae7ff:0xff6794,cut)); f.pop();
            }
        }
        if (t<.364) {
            double swing=smooth(.13,.37,t), scale=smooth(.0,.105,t)*(1-smooth(.297,.364,t));
            f.push();
            f.move(0,2.82,.68); f.scale(scale);
            f.rz(PI+(swing-.5)*2.89);
            // A curved silver blade, cutting edge and a fan of motion behind it.
            f.push(); f.fade(.57);
            for (int i=0;i<11;i++) {
                double a=i*.105, b=a+.105, r=2.75;
                int c=mix(0xdbfaff,0x714be7,i/11.0);
                f.tri(0,.28,-.079, -r*sin(a),r*cos(a),-.079, -r*sin(b),r*cos(b),-.079,c);
                f.rod(-r*sin(a),r*cos(a),-.06, -r*sin(b),r*cos(b),-.06,.019,0xfff7fe);
            }
            f.pop();
            for (int i=0;i<10;i++) {
                double u=i*.1, v=u+.1;
                double x=.064-.197*u*u, X=.064-.197*v*v;
                f.rod(x,2.63*u,0,X,2.63*v,0,.073,0x7584af);
                f.rod(x-.061,2.63*u,.045,X-.061,2.63*v,.045,.038,WHITE);
            }
            f.tri(-.213,2.575,.06, -.059,2.575,.06, -.227,2.914,.06,0xd7f9ff);
            f.box(.066,-.38,0,.163,.76,.165,0x311d44);
            for (int i=0;i<5;i++) f.gem(.066,-.121-.13*i,.075,.076,.065,.034,0xf34060);
            f.box(.066,-.77,0,.2,.088,.21,0xffc151);
            f.box(.066,0,0,.61,.094,.38,0xffc151);
            f.gem(.066,0,.18,.162,.126,.055,0xff4563);
            f.pop();
        }
        if (t>.23 && t<.37) glint(f,0,1.45,.84,1.73*sin(PI*ramp(.23,.37,t)),WHITE);
        if (t>.78) {
            double p=ramp(.78,1,t);
            f.push(); f.move(0,1.53,.1); f.scale(1-p,1,.6);
            glint(f,0,0,0,2.01*sin(PI*sqrt(p)),WHITE); f.pop();
            for (int i=0;i<21;i++) {
                double a=TAU*i/21, r=(1.2+rand(19+i))*sqrt(p);
                glint(f,r*cos(a),1.5+r*sin(a)*.72,.3*cos(21*i),.14*(1-p),i%2==0?0xff8cb3:0x9eecff);
            }
        }
    }

    // A pointed, asymmetric faceted crystal with a ridge near its upper end.
    private static void lance(Fx f, double length, double radius, int color) {
        for (int i=0;i<5;i++) {
            double a=TAU*i/5,b=TAU*(i+1)/5;
            double x=radius*cos(a), z=radius*sin(a), X=radius*cos(b), Z=radius*sin(b);
            double y=.61*length;
            int base=mix(color,0x140b42,.16+.14*sin(a+.33));
            f.tri(0,0,0, x,y,z, X,y,Z,base);
            f.tri(-.25*radius,length,0, x,y,z, X,y,Z,mix(color,WHITE,.46+.24*sin(b)));
        }
    }

    private static void prism(Fx f, double t) {
        double grow=smooth(.025,.29,t), crush=smooth(.407,.552,t);
        if (t<.552) {
            f.push();
            f.move(0,.97+.29*grow,0); f.scale(1-crush);
            f.ry(.59*grow+3*crush);
            f.push(); f.move(0,-.97,0);
            f.figure(mix(0xa6dfff,WHITE,grow)); f.pop();
            for (int i=0;i<8;i++) {
                int col=PRISM[i];
                double a=TAU*i/8+t*1.57, v=smooth(.03+.077*rand(i+59),.31,t);
                if (v<.002) continue;
                double r=.82+.085*sin(t*18);
                f.push();
                f.ry(a); f.move(r,-.92-.29*grow,0);
                f.rz(-.36+.58*grow+.3*crush); f.ry(4*t);
                double h=v*(2.67+.35*(i%2)-1.62*max(0,-sin(a+.59*grow)));
                lance(f,h,.238*v,col);
                glint(f,0,h,0,.155*abs(sin(23*t+i)),WHITE);
                f.pop();
                f.push(); f.ry(a+PI/8); f.move(.99,-.91-.29*grow,0);
                f.rz(-.74-.12*sin(i)); f.ry(3*t); lance(f,v*.88,.18*v,col);
                f.pop();
            }
            f.pop();
            if (t>.072) {
                f.push(); f.move(0,.068,0); f.rx(PI/2); f.rz(3*t);
                double scale=grow*(1-crush); f.scale(scale);
                band(f,1.48,.023,0xd8f8ff);
                for (int i=0;i<8;i++) {
                    double a=TAU*i/8, b=a+3*TAU/8;
                    f.rod(1.46*cos(a),1.46*sin(a),0,1.46*cos(b),1.46*sin(b),0,.019,PRISM[i]);
                }
                f.pop();
            }
        }
        if (t>.525) {
            double p=ramp(.525,1,t), boom=1-pow(1-p,3), shrink=1-smooth(.66,1,t);
            f.push(); f.move(0,1.26,0);
            glint(f,0,0,.17,1.62*sin(PI*boom),WHITE);
            f.push(); f.rz(-.37); f.rx(1.17);
            band(f,2.49*boom,.083*(1-p),0xe7fcff);
            f.pop();
            for (int i=0;i<42;i++) {
                double a=TAU*i*.381966, v=rand(i+71)*2-1, speed=.92+rand(i+113)*1.51;
                double r=boom*speed*sqrt(1-v*v), y=.46*boom+v*speed*boom-1.44*p*p;
                double s=(.19+.6*rand(63+i))*shrink;
                f.push(); f.move(r*cos(a),y,.83*r*sin(a));
                f.ry(-a); f.rz(-1.57+asin(v)+p*(rand(359+i)-.5)*11);
                f.ry(p*9); f.move(0,-s*.47,0);
                lance(f,s,s*.22,PRISM[i%8]); f.pop();
                glint(f,r*cos(a),y,.83*r*sin(a),s*.23*abs(cos(19*p+i)),WHITE);
            }
            f.pop();
        }
    }

    private static final int SEA=0x138dba, FOAM=0xb5faff, NAVY=0x08244c, FIN=0xff7254;
    // Arc-length parameterization keeps every scale attached as the head turns.
    private static double angle(double s) { return PI*clamp((s-1.754)/(.89*PI)); }
    private static double sx(double s) { return .89*(1-cos(angle(s))); }
    private static double sy(double s) {
        return min(s,1.754)+.89*sin(angle(s))-max(0,s-1.754-.89*PI);
    }
    private static double girth(double d) { return .55*(1-.91*pow(clamp(d/4.45),1.52)); }

    private static void scales(Fx f, double s) {
        for (int i=0;i<16;i++) {
            double d=i*.278, u=s-d, v=u-.278, r=girth(d), R=girth(d+.278);
            double x=sx(u), y=sy(u), X=sx(v), Y=sy(v);
            if (y<-.56 && Y<-.56) continue;
            double cs=cos(angle(u)), sn=sin(angle(u)), C=cos(angle(v)), S=sin(angle(v));
            for (int j=0;j<8;j++) {
                double a=TAU*j/8, b=a+TAU/8;
                double h=cos(a), H=cos(b), k=sin(a), K=sin(b);
                int col=j==0||j==7?0xffc76b:j==1||j==6?0x46e5d7:j==2||j==5?SEA:NAVY;
                f.tri(x+r*h*cs,y-r*h*sn,r*k, x+r*H*cs,y-r*H*sn,r*K,
                    X+R*h*C,Y-R*h*S,R*k,col);
                f.tri(X+R*H*C,Y-R*H*S,R*K, x+r*H*cs,y-r*H*sn,r*K,
                    X+R*h*C,Y-R*h*S,R*k,mix(col,NAVY,i%2==0?.16:.34));
            }
            f.push(); f.move(x,y,0); f.rz(-angle(u));
            f.tri(-r*.93,.12,0, -r*.88,-.26,0, -r*1.78,-.31,0,i%2==0?FIN:0xffb158);
            f.pop();
        }
        double e=s-4.448;
        if (sy(e)>-.42) {
            f.push(); f.move(sx(e),sy(e),0); f.rz(-angle(e));
            for (int i=-1;i<=1;i+=2) {
                f.tri(0,.28,0,0,-.22,0,i*.66,-.49,0,FIN);
                f.tri(0,.28,0,i*.46,-.135,0,i*.66,-.49,0,0xffbf61);
            }
            f.pop();
        }
    }

    private static void jaws(Fx f, double gape) {
        f.ball(0,0,0,.624,NAVY);
        f.ball(0,.22,0,.505,0x841946);
        for (int side=-1;side<=1;side+=2) {
            f.push(); f.scale(side,1,1);
            f.tri(.29,.16,.28,1.03,-.53,.23,.49,-.48,.16,FIN);
            f.tri(.29,.16,.28,.93,-.21,.17,1.03,-.53,.23,0xffb237);
            f.gem(.343,.04,.483,.25,.216,.108,0xffbc24);
            f.gem(.31,.048,.577,.054,.153,.035,NAVY);
            glint(f,.346,.11,.617,.047,WHITE);
            f.rod(.106,.284,.503,.589,.142,.51,.077,0x21cac8);
            f.rz(-gape);
            f.box(.276,.69,0,.473,.924,.759,SEA);
            f.box(.131,.725,0,.229,.878,.793,0x9f184f);
            f.box(.061,.716,.39,.087,.892,.078,0xffd36d);
            f.box(.225,1.173,0,.386,.216,.719,0x20dfc8);
            f.box(.206,1.21,.368,.126,.074,.036,0x102951);
            for (int i=0;i<4;i++) {
                f.gem(.02,.402+.216*i+.047*side,.356,i==3?.287:.185,.088,.069,WHITE);
            }
            // Swept golden whiskers, outside the silhouette of the jaws.
            f.rod(.362,1.151,.31,.695,.875,.459,.029,0xffd757);
            f.rod(.695,.875,.459,.89,.26,.419,.021,0xffbe57);
            f.pop();
        }
    }

    private static void splash(Fx f,double x,double p) {
        if (p<=0||p>=1) return;
        double r=sqrt(p);
        f.push(); f.move(x,.084,0); f.rx(PI/2);
        band(f,1.88*r,.107*(1-p),FOAM);
        band(f,1.73*r,.205*(1-p),SEA);
        f.pop();
        for (int i=0;i<21;i++) {
            double a=TAU*i/21, ca=cos(a), sa=sin(a);
            double h=(.47+rand(i*79+18)*1.23)*sin(PI*pow(p,.64));
            double radius=(.92+.82*rand(142+i))*r, w=.087*(1-p);
            double X=x+radius*ca, Z=radius*sa;
            f.tri(x+radius*.53*ca-.15*sa,.07,radius*.53*sa+.15*ca,
                  x+radius*.53*ca+.15*sa,.07,radius*.53*sa-.15*ca, X,h*.84,Z,i%2==0?SEA:0x4fe3ec);
            f.gem(X,h,Z,w,w*1.86,w,FOAM);
        }
    }

    private static void leviathan(Fx f,double t) {
        double d=max(0,t-.49);
        double s=(t-.15)*8.1-1+21*d*d;
        double bite=smooth(.391,.437,t), leap=smooth(.116,.357,t);
        if (t<.437) {
            f.push(); f.move(0,.93+leap*1.23+.16*bite,.042);
            f.rz(.28*sin(leap*PI)); f.scale(1-.46*leap-.54*bite);
            f.move(0,-.93,0); f.figure(FOAM); f.pop();
        }
        if (t>.10) {
            scales(f,s);
            if (sy(s)>-1.32) {
                f.push(); f.move(sx(s),sy(s),0); f.rz(-angle(s));
                jaws(f,.86*(1-bite)+.038); f.pop();
            }
        }
        splash(f,0,ramp(0,.39,t));
        splash(f,0,ramp(.18,.63,t));
        splash(f,1.78,ramp(.745,1,t));
        if (t>.41 && t<.55) {
            double p=ramp(.41,.55,t);
            for (int i=0;i<12;i++) {
                double a=TAU*i/12, r=.53+sqrt(p);
                glint(f,r*cos(a),2.32+r*sin(a),.38,.224*(1-p),i%2==0?0xffc16a:FOAM);
            }
        }
    }
}
