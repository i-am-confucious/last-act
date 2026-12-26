package dev.lastact;

import static java.lang.Math.*;
import static dev.lastact.Fx.*;
import static dev.lastact.Fx.TAU;

/** Independent local-space timelines. All particle trajectories are deterministic. */
final class Mythic {
    static void draw(Fx f,int id,double t) {
        switch (id) {
            case 20 -> rewind(f,t);
            case 21 -> phoenix(f,t);
            case 22 -> saturn(f,t);
            case 23 -> rabbit(f,t);
            case 24 -> royal(f,t);
        }
    }
    private static final int LIGHT=0xfffbde, GOLD=0xffc045, HONEY=0xe98024, INK=0x241638,
        AQUA=0x71f7f1, VIOLET=0x9355f7, ROSE=0xff4389, FLAME=0xff4623;

    private static double out(double t) { return t*(2-t); }
    private static void glint(Fx f,double x,double y,double z,double r,int color) {
        if(r<.002)return;
        for(int k=-1;k<=1;k+=2){
            f.tri(x-r*.16,y,z, x+r*.16,y,z, x,y+r*k,z,color);
            f.tri(x,y-r*.16,z, x,y+r*.16,z, x+.76*r*k,y,z,color);
        }
    }
    private static void star(Fx f,double x,double y,double z,double r,int color) {
        for(int i=0;i<10;i++){
            double a=i*PI/5,b=a+PI/5,u=(i%2==0?1:.43)*r,v=1.43*r-u;
            f.tri(x,y,z+.16*r,x+u*sin(a),y+u*cos(a),z,x+v*sin(b),y+v*cos(b),z,
                  i%2==0?color:mix(color,LIGHT,.48));
        }
    }
    // Planar polar segment, used for surfaces which need a continuous bright rim.
    private static void arc(Fx f,double a,double b,double r,double R,double z,int c) {
        double x=sin(a),y=cos(a),X=sin(b),Y=cos(b);
        f.tri(x*r,y*r,z,x*R,y*R,z,X*R,Y*R,z,c);
        if(r>0) f.tri(x*r,y*r,z,X*r,Y*r,z,X*R,Y*R,z,c);
    }
    private static void gear(Fx f,int n,double r,double angle) {
        f.push(); f.rz(angle); f.scale(r);
        for(int i=0;i<n;i++){
            double a=TAU*i/n,b=a+TAU/n;
            arc(f,a,b,.53,.87,0,HONEY);
            arc(f,a,b,.57,.83,.01,GOLD);
            f.rz(TAU/n);
            f.box(0,.9,0,.22,.26,.14,0xffd870);
            if(i%3==0) f.box(0,.34,0,.128,.58,.081,HONEY);
        }
        f.gem(0,0,.07,.25,.25,.13,LIGHT);
        f.pop();
    }

    private static void hand(Fx f,double angle,double length,int color) {
        f.push(); f.rz(angle);
        f.box(0,.41*length,.105,.051,length*.97,.035,color);
        f.gem(0,.85*length,.12,.098,.2,.036,color);
        f.gem(0,-.22,.12,.068,.19,.039,color);
        f.pop();
    }
    private static void numeral(Fx f,int n){
        if(n==0) {
            for(int j=-1;j<=1;j+=2) f.rod(-.09+j*.053,1.13,.058,-.09-j*.053,1.332,.058,.014,LIGHT);
            for(int j=0;j<2;j++) f.box(.029+j*.077,1.231,.058,.03,.20,.027,LIGHT);
        } else if(n==3) {
            for(int j=-1;j<=1;j++) f.box(.083*j,1.231,.058,.033,.20,.027,LIGHT);
        } else if(n==6) {
            for(int j=-1;j<=1;j+=2) f.rod(.052,1.33,.058,.052+j*.068,1.13,.058,.015,LIGHT);
            f.box(-.084,1.231,.058,.033,.20,.027,LIGHT);
        } else if(n==9) {
            for(int j=-1;j<=1;j+=2) f.rod(.047+j*.059,1.13,.058,.047-j*.059,1.332,.058,.014,LIGHT);
            f.box(-.091,1.231,.058,.033,.20,.027,LIGHT);
        } else f.gem(0,1.223,.064,.045,.121,.027,AQUA);
    }
    private static void rewind(Fx f,double t) {
        double build=smooth(0,.21,t), rev=smooth(.206,.623,t);
        double explode=ramp(.627,1,t), chip=out(explode), fade=1-smooth(.768,.99,t);
        double speed=-3.5*t+3.8*PI*rev;
        double y=2.07+.085*sin(15*t);
        if(t<.99) {
            f.push(); f.move(0,y,-.41); f.scale(.47+.53*build);
            f.ry(-.49*(1-build)+.115*sin(8*t));
            for(int s=-1;s<=1;s+=2) {
                f.push(); f.move(s*(1.42+chip*.7),-.77+chip,.04);
                f.scale(fade); gear(f,12,.495,s*speed); f.pop();
                f.push(); f.move(s*1.63,.035-.62*chip,-.22);
                f.scale(fade); gear(f,9,.366,-s*speed*1.4); f.pop();
            }
            for(int i=0;i<12;i++) {
                double phase=i*TAU/12, shift=(.44+rand(420+i));
                double split=(1-build)*shift+chip*shift;
                f.push();
                f.rz(-phase);
                f.move(.116*split,1.15+split,(rand(82+i)-.5)*split*1.55);
                f.rx(split*1.77); f.rz(split*(rand(603+i)-.5)*5);
                f.scale((.22+.78*build)*fade);
                f.move(0,-1.15,0);
                for(int j=-2;j<=2;j++) {
                    double a=(j-.475)*TAU/60,b=(j+.475)*TAU/60;
                    arc(f,a,b,0,1.51,0,i%2==0?0x153654:0x12304a);
                    arc(f,a,b,1.48,1.58,.03,j==0?LIGHT:GOLD);
                    arc(f,a,b,.99,1.017,.025,AQUA);
                    f.push(); f.rz(-j*TAU/60);
                    f.box(0,1.422,.04,j==0?.052:.023,j==0?.156:.065,.036,j==0?LIGHT:GOLD);
                    f.pop();
                }
                numeral(f,i);
                f.gem(0,1.585,0,.066,.111,.08,i%3==0?LIGHT:HONEY);
                f.pop();
            }
            if(t<.698) {
                f.push(); f.scale(1-smooth(.61,.698,t));
                hand(f,speed*.412-1.42,.77,GOLD);
                hand(f,speed+1.3,1.02,LIGHT);
                f.push(); f.rz(4*speed+.56);
                f.box(0,.543,.17,.021,1.61,.025,ROSE); f.pop();
                f.gem(0,0,.192,.151,.151,.144,0xffdd83);
                f.pop();
            }
            f.pop();
        }
        // A fall runs in reverse, then three echoes wind back into the spindle.
        if(t<.635) {
            for(int i=2;i>=0;i--) {
                double q=max(0,t-.034*i);
                double fall=smooth(.003,.188,q)*(1-smooth(.195,.371,q));
                double pull=smooth(.335,.599,q);
                double spin=TAU*1.37*pull;
                if(i>0 && (q<.186||q>.56))continue;
                f.push();
                if(i>0) f.fade(.36-.11*i);
                f.move(-.26*fall,0,.39-.125*i);
                f.rz(1.21*fall);
                f.move(.96*sin(spin)*sin(PI*pull),y*pull-.26*sin(spin)*sin(PI*pull),0);
                f.rz(spin); f.scale(1-pull);
                f.figure(i==0?0xaffff0:0x43e9ed);
                f.pop();
            }
        }
        if(explode>0) {
            glint(f,0,y,.16,1.96*sin(PI*chip),LIGHT);
            for(int i=0;i<26;i++) {
                double a=TAU*i/26+explode,r=chip*(1.14+rand(i+46));
                double u=.064*(1-explode);
                f.gem(cos(a)*r,y+sin(a)*r-1.43*explode*explode,sin(i*13)*r*.39,u,u*2.6,u,i%2==0?GOLD:AQUA);
            }
        }
    }

    // Curved, ridged flight feather: a hot gold spine and two cooler flame vanes.
    private static void feather(Fx f,double x,double y,double z,double X,double Y,double Z,double w,int color) {
        double dx=X-x,dy=Y-y,inv=w/sqrt(.001+dx*dx+dy*dy);
        double nx=-dy*inv,ny=dx*inv, mx=x+.51*dx,my=y+.51*dy,mz=(z+Z)*.5;
        for(int k=-1;k<=1;k+=2) {
            double bx=mx+k*nx,by=my+k*ny;
            f.tri(x,y,z,bx,by,mz,X,Y,Z,k==-1?color:mix(color,GOLD,.38));
            f.tri(x,y,z,bx,by,mz,mx,my,mz+.076,mix(color,GOLD,.64));
            f.tri(mx,my,mz+.076,bx,by,mz,X,Y,Z,k<0?color:mix(color,HONEY,.4));
        }
        f.tri(x,y,z+.011,mx+.19*nx,my+.19*ny,mz+.09,X,Y,Z+.005,0xffee80);
    }
    private static void wing(Fx f,int side,double t,double beat) {
        f.push(); f.scale(side,1,1); f.move(.10,.25,0);
        f.rz(.19*beat); f.ry(.25*beat-.17);
        // Shoulder and elbow continue the same motion into a more flexible wrist.
        f.tri(0,-.17,0,.74,.46,0,1.51,.39,-.14,0xab1230);
        f.tri(0,-.17,0,1.51,.39,-.14,1.17,-.39,-.23,FLAME);
        for(int i=0;i<13;i++) {
            double q=i/12., h=1.29-2.47*q+.12*sin(22*t-i*.8)+.23*beat;
            double reach=2.48-.14*cos(q*TAU)-1.5*pow(q,1.87);
            feather(f,.83-.66*q,.313-.536*q,-.23*q,reach,h,.17-.67*q+.13*sin(23*t-i),
                    .171-.064*q,mix(0xf82420,0xb5084a,q));
        }
        for(int i=0;i<9;i++) {
            double q=i/8.;
            feather(f,.41-.31*q,.19-.31*q,.11,1.92-1.13*q,.953-1.61*q+.07*sin(21*t-i*.8),
                    .18-.38*q,.162-.064*q,mix(0xff9223,FLAME,q));
        }
        for(int i=0;i<6;i++) {
            double q=i/5.;
            feather(f,.07,.15-.21*q,.20,1.25-.69*q,.63-.88*q,.19,.117,0xffca42);
        }
        f.pop();
    }
    private static void phoenix(Fx f,double t) {
        double ash=smooth(.19,.38,t), full=smooth(.24,.50,t);
        double flight=smooth(.71,.99,t), beat=sin((t-.35)*22.3);
        double y=1.32+.85*full+.16*beat*full+flight*2.86;
        if(ash<1) {
            f.push(); f.move(0,.23*ash,0); f.scale(1-.53*ash,1-ash,1-.53*ash);
            f.figure(mix(0xff9345,0x522437,ash)); f.pop();
        }
        for(int i=0;i<34;i++) {
            double q=ramp(.006+.12*rand(60+i),.83+.16*rand(960+i),t);
            double r=sin(PI*q)*(.53+rand(8+i)),a=i*TAU/34+q*2.84;
            double size=(.037+.059*rand(i+134))*sin(PI*q);
            double h=(1+1.76*rand(912+i))*q;
            if(size<.002)continue;
            f.push(); f.move(r*cos(a),.09+h,r*sin(a));
            f.rz(.31*sin(a+14*t)); f.ry(a*2);
            if(i%4==0) f.box(0,0,0,size*1.55,size,.035,0x724151);
            else f.gem(0,0,0,size,size*(1.39+3.5*(1-q)),size,i%3==0?GOLD:FLAME);
            f.pop();
        }
        if(full>0 && flight<1) {
            f.push(); f.move(.49*flight,y,.09);
            f.scale((.106+.894*full)*(1-.92*flight));
            f.rz(-.23*flight+.053*sin(15*t)); f.ry(-.15+.26*sin(13*t));
            for(int i=-4;i<=4;i++) {
                double w=i/4.;
                double x=0,y0=-.14;
                for(int j=1;j<=6;j++) {
                    double u=j/6.;
                    double X=(w*.74+.18*sin(18*t-6*u+2*w))*u, Y=-.14-u*(1.89-.61*abs(w));
                    double thick=.139*(1-.86*u);
                    f.tri(x-thick,y0,-.51*u,x+thick,y0,-.51*u,X+thick,Y,-.52*u,i%2==0?FLAME:GOLD);
                    f.tri(x-thick,y0,-.51*u,X-thick,Y,-.52*u,X+thick,Y,-.52*u,i%2==0?0xe2153c:0xff8921);
                    x=X; y0=Y;
                }
                glint(f,x,y0,-.51,.08*abs(sin(t*23+i)),GOLD);
            }
            wing(f,-1,t,beat); wing(f,1,t,beat);
            f.gem(0,.044,.11,.395,.78,.39,0xd51e22);
            f.gem(0,.08,.37,.27,.627,.218,0xff922c);
            f.gem(0,.08,.527,.127,.396,.097,LIGHT);
            f.push(); f.move(0,.53,.18);
            f.rz(.07*sin(17*t)); f.ry(-.89+.26*beat);
            for(int i=-1;i<=1;i++) {
                feather(f,.068*i,.096,-.08,.31*i,.72-.156*abs(i)+.057*beat,-.61,.14,i==0?GOLD:FLAME);
            }
            f.ball(0,.038,.12,.341,0xff7128);
            f.gem(0,-.034,.501,.171,.154,.315,GOLD);
            f.gem(0,-.154,.643,.069,.104,.083,HONEY);
            for(int i=-1;i<=1;i+=2) {
                f.gem(i*.229,.112,.316,.103,.092,.076,INK);
                f.gem(i*.24,.115,.357,.074,.043,.065,LIGHT);
                f.rod(.147*i,.131,.442,.327*i,.219,.143,.039,0xffdf64);
            }
            f.pop(); f.pop();
        }
        if(t>.303&&t<.57) {
            double q=ramp(.303,.57,t);
            f.ring(0,.064,0,out(q)*1.99,.13*(1-q),0xffdb56);
            for(int i=0;i<18;i++){
                double a=i*TAU/18,r=out(q)*1.99,h=(.26+rand(i+207))*sin(q*PI);
                f.tri(r*cos(a),.046,r*sin(a),r*cos(a+.22),.046,r*sin(a+.22),
                    (r+.23)*cos(a+.18),h,(r+.23)*sin(a+.18),i%2==0?FLAME:GOLD);
            }
        }
    }

    // Latitudinal bands are part of the sphere mesh, so they turn with the gas giant.
    private static final int[] CLOUDS={0xc58062,0xffb278,0xffdfa1,0xf49362,0xfbbf7a,
        0xf88c68,0xffdfa1,0xcc6060,0xf6a26a,0xffdfaa,0xe57763,0xa45175};
    private static final int[] WORLDS={0x9992a5,0xffb479,0x38a3ff,0xff5849,0x976dff,0x46e4c2};
    private static void giant(Fx f,double spin) {
        f.push(); f.rz(-.36+spin);
        for(int j=0;j<12;j++) {
            double a=j*PI/12,b=a+PI/12, y=cos(a),Y=cos(b), r=sin(a),R=sin(b);
            for(int i=0;i<16;i++){
                double u=TAU*i/16,v=TAU*(i+1)/16;
                double x=cos(u),z=sin(u), X=cos(v),Z=sin(v);
                int c=mix(CLOUDS[j],0x331044,.26+.26*cos((a+b)*.5+spin*2)*cos(u));
                f.tri(x*r,y,z*r,X*r,y,Z*r,X*R,Y,Z*R,c);
                f.tri(x*r,y,z*r,x*R,Y,z*R,X*R,Y,Z*R,c);
            }
        }
        f.push(); f.move(.282,-.14,.92); f.ry(.31); f.scale(.24,.103,.063);
        f.ball(0,0,0,1,0xff543f); f.pop();
        f.pop();
        f.push(); f.rz(.34-.15*sin(spin)); f.rx(PI/2-.31);
        for(int i=0;i<40;i++) {
            double a=TAU*i/40,b=a+TAU/40;
            arc(f,a,b,1.16,1.215,0,0xffddb8);
            arc(f,a,b,1.24,1.384,0,0xe6a568);
            arc(f,a,b,1.405,1.62,0,i%3==0?0xffe3a2:0xffcc87);
            arc(f,a,b,1.69,1.718,0,0xffedae);
        }
        f.pop();
    }
    private static void saturn(Fx f,double t) {
        double rise=smooth(0,.25,t), roll=smooth(.426,.814,t);
        double squash=smooth(.538,.621,t), burst=ramp(.595,1,t);
        double system=rise*(1-smooth(.47,.736,t));
        if(system>0){
            f.push(); f.move(0,1.51,-.71); f.scale(system);
            f.ball(0,0,0,.73,0xffc64a);
            for(int i=0;i<20;i++) {
                double a=TAU*i/20+t,r=.85+.107*sin(43*t+i*17);
                f.tri(.69*cos(a),.69*sin(a),0,.68*cos(a+.25),.68*sin(a+.25),0,
                    r*cos(a+.124),r*sin(a+.124),0,i%2==0?0xff8f21:0xffee89);
            }
            for(int i=0;i<6;i++) {
                f.push(); f.rz(-.59+i*.25); f.rx(.32+.17*cos(i));
                double r=1.04+i*.209,a=i*4.21+42*t/(i+2.);
                for(int k=0;k<42;k++){
                    double u=TAU*k/42;
                    f.tri(r*cos(u),0,r*sin(u),r*cos(u+.098),0,r*sin(u+.098),
                        (r+.037)*cos(u),0,(r+.037)*sin(u),mix(WORLDS[i],LIGHT,.39));
                }
                double x=r*cos(a),z=r*sin(a);
                f.ball(x,0,z,.095+.027*i,WORLDS[i]);
                if(i==2) {
                    f.ball(x-.28*cos(t*44),.11,z+.28*sin(t*44),.063,LIGHT);
                    f.gem(x+.032,.052,z+.12,.091,.067,.021,0x93df70);
                }
                f.pop();
            }
            f.pop();
        }
        if(squash<1) {
            f.push();
            f.move(.41*squash,.197*rise*(1-squash),.34); f.rz(-.18*rise+.35*squash);
            f.scale(1+.178*squash,1-squash,1); f.figure(0xbcffff);
            f.pop();
        }
        if(t>.18 && t<.873) {
            double grow=smooth(.18,.507,t), r=(.154+.976*grow)*(1-smooth(.71,.873,t));
            f.push();
            f.move(-1.85+4.72*roll,(1-grow)*2.92+r+.009,.14);
            f.scale(r); giant(f,-4.34*roll+.31); f.pop();
        }
        if(burst>0) {
            double push=out(burst);
            for(int i=0;i<37;i++) {
                double a=i*TAU/37,r=push*(.65+1.79*rand(i+98));
                double x=r*cos(a)+.54*push,y=.124+burst*(3.42+5.69*rand(i+232))-6.975*burst*burst;
                double w=(.054+.123*rand(553+i))*(1-smooth(.63,.99,burst));
                if(y<.025||w<.003)continue;
                f.push(); f.move(x,y,r*sin(a)); f.ry(i+.7*a+burst*11); f.rx(8*burst+i);
                if(i%4==1)f.gem(0,0,0,w,w*2.43,w,0xffb450);
                else {
                    f.box(0,0,0,w*1.55,w,w*1.22,i%3==0?0xc47751:0x826784);
                    f.gem(.19*w,.23*w,0,w*.72,w,w*.81,i%3==0?GOLD:0x504163);
                }
                f.pop();
            }
            if(burst<.58) f.ring(.16,.055,0,push*2.58,.102*(1-burst/.58),GOLD);
        }
    }

    private static void wizardHat(Fx f) {
        f.cyl(0,0,0,1.12,.111,0x493295);
        f.ring(0,0,0,1.115,.078,GOLD);
        f.cyl(0,-.067,0,.716,.038,0x170c39);
        f.ring(0,-.078,0,.724,.062,VIOLET);
        for(int j=0;j<5;j++) {
            double u=j/5.,v=(j+1)/5., r=.761*(1-u),R=.761*(1-v);
            double x=.87*u*u*u, X=.87*v*v*v;
            double y=1.79*u-.87*pow(u,4),Y=1.79*v-.87*pow(v,4);
            for(int i=0;i<16;i++) {
                double a=i*TAU/16,b=(i+1)*TAU/16;
                int c=mix(0x352271,0x9258dd,.36+.31*sin(a)+.21*u);
                f.tri(x+r*cos(a),y,r*sin(a),x+r*cos(b),y,r*sin(b),X+R*cos(a),Y,R*sin(a),c);
                f.tri(X+R*cos(b),Y,R*sin(b),x+r*cos(b),y,r*sin(b),X+R*cos(a),Y,R*sin(a),c);
            }
        }
        f.cyl(0,.168,0,.728,.177,0xb51f71);
        f.ring(0,.255,0,.721,.041,0xff9a69);
        f.box(0,.169,.742,.314,.234,.071,GOLD);
        f.box(0,.169,.787,.167,.094,.017,INK);
        star(f,-.142,.521,.555,.164,GOLD);
        star(f,.244,.684,.49,.093,LIGHT);
        f.gem(.87,.91,0,.098,.136,.1,GOLD);
    }

    private static void magician(Fx f,double t) {
        final int fur=0xfff6e9;
        f.push(); f.scale(.82,1,.72); f.ball(0,.504,0,.818,fur); f.pop();
        f.push(); f.move(0,1.337,.081);
        f.rz(-.114+.094*sin(25*t));
        f.push(); f.scale(1,.89,.92); f.ball(0,0,0,.765,fur); f.pop();
        for(int k=-1;k<=1;k+=2) {
            f.push(); f.scale(k,1,1);
            f.push(); f.move(.43,.314,-.166); f.rz(-.337+.16*sin(27*t+.64*k));
            f.gem(0,.56,0,.258,.873,.208,fur);
            f.gem(0,.608,.114,.13,.626,.133,0xff88ad);
            f.pop();
            f.push(); f.move(.265,.066,.634); f.scale(.74,1,.47);
            f.ball(0,0,0,.173,INK); f.ball(-.044,.05,.151,.052,0xffffff); f.pop();
            f.ball(.117,-.178,.622,.156,0xffead8);
            f.gem(.46,-.146,.549,.125,.059,.038,0xff9cad);
            f.box(.059,-.327,.67,.104,.151,.074,0xffffff);
            for(int j=-1;j<=1;j++) f.rod(.208,-.17+j*.039,.74,.883,-.172+.141*j,.686,.011,0xffd9da);
            f.pop();
        }
        f.gem(0,-.111,.79,.125,.088,.066,0xff4e8f);
        f.cyl(0,.58,0,.564,.087,INK); f.cyl(0,.843,0,.357,.455,0x291f53);
        f.cyl(0,.71,0,.371,.133,ROSE); f.cyl(0,1.081,0,.396,.067,INK);
        star(f,0,.74,.391,.095,GOLD);
        f.pop();
        for(int k=-1;k<=1;k+=2) {
            f.gem(.216*k,.669,.599,.204,.179,.114,0xe21653);
            f.push(); f.move(.49*k,.624,0); f.rz(-k*(.81+.23*sin(31*t+k)));
            f.box(0,.33,0,.284,.696,.335,fur);
            f.ball(0,.679,0,.226,fur);
            f.gem(0,.679,.206,.102,.099,.027,0xff96ab);
            if(k==1) {
                f.push(); f.move(0,.679,0); f.rz(.72+.35*cos(15*t));
                f.box(0,.385,0,.106,1.21,.106,INK);
                f.box(0,.873,0,.112,.249,.112,LIGHT);
                star(f,0,1.137,0,.228,GOLD);
                glint(f,0,1.15,.065,.156+.085*sin(42*t),LIGHT); f.pop();
            }
            f.pop();
        }
        f.gem(0,.669,.671,.122,.141,.102,ROSE);
    }

    private static void rabbit(Fx f,double t) {
        double start=smooth(0,.15,t), pull=smooth(.105,.342,t);
        double flip=smooth(.312,.508,t), pop=smooth(.506,.642,t), vanish=smooth(.828,.937,t);
        double height=2.35-1.26*flip+.22*sin(PI*flip);
        if(pull<1) {
            f.push(); f.move(0,2.28*pull,0); f.scale(1-pull);
            f.ry(9*pull); f.rz(.292*sin(25*t)*pull); f.figure(0xc4a2ff); f.pop();
        }
        if(t<.938) {
            f.push(); f.move(0,height,0); f.rz(PI*flip-.074*sin(28*t));
            f.scale(start*(1-.25*flip)*(1-vanish)); wizardHat(f); f.pop();
        }
        if(t>.506&&t<.932) {
            f.push(); f.move(0,1.131+.297*sin(PI*ramp(.53,.822,t)),0);
            f.scale(pop*(1-vanish)); magician(f,t); f.pop();
        }
        for(int i=0;i<22;i++) {
            double u=(2.7*t+rand(491+i))%1,a=TAU*i/22+9*t;
            double r=1.29+sin(14*t+i)*.39;
            glint(f,r*cos(a),.26+3.46*u,r*sin(a),.157*sin(PI*u),i%2==0?0xff84dc:LIGHT);
        }
        if(t>.505) {
            double u=ramp(.505,.962,t);
            for(int i=0;i<13;i++) {
                double a=TAU*i/13,r=(1.46+.6*rand(819+i))*out(u);
                double y=1.15+u*(4.92+4*rand(514+i))-9.942*u*u;
                if(y<.08)continue;
                f.push(); f.move(r*cos(a),y,r*sin(a)); f.scale(1-smooth(.71,1,u));
                f.rz(9*u+i);
                f.gem(0,0,0,.085,.235,.085,0xff7511);
                for(int k=-1;k<=1;k+=2)f.rod(0,.132,0,.087*k,.29,0,.027,0x8dff73);
                f.pop();
            }
        }
        if(t>.862) {
            double u=ramp(.862,1,t);
            for(int i=0;i<14;i++){
                double a=i*TAU/14;
                star(f,1.736*u*cos(a),1.46+1.48*u*sin(a),.15,.196*(1-u),i%2==0?GOLD:ROSE);
            }
        }
    }

    private static void gauntlet(Fx f,double grip) {
        f.box(0,.143,-.278,1.61,.658,.711,0x494275);
        f.box(0,.186,.092,1.537,.434,.173,0xffca65);
        f.gem(0,.202,.19,.318,.259,.11,0xe72c72);
        f.cyl(0,.795,-.29,.607,.72,0x292153);
        f.cyl(0,.47,-.29,.752,.158,GOLD);
        f.cyl(0,.687,-.29,.695,.094,HONEY);
        for(int i=0;i<4;i++) {
            double x=(i-1.5)*.407;
            f.push(); f.move(x,-.068,-.37);
            f.rz((i-1.5)*(.27-.22*grip));
            f.rx(.414-.595*grip);
            f.scale(.97-.128*abs(i-1.4));
            for(int j=0;j<3;j++) {
                if(j>0) f.rx(-.32-.44*grip);
                f.box(0,-.177,0,.356,.336,.41,0xded4fb);
                f.box(0,-.177,.217,.254,.223,.067,LIGHT);
                f.box(0,-.329,0,.345,.072,.408,GOLD);
                f.move(0,-.36,0);
            }
            f.pop();
        }
        f.push(); f.move(-.637,.011,.088);
        f.rz(-.67+grip*1.11); f.rx(-.43);
        for(int j=0;j<2;j++) {
            f.box(0,-.204,0,.416,.41,.369,0xe6dfff);
            f.box(0,-.207,.181,.218,.231,.072,LIGHT);
            f.box(0,-.394,0,.416,.067,.378,GOLD);
            f.move(0,-.409,0); f.rz(.81*grip);
        }
        f.pop();
    }

    private static void crown(Fx f,double turn) {
        f.push(); f.ry(turn);
        f.cyl(0,.35,0,1.17,.56,0xffb136);
        f.cyl(0,.385,0,1.178,.278,0x983851);
        f.ring(0,.075,0,1.174,.142,0xffde76);
        f.ring(0,.656,0,1.177,.093,0xffe087);
        f.push(); f.move(0,.79,0); f.scale(1,.815,1); f.ball(0,0,0,1.111,0xa51144); f.pop();
        for(int i=0;i<8;i++){
            f.ry(TAU/8);
            double h=i%2==0?1.733:1.344;
            f.gem(0,.38,1.173,.208,.229,.156,GOLD);
            f.gem(0,.38,1.264,.163,.178,.117,i%2==0?0x6efcff:0xff256c);
            f.tri(-.492,.609,1.067,0,h,1.408,0,.666,1.188,GOLD);
            f.tri(.492,.609,1.067,0,h,1.408,0,.666,1.188,HONEY);
            f.rod(-.489,.608,1.067,0,h,1.408,.039,0xffe596);
            f.rod(.489,.608,1.067,0,h,1.408,.039,0xffdc62);
            f.gem(0,h,1.41,.124,.152,.124,GOLD);
            f.gem(0,h-.436,1.354,.122,.163,.074,i%2==0?0xff2266:AQUA);
        }
        f.gem(0,1.72,0,.236,.261,.236,GOLD);
        f.box(0,2.071,0,.133,.581,.156,GOLD);
        f.box(0,2.133,0,.463,.146,.172,GOLD);
        f.pop();
    }

    private static void royal(Fx f,double t) {
        double gate=smooth(0,.101,t)*(1-smooth(.535,.784,t));
        double descend=smooth(.052,.24,t), grip=smooth(.189,.284,t), lift=smooth(.303,.481,t);
        double slam=smooth(.509,.634,t), boom=ramp(.627,.963,t), end=smooth(.858,.981,t);
        if(gate>.002) {
            f.push(); f.move(0,3.985,-.17); f.scale(gate); f.rx(.314); f.ry(8*t);
            f.ring(0,0,0,1.312,.084,GOLD); f.ring(0,0,0,1.156,.053,ROSE);
            f.cyl(0,.082,0,1.258,.036,0x210d4a);
            for(int i=0;i<19;i++) {
                f.ry(TAU/19);
                f.gem(0,0,1.298,.066,.125,.121,i%2==0?0xffeca9:0xff539e);
                glint(f,.64,0,.74*rand(i+36),.113,LIGHT);
            }
            f.pop();
        }
        // The checkerboard heaves from the center outward at the instant of impact.
        for(int i=-3;i<=3;i++) for(int j=-3;j<=3;j++) {
            double radius=sqrt(i*i+j*j), drop=ramp(.63+.019*radius,.967,t);
            double u=smooth(.018*radius,.123+.018*radius,t)*(1-drop);
            if(u<.001)continue;
            double y=radius<1.6?0:drop*(1-drop)*(3.14+5.069*rand(i*43+j));
            f.push(); f.move(.51*i*(1+.52*drop),.029+y,.51*j*(1+.52*drop));
            f.rx(drop*8+i*drop); f.rz(5*drop+j*drop);
            f.box(0,0,0,.501*u,.064,.501*u,(i+j)%2==0?0xffeed2:0x403064);
            f.pop();
        }
        if(t<.479) {
            f.push(); f.move(0,.092*descend+3.75*lift,0); f.scale(1-lift*.81);
            f.cyl(0,.085,0,.496,.127,INK); f.cyl(0,.181,0,.377,.099,GOLD);
            f.move(0,.215,0); f.figure(0xffc987); f.pop();
        }
        if(t<.506) {
            f.push(); f.move(0,3.58-1.255*descend+1.81*lift,.04);
            f.scale(gate*(1-.99*lift)); f.ry(-.2+.19*grip); gauntlet(f,grip); f.pop();
        }
        if(t>.474 && end<1) {
            double grow=smooth(.474,.609,t), bounce=sin(PI*ramp(.635,.802,t));
            f.push(); f.move(0,3.889-3.765*slam+.254*bounce,.093);
            f.scale(grow*(1-end)); f.rz(-.13*bounce); crown(f,.76*(1-slam)+.613*bounce);
            f.pop();
        }
        if(boom>0&&boom<1) {
            for(int i=0;i<27;i++) {
                double a=i*TAU/27,r=(1.71+rand(300+i))*out(boom);
                double y=.184+boom*(5.6+rand(80+i)*5.292)-7.938*boom*boom;
                double size=.18*sin(PI*sqrt(boom));
                if(y<0)continue;
                if(i%2==0)glint(f,r*cos(a),y,r*sin(a),size*1.52,LIGHT);
                else star(f,r*cos(a),y,r*sin(a),size,i%3==1?GOLD:ROSE);
            }
            f.ring(0,.10,0,2.51*out(boom),.12*(1-boom),GOLD);
        }
    }
}
