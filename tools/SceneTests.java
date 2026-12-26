package dev.lastact;

import java.util.*;
import java.nio.file.*;

public final class SceneTests {
    private static void check(boolean ok,String message){
        if(!ok) throw new AssertionError(message);
    }
    private static void settings() throws Exception {
        Path file=Files.createTempFile("crystaloreo-test",".properties");
        try {
            Files.writeString(file,"selected=9\nshuffle=false\nsound=false\nmenuKey=84\nupdates=false\n");
            var s=new Settings(file);
            check(s.selected==9 && !s.shuffle && !s.sound && s.menuKey==84 && !s.updates,"legacy settings");
            check(s.focus && s.crystalPercent==100 && s.lengthPercent==130,"new defaults");
            check(s.changedVersion("1.1.0") && !s.changedVersion("1.1.0"),"install receipt once");
            s.crystalPercent=45; s.lengthPercent=175; s.focus=false; s.save();
            var read=new Settings(file);
            check(!read.changedVersion("1.1.0") && read.changedVersion("1.2.0"),"remembered release");
            check(read.crystalPercent==45 && read.lengthPercent==175 && !read.focus && read.selected==9,"persistence");
            Files.writeString(file,"crystalPercent=-90\nlengthPercent=300\nmenuKey=x\n");
            var bounds=new Settings(file);
            check(bounds.crystalPercent==25 && bounds.lengthPercent==200 && bounds.menuKey==75,"value bounds");
        } finally {Files.deleteIfExists(file);}
    }
    private static void camera(){
        check(Focus.weight(0,3)==0 && Focus.weight(Focus.LEAD,3)==1,"lead");
        check(Focus.weight(3+Focus.LEAD,3)==0 && Focus.weight(2,3)==1,"return");
        check(!Focus.moved(179.98f,1,-179.98f,1) && Focus.moved(0,0,2,0),"manual release");
        var natural=Focus.compose(1,4,-2,45,19,0,1);
        check(natural.yaw()==45 && natural.pitch()==19 && natural.pullback()==0,"no focus");
        var target=Focus.compose(1,0,0,0,0,1,1);
        check(target.yaw()==-90 && target.pitch()==0 && target.pullback()>2,"point blank");
        for(int n=0;n<360;n++){
            double a=Math.toRadians(n);
            var shot=Focus.compose(-3*Math.sin(a),1,3*Math.cos(a),85,0,1,1);
            check(Math.abs(Focus.wrap(shot.yaw()-n))<.001 && shot.pitch()<0,"all angles");
            check(Math.abs(shot.yaw()-85)<=180.01 && shot.pullback()>0 && shot.pullback()<=2.85f,"limits");
        }
    }
    public static void main(String[] args) throws Exception {
        settings();camera();
        var returns=new ReturnCheck();
        check(!returns.changed(true,0),"initial foreground");
        check(!returns.changed(false,10) && !returns.changed(true,3_600_009L),"less than an hour");
        check(!returns.changed(false,4_000_000L) && !returns.changed(false,4_100_000L),"duplicate loss");
        check(returns.changed(true,7_600_000L),"full hour away");
        check(!returns.changed(true,8_000_000L) && !returns.changed(true,25_000_000L),"no periodic polling");
        check(!returns.changed(false,30_000_000L) && returns.changed(true,49_000_000L),"next long absence");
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
            for(int i=0;i<Scenes.NAMES.length;i++){
                int id=CrystalOreo.next();
                check(id!=last && ids.add(id),"shuffle repeat"); last=id;
            }
        }
        Fx f=new Fx();
        int max=0;
        check(Scenes.NAMES.length==25 && Scenes.IMPACT.length==25 && Scenes.SECONDS.length==25,"catalog");
        for(int i=0;i<Scenes.NAMES.length;i++){
            long n=0;
            for(int frame=0;frame<=240;frame++){
                f.reset(); Scenes.draw(f,i,frame/240.);
                for(int j=0;j<f.count*12;j++)check(Float.isFinite(f.xyz[j]),"invalid vertex");
                n+=f.count;
                max=Math.max(max,f.count);
            }
            check(n>10000,"empty scene "+i);
        }
        System.out.println("Settings, focus, kill evidence, shuffle and "+Scenes.NAMES.length*241+" frames passed. Peak quads: "+max);
    }
}
