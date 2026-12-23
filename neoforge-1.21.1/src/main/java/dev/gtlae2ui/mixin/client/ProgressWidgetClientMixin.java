package dev.gtlae2ui.mixin.client;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import com.lowdragmc.lowdraglib.gui.widget.ProgressWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.client.Ae2UiRenderer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.DoubleSupplier;

/**
 * Renders GTCEu progress bars in AE2's Etched Slate + Fluix Cyan-Indigo-Violet style.
 */
@Mixin(value = ProgressWidget.class, remap = false)
public abstract class ProgressWidgetClientMixin extends Widget {

    protected ProgressWidgetClientMixin() {
        super(0, 0, 0, 0);
    }

    @Shadow
    public DoubleSupplier progressSupplier;

    @Shadow
    private IGuiTexture progressTexture;

    @Shadow
    private double lastProgressValue;

    @Inject(method = "drawInBackground", at = @At("HEAD"), cancellable = true)
    private void gtlae2$drawFluixProgress(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!(this.progressTexture instanceof ProgressTexture pt)) return;

        if (progressSupplier == ProgressWidget.JEIProgress || isClientSideWidget) {
            lastProgressValue = progressSupplier.getAsDouble();
        }
        Position pos = getPosition();
        Size size = getSize();
        if (size.width < 6 || size.height < 6) return;

        drawBackgroundTexture(graphics, mouseX, mouseY);
        ProgressTexture.FillDirection dir = ProgressTexture.FillDirection.LEFT_TO_RIGHT;
        Ae2UiRenderer.drawAeFluixProgress(graphics, pos.x, pos.y, size.width, size.height, lastProgressValue, dir);
        ci.cancel();
    }
}
