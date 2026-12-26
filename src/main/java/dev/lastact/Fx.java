package dev.lastact;

import java.util.Arrays;
import java.util.BitSet;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import static java.lang.Math.*;

/** Local-space meshes. Reuse the buffers and all transform storage across frames. */
final class Fx {
    static final double TAU = 2 * PI;
    private final Matrix4fStack mat = new Matrix4fStack(32);
    private final Vector3f v = new Vector3f();
    private final double[] alpha = new double[32];
    private int level;
    int count;
    float[] xyz = new float[12*2048];
    int[] colors = new int[2048];
    int[] cookieColors;
    boolean useSkin, slim;
    final BitSet textured = new BitSet();
    float[] uv = new float[8*2048];

    Fx(){reset();}
    void reset() {
        mat.clear();
        level=count=0;
        alpha[0]=1;
        useSkin=slim=false;
        cookieColors=null;
        textured.clear();
    }
    void push(){mat.pushMatrix(); alpha[level+1]=alpha[level]; ++level;}
    void pop(){mat.popMatrix(); --level;}
    void fade(double a){alpha[level]*=clamp(a);}
    void move(double x,double y,double z){mat.translate((float)x,(float)y,(float)z);}
    void scale(double x,double y,double z){mat.scale((float)x,(float)y,(float)z);}
    void scale(double s){scale(s,s,s);}
    void rx(double x){mat.rotateX((float)x);}
    void ry(double y){mat.rotateY((float)y);}
    void rz(double z){mat.rotateZ((float)z);}

    static double clamp(double v){return max(0,min(1,v));}
    static double ramp(double start,double end,double t){return clamp((t-start)/(end-start));}
    static double smooth(double start,double end,double t){double u=ramp(start,end,t); return u*u*(3-2*u);}
    static double rand(int seed) {
        int x = seed+0x79a76e1d;
        x = (x ^ x>>>16)*0x7feb352d;
        x = (x ^ x>>>15)*0x846ca68b;
        return ((x ^ x>>>16) & 0x7fffffff) / 2147483648.;
    }
    static int mix(int a,int b,double t){
        double u=clamp(t),v=1-u;
        return ((int)(((a>>16)&255)*v+((b>>16)&255)*u)<<16) |
               ((int)(((a>>8)&255)*v+((b>>8)&255)*u)<<8) |
                (int)((a&255)*v+(b&255)*u);
    }
    private void point(int i,double x,double y,double z){
        mat.transformPosition((float)x,(float)y,(float)z,v);
        xyz[i]=v.x; xyz[i+1]=v.y; xyz[i+2]=v.z;
    }
    void face(double x,double y,double z,double a,double b,double c,
                      double i,double j,double k,double p,double q,double r,int rgb){
        int opacity=(int)(alpha[level]*255+.5);
        if(opacity<=0)return;
        if(count==colors.length){
            colors=Arrays.copyOf(colors,count*2); xyz=Arrays.copyOf(xyz,count*24);
            uv=Arrays.copyOf(uv,count*16);
        }
        int n=count*12;
        point(n,x,y,z); point(n+3,a,b,c); point(n+6,i,j,k); point(n+9,p,q,r);
        colors[count++]=opacity<<24|(rgb & 0xffffff);
    }
    void tri(double x,double y,double z,double a,double b,double c,double i,double j,double k,int rgb){
        face(x,y,z,a,b,c,i,j,k,i,j,k,rgb);
    }
    void box(double x,double y,double z,double w,double h,double d,int rgb){
        double l=x-w/2,r=x+w/2,b=y-h/2,t=y+h/2,n=z-d/2,p=z+d/2;
        face(l,b,p,r,b,p,r,t,p,l,t,p,rgb);
        face(l,b,n,r,b,n,r,t,n,l,t,n,mix(rgb,0x1d1538,.19));
        face(l,b,n,l,b,p,l,t,p,l,t,n,mix(rgb,0x151431,.13));
        face(r,b,n,r,b,p,r,t,p,r,t,n,mix(rgb,0x181027,.29));
        face(l,t,p,r,t,p,r,t,n,l,t,n,mix(rgb,0xffffff,.18));
        face(l,b,p,r,b,p,r,b,n,l,b,n,mix(rgb,0x110926,.38));
    }
    void rod(double x,double y,double z,double a,double b,double c,double r,int rgb){
        double dx=a-x,dy=b-y,dz=c-z, horizontal=sqrt(dx*dx+dz*dz);
        double len=sqrt(horizontal*horizontal+dy*dy);
        if(len<.00001 || r<=0)return;
        push(); move(x+dx*.5,y+dy*.5,z+dz*.5);
        ry(atan2(dx,dz)); rx(atan2(horizontal,dy));
        box(0,0,0,2*r,len,2*r,rgb); pop();
    }
    void gem(double x,double y,double z,double w,double h,double d,int rgb) {
        for(int i=0;i<4;i++){
            double a=i*PI*.5, b=a+PI*.5;
            double u=x+cos(a)*w, v=z+sin(a)*d, p=x+cos(b)*w, q=z+sin(b)*d;
            int col=i==1?mix(rgb,0xffffff,.27):mix(rgb,0x1c0e35,.08*i);
            tri(u,y,v,p,y,q,x,y+h,z,col);
            tri(u,y,v,p,y,q,x,y-h,z,mix(col,0x140928,.23));
        }
    }
    void ball(double x,double y,double z,double r,int rgb) {
        if(r<=0)return;
        for(int j=0;j<6;j++){
            double a=PI*j/6,b=PI*(j+1)/6;
            double y1=y+r*cos(a),y2=y+r*cos(b),w=r*sin(a),d=r*sin(b);
            for(int i=0;i<8;i++){
                double u=i*PI/4,l=u+PI/4, X=cos(u),Z=sin(u),U=cos(l),V=sin(l);
                double lit=.35*cos((a+b)/2)+.21*sin((a+b)/2)*sin(u+1)-.08;
                face(x+w*X,y1,z+w*Z, x+w*U,y1,z+w*V, x+d*U,y2,z+d*V, x+d*X,y2,z+d*Z,
                     mix(rgb,lit>0?0xffffff:0x150c27,abs(lit)*.74));
            }
        }
    }
    void cyl(double x,double y,double z,double r,double h,int rgb) {
        double t=y+h/2,b=y-h/2;
        for(int i=0;i<12;i++){
            double a=i*TAU/12, u=a+TAU/12, X=x+r*cos(a),Z=z+r*sin(a),U=x+r*cos(u),V=z+r*sin(u);
            face(X,t,Z,U,t,V,U,b,V,X,b,Z,mix(rgb,0x18112f,.16+.16*cos(a+.74)));
            tri(X,t,Z,U,t,V,x,t,z,mix(rgb,0xffffff,.17));
            tri(X,b,Z,U,b,V,x,b,z,mix(rgb,0x130927,.26));
        }
    }
    void ring(double x,double y,double z,double r,double thickness,int rgb){
        if(r<=0||thickness<=0)return;
        double inner=max(0,r-thickness*.5),outer=r+thickness*.5,t=y+thickness*.5,b=y-thickness*.5;
        int n=r<.55?16:24;
        for(int i=0;i<n;i++){
            double a=TAU*i/n,u=TAU*(i+1)/n;
            double X=x+outer*cos(a),Z=z+outer*sin(a),U=x+outer*cos(u),V=z+outer*sin(u);
            double l=x+inner*cos(a),m=z+inner*sin(a),p=x+inner*cos(u),q=z+inner*sin(u);
            face(l,t,m,p,t,q,U,t,V,X,t,Z,mix(rgb,0xffffff,.14));
            face(l,b,m,p,b,q,U,b,V,X,b,Z,mix(rgb,0x240d3a,.15));
            face(X,t,Z,U,t,V,U,b,V,X,b,Z,rgb);
            face(l,t,m,p,t,q,p,b,q,l,b,m,mix(rgb,0x230a43,.15));
        }
    }
    // A faceted, masked afterimage, split down the middle for the blade effect.
    void figure(int rgb){
        if(useSkin){SkinFigure.draw(this,0); return;}
        half(-1,rgb); half(1,rgb);
    }
    void half(int s,int rgb){
        if(useSkin){SkinFigure.draw(this,s); return;}
        push(); scale(s,1,1);
        int dark=mix(rgb,0x130d35,.68), light=mix(rgb,0xffffff,.54), edge=mix(rgb,0x23103e,.32);
        box(.135,.42,0,.231,.76,.265,edge);
        box(.135,.104,.037,.252,.17,.36,dark);
        box(.135,.59,.139,.18,.29,.025,rgb);
        box(.135,.995,0,.27,.54,.34,rgb);
        box(.152,1.234,0,.304,.236,.389,light);
        box(.142,.803,0,.284,.118,.362,dark);
        box(.126,1.581,0,.252,.47,.457,rgb);
        box(.127,1.808,-.015,.254,.071,.462,light);
        box(.127,1.564,.233,.254,.155,.04,dark);
        box(.112,1.585,.257,.182,.037,.02,0xffffff);
        box(.247,1.565,0,.079,.219,.234,edge);
        push(); move(.389,1.21,0); rz(.134);
        box(0,-.228,0,.205,.635,.274,edge);
        box(0,.015,0,.266,.257,.35,rgb);
        box(0,-.433,.027,.242,.203,.28,light); pop();
        if(s==1)gem(0,1.17,.218,.099,.135,.046,0xffffff);
        pop();
    }
}
