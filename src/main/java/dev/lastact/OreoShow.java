package dev.lastact;

import java.util.ArrayList;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import static java.lang.Math.*;
import static dev.lastact.Fx.*;
import static net.minecraft.sound.SoundEvents.*;

/** Local cosmetic events. Everything here runs on the client thread, including the state hooks. */
public final class OreoShow {
    private record Pop(BlockPos at,int charge,long start){}
    private record Particle(Vec3d pos,int seed,long start){}
    private static final ArrayList<Pop> pops=new ArrayList<>();
    private static final ArrayList<Particle> steps=new ArrayList<>(),blasts=new ArrayList<>();
    private static long hit,totem,stepTime;
    private static int sequence;
    private static Vec3d lastStep;
    private static final double POP=.88,STEP=.65,BLAST=.78,WINGS=1.25;
    private OreoShow(){}

    static void clear(){
        pops.clear(); steps.clear(); blasts.clear();
        lastStep=null;
        hit=totem=stepTime=0;
    }

    private static double age(long now,long start){return (now-start)*1e-9;}
    static int charge(BlockState state){
        return state.isOf(Blocks.RESPAWN_ANCHOR)?state.get(RespawnAnchorBlock.CHARGES):-1;
    }

    public static void changed(ClientWorld world,BlockPos pos,BlockState before,BlockState after){
        if(!before.isOf(Blocks.RESPAWN_ANCHOR) || !(Oreo.CHARGE.on() || sound()))return;
        MinecraftClient mc=OreoCraft.game();
        if(mc.world!=world || mc.player==null)return;
        for(int i=pops.size()-1;i>=0;i--)if(pops.get(i).at.equals(pos))pops.remove(i);
        int charges=charge(after);
        // Never show an activation through a wall or announce a remote player's anchor.
        if(charges<=charge(before) || !(mc.crosshairTarget instanceof BlockHitResult aim)
                || aim.getType()!=HitResult.Type.BLOCK || !pos.equals(aim.getBlockPos()))return;
        if(Oreo.CHARGE.on()){
            if(pops.size()>=3)pops.removeFirst();
            pops.add(new Pop(pos.toImmutable(),charges,System.nanoTime()));
        }
        if(sound()){
            Vec3d p=pos.toCenterPos();
            OreoCraft.playCue(mc,BLOCK_BUBBLE_COLUMN_BUBBLE_POP,p,.45,.5f,.66f+.26f*charges);
            if(charges==4)crunch(mc,p);
        }
    }
    private static boolean sound(){return Oreo.SOUND.on() && OreoCraft.settings.sound;}
    static void crunch(MinecraftClient mc,Vec3d pos){
        if(!sound())return;
        OreoCraft.playCue(mc,ENTITY_PANDA_EAT,pos,.7,.34f,1.48f);
        OreoCraft.playCue(mc,BLOCK_SNOW_BREAK,pos,.7,.23f,1.27f);
    }
    static void hit(){hit=System.nanoTime();}
    static void totem(MinecraftClient mc){
        if(Oreo.TOTEM.on())totem=System.nanoTime();
        crunch(mc,mc.player.getEntityPos());
    }
    public static void blast(Vec3d center){
        if(!Oreo.BLAST.on())return;
        MinecraftClient mc=OreoCraft.game();
        if(mc.player==null || mc.player.getEntityPos().squaredDistanceTo(center)>18*18)return;
        if(blasts.size()>=3)blasts.removeFirst();
        blasts.add(new Particle(center,++sequence,System.nanoTime()));
    }

    static boolean frame(MinecraftClient mc,long now){
        while(!pops.isEmpty() && age(now,pops.getFirst().start)>=POP)pops.removeFirst();
        while(!blasts.isEmpty() && age(now,blasts.getFirst().start)>=BLAST)blasts.removeFirst();
        while(!steps.isEmpty() && age(now,steps.getFirst().start)>=STEP)steps.removeFirst();
        var player=mc.player;
        if(Oreo.TRAIL.on() && player.isAlive() && player.isSprinting() && player.isOnGround()
                && !player.isSpectator() && !player.hasVehicle() && !mc.isPaused()){
            Vec3d here=player.getEntityPos();
            if(lastStep==null)lastStep=here;
            if(age(now,stepTime)>.075 && lastStep.squaredDistanceTo(here)>.25){
                if(steps.size()>=9)steps.removeFirst();
                steps.add(new Particle(here,++sequence,now));
                stepTime=now;
                lastStep=here;
            }
        }else lastStep=null;
        if(totem!=0 && (age(now,totem)>=WINGS || !player.isAlive()))totem=0;
        return !pops.isEmpty() || !blasts.isEmpty() || !steps.isEmpty() ||
                (totem!=0 && mc.gameRenderer.getCamera().isThirdPerson());
    }
    static void draw(MinecraftClient mc,Fx f,Vec3d camera,long now){
        for(int i=0;i<pops.size();i++){
            Pop pop=pops.get(i);
            BlockPos pos=pop.at;
            double x=pos.getX()+.5-camera.x, z=pos.getZ()+.5-camera.z;
            f.push();
            f.move(x,pos.getY()+1.02-camera.y,z);
            f.ry(atan2(-x,-z));
            OreoFx.charge(f,pop.charge,age(now,pop.start)/POP);
            f.pop();
        }
        for(int i=0;i<steps.size();i++){
            Particle p=steps.get(i);
            f.push();
            f.move(p.pos.x-camera.x,p.pos.y-camera.y,p.pos.z-camera.z);
            OreoFx.trail(f,age(now,p.start)/STEP,p.seed);
            f.pop();
        }
        for(int i=0;i<blasts.size();i++){
            Particle p=blasts.get(i);
            f.push();
            f.move(p.pos.x-camera.x,p.pos.y-camera.y,p.pos.z-camera.z);
            explosion(f,age(now,p.start)/BLAST,p.seed);
            f.pop();
        }
        var view=mc.gameRenderer.getCamera();
        if(totem!=0 && view.isThirdPerson() && mc.getCameraEntity()==mc.player){
            Vec3d here=mc.player.getLerpedPos(view.getLastTickProgress());
            f.push();
            f.move(here.x-camera.x,here.y-camera.y,here.z-camera.z);
            f.ry(-toRadians(mc.player.bodyYaw));
            OreoFx.totem(f,age(now,totem)/WINGS);
            f.pop();
        }
    }

    static void explosion(Fx f,double t,int seed){
        if(t>=1)return;
        double size=1-smooth(.57,1,t);
        // The milk droplets fall inside the faster ring of tumbling cookies.
        for(int i=0;i<14;i++){
            int k=seed*113+i*5;
            double a=Fx.TAU*i/14+rand(seed),r=(1.5+rand(k)*1.65)*(1-exp(-4*t));
            double y=.12+t*(2.4+rand(k+1)*4.8-5.4*t);
            f.push();
            f.move(r*cos(a),y,r*sin(a));
            f.ry(a); f.rz(i+t*13); f.rx(t*10);
            f.scale(size*(.073+.073*rand(k+2)));
            OreoBurst.cookie(f);
            f.pop();
            f.gem(r*.77*cos(a+.17),y*.76,r*.77*sin(a+.17),.047*size,.101*size,.047*size,i%2==0?0xfff9dd:0x99dcff);
        }
    }

    static void hud(MinecraftClient mc,DrawContext g){
        if(mc.currentScreen!=null || mc.player==null || mc.world==null || mc.options.hudHidden
                || mc.player.isSpectator() || !mc.player.isAlive())return;
        long now=System.nanoTime();
        int w=g.getScaledWindowWidth(),h=g.getScaledWindowHeight();
        double time=now*1e-9;
        if(Oreo.DIVE.on() && mc.player.isSubmergedInWater())OreoHud.dunk(g,w,h,time);
        if(Oreo.DAMAGE.on() && hit!=0 && age(now,hit)<.72)OreoHud.drips(g,w,h,age(now,hit)/.72);
        if(totem!=0 && !mc.gameRenderer.getCamera().isThirdPerson() && age(now,totem)<WINGS)
            OreoHud.wings(g,w,h,age(now,totem)/WINGS);
        if(OreoCraft.focusAmount()>.02)return;
        if(Oreo.RETICLE.on())OreoHud.orbit(g,w/2,h/2,time);
        if(Oreo.METER.on() && mc.crosshairTarget instanceof BlockHitResult aim && aim.getType()==HitResult.Type.BLOCK){
            int level=charge(mc.world.getBlockState(aim.getBlockPos()));
            if(level>=0)OreoHud.meter(g,w/2+26,h/2,level);
        }
    }
}
