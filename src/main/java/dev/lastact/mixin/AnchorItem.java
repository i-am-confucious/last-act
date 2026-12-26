package dev.lastact.mixin;

import dev.lastact.AnchorAtlas;
import dev.lastact.OreoArt;
import dev.lastact.OreoTextures;
import org.spongepowered.asm.mixin.injection.ModifyArg;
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
    // Only substitute the render model lookup. Leave the stack, components, glint and item usage alone.
    @ModifyArg(method="method_65596",at=@At(value="INVOKE",ordinal=1,
        target="Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"),index=0,remap=false,require=0)
    private Object lastact$cookieItem(Object key){return OreoArt.item(key);}

    @Inject(method="method_65596",at=@At("TAIL"),remap=false)
    private void lastact$anchorIcon(ItemRenderState state,ItemStack stack,ItemDisplayContext context,
                                    World world,HeldItemContext holder,int seed,CallbackInfo ci){
        Object key=AnchorAtlas.itemKey();
        if(key!=null && stack.isOf(Items.RESPAWN_ANCHOR))state.addModelKey(key);
        if(context==ItemDisplayContext.GUI && OreoTextures.itemKey()!=null)state.addModelKey(OreoTextures.itemKey());
    }
}
