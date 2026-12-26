package dev.lastact;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Native widgets keep keyboard navigation, narration and GUI scaling. */
final class Panel extends Screen {
    private final Settings s;
    private int x,y,w,col;
    Panel(Settings settings){super(Text.literal("Last Act"));s=settings;}
    @Override public boolean shouldPause(){return false;}
    private void button(int x,int y,int width,String label,Runnable action){
        addDrawableChild(ButtonWidget.builder(Text.literal(label),b->action.run()).dimensions(x,y,width,19).build());
    }
    private void refresh(){s.save();clearAndInit();}
    private static String on(boolean value){return value?"On":"Off";}
    @Override protected void init(){
        w=Math.min(width-14,393); col=w/3; w=3*col;
        x=(width-w)/2; y=(height-224)/2;
        for(int i=0;i<Scenes.NAMES.length;i++){
            int k=i;
            String name=(s.selected==i?"§b":"")+Scenes.NAMES[i];
            button(x+i%3*col+1,y+30+i/3*21,col-2,name,()->{s.selected=k; refresh();});
        }
        button(x+1,y+139,col-2,"Preview",()->{close();LastAct.preview(s.selected);});
        button(x+col+1,y+139,col-2,s.shuffle?"Mode: Shuffle":"Mode: Pinned",()->{s.shuffle=!s.shuffle; refresh();});
        button(x+col*2+1,y+139,col-2,"Kills: "+on(s.enabled),()->{s.enabled=!s.enabled; refresh();});
        button(x+1,y+160,col-2,"Sound: "+on(s.sound),()->{s.sound=!s.sound; refresh();});
        button(x+col+1,y+160,col-2,s.compact?"Size: Small":"Size: Full",()->{s.compact=!s.compact; refresh();});
        button(x+col*2+1,y+160,col-2,"Updates: "+on(s.updates),()->{s.updates=!s.updates;refresh();});
        button(x+w/2-48,y+201,96,"Done",this::close);
    }
    @Override public void render(DrawContext g,int mouseX,int mouseY,float delta){
        g.fill(x-4,y-2,x+w+4,y+225,0xd4111323);
        g.fill(x-4,y-2,x+w+4,y,0xff83ece7);
        g.drawTextWithShadow(textRenderer,"Last Act  §7"+LastAct.version,x+3,y+5,0xff93fdf2);
        String current=!s.enabled?"Kills disabled":s.shuffle?"Shuffle all 15":"Pinned  "+Scenes.NAMES[s.selected];
        g.drawTextWithShadow(textRenderer,current,x+w-3-textRenderer.getWidth(current),y+5,0xffffffff);
        String hint=s.shuffle?"Select an effect to preview. Pin it to use on every kill.":"Choose an effect for every kill.";
        g.drawCenteredTextWithShadow(textRenderer,hint,width/2,y+18,0xffcad2df);
        String status=s.saved?(s.updates==LastAct.updatesAtLaunch?LastAct.updateStatus:"Update setting takes effect next launch."):"Could not save config/lastact.properties";
        g.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(status,w-5),width/2,y+185,0xffa6bbc9);
        super.render(g,mouseX,mouseY,delta);
    }
}
