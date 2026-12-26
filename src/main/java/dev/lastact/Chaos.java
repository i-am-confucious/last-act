package dev.lastact;

import static java.lang.Math.*;
import static dev.lastact.Fx.*;
import static dev.lastact.Fx.TAU;

/** Five little catastrophes. Coordinates are relative to the victim's feet. */
final class Chaos {
    private static final int INK=0x171428, NAVY=0x30294b, STEEL=0x7384a4, CHROME=0xbfd9ee;
    private static final int MILK=0xfff6df, WHITE=0xffffff, LEMON=0xfff16a, GOLD=0xffbd25;
    private static final int ORANGE=0xff7b28, RED=0xff2949, ROSE=0xff529b, BLUSH=0xffb9be;
    private static final int VIOLET=0x8541f7, BLUE=0x4856f3, MINT=0x3dfade, ICE=0xbcfcff;

    static void draw(Fx f,int id,double t) {
        switch(id){
            case 15 -> cat(f,t);
            case 16 -> burger(f,t);
            case 17 -> grinder(f,t);
            case 18 -> goal(f,t);
            case 19 -> cabinet(f,t);
        }
    }

    private static double out(double x){return x*(2-x);}
    private static double pulse(double a,double b,double t){return sin(PI*ramp(a,b,t));}
    private static void oval(Fx f,double x,double y,double z,double w,double h,double d,int c){
        f.push(); f.move(x,y,z); f.scale(w,h,d); f.ball(0,0,0,1,c); f.pop();
    }
    private static void star(Fx f,double x,double y,double z,double r,int c){
        if(r<.001)return;
        f.gem(x,y,z,r,.208*r,.2*r,c);
        f.gem(x,y,z,.25*r,1.32*r,.2*r,c);
        f.gem(x,y,z+.088*r,.281*r,.36*r,.165*r,WHITE);
    }

    // A striped foreleg ends in a very large, deliberately soft paw.
    private static void paw(Fx f,double grip,double length){
        int fur=0xffa949;
        oval(f,0,-.41-length*.5,-.152,.494,.61+length*.5,.393,fur);
        for(int i=0;i<3;i++){
            double y=-.72-(.13+.32*i)*length;
            f.gem(0,y,.159,.47,.117,.093,0xcd5928);
        }
        oval(f,0,0,0,.774,.72,.319,MILK);
        oval(f,0,-.065,.313,.416,.327,.101,0xff808b);
        for(int j=-1;j<=1;j+=2) {
            oval(f,j*.258,-.189,.289,.208,.19,.12,0xff808b);
            f.gem(j*.274,-.101,.404,.079,.03,.018,BLUSH);
        }
        for(int i=0;i<4;i++) {
            double a=(i-1.5)*(.616-.037*grip);
            f.push();
            f.move(.872*sin(a),.904*cos(a)-.107-.17*grip,.149+.21*grip);
            f.rz(-a*.732); f.rx(.56*grip);
            oval(f,0,0,0,.286,.361,.249,MILK);
            oval(f,0,.037,.203,.177,.201,.081,0xff8498);
            f.gem(-.05,.13,.269,.064,.036,.022,BLUSH);
            f.pop();
        }
    }

    private static void yarn(Fx f,double radius,double phase) {
        if(radius<.004)return;
        f.push();
        f.rz(phase); f.ry(phase*.51);
        f.scale(radius);
        f.ball(0,0,0,.953,0xce2377);
        for(int i=0;i<8;i++){
            f.push();
            f.rz(i<4?.683:-.742); f.rx(i<4?.54:1.211);
            double h=(i%4-1.5)*.239,r=sqrt(1-h*h);
            for(int j=0;j<12;j++){
                double a=j*TAU/12,b=(j+1)*TAU/12;
                f.rod(r*cos(a),h,r*sin(a),r*cos(b),h,r*sin(b),.088,i%2==0?ROSE:0xff91b2);
            }
            f.pop();
        }
        f.pop();
    }
    private static void cat(Fx f,double t){
        double open=smooth(.012,.18,t)*(1-smooth(.739,.933,t));
        double reach=smooth(.135,.348,t), grab=smooth(.304,.424,t);
        double wind=smooth(.391,.529,t), slap=out(ramp(.551,.668,t));
        double back=smooth(.68,.851,t), wrap=smooth(.37,.534,t);
        double fly=ramp(.59,.881,t), pop=ramp(.853,.991,t);
        // A star-filled iris in the air is the far end of the sleeve.
        if(open>.001) {
            f.push();
            f.move(-1.39,2.774,-.83); f.ry(.25); f.rx(PI/2-.24); f.scale(open);
            f.cyl(0,0,0,.996,.089,0x281154);
            f.ring(0,.011,0,1.053,.096,VIOLET);
            f.ring(0,.094,0,.908,.038,0xd7baff);
            for(int i=0;i<21;i++) {
                double a=i*2.4+t*2.6,r=.95*sqrt(rand(300+i));
                f.gem(r*cos(a),.093,r*sin(a),.042,.04,.069,i%3==0?BLUSH:ICE);
            }
            f.pop();
            for(int i=0;i<8;i++){
                double a=TAU*i/8+3*t;
                star(f,-1.39+1.12*open*cos(a),2.774+1.13*open*sin(a),-.47,.136*open,i%2==0?MILK:ROSE);
            }
        }
        double x=-1.39+reach*1.09-wind*.627+slap*1.698, y=2.774-reach*1.49+wind*.269+slap*.684;
        double pawScale=reach*(1-back);
        if(pawScale>.001) {
            double px=x+(-1.39-x)*back,py=y+(2.774-y)*back;
            double dx=px+1.39,dy=py-2.774;
            f.push();
            f.move(px,py,-.65+.594*pawScale);
            f.rz(-atan2(dx,dy)-.47*reach+.78*wind-.236*slap);
            f.scale(pawScale); paw(f,grab*(1-slap),sqrt(dx*dx+dy*dy)*.699); f.pop();
        }
        double bx=.419*grab-.057*wind+1.73*fly,by=.932+.433*grab+.177*wind+3.91*fly-2.226*fly*fly;
        if(wrap<1){
            f.push();
            f.move(bx,by,.24+.36*grab); f.rz(.52*grab+4.05*wrap); f.ry(.78*grab);
            f.scale((1-.19*grab)*(1-wrap)); f.move(0,-.92,0); f.figure(ICE); f.pop();
        }
        if(wrap>.001 && pop<1){
            double r=(.485-.24*fly)*wrap*(1-out(pop));
            yarnAt(f,bx,by,r,t*18+fly*11);
            double xx=bx,yy=by;
            for(int i=1;i<=16;i++){
                double q=i/16.,X=bx-q*(1.02+1.15*fly),Y=by-q*(.71+fly)+.172*sin(10*q-34*t);
                f.rod(xx,yy,.519,X,Y,.519,.032*wrap*(1-pop),ROSE);
                xx=X; yy=Y;
            }
        }
        if(t>.57 && t<.78) {
            double q=ramp(.57,.78,t);
            for(int i=0;i<8;i++){
                double a=TAU*i/8,r=.416+out(q)*.85;
                star(f,.39+r*cos(a),1.61+r*sin(a),.672,.193*pulse(.57,.78,t),i%2==0?LEMON:MILK);
            }
        }
        if(pop>0){
            for(int i=0;i<11;i++) {
                double a=TAU*i/11,r=out(pop)*(.456+.716*rand(i+901));
                star(f,2.06+r*cos(a),3.186+r*sin(a)-pop*.57,.2,.207*(1-pop),i%3==0?ICE:ROSE);
            }
        }
    }
    private static void yarnAt(Fx f,double x,double y,double r,double angle){
        f.push(); f.move(x,y,.652); yarn(f,r,angle); f.pop();
    }

    private static void ingredient(Fx f,int i) {
        switch(i){
            case 0 -> {
                f.cyl(0,0,0,1.032,.284,0xd16a20);
                f.cyl(0,.083,0,1.083,.164,0xffb646);
                f.cyl(0,.169,0,1.051,.058,0xffcf79);
            }
            case 1 -> {
                f.cyl(0,0,0,1.045,.139,0x42a921);
                for(int j=0;j<16;j++){
                    f.push(); f.ry(TAU*j/16); f.move(0,.061*sin(3*j),.945);
                    f.rz(.649*sin(j*4)); f.rx(-.174+.349*cos(j*5));
                    f.box(0,0,0,.523,.124,.42,j%2==0?0x98ed36:0x51cc2a);
                    f.pop();
                }
            }
            case 2 -> {
                f.cyl(0,0,0,1.079,.304,0x7b321e);
                f.cyl(0,-.086,0,1.086,.105,0x51202a);
                for(int j=0;j<18;j++) {
                    f.push(); f.ry(TAU*j/18);
                    f.box(0,.068*cos(j*11),1.053,.223,.12,.081,j%3==0?0xb45221:0x5b2824);
                    f.pop();
                }
            }
            case 3 -> {
                f.ry(.237); f.box(0,0,0,1.799,.097,1.799,LEMON);
                for(int j=0;j<4;j++) {
                    f.ry(PI/2);
                    f.tri(.902,.048,.457, .902,.048,.9, .89,-.265,.857,GOLD);
                    f.tri(.902,.048,.457, .457,.048,.902, .89,-.265,.857,GOLD);
                    f.tri(.902,.048,.902, .457,.048,.902, .89,-.265,.857,LEMON);
                    f.rod(.633,-.01,.851,.847,-.201,.883,.067,GOLD);
                }
            }
            case 4 -> {
                for(int j=0;j<3;j++){
                    f.push(); f.ry(j*TAU/3);
                    f.cyl(0,.018*j,.508,.551,.159,0xf63423);
                    f.cyl(0,.076+.018*j,.508,.468,.043,0xff6a47);
                    for(int k=-1;k<=1;k++) f.gem(.168*k,.115+.018*j,.589,.043,.023,.082,0xffdc86);
                    f.pop();
                }
            }
            case 5 -> {
                for(int j=0;j<3;j++){
                    f.push(); f.ry(.446+TAU*j/3);
                    f.ring(0,0,.593,.43,.108,0xf3b8f8);
                    f.cyl(0,.08,.654,.309,.121,0x64a528);
                    f.cyl(0,.147,.654,.234,.031,0xc7e34a);
                    f.pop();
                }
            }
            case 6 -> {
                f.cyl(0,.03,0,1.077,.188,0xe58227);
                oval(f,0,.159,0,1.139,.541,1.139,0xffaa39);
                for(int j=0;j<32;j++){
                    double a=j*2.4,r=.985*sqrt((j+.48)/32.);
                    f.push(); f.ry(a); f.move(0,.139+.541*sqrt(1-r*r/1.298),r);
                    f.rx(.591*r); f.ry(j*.843);
                    f.gem(0,0,0,.042,.038,.091,0xffefd0); f.pop();
                }
            }
        }
    }
    private static final double[] LAND={.118,.206,.276,.353,.431,.506,.64};
    private static final double[] LAYER={.31,.565,.798,1.004,1.133,1.271,1.497};
    private static void burger(Fx f,double t) {
        double fold=smooth(.577,.64,t), impact=pulse(.617,.726,t), bounce=pulse(.682,.888,t);
        double end=smooth(.861,.994,t);
        if(end>.999)return;
        f.push();
        f.move(0,.275*bounce,0);
        f.rz(.148*bounce-.31*end); f.scale(1-end);
        double plate=out(ramp(0,.125,t));
        f.cyl(0,.072,0,1.298*plate,.13,ICE);
        f.ring(0,.13,0,1.332*plate,.108,MILK);
        f.scale(1+.164*impact,1-.255*impact+.116*bounce,1+.164*impact);
        double height=0;
        for(int i=0;i<7;i++){
            double lag=LAND[i]-t;
            double q=1-ramp(0,i==6?.168:.133,lag);
            if(q<=0)continue;
            double tilt=sin(PI*q);
            double sway=(i%2==0?-1:1)*(1-q);
            double x=sway*(i==6?.544:2.469);
            double y=LAYER[i]+(i==6?2.7*(1-q*q):.502*tilt-.062*pulse(LAND[i],LAND[i]+.074,t));
            f.push();
            f.move(x,y,0); f.rz(sway*.413); f.ry(sway*1.7);
            f.scale(out(q));
            ingredient(f,i); f.pop();
            if(i<6)height+=(i==0?.483:LAYER[i]-LAYER[i-1])*smooth(LAND[i]-.064,LAND[i],t);
        }
        if(fold<1){
            f.push();
            f.move(.112*sin(40*t),height,0);
            f.rz(.113*sin(38*t)); f.ry(.73*sin(20*t));
            f.scale(1+.234*fold,1-fold,1+.173*fold);
            f.figure(ICE); f.pop();
        }
        if(t>.653){
            double q=out(ramp(.653,.774,t));
            f.push(); f.move(-.067,2.039+1.49*(1-q),0); f.rz(.094-.16*bounce); f.scale(q);
            f.rod(0,-.19,0,0,1.072,0,.028,MILK);
            f.gem(0,1.079,0,.065,.065,.065,GOLD);
            f.box(.376,.746,0,.739,.481,.056,RED);
            f.tri(.739,.989,0,.739,.506,0,.937,.75,0,RED);
            for(int j=0;j<3;j++){
                f.box(.389,.66+.094*j,.041,j==1?.462:.363,.068,.052,j==1?LEMON:MILK);
            }
            f.pop();
        }
        f.pop();
        if(t>.624)for(int j=0;j<21;j++){
            double q=ramp(.624,.969,t),a=j*2.4,r=.794+out(q)*(.816+.946*rand(227+j));
            double y=1.143+q*(2.09+3.14*rand(109+j))-5.342*q*q;
            if(y<.04 || q>=1) continue;
            double s=(1-q)*(.094+.079*rand(319+j));
            if(j%3==0)star(f,r*cos(a),y,r*sin(a),s*1.61,LEMON);
            else{
                f.push(); f.move(r*cos(a),y,r*sin(a)); f.rz(q*11+j); f.ry(j*2.4+5*q);
                f.box(0,0,0,s*1.55,s*.782,s,j%2==0?0x9dea3e:RED); f.pop();
            }
        }
    }

    // A segmented machine bores diagonally toward the viewer. Its two tool
    // heads spin in opposite directions while the outer casing stays still.
    private static double boreX(double t){
        return -2.19+1.31*smooth(.08,.394,t)+1.53*smooth(.381,.731,t)+1.24*smooth(.725,.97,t)
                -.526*pulse(.173,.401,t);
    }
    private static double boreY(double t){
        return -1.43+2.94*smooth(.061,.326,t)+.372*sin(11.5*t+1.4)-3.19*smooth(.688,.944,t);
    }
    private static double boreZ(double t){
        return -2.52+3.17*smooth(.131,.717,t)-1.343*smooth(.731,.925,t);
    }
    private static void drill(Fx f,double t){
        double bite=smooth(.504,.614,t)*(1-smooth(.674,.81,t));
        f.push();
        f.rx(PI/2);
        f.cyl(0,-.282,0,1.058,.737,0xe0761b);
        f.cyl(0,-.063,0,1.111,.114,0x8c411b);
        f.cyl(0,.036,0,1.096,.145,INK);
        f.cyl(0,.119,0,.869,.038,0x50111e);
        f.ring(0,.134,0,.953,.098,ORANGE);
        f.ring(0,.154,0,.674,.079,RED);
        f.ring(0,.154,0,.442,.038,GOLD);
        f.cyl(0,.157,0,.381,.037,INK);
        f.pop();
        for(int i=0;i<12;i++) {
            f.push(); f.rz(TAU*i/12);
            f.box(0,1.036,.115,.453,.194,.208,i%2==0?GOLD:STEEL);
            f.gem(0,1.038,.224,.077,.072,.053,i%2==0?MILK:INK);
            f.box(0,1.07,-.26,.176,.106,.43,INK);
            f.pop();
        }
        for(int j=0;j<2;j++) {
            f.push();
            f.rz((j==0?14:-18)*t);
            int n=j==0?11:8;
            for(int i=0;i<n;i++){
                f.rz(TAU/n);
                double r=j==0?.893:.636, h=j==0?.228:.18;
                double tip=r-(j==0?.246:.192)-bite*(j==0?.156:.338);
                double z=j==0?.291:.202;
                double dx=(j==0?1:-1)*.194;
                f.tri(-h,r,z,h,r,z,dx,tip,z+.159,j==0?CHROME:ORANGE);
                f.tri(h,r,z,-.018,r-.059,z+.169,dx,tip,z+.159,j==0?WHITE:LEMON);
                f.tri(-h,r,z,-.018,r-.059,z+.169,dx,tip,z+.159,j==0?STEEL:RED);
                f.tri(-h,r,z,h,r,z,-.018,r-.059,z+.169,j==0?0x566078:0xaa3321);
            }
            f.pop();
        }
        for(int j=-1;j<=1;j+=2) {
            f.push(); f.move(.507*j,.974,.271); f.rz(.295*j);
            f.box(0,0,0,.709,.292,.286,INK);
            f.box(0,.014,.147,.524,.112,.072,RED);
            f.box(-.117*j,.018,.187,.165,.09,.027,LEMON);
            f.box(0,.163,.031,.763,.108,.367,GOLD);
            f.pop();
        }
        f.gem(0,1.123,.075,.22,.162,.207,ORANGE);
    }
    private static void grinder(Fx f,double t){
        double run=smooth(.054,.415,t), suck=smooth(.429,.595,t);
        if(suck<1) {
            double x=.846*run+(boreX(t)-.846)*suck;
            double y=.912+.149*abs(sin(39*t))*run+.192*run+(boreY(t)-.974)*suck;
            f.push();
            f.move(x,y,.428*run+.422*suck);
            f.rz(-.315*run+.148*sin(39*t)+suck*5); f.ry(.646*run+5*suck);
            f.scale(1-.086*run-.914*suck);
            f.move(0,-.913,0); f.figure(ICE); f.pop();
        }
        for(int k=5;k>=0;k--) {
            double u=t-.064*k,x=boreX(u),y=boreY(u),z=boreZ(u);
            if(y<-1.2)continue;
            f.push(); f.move(x,y,z);
            f.ry(.505+.328*cos(7.84*u)+.462*pulse(.257,.578,u));
            f.rx(-.23+.168*sin(9*u)+1.291*smooth(.681,.897,u));
            f.scale((1-k*.064)*(1-smooth(.809,.996,t)));
            if(k==0)drill(f,t);
            else{
                f.rx(PI/2);
                f.cyl(0,-.411,0,.84,1.052,INK);
                f.cyl(0,-.292,0,.969,.47,k%2==0?GOLD:0xf28724);
                f.cyl(0,-.068,0,1.006,.102,STEEL);
                f.ry(5.1*t+k);
                for(int i=0;i<8;i++) {
                    f.ry(TAU/8);
                    f.box(0,-.334,.958,.167,.392,.075,NAVY);
                    f.box(0,-.338,1.006,.078,.26,.045,i%2==0?RED:LEMON);
                }
            }
            f.pop();
        }
        for(int j=0;j<3;j++){
            double start=j==0?.115:j==1?.551:.762;
            double q=ramp(start,j==0?.565:j==1?.851:.989,t);
            if(q<=0||q>=1)continue;
            double x=boreX(start),z=boreZ(start);
            for(int i=0;i<21;i++){
                double a=i*2.4,r=.38+out(q)*(.813+1.284*rand(i+231));
                double h=(j==1?1.392:0)+q*(4.56+4.21*rand(i+412))-8.164*q*q;
                double s=(.089+.164*rand(i+134))*(1-q);
                if(h<0)continue;
                f.push(); f.move(x+r*cos(a),h,z+r*sin(a));
                f.rz(q*11+i); f.rx(q*5+i);
                if(j==1 && i%2==0)f.gem(0,0,0,.45*s,2.75*s,.38*s,LEMON);
                else f.box(0,0,0,1.31*s,.953*s,s,i%3==0?0xda904c:i%3==1?0xbf7042:0x845240);
                f.pop();
            }
        }
    }

    private static void boot(Fx f) {
        // Cuffed football sock, high-top cleat, contrast piping and studs.
        f.box(-.117,1.057,0,.631,.941,.664,MILK);
        f.box(-.117,1.507,0,.757,.199,.763,INK);
        f.box(-.117,1.433,0,.768,.08,.772,MINT);
        f.box(-.117,1.251,0,.646,.076,.681,VIOLET);
        f.box(.364,.126,0,1.838,.205,.824,INK);
        f.box(.364,.223,0,1.873,.102,.841,MINT);
        f.box(0,.583,0,1.048,.654,.831,VIOLET);
        f.box(.73,.425,0,1.058,.365,.793,BLUE);
        oval(f,1.217,.366,0,.361,.279,.417,VIOLET);
        f.rod(.281,.714,0,.949,.361,0,.294,VIOLET);
        for(int i=0;i<4;i++){
            f.box(.269+i*.164,.993-i*.095,0,.083,.09,.672,MILK);
            for(int j=-1;j<=1;j+=2) {
                f.box(-.391+.517*i,-.043,.293*j,.173,.188,.172,GOLD);
                f.rod(.223+i*.173,.883-i*.094,.427*j,.093+i*.174,.404,.428*j,.054,i%2==0?ROSE:LEMON);
            }
        }
        f.box(-.441,.913,0,.139,.265,.28,ROSE);
        f.box(1.315,.15,0,.265,.17,.758,INK);
    }
    private static void scoreboard(Fx f,boolean scored,double t) {
        f.box(0,0,0,2.024,.798,.239,INK);
        f.box(0,.371,.115,2.074,.068,.059,scored?GOLD:MINT);
        f.box(0,-.371,.115,2.074,.068,.059,scored?GOLD:MINT);
        for(int j=-1;j<=1;j+=2){
            f.box(.939*j,0,.141,.077,.727,.078,scored?GOLD:MINT);
            f.box(0,j*.096,.149,.094,.095,.039,MILK);
            int c=j<0?GOLD:ROSE;
            double x=j*.378;
            if(j<0 && scored){
                f.box(x,0,.15,.116,.542,.04,c);
                f.box(x-.062,.187,.15,.213,.086,.042,c);
                f.box(x,-.232,.15,.347,.087,.042,c);
            } else {
                for(int k=-1;k<=1;k+=2){
                    f.box(x+.146*k,0,.15,.093,.471,.04,c);
                    f.box(x,.23*k,.15,.365,.093,.04,c);
                }
            }
            for(int i=0;i<4;i++)f.box(j*.732,-.231+.152*i,.147,.069,.093,.04,(i+(int)(22*t))%3==0?WHITE:c);
        }
    }
    private static void goal(Fx f,double t){
        double aim=out(ramp(.012,.25,t)), kick=smooth(.238,.454,t);
        double leave=smooth(.474,.654,t), flight=out(ramp(.36,.637,t));
        double net=pulse(.615,.786,t), scored=ramp(.626,.989,t);
        double wall=aim*(1-smooth(.857,.988,t));
        if(wall>.002) {
            f.push();
            f.move(.631,0,-1.284); f.scale(wall);
            for(int side=-1;side<=1;side+=2){
                f.box(1.742*side,1.179,0,.137,2.36,.135,MINT);
                f.rod(1.742*side,2.323,0,1.742*side,.098,-1.056,.063,BLUE);
            }
            f.box(0,2.351,0,3.628,.144,.136,MINT);
            f.box(0,.06,-1.052,3.594,.112,.141,BLUE);
            for(int i=0;i<13;i++){
                double x=(i-6)*.29;
                double z=-.51-.756*net*(1-abs(x)/1.75);
                f.rod(x,2.296,-.062,x,1.135,z,.017,0x6e91bd);
                f.rod(x,1.135,z,x,.068,-1.056,.017,0x527b9e);
            }
            for(int i=1;i<=7;i++){
                double y=.29*i,z=-1.044*(1-y/2.32),sag=.743*net*(1-abs(y-1.16)/1.16);
                f.rod(-1.72,y,z,0,y,z-sag,.017,STEEL);
                f.rod(0,y,z-sag,1.72,y,z,.017,STEEL);
            }
            f.move(0,2.86+.144*net,-.183);
            f.scale(1+.289*net); scoreboard(f,scored>0,t);
            f.pop();
        }
        if(leave<1 && aim>.001){
            f.push();
            f.move(-1.796+.572*kick-1.311*leave,.686+.459*aim-.765*kick+.752*leave,.097);
            f.rz(-.52+.958*kick+.363*leave);
            f.ry(-.136);
            f.scale(1.042*aim*(1-leave)); boot(f); f.pop();
        }
        double x=.63*flight,y=.925+.369*flight+2.131*flight*(1-flight),z=-1.816*flight;
        if(flight<.63) {
            f.push(); f.move(x,y,z+.161);
            f.rz(-.054*sin(38*t)-4.71*flight);
            f.scale(1-smooth(0,.63,flight)); f.move(0,-.917,0); f.figure(LEMON); f.pop();
        }
        double orb=smooth(.36,.439,t)*(1-smooth(.628,.741,t));
        if(orb>.002) {
            f.push(); f.move(x,y,z-.363*net); f.rz(-flight*11); f.ry(flight*14);
            f.scale(.424*orb);
            f.ball(0,0,0,1,MILK);
            for(int i=0;i<3;i++){
                f.push();
                if(i==1)f.ry(PI/2);
                if(i==2)f.rx(PI/2);
                for(int k=-1;k<=1;k+=2) f.gem(0,0,.949*k,.538,.534,.126,INK);
                f.pop();
            }
            for(int i=0;i<4;i++){
                f.ry(PI/2);
                for(int j=-1;j<=1;j+=2)f.gem(.561,.578*j,.561,.24,.235,.24,INK);
            }
            f.pop();
        }
        if(t>.349 && t<.554)for(int i=0;i<11;i++){
            double a=TAU*i/11,r=.29+.813*out(ramp(.349,.554,t));
            star(f,r*cos(a),.969+r*sin(a),.366,pulse(.349,.554,t)*.165,i%2==0?GOLD:ICE);
        }
        if(scored>0)for(int i=0;i<61;i++){
            int sign=i%2==0?-1:1;
            double r=out(scored)*(.22+rand(371+i)*2.354);
            double X=.631+sign*(.86+r*cos(i*2.4)),Y=2.83+scored*(1.28+rand(i+277)*3.416)-5.551*scored*scored;
            double s=.077*(1-scored*scored);
            if(Y<.05)continue;
            f.push();f.move(X,Y,-1.184+scored*(.614+2.164*rand(i+811)));
            f.rz(9*scored+i); f.ry(11*scored+i);
            f.box(0,0,0,s,2.22*s,.253*s,i%4==0?GOLD:i%4==1?ROSE:i%4==2?MINT:BLUE);
            f.pop();
        }
    }

    private static void ticket(Fx f,double x,double y,double z,double a,double b,double s,int c){
        if(s<.005)return;
        f.push();f.move(x,y,z);f.rz(a);f.ry(b);f.scale(s);
        f.box(0,0,0,.348,.196,.021,c);
        f.box(.071,0,0,.019,.192,.035,INK);
        f.box(-.057,0,0,.078,.084,.029,MILK);
        for(int j=-1;j<=1;j+=2)f.box(j*.154,0,0,.024,.04,.031,INK);
        f.pop();
    }

    private static void cabinet(Fx f,double t){
        double enter=out(ramp(.027,.298,t)), pull=smooth(.267,.56,t), win=out(ramp(.543,.62,t));
        double quake=pulse(.578,.751,t), gone=smooth(.849,.994,t);
        double yaw=.209+.816*(1-enter)+.058*sin(39*t)*quake;
        double x=-1.39*(1-enter)-.27+.27*pull;
        double z=-.46-.92*(1-enter);
        if(pull<1) {
            f.push();
            f.move(1.027*enter*(1-pull)+.108*pull,.923+1.273*pull+.126*enter,
                   .748*enter*(1-pull)+.082*pull);
            f.rz(.267*enter-pull*6.46); f.ry(5*pull);
            f.scale(1-.814*pull);
            f.move(0,-.925,0); f.figure(LEMON); f.pop();
        }
        if(enter<.001 || gone>.999)return;
        f.push();
        f.move(x,.094*quake,z); f.ry(yaw); f.rz(.063*sin(54*t)*quake-.302*gone);
        f.scale(enter*(1-gone));
        // Deep bevels on the pedestal, chrome trim, illuminated ticket chute.
        f.box(0,.114,0,2.113,.208,1.39,INK);
        f.box(0,.764,-.052,1.941,1.244,1.188,VIOLET);
        f.box(0,.79,.541,1.804,1.133,.07,NAVY);
        for(int j=-1;j<=1;j+=2){
            f.box(j*.798,.785,.593,.086,1.128,.067,ROSE);
            f.box(j*.56,.361,.589,.194,.116,.074,INK);
            for(int i=0;i<3;i++)f.box(j*.576,.624+i*.114,.597,.236,.046,.038,STEEL);
        }
        f.box(0,.914,.595,.792,.41,.141,INK);
        f.box(0,.893,.662,.687,.137,.084,win>.5?LEMON:MINT);
        f.box(0,.879,.707,.577,.076,.046,INK);
        f.box(0,.557,.618,.294,.146,.09,ROSE);
        f.box(0,.565,.671,.228,.071,.042,GOLD);
        f.box(0,1.387,.057,2.121,.25,1.512,INK);
        f.box(0,1.357,.114,2.153,.107,1.481,MINT);
        f.box(0,1.527,.072,2.101,.055,1.471,BLUE);
        f.rod(-.563,1.53,.622,-.564+.093*sin(t*26),1.812,.673,.046,CHROME);
        f.ball(-.564+.093*sin(26*t),1.823,.673,.143,RED);
        for(int i=0;i<3;i++)f.cyl(.147+.245*i,1.581,.604,.107,.108,i==0?LEMON:i==1?ROSE:MINT);
        // Recessed display, illuminated marquee and '1UP' block lettering.
        f.box(0,2.219,-.181,1.892,1.417,.917,INK);
        f.box(0,2.267,.281,1.553,1.124,.065,BLUE);
        f.box(0,2.259,.317,1.425,1.014,.066,0x211e45);
        for(int i=0;i<9;i++)f.box(0,1.82+.931*((2*t+i/9.)%1),.357,1.369,.029,.01,0x393673);
        for(int j=-1;j<=1;j+=2){
            f.box(.957*j,2.342,-.122,.161,1.619,1.075,VIOLET);
            f.box(.969*j,2.352,.432,.097,1.634,.076,ROSE);
            for(int k=0;k<3;k++)f.rod(j*1.041,1.61+k*.367,-.478,j*1.041,1.998+k*.367,.324,.049,k==1?GOLD:MINT);
        }
        f.box(0,3.127,-.015,2.161,.553,1.38,NAVY);
        f.box(0,3.129,.675,2.111,.51,.093,INK);
        for(int j=-1;j<=1;j+=2){
            f.box(0,3.131+j*.245,.73,2.161,.059,.078,MINT);
            star(f,j*.802,3.146,.756,.123,ROSE);
        }
        f.box(-.458,3.13,.747,.095,.326,.063,LEMON);
        f.box(-.503,3.241,.747,.154,.086,.063,LEMON);
        f.box(-.444,3.005,.747,.257,.076,.063,LEMON);
        for(int j=-1;j<=1;j+=2)f.box(-.082+.121*j,3.13,.747,.076,.324,.063,ROSE);
        f.box(-.082,3.006,.747,.243,.076,.063,ROSE);
        f.box(.212,3.132,.747,.076,.324,.063,ICE);
        f.box(.455,3.193,.747,.076,.204,.063,ICE);
        for(int j=0;j<2;j++)f.box(.337,3.13+.127*j,.747,.257,.077,.063,ICE);
        if(win>.001){
            f.push();f.move(0,2.269,.408);f.scale(win);
            f.box(0,.174,0,.543,.284,.107,GOLD);
            f.box(0,.032,0,.351,.132,.107,ORANGE);
            f.box(0,-.135,0,.098,.238,.103,LEMON);
            f.box(0,-.243,0,.387,.093,.106,GOLD);
            f.box(0,-.327,0,.496,.081,.107,ORANGE);
            for(int j=-1;j<=1;j+=2){
                f.box(.334*j,.261,0,.113,.073,.062,LEMON);
                f.box(.396*j,.159,0,.082,.259,.076,LEMON);
                f.box(.321*j,.058,0,.226,.066,.073,LEMON);
                star(f,.524*j,.114*j,.041,.116,MILK);
            }
            star(f,0,.171,.067,.103,MILK);f.pop();
        }
        if(t>.579) {
            for(int j=0;j<3;j++) {
                int c=j==0?GOLD:j==1?ROSE:MINT;
                for(int i=0;i<11;i++) {
                    double u=(t-.58)*3.91-i*.084;
                    if(u<=0 || u>=1)continue;
                    double X=(j-1)*2.16*out(u)+.231*sin(9*u),Y=.897+u*(5.74+.877*j)-6.68*u*u;
                    if(j==1) { X=-1.212*out(u)+.257*sin(9*u); Y=.893+u*.239-.871*u*u; }
                    if(Y<.045)continue;
                    double angle=j==1 ? atan2(.239-1.742*u,-2.424*(1-u)+2.313*cos(9*u))
                                      : atan2(5.74+.877*j-13.36*u,(j-1)*4.32*(1-u)+2.079*cos(9*u));
                    ticket(f,X,Y,.79+.64*u+.106*j,angle,.466*sin(15*u),1-.68*smooth(.663,1,u),c);
                }
            }
            for(int i=0;i<17;i++) {
                double q=ramp(.59+.134*rand(i+753),.974,t);
                if(q<=0 || q>=1)continue;
                double r=.127+out(q)*(1.47+.874*rand(173+i));
                double X=r*cos(i*2.4),Y=.895+q*(3.87+3.51*rand(359+i))-5.654*q*q;
                if(Y<.052)continue;
                ticket(f,X,Y,.936+q*sin(i*2.4),q*12+i,q*8+i,1.12*(1-q*q),i%2==0?MILK:ROSE);
            }
        }
        f.pop();
    }
}
