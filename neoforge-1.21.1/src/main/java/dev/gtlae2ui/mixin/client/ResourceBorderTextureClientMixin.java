package dev.gtlae2ui.mixin.client;

import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import dev.gtlae2ui.client.Ae2UiRenderer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skins 9-slice ResourceBorderTexture instances (BACKGROUND, SLOT, FLUID_SLOT, BUTTON, etc.)
 * directly at full resolution so bevel corners are razor-sharp without 9-slice stretching.
 */
@Mixin(value = ResourceBorderTexture.class, remap = false)
public abstract class ResourceBorderTextureClientMixin extends ResourceTexture {

    @Inject(method = "drawSubAreaInternal", at = @At("HEAD"), cancellable = true)
    private void gtlae2$skinBorderTexture(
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
        if (this.imageLocation == null) return;
        String ns = this.imageLocation.getNamespace();
        if (!"gtceu".equals(ns) && !"ldlib".equals(ns)) return;

        String path = this.imageLocation.getPath();
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(width);
        int ih = Math.round(height);
        if (iw <= 0 || ih <= 0) return;

        if (path.contains("background")) {
            if (path.contains("inverse") || path.contains("display")) {
                Ae2UiRenderer.drawAeTerminalWell(graphics, ix, iy, iw, ih);
            } else {
                Ae2UiRenderer.drawAePanelBox(graphics, ix, iy, iw, ih);
            }
            ci.cancel();
        } else if (path.contains("slot")) {
            Ae2UiRenderer.drawAeSlotWell(graphics, ix, iy, iw, ih);
            ci.cancel();
        } else if (path.contains("button")) {
            Ae2UiRenderer.drawAeButton(graphics, ix, iy, iw, ih, drawnV > 0.25f);
            ci.cancel();
        }
    }
}
