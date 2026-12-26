package dev.lastact;

import java.util.BitSet;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Five columns on wide displays, paged buttons at larger GUI scales. */
final class Panel extends Screen {
    private final Settings s;
    private int x,y,w,top,page=-1,pages,headerEnd;
    private BitSet draft;
    private int charge=-1;
    private boolean anchorError;
    private boolean oreoPage;
    private boolean worldPage=true;
    private boolean ggPage, ggOn;
    private String winDraft, lossDraft;
    private ButtonWidget ggSave;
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
        oreoPage=false;
        ggPage=false;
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
        if(ggPage){ggPage=false;clearAndInit();}
        else if(oreoPage){oreoPage=false;clearAndInit();}
        else if(charge>=0){charge=-1;clearAndInit();}
        else if(s.master && draft!=null)cancelEdit();
        else super.close();
    }
    boolean editingChat(){return ggPage;}
    private void editChat(){
        winDraft=s.winMessage; lossDraft=s.lossMessage;
        ggOn=s.autoGG; ggPage=true;
        clearAndInit();
    }
    private void chatField(int at,String label,String initial,java.util.function.Consumer<String> changed){
        var field=addDrawableChild(new TextFieldWidget(textRenderer,x+9,top+at,w-18,19,Text.literal(label)));
        field.setMaxLength(100);
        field.setPlaceholder(Text.literal("Don't send"));
        field.setText(initial);
        field.setChangedListener(changed);
    }
    private void chatControls(){
        w=Math.min(width-14,360);
        x=(width-w)/2; top=(height-190)/2;
        button(x+w-70,top+6,62,on(ggOn),()->{ggOn=!ggOn;clearAndInit();});
        chatField(44,"Win message",winDraft,v->winDraft=v);
        chatField(86,"Loss message",lossDraft,v->lossDraft=v);
        button(x+8,top+163,w/2-10,"Cancel",this::close);
        ggSave=button(x+w/2+2,top+163,w/2-10,"Save",()->{
            String win=AutoGG.clean(winDraft),loss=AutoGG.clean(lossDraft);
            if(win==null || loss==null)return;
            s.winMessage=win;s.lossMessage=loss;s.autoGG=ggOn;
            s.save();close();
        });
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
            if(skin==AnchorSkin.ORIGINAL || skin==AnchorSkin.STUFFED)continue;
            int index=skin.ordinal()-1;
            addDrawableChild(new AnchorButton(x+index%3*w/3+2,top+24+index/3*86,w/3-4,skin));
        }
        button(x+1,top+199,56,OreoCraft.anchorSkin()==AnchorSkin.ORIGINAL?"§bOriginal":"Original",()->pick(AnchorSkin.ORIGINAL))
            .setTooltip(Tooltip.of(Text.literal("Restore the anchor from your current resource pack.")));
        button(x+59,top+199,70,Oreo.ANCHOR.on()?"§bOreo filling":"Oreo filling",()->pick(AnchorSkin.STUFFED))
            .setTooltip(Tooltip.of(Text.literal("Turn on Oreo Mode and fill the wafers with cream as the anchor charges.")));
        button(x+w-55,top+199,54,"Back",this::close);
    }
    private void pick(AnchorSkin skin){
        anchorError=!OreoCraft.chooseAnchor(skin);
        clearAndInit();
    }
    private void saveOreo(){
        anchorError=!OreoCraft.updateOreo();
        clearAndInit();
    }
    private void oreoControls(){
        w=Math.min(width-14,420)/2*2;
        x=(width-w)/2; top=(height-226)/2;
        button(x+1,top+1,86,"Oreo Mode: "+on(s.oreoMode),()->{s.oreoMode=!s.oreoMode;saveOreo();})
            .setTooltip(Tooltip.of(Text.literal("Pause or resume only these effects. Your selections stay saved.")));
        button(x+89,top+1,w-90,"Super Duper Double Stuffed Maxx",()->{
            s.oreoMode=true;
            s.oreos.addAll(java.util.EnumSet.allOf(Oreo.class));
            saveOreo();
        }).setTooltip(Tooltip.of(Text.literal("Turn on Oreo Mode with every effect selected.")));
        button(x+w-111,top+204,55,"Clear all",()->{s.oreos.clear();saveOreo();})
            .setTooltip(Tooltip.of(Text.literal("Clear the list, then turn on only what you want.")));
        for(Oreo effect:Oreo.values()){
            int i=effect.ordinal()-(worldPage?Oreo.PER_PAGE:0);
            if(i<0 || (!worldPage && i>=Oreo.PER_PAGE))continue;
            boolean checked=s.oreos.contains(effect);
            var choice=button(x+1+(i%2)*w/2,top+23+(i/2)*(worldPage?18:20),w/2-2,
                    (checked?"§b✓  ":"§7")+effect.title,()->{
                if(!s.oreos.remove(effect))s.oreos.add(effect);
                saveOreo();
            });
            if(worldPage)choice.setHeight(17);
            choice.setTooltip(Tooltip.of(Text.literal(effect.hint)));
        }
        button(x+1,top+204,66,worldPage?"§bWorld":"World",()->{worldPage=true;clearAndInit();})
            .setTooltip(Tooltip.of(Text.literal("Player skins, mobs, blocks and textures.")));
        button(x+69,top+204,58,!worldPage?"§bEffects":"Effects",()->{worldPage=false;clearAndInit();})
            .setTooltip(Tooltip.of(Text.literal("Anchors, crystals, finishers, golden Oreos and HUD effects.")));
        button(x+w-54,top+204,53,"Back",this::close);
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
    private void info(int left,int width){
        button(left,top+1,width,"Info",()->client.setScreen(new InfoScreen(this)))
            .setTooltip(Tooltip.of(Text.literal("Watch the mod guide or the origin story.")));
    }
    @Override protected void init(){
        check=null;
        if(!s.master){
            w=Math.min(width-14,280);
            x=(width-w)/2; top=(height-72)/2;
            button(x+8,top+44,w-131,"Turn mod on",this::toggleMaster);
            button(x+w-119,top+44,44,"Info",()->client.setScreen(new InfoScreen(this)));
            button(x+w-71,top+44,63,"Done",this::close);
            return;
        }
        if(charge>=0){anchorControls();return;}
        if(ggPage){chatControls();return;}
        if(oreoPage){oreoControls();return;}
        w=Math.min(width-14,544)/4*4;
        boolean wide=w>=485 && height>=260;
        int cols=wide?5:3;
        int count=(wide?6:5)*cols;
        int extra=wide?20:0;
        pages=(Scenes.NAMES.length+count-1)/count;
        if(page<0 || page>=pages)page=s.selected/count;
        x=(width-w)/2; top=(height-234-extra)/2; y=top+extra;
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
        boolean small=pages>1 && w<340;
        int myDeath=small?55:61,oreo=small?131:144,infoLeft=small?195:220;
        button(x+1,top+1,myDeath-3,"Mod: On",this::toggleMaster)
            .setTooltip(Tooltip.of(Text.literal("Turn off all OreoCraft effects. "+shortcut()+" toggles the mod in game.")));
        button(x+myDeath,top+1,oreo-myDeath-2,"My death: "+on(s.myDeath),()->{s.myDeath=!s.myDeath;refresh();})
            .setTooltip(Tooltip.of(Text.literal("Pull back and play your pinned or shuffled finisher with your skin on the death screen. Respawn at any time.")));
        button(x+oreo,top+1,infoLeft-oreo-2,(s.oreoMode?"§b":"")+"Oreo Mode",()->{oreoPage=true;anchorError=false;clearAndInit();})
            .setTooltip(Tooltip.of(Text.literal("Oreo Mode is "+on(s.oreoMode)+". Choose individual effects or turn them all on.")));
        headerEnd=infoLeft+(small?31:42);
        info(x+infoLeft,headerEnd-infoLeft);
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
        int half=(w-114)/2;
        addDrawableChild(new Percent(x+1,y+173,half-2,"Crystals",25,200,s.crystalPercent,
            v->s.crystalPercent=v,"Scale the floating part of all End Crystals. Hitboxes stay the same."));
        addDrawableChild(new Percent(x+half+1,y+173,half-2,"Duration",100,200,s.lengthPercent,
            v->s.lengthPercent=v,"100% is the original speed. Higher values give you more time to watch."));
        addDrawableChild(new Percent(x+2*half+1,y+173,w-2*half-2,"Totem pop size",0,100,s.totemPercent,
            v->s.totemPercent=v,"0% hides the pop. 100% is normal size. Use the arrow keys for 1% steps."));
        button(x+75,y+195,38,"Reset",()->{s.crystalPercent=100;s.lengthPercent=Scenes.DEFAULT_LENGTH;s.totemPercent=100;refresh();})
            .setTooltip(Tooltip.of(Text.literal("Reset all three sliders.")));
        button(x+1,y+195,72,"Anchor skins",()->{charge=4;anchorError=false;clearAndInit();})
            .setTooltip(Tooltip.of(Text.literal("Respawn Anchor appearance on this client. Current skin: "+OreoCraft.anchorSkin().title)));
        button(x+115,y+195,w-226,"Auto GG: "+on(s.autoGG),this::editChat)
            .setTooltip(Tooltip.of(Text.literal("Set win and loss messages for multiplayer chat. Check your server's rules.")));
        button(x+w-43,y+195,42,"Done",this::close);
        check=button(x+w-109,y+195,64,"Check now",OreoCraft::checkNow);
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
        private int percent(){
            int step=min==0?1:5;
            return min+step*(int)Math.round(value*(max-min)/step);
        }
        @Override protected void setValue(double v){
            super.setValue(min==0?Math.round(v*100)/100.0:v);
        }
        @Override public boolean keyPressed(KeyInput key){
            if(min==0 && sliderFocused && (key.key()==GLFW.GLFW_KEY_LEFT || key.key()==GLFW.GLFW_KEY_RIGHT)){
                setValue((percent()+(key.key()==GLFW.GLFW_KEY_LEFT?-1:1))/100.0);
                return true;
            }
            return super.keyPressed(key);
        }
        @Override protected void updateMessage(){setMessage(Text.literal(name+" "+percent()+"%"));}
        @Override protected void applyValue(){set.accept(percent());}
    }
    @Override public void removed(){s.save(); super.removed();}
    @Override public void render(DrawContext g,int mouseX,int mouseY,float delta){
        int bottom=!s.master?top+72:charge>=0?top+222:oreoPage?top+226:ggPage?top+190:y+(draft==null?234:187);
        g.fill(x-4,top-3,x+w+4,bottom,0xe2111323);
        g.fill(x-4,top-3,x+w+4,top-1,0xff83ece7);
        if(!s.master){
            g.drawCenteredTextWithShadow(textRenderer,"OreoCraft "+OreoCraft.version+" is off",width/2,top+9,0xff93fdf2);
            String message=s.saved?shortcut()+" turns it back on.":"Could not save config/lastact.properties";
            g.drawCenteredTextWithShadow(textRenderer,message,width/2,top+26,s.saved?0xffc9d7e6:0xffffc26b);
            super.render(g,mouseX,mouseY,delta);
            return;
        }
        if(ggPage){
            ggSave.active=AutoGG.clean(winDraft)!=null && AutoGG.clean(lossDraft)!=null;
            g.drawTextWithShadow(textRenderer,"Auto GG",x+8,top+11,0xff93fdf2);
            g.drawTextWithShadow(textRenderer,"Win message",x+8,top+31,0xffecf7ff);
            g.drawTextWithShadow(textRenderer,"Loss message",x+8,top+73,0xffecf7ff);
            g.drawTextWithShadow(textRenderer,"Sends in multiplayer chat on all servers.",x+8,top+114,0xffc9d7e6);
            g.drawTextWithShadow(textRenderer,"Leave a message blank to skip that result.",x+8,top+128,0xffc9d7e6);
            String note=ggSave.active?"Use the same message for generic endings.":"Use plain text without commands or formatting.";
            g.drawTextWithShadow(textRenderer,note,x+8,top+142,ggSave.active?0xff99aabd:0xffffc26b);
            super.render(g,mouseX,mouseY,delta);
            return;
        }
        if(oreoPage){
            boolean failed=anchorError || (Oreo.ANCHOR.on() && AnchorAtlas.itemKey()!=AnchorSkin.STUFFED);
            String count=s.oreos.size()+" / "+Oreo.values().length;
            String label=!s.saved?"Save failed":failed?"Skin error":!s.oreoMode?"Paused":count;
            g.drawCenteredTextWithShadow(textRenderer,label,x+w/2+8,top+210,failed||!s.saved?0xffffc26b:0xffc9d7e6);
            super.render(g,mouseX,mouseY,delta);
            return;
        }
        if(charge>=0){
            g.drawTextWithShadow(textRenderer,"Anchor skins",x+3,top+7,0xff93fdf2);
            g.drawTextWithShadow(textRenderer,"Preview charge",x+w-116-textRenderer.getWidth("Preview charge"),top+7,0xffc9d7e6);
            AnchorSkin skin=OreoCraft.anchorSkin();
            boolean failed=anchorError || (skin!=AnchorSkin.ORIGINAL && AnchorAtlas.itemKey()!=skin);
            String label=failed?"Skin unavailable":!s.saved?"Save failed":skin.title;
            g.drawCenteredTextWithShadow(textRenderer,label,width/2+37,top+205,failed||!s.saved?0xffffc26b:0xffc9d7e6);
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
        int titleSpace=w-headerEnd-(pages>1?76:0);
        if(titleSpace>=40){
            String name=titleSpace>=104?"OreoCraft §7"+OreoCraft.version:"v"+OreoCraft.version;
            int center=x+headerEnd+(pages>1?titleSpace/2:55);
            g.drawCenteredTextWithShadow(textRenderer,name,center,top+7,0xff93fdf2);
        }
        if(pages==1){
            String title=textRenderer.trimToWidth((s.shuffle?"Preview  ":"Pinned  ")+Scenes.NAMES[s.selected],w-headerEnd-117);
            g.drawTextWithShadow(textRenderer,title,x+w-3-textRenderer.getWidth(title),top+7,0xffecf7ff);
        }
        String hint=s.shuffle?"Shuffle · "+s.rotation.cardinality()+" in rotation":"Pinned for every kill";
        if(titleSpace<40)hint="v"+OreoCraft.version+" · "+hint;
        String status=s.saved?OreoCraft.statusText():"Could not save config/lastact.properties";
        if(textRenderer.getWidth(status)+textRenderer.getWidth(hint)+16<=w)
            g.drawTextWithShadow(textRenderer,hint,x+w-3-textRenderer.getWidth(hint),y+220,0xffc9d7e6);
        g.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(status,w-6),x+3,y+220,0xff99aabd);
        super.render(g,mouseX,mouseY,delta);
    }
}
