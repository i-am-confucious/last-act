package dev.lastact.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resource.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Fabric Loader alone does not mount mod assets. Expose just our client resources from the JAR. */
@Mixin(ReloadableResourceManagerImpl.class)
abstract class OreoResources {
    @Shadow(remap=false) @Final private ResourceType field_14294;

    @ModifyVariable(method="method_18232",at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
    private List<ResourcePack> lastact$assets(List<ResourcePack> packs){
        if(field_14294!=ResourceType.CLIENT_RESOURCES)return packs;
        var marker=Identifier.of("lastact","items/golden_oreo.json");
        for(var pack:packs)
            if(pack.getNamespaces(field_14294).contains("lastact") && pack.open(field_14294,marker)!=null)return packs;
        var info=new ResourcePackInfo("lastact",Text.literal("OreoCraft"),ResourcePackSource.BUILTIN,Optional.empty());
        var extra=new ArrayList<ResourcePack>();
        for(var root:FabricLoader.getInstance().getModContainer("lastact").orElseThrow().getRootPaths())
            extra.add(new DirectoryResourcePack(info,root));
        extra.addAll(packs);
        return extra;
    }
}
