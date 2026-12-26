package dev.lastact;

/** Mesh tests run entirely offline and never need a player's skin file. */
final class SkinTests {
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
    }

    // Atlas coordinates in the order bottom-left, bottom-right, top-right, top-left.
    private static void region(Fx f,int quad,int u0,int v0,int u1,int v1){
        int[] expected={u0,v0,u1,v0,u1,v1,u0,v1};
        for(int k=0;k<8;k++)check(f.uv[quad*8+k]*64==expected[k],"skin UV on face "+quad);
    }

    private static void outward(Fx f,int first){
        float[] v=f.xyz;
        double cx=0,cy=0,cz=0;
        for(int i=first*12;i<(first+6)*12;i+=3){
            cx+=v[i]; cy+=v[i+1]; cz+=v[i+2];
        }
        for(int q=first;q<first+6;q++){
            int i=12*q;
            double ax=v[i+3]-v[i],ay=v[i+4]-v[i+1],az=v[i+5]-v[i+2];
            double bx=v[i+9]-v[i],by=v[i+10]-v[i+1],bz=v[i+11]-v[i+2];
            double x=v[i]-cx/24,y=v[i+1]-cy/24,z=v[i+2]-cz/24;
            check((ay*bz-az*by)*x+(az*bx-ax*bz)*y+(ax*by-ay*bx)*z>0,"inverted skin face "+q);
        }
    }

    private static void figure(boolean slim){
        Fx f=new Fx();
        f.useSkin=true; f.slim=slim;
        f.figure(0xabcdef);
        check(f.count==72 && f.textured.cardinality()==72,"six body parts and their outer layers");
        int w=slim?3:4;
        region(f,0,8,16,16,8); region(f,1,24,16,32,8);
        region(f,2,8,8,16,0); region(f,3,16,0,24,8);
        region(f,4,0,16,8,8); region(f,5,16,16,24,8);
        region(f,6,20,32,28,20); region(f,12,44,32,44+w,20);
        region(f,18,4,32,8,20); region(f,24,36,64,36+w,52); region(f,30,20,64,24,52);
        region(f,36,40,16,48,8); region(f,42,20,48,28,36); region(f,48,44,48,44+w,36);
        region(f,54,4,48,8,36); region(f,60,52,64,52+w,52); region(f,66,4,64,8,52);
        for(int q=0;q<72;q+=6){
            outward(f,q);
            check(f.colors[q]==0xffffffff && f.colors[q+4]!=0xffffffff,"neutral front and shaded sides");
        }
        check(f.xyz[0]<0 && f.xyz[3]>0 && f.xyz[2]>0 && f.xyz[7]>f.xyz[1],"forward, upright face");
        check(Math.abs(f.xyz[12*12+3]-f.xyz[12*12])>.17,"arm geometry present");
        for(int s=-1;s<=1;s+=2){
            f.reset(); f.useSkin=true; f.slim=slim;
            f.half(s,0);
            check(f.count==46 && f.textured.cardinality()==46,"sealed split with no duplicate overlay cap");
            int dx=s<0?0:4;
            region(f,0,8+dx,16,12+dx,8);
            region(f,1,28-dx,16,32-dx,8);
            region(f,6,20+dx,32,24+dx,20);
            region(f,24,40+dx,16,44+dx,8);
            int seam=s<0?3:0;
            check(f.xyz[seam]==0 && f.xyz[24*12+seam]==0,"head joins exactly");
            for(int i=0;i<f.count*12;i+=3)check(s*f.xyz[i]>=0,"geometry crossed the split");
        }
    }

    static void run(){
        figure(false); figure(true);
        Fx f=new Fx();
        f.useSkin=true; f.slim=true; f.fade(.5);
        for(int i=0;i<36;i++)f.figure(0);
        check(f.count==2592 && f.textured.cardinality()==2592 && f.uv.length>=8*f.count,"grown buffers");
        check((f.colors[0]>>>24)==128,"effect opacity retained");
        region(f,35*72+60,52,64,55,52);
        f.useSkin=false; f.figure(0xffdd44);
        check(f.count>2592 && f.textured.cardinality()==2592,"mixed output tags");
        f.reset();
        check(!f.useSkin && !f.slim && f.textured.isEmpty(),"subsequent frame has ordinary figures");
        f.box(0,0,0,1,1,1,0); f.fade(0); f.useSkin=true; f.figure(0);
        check(f.count==6 && f.textured.isEmpty(),"hidden skin cannot tag the preceding prop");
        for(int id=0;id<Scenes.NAMES.length;id++) {
            boolean visible=false;
            for(int frame=0;frame<=60;frame++) {
                f.reset(); f.useSkin=true; f.slim=(frame&1)!=0;
                Scenes.draw(f,id,frame/60.);
                visible|=!f.textured.isEmpty();
                check(f.textured.length()<=f.count,"skin tag without geometry");
                for(int q=f.textured.nextSetBit(0);q>=0;q=f.textured.nextSetBit(q+1)){
                    for(int i=q*8;i<q*8+8;i++)check(f.uv[i]>=0 && f.uv[i]<=1,"invalid UV");
                    for(int i=q*12;i<q*12+12;i++)check(Float.isFinite(f.xyz[i]),"invalid skin position");
                }
            }
            check(visible,"missing local figure in "+Scenes.NAMES[id]);
        }
    }
}
