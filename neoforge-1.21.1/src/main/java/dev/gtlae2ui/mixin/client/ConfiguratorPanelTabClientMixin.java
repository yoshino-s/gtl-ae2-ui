package dev.gtlae2ui.mixin.client;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.api.IAe2PanelTabAccess;
import dev.gtlae2ui.client.Ae2UiRenderer;
import dev.gtlae2ui.mixin.ToggleButtonAccessor;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders left-side AE2 Toolbar Buttons (with steel-blue focus state) and right-side
 * seamless AE2 Collapsed Folder Tabs / Expanded Side Docks.
 */
@Mixin(value = ConfiguratorPanel.Tab.class, remap = false)
public abstract class ConfiguratorPanelTabClientMixin extends WidgetGroup {

    @Shadow
    @Final
    protected IFancyConfigurator configurator;

    @Shadow
    @Final
    protected ButtonWidget button;

    @Shadow
    @Final
    protected WidgetGroup view;

    @Inject(method = "drawInBackground", at = @At("HEAD"), cancellable = true)
    private void gtlae2$drawSplitTab(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!(this instanceof IAe2PanelTabAccess access)) return;

        Position pos = this.getPosition();
        Size size = this.getSize();
        boolean hovered = isMouseOverElement(mouseX, mouseY);

        if (!access.gtlae2$isRightDockTab()) {
            // Left Vertical Button Bar button (18x20)
            boolean active = (configurator instanceof ToggleButtonAccessor toggle) && toggle.gtlae2$isPressed();
            Ae2UiRenderer.drawAeToolbarButton(graphics, pos.x, pos.y, active, hovered);
            IGuiTexture icon = configurator.getIcon();
            if (icon != null) {
                icon.draw(graphics, mouseX, mouseY, pos.x + 1, pos.y + 2, 16, 16);
            }
            ci.cancel();
            return;
        }

        // Right Collapsible Side Dock
        if (view != null && view.isVisible()) {
            boolean hoverCollapse = button != null && button.isMouseOverElement(mouseX, mouseY);
            Ae2UiRenderer.drawAeRightSideDock(graphics, pos.x, pos.y, size.width, size.height, configurator.getTitle(), hoverCollapse);
            view.drawInBackground(graphics, mouseX, mouseY, partialTicks);
            ci.cancel();
        } else {
            Ae2UiRenderer.drawAeRightCollapsedTab(graphics, pos.x, pos.y, configurator.getIcon(), mouseX, mouseY, hovered);
            ci.cancel();
        }
    }
}
