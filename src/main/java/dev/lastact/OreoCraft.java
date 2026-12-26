package dev.lastact;

import dev.lastact.update.Updater;
import dev.lastact.mixin.CameraAccess;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.render.Camera;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import java.lang.ref.WeakReference;
import java.nio.file.Path;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.sound.*;
import static net.minecraft.sound.SoundEvents.*;
import net.minecraft.text.*;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class OreoCraft implements ClientModInitializer {
    static Settings settings;
    static String version;
    private static Path installedJar;
    private static final ReturnCheck returnCheck=new ReturnCheck();
    static volatile String updateStatus="Updates disabled.";
    private static volatile Updater.Notice update;
    private static Updater.Notice displayed;
    private static long noticeStarted;
    private static boolean showVersion;
    private static boolean deferredCheck;
    private static Act focus;
    private static float amount;
    private static final KillTracker<OtherClientPlayerEntity> kills=new KillTracker<>();
    private static final List<Act> acts=new ArrayList<>();
    private static final List<SoundInstance> cues=new ArrayList<>();
    private static final Rotation rotation=new Rotation();
    private static final Rotation deathRotation=new Rotation();
    private static final AutoGG autoGG=new AutoGG();
    private static final DeathView.Session deathSession=new DeathView.Session();
    private static int quick=0;
    private static WeakReference<ClientWorld> level=new WeakReference<>(null);

    @Override public void onInitializeClient(){
        settings=new Settings();
        OreoTextures.refresh();
        AnchorAtlas.apply(anchorSkin());
        var container=FabricLoader.getInstance().getModContainer("lastact").orElseThrow();
        version=container.getMetadata().getVersion().getFriendlyString();
        showVersion=settings.changedVersion(version);
        var files=container.getOrigin().getPaths();
        if(files.size()==1)installedJar=files.getFirst();
        if(settings.updates)requestCheck();
    }
    private static boolean active(){return settings!=null && settings.master;}
    public static boolean oreo(String key){
        return switch(key){
            case "sky" -> Oreo.SKY.on();
            case "crystals" -> Oreo.CRYSTALS.on();
            case "suit" -> Oreo.SUIT.on();
            case "players" -> Oreo.PLAYERS.on();
            default -> false;
        };
    }
    static AnchorSkin anchorSkin(){
        if(!active())return AnchorSkin.ORIGINAL;
        return Oreo.ANCHOR.on()?AnchorSkin.STUFFED:settings.anchor;
    }
    static boolean updateOreo(){
        OreoShow.clear();
        OreoTextures.refresh();
        settings.save();
        return AnchorAtlas.apply(anchorSkin());
    }
    static boolean chooseAnchor(AnchorSkin skin){
        if(!active() || !AnchorAtlas.apply(skin))return false;
        if(skin==AnchorSkin.STUFFED){
            settings.oreoMode=true;
            settings.oreos.add(Oreo.ANCHOR);
            OreoTextures.refresh();
        }else{
            if(settings.oreoMode)settings.oreos.remove(Oreo.ANCHOR);
            settings.anchor=skin;
        }
        settings.save();
        return true;
    }
    static void setMaster(boolean on){
        if(settings.master==on)return;
        settings.master=on;
        OreoTextures.refresh();
        AnchorAtlas.apply(anchorSkin());
        if(!on){
            clearPlayback();
            showVersion=false;
        }
        settings.save();
        if(on && deferredCheck)requestCheck();
    }
    private static void clearPlayback(){
        OreoShow.clear();
        release();
        acts.clear();
        kills.clear();
        if(!cues.isEmpty()){
            var sounds=MinecraftClient.getInstance().getSoundManager();
            cues.forEach(sounds::stop);
            cues.clear();
        }
    }
    private static void requestCheck(){
        deferredCheck=!active();
        if(!deferredCheck)checkNow();
    }
    public static void windowFocus(boolean focused){
        if(settings!=null && returnCheck.changed(focused,System.currentTimeMillis()) && settings.updates)requestCheck();
    }
    static boolean canCheck(){
        return active() && settings.updates && installedJar!=null && !Updater.busyOrQueued();
    }
    public static void matchResult(ClientPlayNetworkHandler source,Text text,boolean title){
        if(!active() || !settings.autoGG)return;
        MinecraftClient mc=MinecraftClient.getInstance();
        if(mc.world==null || mc.player==null || mc.getNetworkHandler()!=source || !source.getConnection().isOpen()
                || mc.isInSingleplayer() || mc.getChatRestriction()!=MinecraftClient.ChatRestriction.ENABLED)return;
        String line=autoGG.message(source,text.getString(),title,mc.player.getGameProfile().name(),System.nanoTime(),
                settings.winMessage,settings.lossMessage);
        if(line!=null)source.sendChatMessage(line);
    }
    static void checkNow(){
        if(installedJar==null){updateStatus="Development build. Updates disabled.";return;}
        if(!canCheck())return;
        updateStatus="Checking for updates…";
        Updater.start(installedJar,version,message->{
            System.out.println("[OreoCraft] "+message);
            if(message.contains("up to date"))update=null;
            updateStatus=message.contains("skipped")?"Check failed. See latest.log.":message;
        },value->update=value);
    }
    static String statusText(){
        if(!settings.updates && !Updater.busyOrQueued())return "Automatic checks off.";
        return updateStatus;
    }

    public static float crystalScale(){return active()?settings.crystalPercent/100f:1f;}
    public static float totemScale(){return active()?settings.totemPercent/100f:1f;}
    public static float focusAmount(){return active()?amount:0f;}
    public static void indicator(DrawContext ctx){
        if(!active())return;
        if(settings.oreoMode)OreoShow.hud(game(),ctx);
        Updater.Notice notice=update;
        if(notice==null && !showVersion)return;
        MinecraftClient mc=MinecraftClient.getInstance();
        if(mc.currentScreen!=null || mc.world==null || mc.options.hudHidden)return;
        long now=System.nanoTime();
        if(notice==null){
            if(noticeStarted==0)noticeStarted=now;
            if(now-noticeStarted>6_000_000_000L){showVersion=false;return;}
            badge(ctx,"OreoCraft "+version+" installed",0xff74efe1,false);
            return;
        }
        if(displayed!=notice){displayed=notice;noticeStarted=now;}
        boolean small=now-noticeStarted>8_000_000_000L;
        int accent=notice.phase()==Updater.Phase.RETRY?0xffffc26b:0xff74efe1;
        String state=switch(notice.phase()){
            case DOWNLOADING -> "Downloading";
            case READY -> "Installs on exit";
            case RETRY -> "Retry in settings";
        };
        String label=small?switch(notice.phase()){
            case READY -> "Restart for "+notice.version();
            case RETRY -> "Retry "+notice.version();
            case DOWNLOADING -> "↓ "+notice.version();
        }:"OreoCraft "+notice.version()+" · "+state;
        badge(ctx,label,accent,small);
    }
    private static void badge(DrawContext ctx,String label,int accent,boolean small){
        MinecraftClient mc=MinecraftClient.getInstance();
        int right=14+mc.textRenderer.getWidth(label);
        ctx.fill(4,4,right,19,0xbd101220);
        ctx.fill(4,4,6,19,accent);
        ctx.drawTextWithShadow(mc.textRenderer,label,10,8,small?accent:0xffecfffe);
    }

    static MinecraftClient game(){
        MinecraftClient mc=MinecraftClient.getInstance();
        if(level.get()!=mc.world){
            level=new WeakReference<>(mc.world);
            clearPlayback();
        }
        return mc;
    }

    public static void damage(EntityDamageS2CPacket p){
        if(!active() || (!settings.enabled && !Oreo.DAMAGE.on()))return;
        MinecraftClient mc=game();
        if(mc.world==null || mc.player==null)return;
        if(p.entityId()==mc.player.getId() && Oreo.DAMAGE.on())OreoShow.hit();
        if(!settings.enabled)return;
        if(mc.world.getEntityById(p.entityId()) instanceof OtherClientPlayerEntity victim){
            kills.damage(victim,p.sourceCauseId()==mc.player.getId(),System.nanoTime());
        }
    }
    static boolean names(Object arg,PlayerEntity target){
        if(arg instanceof Text t){
            if(t.getStyle().getHoverEvent() instanceof HoverEvent.ShowEntity ref)
                return ref.entity().uuid.equals(target.getUuid());
            return t.getString().equals(target.getGameProfile().name());
        }
        return arg instanceof String name && name.equals(target.getGameProfile().name());
    }
    public static void message(Text text){
        if(!active() || !settings.enabled)return;
        if(!(text.getContent() instanceof TranslatableTextContent tr))return;
        if(!tr.getKey().startsWith("death.attack.") && !tr.getKey().startsWith("death.fell."))return;
        MinecraftClient mc=game();
        Object[] args=tr.getArgs();
        if(args.length<1 || mc.world==null || mc.player==null)return;
        for(var player:mc.world.getPlayers()){
            if(player instanceof OtherClientPlayerEntity victim && names(args[0],victim)){
                kills.credit(victim,args.length>1 && names(args[1],mc.player),System.nanoTime());
                return;
            }
        }
    }
    public static void status(EntityStatusS2CPacket p){
        if(!active() || (!settings.enabled && !settings.oreoMode))return;
        byte event=p.getStatus();
        if(event!=EntityStatuses.USE_TOTEM_OF_UNDYING &&
           event!=EntityStatuses.PLAY_DEATH_SOUND_OR_ADD_PROJECTILE_HIT_PARTICLES)return;
        MinecraftClient mc=game();
        if(mc.world==null || mc.player==null)return;
        Entity entity=p.getEntity(mc.world);
        if(event==EntityStatuses.USE_TOTEM_OF_UNDYING){
            if(entity==mc.player)OreoShow.totem(mc);
            if(entity instanceof OtherClientPlayerEntity other)kills.reset(other);
            return;
        }
        if(!(entity instanceof LivingEntity e) || e==mc.player || showingDeath())return;
        if(e instanceof OtherClientPlayerEntity victim){
            if(!settings.enabled)return;
            if(kills.death(victim,System.nanoTime()) && !victim.isInvisibleTo(mc.player)){
                play(mc,settings.shuffle?rotation.next(settings.rotation):settings.selected,victim.getEntityPos(),victim);
                return;
            }
        }
        if(OreoShow.enemy(mc,e) && !replaced(e)){
            double scale=Math.clamp(e.getHeight()/1.8,.45,1.9);
            OreoShow.scatter(e,e.getEntityPos(),scale,EnemyColors.forEntity(mc,e));
        }
    }

    enum Shortcut { MENU, TOGGLE, PREVIEW, NONE }
    static Shortcut shortcut(int key,int modifiers){
        if(settings==null || key!=settings.menuKey)return Shortcut.NONE;
        int combo=modifiers & (GLFW.GLFW_MOD_SHIFT|GLFW.GLFW_MOD_CONTROL|GLFW.GLFW_MOD_ALT|GLFW.GLFW_MOD_SUPER);
        return switch(combo){
            case 0 -> Shortcut.MENU;
            case GLFW.GLFW_MOD_CONTROL -> Shortcut.TOGGLE;
            case GLFW.GLFW_MOD_SHIFT -> active()?Shortcut.PREVIEW:Shortcut.NONE;
            default -> Shortcut.NONE;
        };
    }
    public static boolean key(long window,int key,int modifiers){
        Shortcut action=shortcut(key,modifiers);
        if(action==Shortcut.NONE)return false;
        MinecraftClient mc=game();
        if(mc.getWindow().getHandle()!=window)return false;
        if(action==Shortcut.MENU && mc.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen title
                && mc.getOverlay()==null && GroveScreen.available(mc)){
            mc.setScreen(new GroveScreen(title));
            return true;
        }
        if(mc.currentScreen instanceof Panel panel){
            if(panel.editingChat() && action!=Shortcut.TOGGLE)return false;
            if(action==Shortcut.TOGGLE)panel.toggleMaster();
            else panel.close();
            return true;
        }
        if(mc.player==null || mc.world==null || mc.getOverlay()!=null)return false;
        if(mc.currentScreen!=null && !(action==Shortcut.TOGGLE && mc.currentScreen instanceof DeathScreen))return false;
        if(action==Shortcut.TOGGLE){
            setMaster(!active());
            String label=active()?"§bOreoCraft on":"§7OreoCraft off";
            mc.player.sendMessage(Text.literal(label+(settings.saved?"":" §c(not saved)")),true);
        }else if(action==Shortcut.PREVIEW){
            preview(quick); quick=(quick+1)%Scenes.NAMES.length;
        }else mc.setScreen(new Panel(settings));
        return true;
    }
    static void preview(int id){
        if(!active())return;
        MinecraftClient mc=game();
        if(mc.world==null || mc.player==null)return;
        var camera=mc.gameRenderer.getCamera();
        Vec3d eye=camera.getCameraPos();
        double yaw=Math.toRadians(camera.getYaw());
        double dy=Math.clamp(-4.6*Math.tan(Math.toRadians(camera.getPitch())),-2.0,2.0);
        Vec3d pos=eye.add(-4.6*Math.sin(yaw),dy-(settings.compact?.96:1.56),4.6*Math.cos(yaw));
        acts.removeIf(a->a.victim==null);
        play(mc,id,pos,null);
        mc.player.sendMessage(Text.literal("§b"+(id+1)+"/"+Scenes.NAMES.length+"  §f"+Scenes.NAMES[id]),true);
    }
    private static void play(MinecraftClient mc,int id,Vec3d pos,OtherClientPlayerEntity victim){
        Vec3d view=mc.gameRenderer.getCamera().getCameraPos().subtract(pos);
        if(acts.size()>=4)acts.removeFirst();
        Act act=new Act(id,pos,Math.atan2(view.x,view.z),victim,mc,null);
        acts.add(act);
        if(act.lead>0)focus=act;
        else release();
    }
    private static final class Act {
        final int id;
        final Vec3d pos;
        final double yaw;
        final WeakReference<OtherClientPlayerEntity> victim;
        final DeathView death;
        final SkinTextures skin;
        final int[] palette;
        final long start=System.nanoTime();
        final double length,scale;
        final float initialYaw,initialPitch;
        double lead;
        boolean impact,opening,heldAttack,heldUse;
        Act(int id,Vec3d pos,double yaw,OtherClientPlayerEntity player,MinecraftClient mc,DeathView death){
            this.id=id;this.pos=pos;this.yaw=yaw;
            this.death=death;
            skin=death==null?null:mc.player.getSkin();
            palette=player!=null && OreoShow.enemy(mc,player)?EnemyColors.forEntity(mc,player):null;
            victim=player==null?null:new WeakReference<>(player);
            length=Scenes.SECONDS[id]*settings.lengthPercent/100.;
            scale=settings.compact?.58:1;
            lead=death!=null?DeathView.LEAD:settings.focus?Focus.LEAD:0;
            initialYaw=mc.player.getYaw(); initialPitch=mc.player.getPitch();
            heldAttack=mc.options.attackKey.isPressed(); heldUse=mc.options.useKey.isPressed();
        }
        double elapsed(long now){return (now-start)*1e-9;}
        double progress(long now){return Math.max(0,(elapsed(now)-lead)/length);}
    }
    private static void release(){
        if(focus!=null)focus.lead=Math.min(focus.lead,focus.elapsed(System.nanoTime()));
        focus=null;
        amount=0;
    }
    public static boolean showingDeath(){
        return active() && focus!=null && focus.death!=null;
    }
    public static float deathShift(){
        if(!showingDeath())return 0;
        var window=MinecraftClient.getInstance().getWindow();
        return DeathView.shift(window.getScaledWidth(),window.getScaledHeight())*amount;
    }
    private static void frameDeath(MinecraftClient mc){
        Camera camera=mc.gameRenderer.getCamera();
        CameraAccess access=(CameraAccess)camera;
        float yaw=camera.getYaw(),pitch=camera.getPitch();
        Vec3d eye=camera.getCameraPos();
        if(deathSession.enter(mc.player,mc.currentScreen)){
            clearPlayback();
            Vec3d feet=mc.player.getEntityPos();
            var view=DeathView.choose(access,feet,yaw,settings.compact?.58:1);
            int id=settings.shuffle?deathRotation.next(settings.rotation):settings.selected;
            focus=new Act(id,feet,view.facing(),null,mc,view);
            acts.add(focus);
        }
        if(!showingDeath())return;
        if(!deathSession.current(mc.player,mc.currentScreen)){clearPlayback();return;}
        long now=System.nanoTime();
        if(focus.progress(now)>=1){clearPlayback();return;}
        amount=(float)DeathView.weight(focus.elapsed(now),focus.length);
        focus.death.frame(access,eye,yaw,pitch,amount);
    }
    public static void frameCamera(){
        if(!active())return;
        MinecraftClient mc=MinecraftClient.getInstance();
        // Only a real death screen can take the camera. Totems and instant respawns skip it.
        if(settings.myDeath && mc.currentScreen instanceof DeathScreen && mc.world!=null &&
                mc.player!=null && mc.getCameraEntity()==mc.player && mc.isWindowFocused()){
            frameDeath(game());
            return;
        }
        if(showingDeath()){clearPlayback();return;}
        if(focus==null)return;
        game();
        Act a=focus;
        if(a==null)return;
        long now=System.nanoTime();
        if(!settings.focus || mc.player==null || !mc.player.isAlive() || mc.player.isSleeping()
                || mc.currentScreen!=null || !mc.isWindowFocused() || mc.getCameraEntity()!=mc.player
                || a.progress(now)>=1 || Focus.moved(a.initialYaw,a.initialPitch,mc.player.getYaw(),mc.player.getPitch())
                || (!a.heldAttack && mc.options.attackKey.isPressed())
                || (!a.heldUse && mc.options.useKey.isPressed())){
            release();
            return;
        }
        a.heldAttack=mc.options.attackKey.isPressed(); a.heldUse=mc.options.useKey.isPressed();
        amount=(float)Focus.weight(a.elapsed(now),a.length);
        Camera camera=mc.gameRenderer.getCamera();
        Vec3d delta=a.pos.subtract(camera.getCameraPos());
        double center=1.42+.32*Fx.smooth(0,.26,a.progress(now));
        Focus.Frame frame=Focus.compose(delta.x,delta.y+center*a.scale,delta.z,camera.getYaw(),camera.getPitch(),amount,a.scale);
        CameraAccess access=(CameraAccess)camera;
        access.lastact$setRotation(frame.yaw(),frame.pitch());
        float pullback=access.lastact$clipToSpace(frame.pullback());
        access.lastact$moveBy(-pullback,0,0);
    }
    public static boolean replaced(Entity player){
        if(showingDeath() && deathSession.owns(player))return true;
        if(!active() || !(player instanceof LivingEntity living) || !living.isDead())return false;
        if(OreoShow.replaced(living))return true;
        if(acts.isEmpty() || !(player instanceof OtherClientPlayerEntity p))return false;
        for(Act a:acts)if(a.victim!=null && a.victim.get()==p && a.progress(System.nanoTime())<1)return true;
        return false;
    }
    public static void render(VertexConsumerProvider.Immediate buffers, Vec3d camera){
        if(!active() || (acts.isEmpty() && !settings.oreoMode))return;
        MinecraftClient mc=game();
        if(mc.world==null || mc.player==null)return;
        long now=System.nanoTime();
        boolean extra=settings.oreoMode && OreoShow.frame(mc,now);
        if(acts.isEmpty() && !extra)return;
        if(amount>0)Stage.dim(buffers,mc.gameRenderer.getCamera().getRotation(),amount);
        Stage.begin();
        if(extra)OreoShow.draw(mc,Stage.effects(),camera,now);
        for(Iterator<Act> it=acts.iterator();it.hasNext();){
            Act a=it.next();
            double t=a.progress(now);
            if(t>=1){it.remove();continue;}
            if(!a.opening && a.elapsed(now)>=a.lead){
                a.opening=true;
                if(settings.sound)cue(mc,a.pos,a.id,false);
            }
            if(!a.impact && t>=Scenes.IMPACT[a.id]){
                a.impact=true;
                if(settings.sound)cue(mc,a.pos,a.id,true);
                OreoShow.crunch(mc,a.pos);
                if(a.palette!=null && Oreo.DEATHS.on() && a.id!=Scenes.OREO_BURST)
                    OreoShow.scatter(null,a.pos,a.scale,a.palette);
            }
            Stage.effects().cookieColors=Oreo.DEATHS.on()?a.palette:null;
            Stage.draw(a.id,t,a.pos,camera,a.yaw,a.scale,a.skin);
        }
        Stage.flush(buffers);
    }
    private static void cue(MinecraftClient mc,Vec3d pos,int id,boolean hit){
        SoundEvent sound=switch(id){
            case 0 -> hit?BLOCK_BEACON_POWER_SELECT:BLOCK_CONDUIT_ACTIVATE;
            case 1 -> hit?ENTITY_IRON_GOLEM_ATTACK:BLOCK_PISTON_EXTEND;
            case 2 -> hit?BLOCK_ENDER_CHEST_CLOSE:BLOCK_ENDER_CHEST_OPEN;
            case 3 -> hit?ENTITY_CHICKEN_EGG:BLOCK_SLIME_BLOCK_PLACE;
            case 4 -> hit?BLOCK_ANVIL_LAND:BLOCK_BELL_USE;
            case 5 -> hit?ITEM_CHORUS_FRUIT_TELEPORT:BLOCK_CONDUIT_AMBIENT_SHORT;
            case 6 -> hit?ENTITY_LIGHTNING_BOLT_IMPACT:ENTITY_ENDER_DRAGON_FLAP;
            case 7 -> hit?ENTITY_PLAYER_ATTACK_SWEEP:ITEM_TRIDENT_RETURN;
            case 8 -> hit?BLOCK_AMETHYST_BLOCK_BREAK:BLOCK_AMETHYST_BLOCK_CHIME;
            case 9 -> hit?ENTITY_ENDER_DRAGON_GROWL:ENTITY_PLAYER_SPLASH_HIGH_SPEED;
            case 10 -> hit?ENTITY_EXPERIENCE_ORB_PICKUP:BLOCK_CHAIN_BREAK;
            case 11 -> hit?BLOCK_BEACON_DEACTIVATE:BLOCK_PISTON_CONTRACT;
            case 12 -> hit?ITEM_MACE_SMASH_GROUND_HEAVY:BLOCK_CONDUIT_ATTACK_TARGET;
            case 13 -> hit?BLOCK_SLIME_BLOCK_FALL:ENTITY_CHICKEN_AMBIENT;
            case 14 -> hit?ENTITY_FIREWORK_ROCKET_LAUNCH:ENTITY_WIND_CHARGE_THROW;
            case 15 -> hit?ENTITY_CAT_HISS:ENTITY_CAT_PURREOW;
            case 16 -> hit?ENTITY_PLAYER_BURP:BLOCK_SLIME_BLOCK_PLACE;
            case 17 -> hit?ENTITY_RAVAGER_ROAR:BLOCK_GRINDSTONE_USE;
            case 18 -> hit?ENTITY_IRON_GOLEM_ATTACK:ENTITY_BREEZE_SHOOT;
            case 19 -> hit?BLOCK_DISPENSER_LAUNCH:BLOCK_COPPER_BULB_TURN_ON;
            case 20 -> hit?BLOCK_AMETHYST_CLUSTER_BREAK:BLOCK_BELL_USE;
            case 21 -> hit?ITEM_FIRECHARGE_USE:ENTITY_ENDER_DRAGON_FLAP;
            case 22 -> hit?ITEM_MACE_SMASH_GROUND_HEAVY:BLOCK_CONDUIT_AMBIENT_SHORT;
            case 23 -> hit?ENTITY_RABBIT_AMBIENT:ENTITY_EVOKER_CAST_SPELL;
            case 25 -> hit?ENTITY_TURTLE_EGG_BREAK:ENTITY_PANDA_EAT;
            default -> hit?BLOCK_ANVIL_LAND:BLOCK_ENCHANTMENT_TABLE_USE;
        };
        float pitch=switch(id){case 3,10,13->1.45f;case 1,4,5,12->.72f;default->1.1f;};
        playCue(mc,sound,pos,.85,hit?.55f:.32f,pitch);
        if(id==25 && hit)playCue(mc,ENTITY_CHICKEN_EGG,pos,1,.43f,1.32f);
    }
    // Keep handles so switching off never silences matching sounds from the game.
    static void playCue(MinecraftClient mc,SoundEvent sound,Vec3d pos,double height,float volume,float pitch){
        cues.removeIf(cue->!mc.getSoundManager().isPlaying(cue));
        var cue=new PositionedSoundInstance(sound,SoundCategory.PLAYERS,volume,pitch,
                SoundInstance.createRandom(),pos.x,pos.y+height,pos.z);
        if(mc.getSoundManager().play(cue)!=SoundSystem.PlayResult.NOT_STARTED)cues.add(cue);
    }
}
