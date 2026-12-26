package dev.lastact;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Five columns on wide displays, paged buttons at larger GUI scales. */
final class Panel extends Screen {
    private final Settings s;
    private int x,y,w,page=-1,pages;
    private ButtonWidget check;
    Panel(Settings settings){super(Text.literal("CrystalOreo"));s=settings;}
    @Override public boolean shouldPause(){return false;}
    private ButtonWidget button(int left,int top,int width,String label,Runnable action){
        return addDrawableChild(ButtonWidget.builder(Text.literal(label),b->action.run())
            .dimensions(left,top,width,19).build());
    }
    private void control(int column,int row,String label,String tooltip,Runnable action){
        button(x+column*w/4+1,y+129+row*21,w/4-2,label,action)
            .setTooltip(Tooltip.of(Text.literal(tooltip)));
    }
    private void refresh(){s.save();clearAndInit();}
    private static String on(boolean value){return value?"On":"Off";}
    @Override protected void init(){
        w=Math.min(width-14,544)/4*4;
        int cols=w>=485?5:3;
        int count=5*cols;
        pages=(Scenes.NAMES.length+count-1)/count;
        if(page<0 || page>=pages)page=s.selected/count;
        x=(width-w)/2; y=(height-226)/2;
        if(pages>1){
            button(x+w-76,y+1,20,"<",()->{page=(page+pages-1)%pages; clearAndInit();});
            button(x+w-21,y+1,20,">",()->{page=(page+1)%pages; clearAndInit();});
        }
        for(int i=0;i<count && page*count+i<Scenes.NAMES.length;i++){
            int k=page*count+i;
            var choice=button(x+(i%cols)*w/cols+1,y+23+i/cols*20,w/cols-2,Scenes.NAMES[k],()->{
                s.selected=k;refresh();
            });
            if(k==s.selected)choice.setMessage(Text.literal(Scenes.NAMES[k]).formatted(Formatting.AQUA));
        }
        control(0,0,"Preview","Play "+Scenes.NAMES[s.selected]+" in front of you.",()->{close();CrystalOreo.preview(s.selected);});
        control(1,0,s.shuffle?"Shuffle":"Pinned","Shuffle all 25, or pin the selected scene for every kill.",()->{s.shuffle=!s.shuffle;refresh();});
        control(2,0,"Focus: "+on(s.focus),"Turn toward the scene and dim the world. Move the mouse to release the camera.",()->{s.focus=!s.focus;refresh();});
        control(3,0,"Kills: "+on(s.enabled),"Play effects on player kills. Previews work either way.",()->{s.enabled=!s.enabled;refresh();});
        control(0,1,"Sound: "+on(s.sound),"Play local sound effects.",()->{s.sound=!s.sound;refresh();});
        control(1,1,s.compact?"FX: Small":"FX: Full","Change the size of the finisher.",()->{s.compact=!s.compact;refresh();});
        control(2,1,"Updates: "+on(s.updates),"Check on launch and when returning after an hour away. Queued updates install on exit.",()->{
            s.updates=!s.updates;
            if(s.updates)CrystalOreo.checkNow();
            refresh();
        });
        control(3,1,"Done","Save and close.",this::close);
        int half=(w-48)/2;
        addDrawableChild(new Percent(x+1,y+173,half-2,"Crystals",25,200,s.crystalPercent,
            v->s.crystalPercent=v,"Scale the floating part of all End Crystals. Hitboxes stay the same."));
        addDrawableChild(new Percent(x+half+1,y+173,half-2,"Duration",100,200,s.lengthPercent,
            v->s.lengthPercent=v,"100% is the original speed. Higher values give you more time to watch."));
        button(x+2*half+1,y+173,46,"Reset",()->{s.crystalPercent=100;s.lengthPercent=Scenes.DEFAULT_LENGTH;refresh();})
            .setTooltip(Tooltip.of(Text.literal("Reset both sliders.")));
        check=button(x+w-71,y+199,70,"Check now",CrystalOreo::checkNow);
        check.active=CrystalOreo.canCheck();
        check.setTooltip(Tooltip.of(Text.literal("With Updates on, check GitHub now and install a verified update on exit.")));
    }
    @Override public void tick(){super.tick();if(check!=null)check.active=CrystalOreo.canCheck();}
    private static final class Percent extends SliderWidget {
        private final int min,max;
        private final String name;
        private final IntConsumer set;
        Percent(int x,int y,int width,String name,int min,int max,int percent,IntConsumer set,String hint){
            super(x,y,width,19,Text.empty(),(percent-min)/(double)(max-min));
            this.name=name;this.set=set;this.min=min;this.max=max;
            setTooltip(Tooltip.of(Text.literal(hint)));
            updateMessage();
        }
        private int percent(){return min+5*(int)Math.round(value*(max-min)/5);}
        @Override protected void updateMessage(){setMessage(Text.literal(name+" "+percent()+"%"));}
        @Override protected void applyValue(){set.accept(percent());}
    }
    @Override public void removed(){s.save(); super.removed();}
    @Override public void render(DrawContext g,int mouseX,int mouseY,float delta){
        g.fill(x-4,y-3,x+w+4,y+226,0xe2111323);
        g.fill(x-4,y-3,x+w+4,y-1,0xff83ece7);
        g.drawTextWithShadow(textRenderer,"CrystalOreo  §7"+CrystalOreo.version,x+3,y+7,0xff93fdf2);
        if(pages>1)g.drawCenteredTextWithShadow(textRenderer,(page+1)+"/"+pages,x+w-39,y+7,0xffffffff);
        g.drawCenteredTextWithShadow(textRenderer,(s.shuffle?"Preview  ":"Pinned  ")+Scenes.NAMES[s.selected],
                width/2+(pages>1?12:0),y+7,0xffecf7ff);
        String hint=s.shuffle?"Select a scene. Click Shuffle to pin it.":"Pinned scene plays on every kill.";
        g.drawTextWithShadow(textRenderer,hint,x+3,y+198,0xffc9d7e6);
        String status=s.saved?CrystalOreo.statusText():"Could not save config/lastact.properties";
        g.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(status,w-78),x+3,y+211,0xff99aabd);
        super.render(g,mouseX,mouseY,delta);
    }
}
