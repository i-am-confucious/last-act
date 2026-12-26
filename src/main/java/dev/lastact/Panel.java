package dev.lastact;

import java.util.BitSet;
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
    private int x,y,w,top,page=-1,pages;
    private BitSet draft;
    private int charge=-1;
    private boolean anchorError;
    private ButtonWidget check;
    Panel(Settings settings){super(Text.literal("OreoCraft"));s=settings;}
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
    void toggleMaster(){
        charge=-1;
        OreoCraft.setMaster(!s.master);
        clearAndInit();
    }
    private String shortcut(){return s.menuKey==75?"Ctrl + K":"Ctrl + menu key";}
    private void editRotation(){
        draft=(BitSet)s.rotation.clone();
        clearAndInit();
    }
    private void cancelEdit(){draft=null;clearAndInit();}
    @Override public void close(){
        if(charge>=0){charge=-1;clearAndInit();}
        else if(s.master && draft!=null)cancelEdit();
        else super.close();
    }
    private void anchorControls(){
        AnchorIcons.prepare(client.getTextureManager());
        w=Math.min(width-14,444)/3*3;
        x=(width-w)/2; top=(height-222)/2;
        for(int i=0;i<=4;i++){
            int value=i;
            button(x+w-108+i*22,top+1,20,(charge==i?"§b":"")+i,()->{charge=value;clearAndInit();});
        }
        for(AnchorSkin skin:AnchorSkin.values()){
            if(skin==AnchorSkin.ORIGINAL)continue;
            int index=skin.ordinal()-1;
            addDrawableChild(new AnchorButton(x+index%3*w/3+2,top+24+index/3*86,w/3-4,skin));
        }
        button(x+1,top+199,73,s.anchor==AnchorSkin.ORIGINAL?"§bOriginal":"Original",()->pick(AnchorSkin.ORIGINAL))
            .setTooltip(Tooltip.of(Text.literal("Restore the anchor from your current resource pack.")));
        button(x+w-55,top+199,54,"Back",this::close);
    }
    private void pick(AnchorSkin skin){
        anchorError=!OreoCraft.chooseAnchor(skin);
        clearAndInit();
    }
    private final class AnchorButton extends ButtonWidget {
        final AnchorSkin skin;
        AnchorButton(int x,int y,int width,AnchorSkin skin){
            super(x,y,width,83,net.minecraft.text.Text.literal(skin.title),b->Panel.this.pick(skin),DEFAULT_NARRATION_SUPPLIER);
            this.skin=skin;
        }
        @Override protected void drawIcon(DrawContext g,int mouseX,int mouseY,float delta){
            boolean applied=skin==AnchorAtlas.itemKey();
            int left=getX(),top=getY(),center=left+getWidth()/2;
            int border=isSelected()?0xfff6fbff:applied?0xff83ece7:0xff3e475c;
            g.fill(left,top,left+getWidth(),top+getHeight(),border);
            g.fill(left+1,top+1,left+getWidth()-1,top+getHeight()-1,applied?0xff1c3c45:isSelected()?0xff283147:0xff191e30);
            AnchorIcons.draw(g,skin,charge,center-32,top+3);
            g.drawCenteredTextWithShadow(textRenderer,skin.title,center,top+69,applied?0xff93fdf2:0xffedf4fb);
            if(applied)g.drawTextWithShadow(textRenderer,"✓",left+5,top+5,0xff93fdf2);
        }
    }
    private void rotationControls(){
        control(0,0,"Select all","Include every finisher.",()->{draft=Rotation.all();clearAndInit();});
        control(1,0,"Clear","Uncheck everything so you can pick a few.",()->{draft.clear();clearAndInit();});
        control(2,0,"Cancel","Keep your previous rotation.",this::cancelEdit);
        var save=button(x+3*w/4+1,y+129,w/4-2,"Save",()->{
            if(draft.isEmpty())return;
            s.rotation=draft;
            s.shuffle=true;
            draft=null;
            refresh();
        });
        save.active=!draft.isEmpty();
        save.setTooltip(Tooltip.of(Text.literal("Save the checked finishers and switch to Shuffle.")));
    }
    private static String on(boolean value){return value?"On":"Off";}
    @Override protected void init(){
        check=null;
        if(!s.master){
            w=Math.min(width-14,280);
            x=(width-w)/2; top=(height-72)/2;
            button(x+8,top+44,w-83,"Turn mod on",this::toggleMaster);
            button(x+w-71,top+44,63,"Done",this::close);
            return;
        }
        if(charge>=0){anchorControls();return;}
        w=Math.min(width-14,544)/4*4;
        boolean wide=w>=485 && height>=260;
        int cols=wide?5:3;
        int count=(wide?6:5)*cols;
        int extra=wide?20:0;
        pages=(Scenes.NAMES.length+count-1)/count;
        if(page<0 || page>=pages)page=s.selected/count;
        x=(width-w)/2; top=(height-226-extra)/2; y=top+extra;
        if(pages>1){
            button(x+w-76,top+1,20,"<",()->{page=(page+pages-1)%pages; clearAndInit();});
            button(x+w-21,top+1,20,">",()->{page=(page+1)%pages; clearAndInit();});
        }
        for(int i=0;i<count && page*count+i<Scenes.NAMES.length;i++){
            int k=page*count+i;
            int rowCount=Math.min(cols,Scenes.NAMES.length-page*count-i/cols*cols);
            int inset=(cols-rowCount)*w/(2*cols);
            var choice=button(x+inset+(i%cols)*w/cols+1,top+23+i/cols*20,w/cols-2,Scenes.NAMES[k],()->{
                if(draft!=null){draft.flip(k); clearAndInit();}
                else {s.selected=k;refresh();}
            });
            if(draft!=null){
                boolean included=draft.get(k);
                choice.setMessage(Text.literal((included?"✓ ":"")+Scenes.NAMES[k])
                    .formatted(included?Formatting.AQUA:Formatting.GRAY));
            }else if(k==s.selected)choice.setMessage(Text.literal(Scenes.NAMES[k]).formatted(Formatting.AQUA));
        }
        if(draft!=null){rotationControls();return;}
        button(x+1,top+1,58,"Mod: On",this::toggleMaster)
            .setTooltip(Tooltip.of(Text.literal("Turn off all OreoCraft effects. "+shortcut()+" toggles the mod in game.")));
        button(x+61,top+1,81,"My death: "+on(s.myDeath),()->{s.myDeath=!s.myDeath;refresh();})
            .setTooltip(Tooltip.of(Text.literal("Pull back and play your pinned or shuffled finisher with your skin on the death screen. Respawn at any time.")));
        control(0,0,"Preview","Play "+Scenes.NAMES[s.selected]+" in front of you.",()->{close();OreoCraft.preview(s.selected);});
        control(1,0,s.shuffle?"Shuffle":"Pinned","Switch between your saved rotation and a single pinned scene.",()->{s.shuffle=!s.shuffle;refresh();});
        control(2,0,"Edit rotation","Choose the finishers that play in Shuffle.",this::editRotation);
        control(3,0,"Focus: "+on(s.focus),"Turn toward the scene and dim the world. Move the mouse to release the camera.",()->{s.focus=!s.focus;refresh();});
        control(0,1,"Sound: "+on(s.sound),"Play local sound effects.",()->{s.sound=!s.sound;refresh();});
        control(1,1,s.compact?"FX: Small":"FX: Full","Change the size of the finisher.",()->{s.compact=!s.compact;refresh();});
        control(2,1,"Updates: "+on(s.updates),"Check on launch and when returning after an hour away. Queued updates install on exit.",()->{
            s.updates=!s.updates;
            if(s.updates)OreoCraft.checkNow();
            refresh();
        });
        control(3,1,"Kills: "+on(s.enabled),"Play effects on player kills. Previews work either way.",()->{s.enabled=!s.enabled;refresh();});
        int half=(w-122)/2;
        addDrawableChild(new Percent(x+1,y+173,half-2,"Crystals",25,200,s.crystalPercent,
            v->s.crystalPercent=v,"Scale the floating part of all End Crystals. Hitboxes stay the same."));
        addDrawableChild(new Percent(x+half+1,y+173,half-2,"Duration",100,200,s.lengthPercent,
            v->s.lengthPercent=v,"100% is the original speed. Higher values give you more time to watch."));
        button(x+2*half+1,y+173,46,"Reset",()->{s.crystalPercent=100;s.lengthPercent=Scenes.DEFAULT_LENGTH;refresh();})
            .setTooltip(Tooltip.of(Text.literal("Reset both sliders.")));
        button(x+w-73,y+173,72,"Anchor skins",()->{charge=4;anchorError=false;clearAndInit();})
            .setTooltip(Tooltip.of(Text.literal("Respawn Anchor appearance on this client. Current skin: "+s.anchor.title)));
        button(x+w-47,y+199,46,"Done",this::close);
        check=button(x+w-115,y+199,66,"Check now",OreoCraft::checkNow);
        check.active=OreoCraft.canCheck();
        check.setTooltip(Tooltip.of(Text.literal("With Updates on, check GitHub now and install a verified update on exit.")));
    }
    @Override public void tick(){super.tick();if(check!=null)check.active=OreoCraft.canCheck();}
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
        int bottom=!s.master?top+72:charge>=0?top+222:y+(draft==null?226:187);
        g.fill(x-4,top-3,x+w+4,bottom,0xe2111323);
        g.fill(x-4,top-3,x+w+4,top-1,0xff83ece7);
        if(!s.master){
            g.drawCenteredTextWithShadow(textRenderer,"OreoCraft "+OreoCraft.version+" is off",width/2,top+9,0xff93fdf2);
            String message=s.saved?shortcut()+" turns it back on.":"Could not save config/lastact.properties";
            g.drawCenteredTextWithShadow(textRenderer,message,width/2,top+26,s.saved?0xffc9d7e6:0xffffc26b);
            super.render(g,mouseX,mouseY,delta);
            return;
        }
        if(charge>=0){
            g.drawTextWithShadow(textRenderer,"Anchor skins",x+3,top+7,0xff93fdf2);
            g.drawTextWithShadow(textRenderer,"Preview charge",x+w-116-textRenderer.getWidth("Preview charge"),top+7,0xffc9d7e6);
            boolean failed=anchorError || (s.anchor!=AnchorSkin.ORIGINAL && AnchorAtlas.itemKey()!=s.anchor);
            String label=failed?"Skin unavailable":!s.saved?"Could not save settings":"Selected: "+s.anchor.title;
            g.drawCenteredTextWithShadow(textRenderer,label,width/2+9,top+205,failed||!s.saved?0xffffc26b:0xffc9d7e6);
            super.render(g,mouseX,mouseY,delta);
            return;
        }
        if(pages>1)g.drawCenteredTextWithShadow(textRenderer,(page+1)+"/"+pages,x+w-39,top+7,0xffffffff);
        if(draft!=null){
            g.drawTextWithShadow(textRenderer,"Edit rotation",x+3,top+7,0xff93fdf2);
            String count=draft.cardinality()+" / "+Scenes.NAMES.length+" selected";
            g.drawCenteredTextWithShadow(textRenderer,count,width/2,top+7,0xffecf7ff);
            String line=draft.isEmpty()?"Select at least one finisher.":"Only checked finishers will play in Shuffle.";
            g.drawCenteredTextWithShadow(textRenderer,line,width/2,y+155,draft.isEmpty()?0xffffc26b:0xffc9d7e6);
            g.drawCenteredTextWithShadow(textRenderer,"Save to switch to this rotation.",width/2,y+169,0xff99aabd);
            super.render(g,mouseX,mouseY,delta);
            return;
        }
        int center=pages>1?x+(w+142-76)/2:width/2;
        g.drawCenteredTextWithShadow(textRenderer,"OreoCraft §7"+OreoCraft.version,center,top+7,0xff93fdf2);
        if(pages==1){
            String title=(s.shuffle?"Preview  ":"Pinned  ")+Scenes.NAMES[s.selected];
            g.drawTextWithShadow(textRenderer,title,x+w-3-textRenderer.getWidth(title),top+7,0xffecf7ff);
        }
        String hint=s.shuffle?"Shuffle · "+s.rotation.cardinality()+" in rotation":"Pinned for every kill";
        g.drawTextWithShadow(textRenderer,hint,x+3,y+198,0xffc9d7e6);
        String status=s.saved?OreoCraft.statusText():"Could not save config/lastact.properties";
        g.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(status,w-121),x+3,y+211,0xff99aabd);
        super.render(g,mouseX,mouseY,delta);
    }
}
