package dev.lastact;

import java.util.*;
import java.nio.file.*;
import static dev.lastact.OreoCraft.Shortcut.*;
import static org.lwjgl.glfw.GLFW.*;
import dev.lastact.mixin.CameraAccess;
import net.minecraft.util.math.Vec3d;

public final class SceneTests {
    private static void check(boolean ok,String message){
        if(!ok) throw new AssertionError(message);
    }
    private static void settings() throws Exception {
        Path file=Files.createTempFile("oreocraft-test",".properties");
        try {
            Files.writeString(file,"selected=9\nshuffle=false\nsound=false\nmenuKey=84\nupdates=false\n");
            var s=new Settings(file);
            check(s.selected==9 && !s.shuffle && !s.sound && s.menuKey==84 && !s.updates,"legacy settings");
            check(s.rotation.equals(Rotation.all()),"legacy config includes new effects");
            s.rotation=Rotation.parse("5,12,25");
            check(s.myDeath && s.focus && s.crystalPercent==100 && s.lengthPercent==130,"new defaults");
            check(s.changedVersion("1.1.0") && !s.changedVersion("1.1.0"),"install receipt once");
            s.crystalPercent=45; s.lengthPercent=175; s.focus=false; s.myDeath=false; s.save();
            var read=new Settings(file);
            check(read.rotation.equals(s.rotation) && !read.shuffle,"custom list survives pinning and restart");
            check(!read.changedVersion("1.1.0") && read.changedVersion("1.2.0"),"remembered release");
            check(read.crystalPercent==45 && read.lengthPercent==175 && !read.focus && !read.myDeath && read.selected==9,"persistence");
            Files.writeString(file,"crystalPercent=-90\nlengthPercent=300\nmenuKey=x\n");
            var bounds=new Settings(file);
            check(bounds.crystalPercent==25 && bounds.lengthPercent==200 && bounds.menuKey==75,"value bounds");
        } finally {Files.deleteIfExists(file);}
    }
    private static void checkChoices(Settings s,boolean kills){
        check(s.enabled==kills,"legacy enabled controls Kills independently");
        check(!s.shuffle && s.selected==12 && s.rotation.equals(Rotation.parse("5,12,25")),"preserve effect selection");
        check(s.compact && s.focus && !s.sound && s.lengthPercent==175,"preserve effect controls");
        check(s.crystalPercent==45 && s.menuKey==84 && !s.updates,"preserve scale, key and update preference");
    }
    private static void disabledHooks(){
        // With master off even a preview or packet callback must exit before accessing the client.
        OreoCraft.damage(null);
        OreoCraft.message(null);
        OreoCraft.status(null);
        OreoCraft.preview(0);
        OreoCraft.frameCamera();
        OreoCraft.render(null,null);
        OreoCraft.indicator(null);
        check(OreoCraft.focusAmount()==0 && !OreoCraft.replaced(null),"vanilla camera and player rendering");
        check(OreoCraft.crystalScale()==1f,"vanilla crystal size while bypassed");
        check(!OreoCraft.showingDeath() && OreoCraft.deathShift()==0,"no self camera during bypass");
        check(!OreoCraft.canCheck(),"no update checks during bypass");
        check(!OreoCraft.key(0,75,0),"ignore the default key after remapping");
        check(!OreoCraft.key(0,OreoCraft.settings.menuKey,14),"ignore Ctrl+Alt+Super shortcuts");
        check(OreoCraft.shortcut(84,0)==MENU && OreoCraft.shortcut(84,GLFW_MOD_CONTROL)==TOGGLE,"can re-enable");
        check(OreoCraft.shortcut(84,GLFW_MOD_SHIFT)==NONE,"no previews while off");
    }
    private static void masterSwitch() throws Exception {
        Settings previous=OreoCraft.settings;
        Path file=Files.createTempFile("oreocraft-master-test",".properties");
        try {
            for(boolean kills:new boolean[]{false,true}){
                Files.writeString(file,"enabled="+kills+"\nselected=12\nshuffle=false\nrotation=5,12,25\n"
                        +"compact=true\nfocus=true\nsound=false\nlengthPercent=175\n"
                        +"crystalPercent=45\nmenuKey=84\nupdates=false\n");
                OreoCraft.settings=new Settings(file);
                check(OreoCraft.settings.master,"old configs default to master on");
                check(OreoCraft.shortcut(84,GLFW_MOD_CONTROL|GLFW_MOD_CAPS_LOCK)==TOGGLE,"Ctrl + remapped menu key");
                check(OreoCraft.shortcut(84,GLFW_MOD_SHIFT)==PREVIEW,"preview shortcut");
                check(OreoCraft.shortcut(84,GLFW_MOD_CONTROL|GLFW_MOD_SHIFT)==NONE,"ignore mixed shortcuts");
                checkChoices(OreoCraft.settings,kills);
                check(OreoCraft.crystalScale()==.45f,"crystal scaling independent of Kills");

                OreoCraft.setMaster(false);
                check(!OreoCraft.settings.master,"immediate master bypass");
                checkChoices(OreoCraft.settings,kills);
                disabledHooks();
                OreoCraft.settings=new Settings(file);
                check(!OreoCraft.settings.master,"master bypass survives restart");
                checkChoices(OreoCraft.settings,kills);
                disabledHooks();

                OreoCraft.setMaster(true);
                check(OreoCraft.settings.master && OreoCraft.crystalScale()==.45f,"restore saved scale immediately");
                checkChoices(OreoCraft.settings,kills);
                var restored=new Settings(file);
                check(restored.master,"master restored on disk");
                checkChoices(restored,kills);
            }
            Files.writeString(file,"master=false\nupdates=true\n");
            OreoCraft.settings=new Settings(file);
            check(OreoCraft.shortcut(GLFW_KEY_K,GLFW_MOD_CONTROL)==TOGGLE,"default Ctrl + K");
        } finally {
            OreoCraft.settings=previous;
            Files.deleteIfExists(file);
        }
    }
    private static void rotations(){
        var rotation=new Rotation();
        BitSet allowed=Rotation.all();
        check(Rotation.parse("-1,10000,oops").equals(allowed),"invalid IDs");
        check(Rotation.encode(allowed).equals("all"),"default includes future scenes");
        check(Rotation.encode(Rotation.parse("25,0,25,101,1")).equals("0,1,25"),"stable IDs");
        for(String raw:List.of("all","5,25","1,7,8,12,25","25")){
            allowed=Rotation.parse(raw);
            int last=-1;
            for(int bag=0;bag<50;bag++){
                BitSet played=new BitSet();
                for(int i=0;i<allowed.cardinality();i++){
                    int id=rotation.next(allowed);
                    check(allowed.get(id) && !played.get(id),"included once");
                    check(id!=last || allowed.cardinality()==1,"bag boundary");
                    played.set(id); last=id;
                }
                check(played.equals(allowed),"rotation completeness");
            }
        }
        allowed=Rotation.all();
        rotation.next(allowed);
        allowed.clear();allowed.set(25);
        check(rotation.next(allowed)==25,"removed items leave the queue immediately");
    }
    private static void burst(){
        Fx f=new Fx();
        Scenes.draw(f,25,.50);
        int cream=0;
        float lo=0,hi=0,back=0,front=0;
        for(int i=0;i<f.count;i++){
            if((f.colors[i]&0xffffff)==0xfff6d9)cream++;
            lo=Math.min(lo,f.xyz[12*i]); hi=Math.max(hi,f.xyz[12*i]);
            back=Math.min(back,f.xyz[12*i+2]); front=Math.max(front,f.xyz[12*i+2]);
        }
        check(cream>=6*OreoBurst.COOKIES,"cream filling");
        check(lo< -2 && hi>2 && back< -1.6 && front>1.6,"cookies spread in 3D");
        f.reset();Scenes.draw(f,25,1);check(f.count==0,"clean exit");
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
    private static void deathView(){
        var session=new DeathView.Session();
        var first=new Object();
        var second=new Object();
        var screen=new Object();
        check(!session.enter(first,null),"totem or instant respawn");
        check(session.enter(first,screen) && session.current(first,screen),"enter death view");
        check(!session.enter(first,screen) && !session.enter(first,new Object()),"one effect per life");
        check(!session.current(first,null) && !session.current(null,screen),"leave screen or disconnect");
        check(!session.current(second,screen) && !session.enter(second,screen),"respawn with stale screen");
        check(session.enter(second,new Object()),"new life can have its own finisher");
        class Lens implements CameraAccess {
            Vec3d pos;
            float yaw,pitch,retreat;
            float limit=10;
            boolean wall;
            public void lastact$setPos(Vec3d pos){this.pos=pos;}
            public void lastact$setRotation(float yaw,float pitch){this.yaw=yaw;this.pitch=pitch;}
            public float lastact$clipToSpace(float request){
                return Math.min(request,wall && yaw==0?.2f:limit);
            }
            public void lastact$moveBy(float forward,float up,float right){retreat=-forward;}
        }
        Lens lens=new Lens();
        Vec3d eye=new Vec3d(10,65.62,20),feet=new Vec3d(10,64,20);
        var open=DeathView.choose(lens,feet,0,1);
        check(open.distance==4.25f && open.pitch>0 && open.yaw==0,"pull back from the player");
        open.frame(lens,eye,0,89,0);
        check(lens.pos.equals(eye) && lens.pitch==89 && lens.retreat==0,"unchanged at entry");
        open.frame(lens,eye,0,89,1);
        check(lens.pos.y>65 && lens.retreat==4.25f && lens.pitch==11,"ignore steep combat pitch");
        check(Math.cos(open.facing())<-.99,"face the lens");
        lens.wall=true;
        var corner=DeathView.choose(lens,feet,0,.58);
        check(corner.yaw!=0 && corner.distance>2 && corner.distance<2.5,"compact, alternative angle");
        lens.limit=.9f;
        corner.frame(lens,eye,0,-85,1);
        check(lens.retreat==.9f,"new obstacle during playback");
        for(int width:new int[]{320,440,640,960,1280}){
            float shift=DeathView.shift(width,Math.max(240,width*9/16));
            check(shift<1 && shift*width/2>100,"clear of the respawn controls");
        }
        for(double duration:Scenes.SECONDS){
            double end=duration+DeathView.LEAD;
            check(DeathView.weight(0,duration)==0 && DeathView.weight(DeathView.LEAD,duration)==1
                && DeathView.weight(end,duration)==0,"smooth entry and exit");
        }
    }
    public static void main(String[] args) throws Exception {
        settings();masterSwitch();camera();deathView();SkinTests.run();AnchorTests.run();
        AutoGGTests.run();
        OreoTests.run();
        OreoPlayerTests.run();
        System.out.println("Local death camera, collision limits and 26 skin animations passed.");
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
        rotations();burst();
        Fx f=new Fx();
        int max=0;
        check(Scenes.NAMES.length==26 && Scenes.IMPACT.length==26 && Scenes.SECONDS.length==26,"catalog");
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
        System.out.println("Settings, master switch, focus, kill evidence, shuffle and "+Scenes.NAMES.length*241+" frames passed. Peak quads: "+max);
    }
}
