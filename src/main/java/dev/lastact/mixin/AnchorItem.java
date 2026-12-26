package dev.lastact.mixin;

import dev.lastact.AnchorAtlas;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.HeldItemContext;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelManager.class)
abstract class AnchorItem {
    @Inject(method="method_65596",at=@At("TAIL"),remap=false)
    private void lastact$anchorIcon(ItemRenderState state,ItemStack stack,ItemDisplayContext context,
                                    World world,HeldItemContext holder,int seed,CallbackInfo ci){
        Object key=AnchorAtlas.itemKey();
        if(key!=null && stack.isOf(Items.RESPAWN_ANCHOR))state.addModelKey(key);
    }
}
