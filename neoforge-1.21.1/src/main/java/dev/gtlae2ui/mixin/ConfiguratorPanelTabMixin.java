package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfiguratorButton;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.api.IAe2PanelTabAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Positions left-side instant action buttons at (-18, 3 + i * 22) and right-side
 * collapsible auxiliary slot drawers at (hostWidth, 10 + j * 24) collapsed /
 * (hostWidth - 1, 10) expanded (matching AE2 UpgradesPanel dock behavior).
 */
@Mixin(value = ConfiguratorPanel.Tab.class, remap = false)
public abstract class ConfiguratorPanelTabMixin extends WidgetGroup implements IAe2PanelTabAccess {

    @Shadow
    @Final
    protected IFancyConfigurator configurator;

    @Shadow
    @Final
    protected ButtonWidget button;

    @Shadow
    @Final
    protected WidgetGroup view;

    @Unique
    private boolean gtlae2$rightDock = false;

    @Unique
    private int gtlae2$slotIndex = 0;

    @Unique
    private int gtlae2$hostWidth = 176;

    @Override
    public boolean gtlae2$isRightDockTab() {
        return gtlae2$rightDock || !(configurator instanceof IFancyConfiguratorButton);
    }

    @Override
    public void gtlae2$setDockMeta(boolean rightDock, int index, int hostWidth) {
        this.gtlae2$rightDock = rightDock;
        this.gtlae2$slotIndex = index;
        this.gtlae2$hostWidth = hostWidth;
    }

    @Override
    public void gtlae2$clearAnim() {
        this.animation = null;
    }

    @Override
    public int gtlae2$getSlotIndex() {
        return gtlae2$slotIndex;
    }

    @Override
    public int gtlae2$getHostWidth() {
        return gtlae2$hostWidth;
    }

    @Override
    public IFancyConfigurator gtlae2$getConfigurator() {
        return configurator;
    }

    @Override
    public ButtonWidget gtlae2$getButton() {
        return button;
    }

    @Override
    public WidgetGroup gtlae2$getView() {
        return view;
    }

    @Inject(method = "expand", at = @At("TAIL"))
    private void gtlae2$anchorExpandedRightDock(CallbackInfo ci) {
        if (view != null && gtlae2$isRightDockTab()) {
            this.animation = null;
            Size vs = view.getSize();
            int dockW = Math.max(52, vs.width + 4);
            int dockH = Math.max(44, vs.height + 4);
            this.setSelfPosition(new Position(gtlae2$hostWidth - 1, 10));
            super.setSize(new Size(dockW, dockH));
            view.setSelfPosition(new Position(2, 2));
            view.setVisible(true);
            view.setActive(true);
            for (Widget child : view.widgets) {
                if (child instanceof ImageWidget) {
                    child.setVisible(false);
                }
            }
            if (button != null) {
                button.setSelfPosition(new Position(dockW - 18, 3));
                button.setSize(new Size(14, 14));
            }
        }
    }

    @Inject(method = "collapseTo", at = @At("TAIL"))
    private void gtlae2$anchorCollapsedPosition(int x, int y, CallbackInfo ci) {
        this.animation = null;
        if (gtlae2$isRightDockTab()) {
            int ry = 10 + gtlae2$slotIndex * 24;
            this.setSelfPosition(new Position(gtlae2$hostWidth, ry));
            super.setSize(new Size(20, 22));
            if (button != null) {
                button.setSelfPosition(new Position(0, 0));
                button.setSize(new Size(20, 22));
            }
            if (view != null) {
                view.setVisible(false);
                view.setActive(false);
            }
        } else {
            int ly = 3 + gtlae2$slotIndex * 22;
            this.setSelfPosition(new Position(-18, ly));
            super.setSize(new Size(18, 20));
            if (button != null) {
                button.setSelfPosition(new Position(0, 0));
                button.setSize(new Size(18, 20));
            }
        }
    }
}
