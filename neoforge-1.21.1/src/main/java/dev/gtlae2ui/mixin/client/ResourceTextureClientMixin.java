package dev.gtlae2ui.mixin.client;

import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import dev.gtlae2ui.client.Ae2UiRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skins GTCEu & LDLib full-area ResourceTextures (displays, steam panels, slots, fluid overlays)
 * into crisp procedural AE2 Cool Lavender-Slate & Dark Terminal HUD primitives.
 */
@Mixin(value = ResourceTexture.class, remap = false)
public abstract class ResourceTextureClientMixin {

    @Shadow
    public ResourceLocation imageLocation;

    @Inject(method = "drawSubAreaInternal", at = @At("HEAD"), cancellable = true)
    private void gtlae2$skinResourceTexture(
            GuiGraphics graphics,
            float x,
            float y,
            float width,
            float height,
            float drawnU,
            float drawnV,
            float drawnWidth,
            float drawnHeight,
            CallbackInfo ci
    ) {
        if (imageLocation == null) return;
        String ns = imageLocation.getNamespace();
        if (!"gtceu".equals(ns) && !"ldlib".equals(ns)) return;

        String path = imageLocation.getPath();
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(width);
        int ih = Math.round(height);
        if (iw <= 0 || ih <= 0) return;

        if (gtlae2$isDisplayWell(path)) {
            Ae2UiRenderer.drawAeTerminalWell(graphics, ix, iy, iw, ih);
            ci.cancel();
        } else if (gtlae2$isPanelBackground(path)) {
            Ae2UiRenderer.drawAePanelBox(graphics, ix, iy, iw, ih);
            ci.cancel();
        } else if (gtlae2$isSlotWell(path)) {
            Ae2UiRenderer.drawAeSlotWell(graphics, ix, iy, iw, ih);
            ci.cancel();
        } else if (gtlae2$isButtonSurface(path)) {
            Ae2UiRenderer.drawAeButton(graphics, ix, iy, iw, ih, drawnV > 0.25f);
            ci.cancel();
        } else if ("textures/gui/base/fluid_tank_overlay.png".equals(path)) {
            // Replaced by TankWidgetClientMixin's crisp AE2 meniscus & gauge ticks
            ci.cancel();
        }
    }

    @Unique
    private static boolean gtlae2$isDisplayWell(String path) {
        return "textures/gui/base/display.png".equals(path)
                || "textures/gui/base/display_bronze.png".equals(path)
                || "textures/gui/base/display_steel.png".equals(path)
                || "textures/gui/base/display_frame.png".equals(path);
    }

    @Unique
    private static boolean gtlae2$isPanelBackground(String path) {
        return "textures/gui/base/background.png".equals(path)
                || "textures/gui/base/background_bronze.png".equals(path)
                || "textures/gui/base/background_steel.png".equals(path)
                || "textures/gui/base/background_inverse.png".equals(path)
                || "textures/gui/base/bordered_background.png".equals(path)
                || "textures/gui/base/boxed_background.png".equals(path)
                || "textures/gui/primitive/primitive_background.png".equals(path)
                || "textures/gui/background.png".equals(path)
                || "textures/gui/bordered_background.png".equals(path)
                || "textures/gui/bordered_background_blue.png".equals(path);
    }

    @Unique
    private static boolean gtlae2$isSlotWell(String path) {
        return "textures/gui/base/slot.png".equals(path)
                || "textures/gui/base/slot_bronze.png".equals(path)
                || "textures/gui/base/slot_steel.png".equals(path)
                || "textures/gui/base/slot_dark.png".equals(path)
                || "textures/gui/base/darkened_slot.png".equals(path)
                || "textures/gui/base/fluid_slot.png".equals(path)
                || "textures/gui/base/fluid_tank_background.png".equals(path)
                || "textures/gui/primitive/primitive_slot.png".equals(path)
                || "textures/gui/primitive/primitive_large_fluid_tank.png".equals(path)
                || "textures/gui/slot.png".equals(path)
                || "textures/gui/darkened_slot.png".equals(path)
                || "textures/gui/fluid_slot.png".equals(path);
    }

    @Unique
    private static boolean gtlae2$isButtonSurface(String path) {
        return "textures/gui/widget/vanilla_button.png".equals(path)
                || "textures/gui/widget/toggle_button_background.png".equals(path)
                || "textures/gui/widget/number_background.png".equals(path)
                || "textures/gui/button.png".equals(path)
                || "textures/gui/button_common.png".equals(path);
    }
}
