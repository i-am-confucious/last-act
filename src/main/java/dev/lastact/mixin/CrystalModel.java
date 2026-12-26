package dev.lastact.mixin;

import dev.lastact.CrystalOreo;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntityModel.class)
abstract class CrystalModel {
    // Vanilla resets the pose before setAngles. The two inner parts inherit this scale once.
    @Inject(method="method_62083",at=@At("TAIL"),remap=false)
    private void lastact$crystalScale(EndCrystalEntityRenderState state, CallbackInfo ci){
        float scale=CrystalOreo.crystalScale();
        if(scale==1f)return;
        ModelPart outer=((EndCrystalEntityModel)(Object)this).outerGlass;
        outer.xScale*=scale;
        outer.yScale*=scale;
        outer.zScale*=scale;
    }
}
