package dev.gtlae2ui.mixin.client;

import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.GtlAe2Palette;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders AE2's electric-blue #ace9ff selection highlight on hovered slots.
 */
@Mixin(value = SlotWidget.class, remap = false)
public abstract class SlotWidgetClientMixin extends Widget {

    protected SlotWidgetClientMixin() {
        super(0, 0, 0, 0);
    }

    @Shadow
    public boolean drawHoverOverlay;

    @Inject(method = "drawInForeground", at = @At("TAIL"))
    private void gtlae2$drawAeSlotSelectionHighlight(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (drawHoverOverlay && isMouseOverElement(mouseX, mouseY)) {
            Position pos = getPosition();
            Size size = getSize();
            int x0 = pos.x;
            int y0 = pos.y;
            int x1 = pos.x + size.width;
            int y1 = pos.y + size.height;
            graphics.fill(x0, y0, x1, y0 + 1, GtlAe2Palette.SELECTION);
            graphics.fill(x0, y1 - 1, x1, y1, GtlAe2Palette.SELECTION);
            graphics.fill(x0, y0, x0 + 1, y1, GtlAe2Palette.SELECTION);
            graphics.fill(x1 - 1, y0, x1, y1, GtlAe2Palette.SELECTION);
        }
    }
}
