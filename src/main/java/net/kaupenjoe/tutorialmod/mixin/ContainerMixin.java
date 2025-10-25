package net.kaupenjoe.tutorialmod.mixin;


import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.kaupenjoe.tutorialmod.Tutorialmod;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Container.class)
public interface ContainerMixin {
    @ModifyReturnValue(
            method = "Lnet/minecraft/world/Container;getMaxStackSize()I",
            at = @At("RETURN")
    )
    private int maximizeStackSize(int original) {
        return Tutorialmod.ABSOLUTE_MAXIMUM_STACK_SIZE;
    }
}
