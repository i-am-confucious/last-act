package dev.lastact.mixin;

import dev.lastact.GroveScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Use the space beside the 200px search field. Leave the world's search input alone. */
@Mixin(SelectWorldScreen.class)
abstract class GroveButton extends Screen {
    @Unique private ButtonWidget lastact$grove;
    protected GroveButton(Text title){super(title);}

    @Inject(method="method_25426",at=@At("TAIL"),remap=false)
    private void lastact$addGrove(CallbackInfo ci){
        if(!GroveScreen.available(client))return;
        lastact$grove=addDrawableChild(ButtonWidget.builder(Text.literal("Oreo Grove"),
                b->client.setScreen(new GroveScreen(this))).dimensions(0,0,80,20).build());
        lastact$grove.setTooltip(Tooltip.of(Text.literal("Create a new Oreo Grove world.")));
        lastact$placeGrove();
    }
    @Inject(method="method_48640",at=@At("TAIL"),remap=false)
    private void lastact$resizeGrove(CallbackInfo ci){lastact$placeGrove();}
    @Unique private void lastact$placeGrove(){
        if(lastact$grove==null)return;
        int room=Math.min(86,width/2-111);
        lastact$grove.visible=room>=39;
        lastact$grove.setDimensionsAndPosition(Math.max(39,room),20,width/2+106,22);
        lastact$grove.setMessage(Text.literal(room>=67?"Oreo Grove":"Grove"));
    }
}
