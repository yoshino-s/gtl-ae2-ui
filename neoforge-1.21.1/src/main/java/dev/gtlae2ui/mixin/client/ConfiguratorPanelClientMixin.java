package dev.gtlae2ui.mixin.client;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import dev.gtlae2ui.api.IAe2PanelTabAccess;
import dev.gtlae2ui.client.Ae2UiRenderer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Renders the fused Left AE2 Vertical Button Bar backdrop behind left-side instant toggle buttons.
 */
@Mixin(value = ConfiguratorPanel.class, remap = false)
public abstract class ConfiguratorPanelClientMixin extends WidgetGroup {

    @Shadow
    protected List<ConfiguratorPanel.Tab> tabs;

    @Inject(method = "drawWidgetsBackground", at = @At("HEAD"))
    private void gtlae2$drawLeftButtonBarBackdrop(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (this.tabs == null || this.tabs.isEmpty()) return;
        int leftCount = 0;
        for (ConfiguratorPanel.Tab tab : this.tabs) {
            if (tab.isVisible() && tab instanceof IAe2PanelTabAccess acc && !acc.gtlae2$isRightDockTab()) {
                leftCount++;
            }
        }
        if (leftCount > 0) {
            Position p = this.getParent() != null ? this.getParent().getPosition() : this.getPosition();
            Ae2UiRenderer.drawAeLeftButtonBar(graphics, p.x, p.y, leftCount);
        }
    }
}
