package dev.lastact;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.Channels;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** Offline playback. Only the HD button can open the external video. */
public final class InfoScreen extends Screen {
    private static final Identifier FRAME=Identifier.of("lastact","dynamic/guide");
    private static final long SECOND=1_000_000_000L,CHAPTER=8*SECOND;
    enum Movie {
        MOD("guide","Guide","Mod guide",0xff85f6e0,1.4,
                "Finishers","PvP controls","Oreo Mode","Oreo Grove",
                "Eight landmarks","World scale","Cookie powers","Quick controls"),
        LORE("lore","Origin","The Last Thread",0xffffc18b,22.3,
                "White Fire","The Split","The Survivor","Three Winters","The Signal","The Choice","The Bridge","The First Flower");

        final String path,label;
        final URI hd;
        final Identifier poster;
        final int color,seconds;
        final double posterTime;
        final String[] chapters;
        Movie(String file,String video,String label,int color,double posterTime,String... chapters){
            path="/tour/"+file;
            String release=file.equals("guide")?"v1.7.1":"v1.7.0";
            hd=URI.create("https://github.com/i-am-confucious/last-act/releases/download/"+release+"/OreoCraft-"+video+".mp4");
            poster=Identifier.of("lastact","dynamic/"+file+"_poster");
            this.label=label;
            this.color=color;
            this.posterTime=posterTime;
            this.chapters=chapters;
            seconds=8*chapters.length;
        }
    }
    private final Screen parent;
    private final Movie movie;
    private final long end;
    private final FrameTexture[] posters=new FrameTexture[Movie.values().length];
    private int heading;
    private Film film;
    private NativeImageBackedTexture texture;
    private ButtonWidget previous,play,next,sound;
    private Clip audio;
    private float audioLevel;
    private boolean muted;
    private int left,span,bar,displayed=-1;
    private long time,updated;
    private boolean playing=true,dragging,resume;

    public InfoScreen(Screen parent){this(parent,null);}
    private InfoScreen(Screen parent,Movie movie){
        super(Text.literal(movie==null?"OreoCraft  ·  Info":movie.label));
        this.parent=parent;
        this.movie=movie;
        end=movie==null?0:movie.seconds*SECOND;
    }

    @Override public boolean shouldPause(){return true;}
    private static String clock(int seconds){
        return seconds/60+":"+(seconds%60<10?"0":"")+seconds%60;
    }
    private void chooser(){
        int card=Math.min(198,(width-28)/2),h=(card-4)*9/16+37;
        heading=(height-h-48)/2;
        for(Movie choice:Movie.values()){
            int index=choice.ordinal();
            if(posters[index]==null)try(var preview=Film.open(choice,true)){
                FrameTexture poster=new FrameTexture(preview.width,preview.height);
                try{
                    preview.decode(0,poster.getImage());
                    poster.upload();
                    client.getTextureManager().registerTexture(choice.poster,poster);
                    posters[index]=poster;
                }finally{if(posters[index]==null)poster.close();}
            }catch(IOException | RuntimeException failure){
                System.err.println("[OreoCraft] "+choice+" preview unavailable. "+failure);
            }
            addDrawableChild(new Choice(width/2-card-4+index*(card+8),heading+19,card,h,choice));
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"),b->close())
                .dimensions(width/2-52,heading+h+28,104,20).build());
    }
    private final class Choice extends ButtonWidget {
        final Movie choice;
        Choice(int x,int y,int width,int height,Movie choice){
            super(x,y,width,height,net.minecraft.text.Text.literal(choice.name()+" · "+choice.label+" · "+clock(choice.seconds)),
                    b->InfoScreen.this.client.setScreen(new InfoScreen(InfoScreen.this,choice)),DEFAULT_NARRATION_SUPPLIER);
            this.choice=choice;
        }
        @Override protected void drawIcon(DrawContext g,int mx,int my,float delta){
            int x=getX(),y=getY(),w=getWidth(),h=getHeight(),base=y+h-34;
            g.fill(x,y,x+w,y+h,isSelected()?choice.color:0xff3c455a);
            g.fill(x+1,y+1,x+w-1,y+h-1,isSelected()?0xff263047:0xff141c30);
            var poster=posters[choice.ordinal()];
            if(poster!=null){
                var image=poster.getImage();
                int pw=image.getWidth(),ph=image.getHeight();
                double fit=Math.min((w-4)/(double)pw,(h-37)/(double)ph);
                int fw=(int)Math.round(pw*fit),fh=(int)Math.round(ph*fit);
                g.drawTexture(RenderPipelines.GUI_TEXTURED,choice.poster,x+(w-fw)/2,y+2+(h-37-fh)/2,
                        0,0,fw,fh,pw,ph,pw,ph);
            }else g.drawCenteredTextWithShadow(textRenderer,"HD video",x+w/2,y+(h-37)/2,choice.color);
            g.fill(x+2,base,x+w-2,base+2,choice.color);
            g.drawTextWithShadow(textRenderer,choice.name(),x+7,base+7,choice.color);
            String duration=clock(choice.seconds);
            g.drawTextWithShadow(textRenderer,duration,x+w-7-textRenderer.getWidth(duration),base+7,0xffffffff);
            String label=choice.label+" · "+choice.chapters.length+" chapters";
            if(textRenderer.getWidth(label)>w-14)label=choice.label;
            g.drawTextWithShadow(textRenderer,label,x+7,base+20,0xffcdd8ea);
        }
    }

    @Override protected void init(){
        if(movie==null){chooser();return;}
        span=Math.min(width-12,Math.max(290,Math.min(520,(height-54)*16/9)));
        left=(width-span)/2;
        bar=height-33;
        previous=button(0,span<350?"Prev":"Previous",b->seek((chapter()-1)*CHAPTER));
        play=button(1,"Pause",b->toggle());
        next=button(2,"Next",b->seek((chapter()+1)*CHAPTER));
        sound=button(3,"Mute",b->{muted=!muted;controls();syncAudio();});
        button(4,"HD video",b->{
            playing=false;
            ConfirmLinkScreen.open(this,movie.hd,false);
        }).setTooltip(Tooltip.of(Text.literal("Open the HD video with sound on GitHub.")));
        button(5,"Back",b->close());
        if(film==null){
            try{
                film=Film.open(movie,false);
                texture=new FrameTexture(film.width,film.height);
                client.getTextureManager().registerTexture(FRAME,texture);
                openAudio();
            }catch(IOException | RuntimeException failure){unavailable(failure);}
        }
        updated=System.nanoTime();
        controls();
        syncAudio();
    }
    private ButtonWidget button(int index,String label,ButtonWidget.PressAction action){
        int start=(span+3)*index/6,stop=(span+3)*(index+1)/6;
        return addDrawableChild(ButtonWidget.builder(Text.literal(label),action)
                .dimensions(left+start,height-24,stop-start-3,20).build());
    }
    private int chapter(){return (int)Math.min(time/CHAPTER,movie.chapters.length-1);}
    private void controls(){
        previous.active=film!=null && chapter()>0;
        next.active=film!=null && chapter()<movie.chapters.length-1;
        play.active=film!=null;
        play.setMessage(Text.literal(time==end?"Replay":playing?"Pause":"Play"));
        sound.active=audio!=null && volume()>0;
        sound.setMessage(Text.literal(!sound.active?"Silent":muted?"Unmute":"Mute"));
    }
    private float volume(){
        Settings settings=OreoCraft.settings;
        return settings!=null && settings.master && settings.sound
                ?Math.clamp(client.options.getSoundVolume(SoundCategory.MASTER),0f,1f):0;
    }
    private void openAudio(){
        audioLevel=volume();
        if(audioLevel<=0)return;
        try(var source=InfoScreen.class.getResourceAsStream(movie.path+".ogg")){
            if(source==null)return;
            byte[] pcm=Film.pcm(source,audioLevel,movie.seconds);
            audio=AudioSystem.getClip();
            audio.open(new AudioFormat(22050,16,1,true,false),pcm,0,pcm.length);
        }catch(IOException | LineUnavailableException | RuntimeException failure){
            stopAudio();
            System.err.println("[OreoCraft] Guide audio unavailable. "+failure);
        }
    }
    private void syncAudio(){
        if(audio==null)return;
        try{
            audio.stop();
            if(!playing || muted || dragging || volume()<=0 || time/1000>=audio.getMicrosecondLength())return;
            audio.setMicrosecondPosition(time/1000);
            audio.start();
        }catch(RuntimeException failure){stopAudio();controls();}
    }
    private void stopAudio(){
        if(audio!=null){
            try{audio.close();}catch(RuntimeException ignored){}
            audio=null;
        }
    }
    private void seek(long target){
        time=Math.clamp(target,0L,end);
        if(time==end)playing=false;
        updated=System.nanoTime();
        controls();
        if(!dragging)syncAudio();
    }
    private void toggle(){
        if(film==null)return;
        playing=!playing;
        seek(time==end?0:time);
    }
    private void scrub(double x){seek(Math.round((x-left)*end/(span-1)));}
    @Override public boolean mouseClicked(Click click,boolean twice){
        if(film!=null && click.button()==0 && click.x()>=left && click.x()<left+span && Math.abs(click.y()-bar)<=6){
            dragging=true;
            resume=playing;
            playing=false;
            syncAudio();
            scrub(click.x());
            return true;
        }
        return super.mouseClicked(click,twice);
    }
    @Override public boolean mouseDragged(Click click,double dx,double dy){
        if(dragging){scrub(click.x());return true;}
        return super.mouseDragged(click,dx,dy);
    }
    @Override public boolean mouseReleased(Click click){
        if(dragging && click.button()==0){
            dragging=false;
            playing=resume;
            scrub(click.x());
            return true;
        }
        return super.mouseReleased(click);
    }
    @Override public boolean keyPressed(KeyInput key){
        if(film!=null)switch(key.key()){
            case GLFW.GLFW_KEY_SPACE -> {toggle();return true;}
            case GLFW.GLFW_KEY_LEFT -> {seek(time-5*SECOND);return true;}
            case GLFW.GLFW_KEY_RIGHT -> {seek(time+5*SECOND);return true;}
        }
        return super.keyPressed(key);
    }
    @Override public void close(){client.setScreen(parent);}
    @Override public void removed(){
        for(Movie item:Movie.values())if(posters[item.ordinal()]!=null){
            client.getTextureManager().destroyTexture(item.poster);
            posters[item.ordinal()]=null;
        }
        release();
        super.removed();
    }
    private void release(){
        dragging=false;
        stopAudio();
        displayed=-1;
        if(texture!=null){
            client.getTextureManager().destroyTexture(FRAME);
            texture=null;
        }
        if(film!=null){film.close();film=null;}
    }
    private void unavailable(Exception failure){
        System.err.println("[OreoCraft] Guide unavailable. "+failure);
        release();
        playing=false;
        controls();
    }
    private void update() throws IOException {
        if(volume()!=audioLevel){
            stopAudio();
            openAudio();
            controls();
            syncAudio();
        }
        if(playing){
            long now=System.nanoTime();
            int before=chapter();
            time=Math.min(end,time+Math.max(0,now-updated));
            updated=now;
            if(time==end){playing=false;syncAudio();}
            if(audio!=null && !muted && playing && time/1000<audio.getMicrosecondLength()
                    && Math.abs(audio.getMicrosecondPosition()-time/1000)>250_000L)syncAudio();
            if(!playing || chapter()!=before)controls();
        }
        // Catch up by jumping to the current frame, never decoding all the missed frames.
        int frame=(int)Math.min(time*film.fps/SECOND,film.count-1);
        if(frame!=displayed){
            film.decode(frame,texture.getImage());
            texture.upload();
            displayed=frame;
        }
    }
    @Override public void renderBackground(DrawContext g,int x,int y,float delta){
        g.fill(0,0,width,height,0xff080c16);
    }
    @Override public void render(DrawContext g,int mx,int my,float delta){
        if(movie==null){
            g.drawCenteredTextWithShadow(textRenderer,title,width/2,heading,0xfff1f6ff);
            super.render(g,mx,my,delta);
            return;
        }
        if(film!=null)try{update();}catch(IOException | RuntimeException failure){unavailable(failure);}
        int area=height-54;
        if(film==null){
            g.drawCenteredTextWithShadow(textRenderer,"Offline video unavailable.",width/2,area/2-5,0xffffc589);
        }else{
            double scale=Math.min(width/(double)film.width,area/(double)film.height);
            int w=(int)Math.round(film.width*scale),h=(int)Math.round(film.height*scale);
            g.drawTexture(RenderPipelines.GUI_TEXTURED,FRAME,(width-w)/2,(area-h)/2,0,0,w,h,
                    film.width,film.height,film.width,film.height);
            int ch=chapter(),sec=(int)(time/SECOND);
            String stamp=clock(sec)+" / "+clock(movie.seconds);
            String readout=span>=282 && audio==null?"Sound in HD    "+stamp:stamp;
            int chapters=movie.chapters.length;
            String label=movie.name()+"   "+(ch+1)+"/"+chapters+"   "+movie.chapters[ch];
            g.drawTextWithShadow(textRenderer,label,left,bar-16,movie.color);
            g.drawTextWithShadow(textRenderer,readout,left+span-textRenderer.getWidth(readout),bar-16,0xffd6dfee);
            int cursor=left+(int)((span-1)*time/end);
            g.fill(left,bar-2,left+span,bar+2,0xff475167);
            g.fill(left,bar-2,cursor+1,bar+2,movie.color);
            for(int i=1;i<chapters;i++){
                int x=left+span*i/chapters;
                g.fill(x-1,bar-2,x+1,bar+2,0xff080c16);
            }
            g.fill(cursor-1,bar-4,cursor+2,bar+4,0xffffffff);
        }
        super.render(g,mx,my,delta);
    }

    private static final class FrameTexture extends NativeImageBackedTexture {
        FrameTexture(int w,int h){
            super("OreoCraft guide",w,h,false);
            sampler=RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        }
    }

    /** Only the compressed bytes and a single display frame are retained, even when scrubbing. */
    static final class Film implements AutoCloseable {
        final int fps,count;
        private final int[] offsets;
        private ByteBuffer bytes;
        int width,height;

        // Scale only this clip's samples. Never change a mixer, device or global volume.
        static byte[] pcm(InputStream source,float level,int seconds) throws IOException {
            byte[] data=source.readNBytes(4*1024*1024+1);
            if(data.length<4 || data.length>4*1024*1024)throw new IOException("Invalid audio size");
            var compressed=MemoryUtil.memAlloc(data.length);
            try(var stack=MemoryStack.stackPush()){
                compressed.put(data).flip();
                long stream=STBVorbis.stb_vorbis_open_memory(compressed,stack.mallocInt(1),null);
                if(stream==0)throw new IOException("Invalid Vorbis stream");
                try{
                    var info=STBVorbis.stb_vorbis_get_info(stream,STBVorbisInfo.malloc(stack));
                    if(info.channels()!=1 || info.sample_rate()!=22050)throw new IOException("Expected mono 22050 Hz audio");
                    var samples=new short[22050*seconds];
                    int count=STBVorbis.stb_vorbis_get_samples_short_interleaved(stream,1,samples);
                    if(count<22050*(seconds-1))throw new IOException("Incomplete audio");
                    var out=ByteBuffer.allocate(count*2).order(ByteOrder.LITTLE_ENDIAN);
                    for(int i=0;i<count;i++)out.putShort((short)(samples[i]*level));
                    return out.array();
                }finally{STBVorbis.stb_vorbis_close(stream);}
            }finally{MemoryUtil.memFree(compressed);}
        }

        static Film open(Movie movie,boolean preview) throws IOException {
            try(var index=InfoScreen.class.getResourceAsStream(movie.path+".idx");
                var jpeg=InfoScreen.class.getResourceAsStream(movie.path+".mjpg")){
                if(index==null || jpeg==null)throw new IOException("Missing guide files");
                return new Film(new DataInputStream(index),jpeg,movie.seconds,preview?movie.posterTime:-1);
            }
        }
        Film(DataInputStream index,InputStream jpeg,int seconds,double posterTime) throws IOException {
            fps=index.readInt();
            int frames=index.readInt();
            if(fps<1 || fps>30 || frames!=fps*seconds)throw new IOException("Invalid video duration");
            int[] starts=new int[frames+1];
            for(int i=0;i<frames;i++){
                int length=index.readInt();
                if(length<4 || length>1024*1024 || starts[i]+length>64*1024*1024)
                    throw new IOException("Invalid frame length");
                starts[i+1]=starts[i]+length;
            }
            if(index.read()!=-1)throw new IOException("Unexpected index data");
            boolean preview=posterTime>=0;
            if(preview){
                int frame=(int)Math.round(posterTime*fps);
                jpeg.skipNBytes(starts[frame]);
                count=1;
                offsets=new int[]{0,starts[frame+1]-starts[frame]};
            }else{
                count=frames;
                offsets=starts;
            }
            bytes=MemoryUtil.memAlloc(offsets[count]);
            try{
                var channel=Channels.newChannel(jpeg);
                while(bytes.hasRemaining())if(channel.read(bytes)<0)throw new IOException("Incomplete video");
                if(!preview && jpeg.read()!=-1)throw new IOException("Unexpected video data");
                bytes.flip();
                decode(0,null);
            }catch(IOException | RuntimeException e){close();throw e;}
        }
        void decode(int frame,NativeImage image) throws IOException {
            ByteBuffer jpeg=bytes.slice(offsets[frame],offsets[frame+1]-offsets[frame]);
            try(var stack=MemoryStack.stackPush()){
                var w=stack.mallocInt(1);
                var h=stack.mallocInt(1);
                var channels=stack.mallocInt(1);
                if(jpeg.getShort(0)!=(short)0xffd8 || !STBImage.stbi_info_from_memory(jpeg,w,h,channels)
                        || w.get(0)<1 || h.get(0)<1 || w.get(0)>1920 || h.get(0)>1080)
                    throw new IOException("Invalid JPEG header");
                if(image==null){width=w.get(0);height=h.get(0);return;}
                if(w.get(0)!=width || h.get(0)!=height || image.getWidth()!=width || image.getHeight()!=height
                        || image.getFormat()!=NativeImage.Format.RGBA || image.imageId()==0)
                    throw new IOException("Unexpected frame dimensions");
                var pixels=STBImage.stbi_load_from_memory(jpeg,w,h,channels,4);
                if(pixels==null)throw new IOException("Invalid JPEG frame");
                try{
                    if(pixels.remaining()!=width*height*4)throw new IOException("Unexpected decoded size");
                    MemoryUtil.memCopy(MemoryUtil.memAddress(pixels),image.imageId(),pixels.remaining());
                }finally{STBImage.stbi_image_free(pixels);}
            }
        }
        @Override public void close(){
            if(bytes!=null){MemoryUtil.memFree(bytes);bytes=null;}
        }
    }
}
