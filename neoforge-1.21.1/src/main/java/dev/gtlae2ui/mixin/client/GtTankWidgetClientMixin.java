package dev.gtlae2ui.mixin.client;

import com.gregtechceu.gtceu.api.gui.widget.TankWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.client.Ae2UiRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TankWidget.class, remap = false)
public abstract class GtTankWidgetClientMixin extends Widget {

    protected GtTankWidgetClientMixin() {
        super(0, 0, 0, 0);
    }

    @Shadow
    protected FluidStack lastFluidInTank;

    @Shadow
    protected int lastTankCapacity;

    @Inject(method = "drawInBackground", at = @At("TAIL"))
    private void gtlae2$drawGtFluidMeniscusAndTicks(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        Position pos = getPosition();
        Size size = getSize();
        double ratio = 0.0;
        if (lastFluidInTank != null && !lastFluidInTank.isEmpty()) {
            double cap = Math.max(1.0, Math.max(lastTankCapacity, lastFluidInTank.getAmount()));
            ratio = lastFluidInTank.getAmount() / cap;
        }
        Ae2UiRenderer.drawFluidTankEnhancements(graphics, pos.x, pos.y, size.width, size.height, ratio);
    }
}
