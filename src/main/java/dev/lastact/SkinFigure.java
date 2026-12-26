package dev.lastact;

/**
 * Mesh for the local player's current skin. The client already expands legacy
 * skins into the standard square atlas, so these coordinates also scale to HD.
 * In effect space +Y is up, +Z is the front and the player's right is -X.
 */
final class SkinFigure {
    private static final int FRONT=0xffffff, BACK=0xd8d8d8, TOP=0xfafafa, BOTTOM=0xa8a8a8;
    private static final int LEFT=0xeaeaea, RIGHT=0xcacaca;

    // Zero draws complete head/body boxes. Riftblade requests the two sides separately.
    static void draw(Fx f,int side) {
        f.push();
        f.scale(.06,1.85/32.75,.06);
        f.move(0,.25,0);
        for(int layer=0;layer<=1;layer++) {
            double extra=.25*layer;
            part(f,32*layer,0,8,8,8,24,.5*layer,side);
            part(f,16,16+16*layer,8,12,4,12,extra,side);
            if(side<=0) limbs(f,-1,layer,extra);
            if(side>=0) limbs(f, 1,layer,extra);
        }
        f.pop();
    }

    private static void limbs(Fx f,int side,int layer,double extra) {
        // The sleeve/pants islands for each arm and leg are independent. Never
        // mirror the UVs or apply a negative scale to one side of the avatar.
        boolean right=side<0;
        int arm=f.slim?3:4;
        f.push();
        f.move(side*(4+arm*.5),22,0);
        f.rz(side*.104);
        f.rx(-.04);
        part(f,right?40:32+16*layer,right?16+16*layer:48,arm,12,4,-10,extra,0);
        f.pop();

        f.push();
        f.move(side*2.01,12.063,0);
        // Flare the feet slightly and keep the trousers just inside the
        // jacket at the waist, where two coplanar overlays would flicker.
        f.rz(side*.035);
        f.scale(1,1,.992);
        f.move(side*extra,-12,0);
        part(f,right?0:16-16*layer,right?16+16*layer:48,4,12,4,0,extra,0);
        f.pop();
    }

    private static void part(Fx f,int u,int v,int w,int h,int d,double bottom,double pad,int half) {
        double l=half>0?0:-w*.5-pad, r=half<0?0:w*.5+pad;
        double b=bottom-pad, t=bottom+h+pad, p=d*.5+pad, n=-p;
        int front=u+d, back=u+2*d+w, top=v+d, end=top+h;
        int lo=half>0?w/2:0, hi=half<0?w/2:0;

        // Each quad is CCW seen from outside. The back reads right to left
        // in model X. Its split therefore discards the opposite atlas half.
        quad(f,l,b,p, r,b,p, r,t,p, l,t,p, FRONT,front+lo,end,front+w-hi,top);
        quad(f,r,b,n, l,b,n, l,t,n, r,t,n, BACK,back+hi,end,back+w-lo,top);
        quad(f,l,t,p, r,t,p, r,t,n, l,t,n, TOP,front+lo,top,front+w-hi,v);
        quad(f,l,b,n, r,b,n, r,b,p, l,b,p, BOTTOM,front+w+lo,v,front+2*w-hi,top);
        // Reuse the base side island to cap each cut. Stop the overlay at the
        // cut edge rather than placing a second coplanar polygon over the cap.
        if(half<=0||pad==0) quad(f,l,b,n, l,b,p, l,t,p, l,t,n, LEFT,u,end,front,top);
        if(half>=0||pad==0) quad(f,r,b,p, r,b,n, r,t,n, r,t,p, RIGHT,front+w,end,back,top);
    }

    private static void quad(Fx f,double x0,double y0,double z0,double x1,double y1,double z1,
                             double x2,double y2,double z2,double x3,double y3,double z3,
                             int shade,int u0,int v0,int u1,int v1) {
        int index=f.count;
        f.face(x0,y0,z0,x1,y1,z1,x2,y2,z2,x3,y3,z3,shade);
        if(f.count==index)return; // A completely faded frame emits no vertices.
        f.textured.set(index);
        int i=index*8;
        float[] uv=f.uv;
        uv[i]=uv[i+6]=u0/64f;
        uv[i+2]=uv[i+4]=u1/64f;
        uv[i+1]=uv[i+3]=v0/64f;
        uv[i+5]=uv[i+7]=v1/64f;
    }
}
