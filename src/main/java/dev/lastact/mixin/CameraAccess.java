package dev.lastact.mixin;

import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface CameraAccess {
    @Invoker(value="method_19325",remap=false)
    void lastact$setRotation(float yaw,float pitch);

    @Invoker(value="method_19318",remap=false)
    float lastact$clipToSpace(float distance);

    @Invoker(value="method_19324",remap=false)
    void lastact$moveBy(float forward,float up,float right);
}
