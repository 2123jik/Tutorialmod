//package net.kaupenjoe.tutorialmod.mixin;
//
//import com.anthonyhilyard.legendarytooltips.tooltip.ItemModelComponent;
//import org.joml.Matrix4f;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Redirect;
//
//@Mixin(ItemModelComponent.class)
//public class LTPItemModelComponetMixin {
//
//
//    @Redirect(
//            method = "renderImage",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lcom/anthonyhilyard/iceberg/util/GuiHelper;drawGradientRect(Lorg/joml/Matrix4f;IIIIIII)V"
//            )
//    )
//    private void redirectDrawGradientRect(Matrix4f matrix, int z, int left, int top, int right, int bottom, int startColor, int endColor) {
//    }
//
//    @Redirect(
//            method = "renderImage",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lcom/anthonyhilyard/iceberg/util/GuiHelper;drawGradientRectHorizontal(Lorg/joml/Matrix4f;IIIIIII)V"
//            )
//    )
//    private void redirectDrawGradientRectHorizontal(Matrix4f matrix, int z, int left, int top, int right, int bottom, int startColor, int endColor) {
//
//    }
//
//}
