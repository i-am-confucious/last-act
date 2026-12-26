package dev.lastact;

import static java.lang.Math.*;
import static dev.lastact.Fx.*;
import static dev.lastact.Fx.TAU;

/** Toy machines, electronic malfunctions and other unlikely exits. */
final class Arcade {
    private static final int INK=0x161529, DARK=0x33234b, STEEL=0x77809e, SILVER=0xd8e7ff;
    private static final int MILK=0xfff9e6, GOLD=0xffb527, YELLOW=0xffef53, PEACH=0xff7041;
    private static final int RED=0xff264c, PINK=0xff43ad, BLUE=0x3958f5, ICE=0x80fafa, CYAN=0x19d6ef;

    static void draw(Fx f, int id, double t) {
        switch (id) {
            case 10 -> claw(f,t);
            case 11 -> unplug(f,t);
            case 12 -> bass(f,t);
            case 13 -> duckDrop(f,t);
            case 14 -> launch(f,t);
        }
    }

    private static double out(double u) {
        return u*(2-u);
    }

    private static void flash(Fx f,double x,double y,double z,double r,int c) {
        if (r<.001) return;
        f.gem(x,y,z,r*.22,1.22*r,.15*r,c);
        f.gem(x,y,z,r,.2*r,.15*r,c);
        f.gem(x,y,z+.14*r,.22*r,.24*r,.14*r,0xffffff);
    }

    // Slotted prize disk, grooved on both faces. The axis of rotation is local Y.
    private static void token(Fx f,double x,double y,double z,double a,double b,double s) {
        if (s<.001) return;
        f.push();
        f.move(x,y,z);
        f.ry(a);
        f.rx(b);
        f.scale(s);
        f.cyl(0,0,0,1,.28,GOLD);
        f.cyl(0,0,0,.78,.33,YELLOW);
        f.box(0,0,0,.28,.39,1.035,0xf68814);
        f.pop();
    }

    private static void claw(Fx f,double t) {
        double down=out(ramp(0,.221,t)), grip=smooth(.212,.32,t);
        double up=smooth(.357,.657,t), pay=smooth(.634,.707,t);
        double wind=sin(PI*ramp(.316,.4,t)), away=smooth(.717,.887,t);
        double y=3.52-1.64*down+1.53*up-.13*wind+1.47*away;
        double x=.52*(1-down)+.20*sin(18*t)*up;
        double body=(1-pay)*(1-.20*grip);
        if(body>.001) {
            f.push();
            f.move(x*up,.90+1.53*up-.065*wind,0);
            f.rz(-.22*sin(18*t)*grip);
            f.ry(5*up);
            f.scale(body,body*(1+.25*wind),body);
            f.move(0,-.92,0);
            f.figure(mix(ICE,YELLOW,grip));
            f.pop();
        }
        if(away<1) {
            f.push();
            f.move(x,y,0);
            double s=(.38+.62*smooth(0,.113,t))*(1-.96*away);
            f.scale(s);
            f.rod(0,.25,0,0,.42+(5-y)/s,0,.045,INK);
            for(int j=0;j<6;j++){
                double h=.45+.225*j;
                if (y+h*s<4.8) f.box(0,h,0,.117,.066,.117,GOLD);
            }
            f.cyl(0,.31,0,.185,.16,STEEL);
            f.cyl(0,.185,0,.335,.183,INK);
            f.cyl(0,.1,0,.359,.126,RED);
            f.cyl(0,.018,0,.31,.092,GOLD);
            f.ry(t*4.2);
            for(int i=0;i<8;i++){
                double a=TAU*i/8;
                f.gem(.37*cos(a),.121,.37*sin(a),.044,.052,.044,(i+(int)(37*t))%3==0?YELLOW:MILK);
            }
            f.pop();
            // Four compound chrome fingers flex inwards, pause, and reopen at payout.
            double pinch=grip*(1-pay), angle=.51+.14*sin(16*t);
            for(int i=0;i<4;i++) {
                f.push();
                f.move(x,y,0);
                f.scale(s);
                f.ry(angle+TAU*i/4);
                double jx=.86-.41*pinch, jy=-.43-.16*pinch;
                double kx=1.02-.64*pinch, ky=-.89-.16*pinch;
                f.rod(.194,0,0,jx,jy,0,.074,STEEL);
                f.rod(.185,.043,.04,jx,jy+.06,.04,.028,SILVER);
                f.gem(jx,jy,0,.141,.14,.112,RED);
                f.rod(jx,jy,0,kx,ky,0,.084,SILVER);
                f.rod(kx,ky,0,kx-.217,ky-.11,0,.053,GOLD);
                f.gem(kx-.216,ky-.09,0,.053,.12,.07,INK);
                f.pop();
            }
        }
        double chance=ramp(.318,.493,t);
        if(chance>0 && chance<1) {
            for (int i=0;i<8;i++) {
                double a=i*TAU/8,r=.55+out(chance)*.59;
                flash(f,r*cos(a),.98+.45*sin(a*3),r*sin(a),.192*sin(PI*chance),YELLOW);
            }
        }
        if(t>.65) {
            double q=ramp(.65,1,t);
            for(int i=0;i<15;i++){
                double u=ramp(.17*rand(129+i),1,q),a=i*2.4,r=out(u)*(.85+1.48*rand(576+i));
                double alt=2.43+u*(1.36+rand(i+800)*2)-6.42*u*u;
                if(alt<.12) alt=.12+.41*abs(sin((alt-.12)*2.42));
                double size=(.127+.103*rand(i+909))*smooth(0,.065,u)*(1-smooth(.73,1,q));
                token(f,r*cos(a),alt,r*sin(a),u*4+a,PI/2+u*12-i*.42,size);
                if(i%2==0) flash(f,r*cos(a)+.12,alt+.14,r*sin(a)+.08,size*.81,0xffffd3);
            }
        }
    }

    private static void unplug(Fx f,double t) {
        double appear=out(ramp(.01,.208,t)), fit=smooth(.093,.363,t);
        double yank=out(ramp(.413,.559,t)), fall=smooth(.565,.828,t);
        double zaps=sin(PI*ramp(.41,.553,t));
        double shut=smooth(.575,.65,t), dot=smooth(.65,.752,t);
        double scale=appear*(1-smooth(.736,.932,t));
        double y=.974;
        if(scale>.001) {
            f.push();
            f.move(0,y,0);
            f.rz(.103*sin(50*t)*zaps);
            f.scale(scale);
            // A deep CRT with timber rails, separate controls and bent rabbit ears.
            f.box(0,.014,-.51,2.16,1.39,.794,DARK);
            f.box(0,.045,-.111,2.56,1.605,.514,0x85506d);
            f.box(0,.087,.092,2.5,1.567,.195,0xe9af84);
            f.box(-.19,.08,.196,1.962,1.443,.152,DARK);
            f.box(-.19,.08,.28,1.843,1.315,.041,INK);
            for(int i=-1;i<=1;i+=2){
                f.box(i*.867,-.822,0,.29,.225,.364,DARK);
                f.rod(i*.226,.836,-.26,i*.721,1.283,-.436,.027,SILVER);
                f.gem(i*.721,1.283,-.436,.061,.061,.061,PINK);
            }
            for(int j=0;j<2;j++){
                f.push();
                f.move(1.019,.568-.363*j,.223);
                f.rx(PI/2);
                f.cyl(0,0,0,.146,.104,INK);
                f.ry(t*5+j);
                f.box(0,.053,0,.184,.03,.046,SILVER);
                f.pop();
            }
            for(int i=0;i<6;i++) f.box(1.007,-.069-.072*i,.211,.304,.04,.052,DARK);
            f.box(1.006,-.556,.209,.097,.048,.055,shut>.5?RED:ICE);
            if(dot<.995) {
                f.push();
                f.move(-.19,.08,.305);
                f.scale(1-.986*dot,1-.966*shut,1);
                f.box(0,0,0,1.708,1.206,.026,mix(0x183860,MILK,shut));
                for(int i=0;i<7;i++){
                    double a=-.542+1.084*((t*2.14+i/7.)%1);
                    double x=(.027+.084*zaps)*sin(i*16+66*t);
                    f.box(x,a,.021,1.58,.024,.011,i%2==0?0x376bad:0x335a91);
                }
                f.box(0,.991*((t*3.35)%1)-.49,.036,1.669,.061,.013,ICE);
                f.pop();
            }
            f.pop();
        }
        if(shut<.998) {
            double q=.054+.106*zaps+.013*sin(47*t);
            // Separated RGB ghosts follow the contracting phosphor raster.
            for(int j=-1;j<=1;j++){
                if(j!=0 && fit<.04)continue;
                f.push();
                double depth=appear*(j==0?.535:.466)+.132*fit*(1-fit);
                f.move(-.19*fit+j*q*fit,.928+.126*fit+.033*j*sin(67*t)*fit,depth);
                f.scale(1-.373*fit,(1-.423*fit)*(1-shut),1-.81*fit);
                f.move(0,-.922,0);
                f.figure(j<0?RED:j>0?CYAN:MILK);
                f.pop();
            }
            if(t>.115)for(int i=0;i<8;i++){
                double r=rand(87*i+(int)(24*t)),px=-.19+(i%2==0?-1:1)*(.32+.39*r+.23*zaps);
                double py=1.064+(.97*((4*t+i*.4)%1)-.48)*(1-shut);
                f.box(px,py,.693,.157+.313*r,.026+.076*rand(i+222),.029,i%3==0?PINK:i%3==1?ICE:MILK);
            }
        }
        flash(f,-.19,1.053,.67,.52*sin(PI*ramp(.628,.895,t)),ICE);
        if(t<.834 && appear>.001) {
            double outlet=3.722+.592*(1-appear)+.64*fall;
            double plugX=.886*yank+.76*fall,plugY=outlet-.411-.73*yank-2.49*fall;
            double s=appear*(1-.999*fall);
            f.push();
            f.move(0,outlet,0);
            f.scale(s);
            f.box(0,0,0,1.08,.364,.785,DARK);
            f.box(0,-.076,0,1.121,.167,.822,0x8fa4dc);
            f.box(0,-.071,.42,.426,.073,.051,RED);
            for(int j=-1;j<=1;j+=2) f.box(j*.147,-.157,0,.138,.074,.243,INK);
            f.pop();
            f.push();
            f.move(plugX,plugY,0);
            f.rz(.626*yank+.678*fall);
            f.scale(s);
            f.box(0,0,0,.707,.411,.58,RED);
            f.box(0,.133,0,.757,.12,.607,MILK);
            f.box(0,-.265,0,.272,.165,.251,DARK);
            for(int j=-1;j<=1;j+=2) f.box(j*.147,.358,0,.097,.373,.12,GOLD);
            f.pop();
            // The cable lags the falling plug rather than following it rigidly.
            double sx=plugX+.157*yank,sy=plugY-.26;
            double lx=sx,ly=sy;
            for(int i=1;i<=8;i++){
                double u=i/8.,px=sx+(.643-sx)*u+.539*sin(PI*u);
                double py=sy+(1.771-sy)*u-.44*sin(PI*u);
                f.rod(lx,ly,-.184*(i-1)/8.,px,py,-.184*u,.047*s,INK);
                lx=px;ly=py;
            }
            if(yank>.02 && zaps>.01)for(int j=-1;j<=1;j+=2){
                for(int i=0;i<5;i++){
                    double a=i/5.,b=(i+1)/5.;
                    double xa=.14*j+(plugX-.229)*a+.091*sin(i*57+t*110);
                    double xb=.14*j+(plugX-.229)*b+.091*sin((i+1)*57+t*110);
                    double dy=plugY+.41-outlet;
                    f.rod(xa,outlet-.15+a*dy,.04,xb,outlet-.15+b*dy,.04,.031*zaps,j>0?YELLOW:ICE);
                }
            }
        }
    }

    private static void bass(Fx f,double t) {
        double arrive=out(ramp(0,.183,t)), charge=smooth(.206,.417,t);
        double kick=sin(PI*ramp(.414,.57,t)), gone=smooth(.721,.969,t);
        double beat=.5+.5*cos(TAU*(t-.43)*7.1);
        double boom=ramp(.43,.98,t);
        if(boom<.18) {
            f.push();
            f.move(.043*sin(103*t)*charge,0,0);
            f.ry(.45*sin(29*t)*charge);
            f.scale(1+.241*charge,1-.194*charge,1);
            f.scale(1-smooth(0,.18,boom));
            f.figure(mix(YELLOW,MILK,charge));
            f.pop();
        }
        double scale=arrive*(1-gone);
        if(scale>.003) {
            for(int side=-1;side<=1;side+=2){
                f.push();
                f.move(side*(1.257+.597*(1-arrive)+.194*kick),.073,0);
                f.scale(scale);
                f.ry(-.45*side);
                f.rz(side*(.058*beat+.14*kick));
                int neon=side<0?PINK:ICE;
                f.box(0,1.122,0,1.205,2.231,.813,INK);
                f.box(0,1.122,.407,1.124,2.153,.045,DARK);
                for(int j=-1;j<=1;j+=2) f.box(j*.572,1.12,.434,.056,2.132,.031,neon);
                for(int j=0;j<2;j++){
                    f.push();
                    f.move(0,j==0?.628:1.668,.45);
                    f.rx(PI/2);
                    double s=j==0?1:.681;
                    f.scale(s);
                    f.cyl(0,0,0,.514,.116,INK);
                    f.ring(0,.07,0,.447,.049,neon);
                    f.cyl(0,.083,0,.385,.115,0x564d76);
                    f.cyl(0,.122+.094*beat+.178*kick,0,.251,.136,INK);
                    f.cyl(0,.189+.094*beat+.178*kick,0,.154,.038,neon);
                    f.pop();
                }
                // The high-frequency meter on the top of each speaker follows the kick.
                for(int j=-3;j<=3;j++) {
                    double h=.053+(.06+.67*beat+.34*kick)*(.5+.49*sin(28*t+j*2.28));
                    f.box(j*.149,2.24+h/2,.011,.116,h,.109,j%2==0?neon:YELLOW);
                }
                f.pop();
            }
        }
        if(boom>0) {
            for(int i=0;i<2;i++){
                double q=ramp(.137*i,.465+.138*i,boom);
                if(q<=0||q>=1) continue;
                f.push();
                f.move(0,1.18,.57+q*.277);
                f.rx(PI/2);
                f.ring(0,0,0,.24+1.65*out(q),.104*(1-q),i==0?PINK:ICE);
                f.pop();
            }
            for(int j=0;j<13;j++){
                double a=j*2.39996, v=.76+rand(j+79)*1.67;
                double x=v*cos(a)*out(boom),z=.45+.79*sin(a)*out(boom);
                double y=.82+boom*(4.87+2.31*rand(21+j))-5.27*boom*boom;
                double r=(.044+.034*rand(j+89))*out(ramp(0,.213,boom))*(1-smooth(.57,1,boom));
                if(r<.001)continue;
                int c=j%3==0?PINK:j%3==1?YELLOW:ICE;
                f.push();
                f.move(x,y,z);
                f.rz(j+3*boom);
                f.ry(1.18*sin(j+4*boom));
                f.scale(r);
                // Extruded five-point, seven-pixel arcade star.
                f.box(0,3,0,1,1,1,c);
                f.box(0,2,0,3,1,1,c);
                f.box(0,1,0,7,1,1,c);
                f.box(0,0,0,5,1,1,c);
                f.box(0,-1,0,3,1,1,c);
                for(int i=-1;i<=1;i+=2) {
                    f.box(i*1.5,-2,0,2,1,1,c);
                    f.box(i*2,-3,0,1,1,1,c);
                }
                f.box(-1,.5,.56,.87,1.8,.14,MILK);
                f.pop();
            }
        }
    }

    private static void duck(Fx f, boolean giant,int color) {
        f.push();
        f.move(0,.604,0);
        f.scale(1,.673,1.096);
        f.ball(0,0,0,.895,color);
        f.pop();
        f.ball(0,1.299,.403,.61,color);
        f.gem(0,.862,-.795,.292,.42,.432,color);
        f.box(0,1.171,1.035,.819,.153,.493,PEACH);
        f.box(0,1.065,1,.649,.092,.357,0xea5417);
        for(int j=-1;j<=1;j+=2){
            f.push();
            f.move(.265*j,1.467,.924);
            f.ry(.328*j);
            f.box(0,0,0,.477,.285,.074,INK);
            if(giant) {
                f.rz(.77);
                f.box(-.086,.048,.042,.051,.267,.026,ICE);
                f.box(.018,.047,.042,.024,.211,.026,SILVER);
            }
            f.pop();
            if(giant){
                f.push();
                f.move(j*.777,.694,0);
                f.rx(.278);
                f.scale(.45,.62,1.043);
                f.ball(0,0,0,.578,GOLD);
                f.pop();
                f.box(.184*j,1.246,1.146,.066,.036,.087,0xce3e31);
                f.rod(.498*j,1.504,.862,.59*j,1.478,.419,.044,INK);
            }
        }
        f.box(0,1.506,.984,.19,.065,.055,INK);
        if(giant) {
            f.gem(-.097,1.885,.341,.134,.212,.118,GOLD);
            f.gem(.083,1.844,.263,.107,.173,.126,YELLOW);
            flash(f,.421,1.603,.997,.102,MILK);
        }
    }

    private static void duckDrop(Fx f,double t) {
        double drop=ramp(.031,.35,t);
        double squash=sin(PI*ramp(.333,.43,t));
        double spring=sin(PI*ramp(.394,.673,t)), burst=ramp(.659,1,t);
        double flatten=1-smooth(.269,.366,t);
        if(flatten>.001) {
            f.push();
            f.scale(1+.677*(1-flatten),flatten,1+.633*(1-flatten));
            f.figure(ICE);
            f.pop();
        }
        double scale=(.12+1.29*out(ramp(.008,.246,t)))*(1-smooth(.665,.735,t));
        if(scale>.001){
            f.push();
            f.move(.21*spring,.06+3.71*(1-drop*drop)+1.006*spring,0);
            f.ry(-.512+.955*spring);
            f.rz(.198*spring-.32*(1-drop));
            f.scale(scale);
            f.scale(1+.26*squash,1-.461*squash+.142*spring,1+.28*squash);
            duck(f,true,YELLOW);
            f.pop();
        }
        for(int j=0;j<2;j++){
            double q=j==0?ramp(.337,.707,t):ramp(.667,.97,t);
            if(q<=0||q>=1)continue;
            f.ring(0,.082,0,.411+out(q)*1.912,.096*(1-q),j==0?ICE:CYAN);
            for(int i=0;i<17;i++){
                double a=TAU*i/17, r=.771+out(q)*(1.02+rand(i+29)*.79);
                double y=.076+q*(1-q)*(2.37+4.53*rand(i+917));
                double size=(1-q)*.124;
                f.gem(r*cos(a),y,r*sin(a),size,2*size,size,i%2==0?CYAN:ICE);
            }
        }
        if(burst>0 && burst<1) {
            for(int i=0;i<8;i++) {
                double a=i*2.4, q=ramp(.086*rand(771+i),1,burst);
                double r=out(q)*(1.49+.984*rand(699+i));
                double y=.789+(6.04+3.576*rand(i+171))*q-9.84*q*q;
                if(y<.068)y=.068+.385*abs(sin((y-.068)*2.5));
                double size=(.19+.104*rand(799+i))*smooth(0,.224,q)*(1-smooth(.772,1,q));
                if(size<.001)continue;
                f.push();
                f.move(r*cos(a),y,r*sin(a));
                f.ry(.981*cos(a)+q*.87);
                f.rz((i%2==0?1:-1)*TAU*smooth(.04,.842,q));
                f.scale(size);
                duck(f,false,i==2?PINK:i==6?ICE:YELLOW);
                f.pop();
            }
        }
    }

    private static void launch(Fx f,double t) {
        double build=smooth(.012,.346,t), hatch=smooth(.279,.412,t);
        double fire=out(ramp(.442,.513,t));
        double fly=ramp(.587,.969,t), far=fly*fly;
        double h=.079+far*4.27+.037*fire*sin(157*t);
        double sx=.032*fire*sin(231*t)+.567*far;
        double s=1-.949*far;
        if(hatch<.999){
            f.push();
            f.move(0,.869*build,.489*build);
            f.scale((1-.408*build)*(1-hatch));
            f.figure(MILK);
            f.pop();
        }
        if(build>.001 && fly<1) {
            f.push();
            f.move(sx,h,0);
            f.rz(-.291*far);
            f.scale(s);
            f.ry(.246*sin(t*13));
            // Rear cryogenic tank, with bands and a pair of detach-ready boosters.
            f.push();
            f.move(0,-.412*(1-build),-.406);
            f.scale(build);
            f.cyl(0,1.463,0,.497,2.398,0xde642a);
            f.gem(0,2.661,0,.573,.629,.573,0xff9648);
            for(int i=0;i<3;i++) f.cyl(0,.434+.938*i,0,.513,.062,0xc15324);
            f.pop();
            for(int side=-1;side<=1;side+=2) {
                double split=smooth(.777,.935,t);
                f.push();
                f.move(side*(.691+1.59*(1-build)+split*1.657),-.61*split,-.327);
                f.rz(-.382*side*split);
                f.scale(build*(1-.84*split));
                f.cyl(0,1.196,0,.188,1.923,MILK);
                f.gem(0,2.117,0,.209,.46,.209,MILK);
                for(int i=0;i<4;i++)f.cyl(0,.236+i*.546,0,.196,.062,NAVY_BLUE);
                f.cyl(0,.119,0,.227,.18,INK);
                f.cyl(0,.022,0,.18,.05,GOLD);
                if(fire>.01){
                    double jet=fire*(.65+.144*sin(177*t+side));
                    f.gem(0,-.196*jet,0,.196,.788*jet,.196,PEACH);
                    f.gem(0,-.18*jet,.068,.123,.526*jet,.131,YELLOW);
                }
                f.pop();
            }
            // Delta wings with black heat shields, bright leading stripes and fins.
            for(int side=-1;side<=1;side+=2) {
                f.push();
                f.move(side*(1-build)*1.979,.042,0);
                f.scale(build);
                f.tri(.26*side,.27,.079, .26*side,1.783,.079, 1.629*side,.301,.079,INK);
                f.tri(.26*side,.383,.091, .26*side,1.633,.091, 1.486*side,.398,.091,MILK);
                f.rod(.3*side,.332,.13,1.537*side,.332,.13,.067,SILVER);
                f.rod(.592*side,1.21,.162,1.33*side,.439,.162,.053,RED);
                f.box(.843*side,.651,.13,.26,.112,.045,BLUE);
                f.gem(1.476*side,.465,.078,.111,.361,.102,MILK);
                f.gem(1.476*side,.781,.078,.059,.084,.061,side<0?RED:ICE);
                // Two fuselage shells close over the passenger.
                double u=.217+.421*(1-hatch);
                f.box(side*u,1.178,.194,.427,1.758,.514,MILK);
                f.box(side*u,.436,.429,.443,.216,.118,INK);
                f.box(side*u,.774,.463,.415,.149,.084,STEEL);
                f.rod(u*side,1.914,.173,side*(u-.139),2.308,.164,.183,MILK);
                f.cyl(.322*side,.216,.25,.157,.23,NAVY_BLUE);
                f.pop();
            }
            if(hatch>.001){
                f.push();
                f.move(0,1.837,.413);
                f.scale(hatch);
                f.gem(0,.502,-.24,.301,.542,.279,INK);
                f.box(0,.105,.064,.721,.395,.226,INK);
                for(int side=-1;side<=1;side+=2){
                    f.push();
                    f.move(side*.162,.128,.196);
                    f.rz(-.18*side);
                    f.box(0,0,0,.276,.183,.073,CYAN);
                    f.box(0,.031,.039,.221,.053,.024,ICE);
                    f.pop();
                }
                f.pop();
            }
            f.pop();
        }
        if(fire>.001) {
            double len=(.59+fly*2.14)*fire*(1-smooth(.864,.984,t));
            if(len>.001) {
                for(int i=-1;i<=1;i++) {
                    double l=len*(1+.183*sin(t*164+i))*(i==0?1:.711);
                    double x=sx+i*.32*s;
                    f.gem(x-.084*l,h-.193*l,.224*s,.204*s,.742*l,.191*s,0xff542b);
                    f.gem(x-.066*l,h-.153*l,.324*s,.169*s,.641*l,.142*s,GOLD);
                    f.gem(x-.035*l,h-.116*l,.382*s,.118*s,.498*l,.124*s,MILK);
                }
            }
            for(int i=0;i<15;i++) {
                double a=TAU*i/15,q=ramp(.437+.168*rand(i+11),.868+.132*rand(i+321),t);
                double r=out(q)*(.779+rand(i+38)*1.31);
                double y=.19+q*q*(.641+1.102*rand(i+127));
                double size=(.19+.303*rand(123+i))*sin(PI*q);
                if(size<.001)continue;
                f.ball(r*cos(a),y,r*sin(a),size,mix(0xff9947,i%2==0?0xfff7ea:0x989eb7,smooth(.04,.679,q)));
            }
            for(int i=0;i<17;i++){
                double q=(4*t+i/17.)%1,a=i*2.39996;
                double r=(.14+q*.961)*fire;
                double size=.044*(1-q)*fire*(1-far);
                f.gem(sx+r*cos(a),.128+1.62*q*(1+.26*sin(i)),r*sin(a),size,size*3,size,i%2==0?YELLOW:PEACH);
            }
            flash(f,.567,4.31,0,.46*sin(PI*ramp(.916,1,t)),ICE);
        }
    }

    private static final int NAVY_BLUE=0x344469;
}
