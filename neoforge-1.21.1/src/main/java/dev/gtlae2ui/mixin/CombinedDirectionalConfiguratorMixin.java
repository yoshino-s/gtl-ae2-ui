package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.widget.directional.CombinedDirectionalConfigurator;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CombinedDirectionalConfigurator.class, remap = false)
public abstract class CombinedDirectionalConfiguratorMixin {

    @Shadow
    protected ImageWidget imageWidget;

    @Inject(method = "initWidget", at = @At("TAIL"))
    private void gtlae2$styleDirectionalViewport(CallbackInfo ci) {
        if (this.imageWidget != null) {
            this.imageWidget.setImage(GuiTextures.DISPLAY);
        }
    }
}
