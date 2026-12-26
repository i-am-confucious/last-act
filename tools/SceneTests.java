package dev.lastact;

import java.util.*;

public final class SceneTests {
    private static void check(boolean ok,String message){
        if(!ok) throw new AssertionError(message);
    }
    public static void main(String[] args){
        var k=new KillTracker<Object>();
        Object a=new Object(),b=new Object();
        k.damage(a,true,100);
        check(!k.death(b,101),"unrelated player");
        check(k.death(a,101),"direct damage");
        check(!k.death(a,102),"duplicate");
        k.clear();
        k.damage(a,true,0);
        k.damage(a,false,1);
        check(!k.death(a,2),"different last hit");
        k.clear();
        k.damage(a,true,0);
        k.reset(a);
        check(!k.death(a,1),"totem");
        k.clear();
        k.damage(a,true,0);
        check(!k.death(a,900_000_000L),"old hit");
        k.clear();
        k.damage(a,true,0);
        k.credit(a,false,1);
        check(!k.death(a,2),"other killer named");
        k.clear();
        k.credit(a,true,0);
        check(k.death(a,10),"server credit without damage");
        k.clear();
        k.damage(a,true,0);
        k.clear();
        check(!k.death(a,2),"world change");
        int last=-1;
        for(int bag=0;bag<50;bag++){
            Set<Integer> ids=new HashSet<>();
            for(int i=0;i<15;i++){
                int id=LastAct.next();
                check(id!=last && ids.add(id),"shuffle repeat"); last=id;
            }
        }
        Fx f=new Fx();
        int max=0;
        for(int i=0;i<15;i++){
            long n=0;
            for(int frame=0;frame<=240;frame++){
                f.reset(); Scenes.draw(f,i,frame/240.);
                for(int j=0;j<f.count*12;j++)check(Float.isFinite(f.xyz[j]),"invalid vertex");
                n+=f.count;
                max=Math.max(max,f.count);
            }
            check(n>10000,"empty scene "+i);
        }
        System.out.println("Kill evidence, shuffle and 3,615 frames passed. Peak quads: "+max);
    }
}
