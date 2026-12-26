package dev.lastact.mixin;

import dev.lastact.OreoCraft;
import dev.lastact.OreoSkyCrystal;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EndCrystalEntityRenderer.class)
abstract class OreoCrystalHook {
    // Only the floating model changes. Keep vanilla lighting, outlines, beam and pedestal.
    @ModifyArgs(method="method_3908",at=@At(value="INVOKE",
        target="Lnet/minecraft/class_11659;method_73489(Lnet/minecraft/class_3879;Ljava/lang/Object;Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;IIILnet/minecraft/class_11683$class_11792;)V",
        remap=false),require=0,remap=false)
    private void lastact$cookie(Args args,EndCrystalEntityRenderState state,MatrixStack matrices,
                                OrderedRenderCommandQueue queue,CameraRenderState camera) {
        if(!OreoCraft.oreo("crystals"))return;
        var model=OreoSkyCrystal.get();
        if(model==null)return;
        if(state.baseVisible)
            queue.submitModel(model.pedestal,state,matrices,args.get(3),args.get(4),args.get(5),args.get(6),args.get(7));
        args.set(0,model);
        args.set(3,model.layer);
    }
}
