package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only the 40-tick floating Totem of Undying. The timer still advances when hidden. */
@Mixin(InGameOverlayRenderer.class)
abstract class TotemPop {
    @Shadow(remap=false) private ItemStack field_59972;

    @Inject(method="method_70939",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void lastact$hidePop(CallbackInfo ci) {
        if(field_59972!=null && field_59972.isOf(Items.TOTEM_OF_UNDYING) && OreoCraft.totemScale()<=0)
            ci.cancel();
    }

    @Inject(method="method_70939",at=@At(value="INVOKE",target="Lnet/minecraft/class_4587;method_22903()V",
            shift=At.Shift.AFTER,remap=false),remap=false,require=0)
    private void lastact$sizePop(MatrixStack matrices,float tickProgress,OrderedRenderCommandQueue queue,CallbackInfo ci) {
        if(field_59972==null || !field_59972.isOf(Items.TOTEM_OF_UNDYING))return;
        float size=OreoCraft.totemScale();
        // Scale before the vanilla wobble, inside its push/pop. Leave depth and lighting normals alone.
        if(size>0 && size<1)matrices.peek().getPositionMatrix().scale(size,size,1f);
    }
}
