package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfiguratorButton;
import com.gregtechceu.gtceu.api.machine.fancyconfigurator.CircuitFancyConfigurator;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.api.IAe2ConfiguratorPanelAccess;
import dev.gtlae2ui.api.IAe2LayoutAccess;
import dev.gtlae2ui.api.IAe2PanelTabAccess;
import dev.gtlae2ui.tabs.CircuitTabProbe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = ConfiguratorPanel.class, remap = false)
public abstract class ConfiguratorPanelMixin extends WidgetGroup implements IAe2ConfiguratorPanelAccess {

    @Shadow
    protected List<ConfiguratorPanel.Tab> tabs;

    @Shadow
    protected ConfiguratorPanel.Tab expanded;

    @ModifyVariable(method = "attachConfigurators", at = @At("HEAD"), argsOnly = true)
    private IFancyConfigurator[] gtlae2$filterPromotedCircuitTabs(IFancyConfigurator[] configurators) {
        if (!(this.getParent() instanceof IAe2LayoutAccess)) {
            return configurators;
        }
        List<IFancyConfigurator> kept = new ArrayList<>(configurators.length);
        for (IFancyConfigurator c : configurators) {
            if (c == null) continue;
            if (gtlae2$isPromotedToTopTab(c)) continue;
            kept.add(c);
        }
        return kept.toArray(new IFancyConfigurator[0]);
    }

    @Inject(method = "attachConfigurators", at = @At("TAIL"))
    private void gtlae2$recomputeSplitZones(IFancyConfigurator[] configurators, CallbackInfo ci) {
        gtlae2$applyZonePositions();
    }

    @Inject(method = "collapseTab", at = @At("TAIL"))
    private void gtlae2$afterCollapse(CallbackInfo ci) {
        gtlae2$applyZonePositions();
    }

    @Override
    public void gtlae2$applyZonePositions() {
        int hostWidth = 176;
        if (this.getParent() instanceof IAe2LayoutAccess layout) {
            hostWidth = layout.gtlae2$getMainWidth();
        }
        int leftIdx = 0;
        int rightIdx = 0;
        for (ConfiguratorPanel.Tab tab : this.tabs) {
            if (tab instanceof IAe2PanelTabAccess access) {
                access.gtlae2$clearAnim();
                IFancyConfigurator cfg = access.gtlae2$getConfigurator();
                boolean isRight = !(cfg instanceof IFancyConfiguratorButton);
                int idx = isRight ? rightIdx++ : leftIdx++;
                access.gtlae2$setDockMeta(isRight, idx, hostWidth);
                if (tab == this.expanded && isRight && access.gtlae2$getView() != null) {
                    Size vs = access.gtlae2$getView().getSize();
                    int dockW = Math.max(52, vs.width + 4);
                    int dockH = Math.max(44, vs.height + 4);
                    tab.setSelfPosition(new Position(hostWidth - 1, 10));
                    tab.setSize(new Size(dockW, dockH));
                } else if (isRight) {
                    tab.setSelfPosition(new Position(hostWidth, 10 + idx * 24));
                    tab.setSize(new Size(20, 22));
                    if (access.gtlae2$getButton() != null) {
                        access.gtlae2$getButton().setSelfPosition(new Position(0, 0));
                        access.gtlae2$getButton().setSize(new Size(20, 22));
                    }
                } else {
                    tab.setSelfPosition(new Position(-18, 3 + idx * 22));
                    tab.setSize(new Size(18, 20));
                    if (access.gtlae2$getButton() != null) {
                        access.gtlae2$getButton().setSelfPosition(new Position(0, 0));
                        access.gtlae2$getButton().setSize(new Size(18, 20));
                    }
                }
            }
        }
    }

    @Unique
    private static boolean gtlae2$isPromotedToTopTab(IFancyConfigurator c) {
        return c instanceof CircuitFancyConfigurator || CircuitTabProbe.isPatternCircuit(c);
    }
}
