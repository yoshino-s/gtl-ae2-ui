package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.fancy.TitleBarWidget;
import com.gregtechceu.gtceu.api.gui.fancy.TooltipsPanel;
import com.gregtechceu.gtceu.api.gui.fancy.VerticalTabsWidget;
import com.gregtechceu.gtceu.api.machine.fancyconfigurator.CombinedDirectionalFancyConfigurator;
import com.gregtechceu.gtceu.api.machine.fancyconfigurator.MachineModeFancyConfigurator;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.custom.PlayerInventoryWidget;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.GtlAe2Palette;
import dev.gtlae2ui.api.IAe2ConfiguratorPanelAccess;
import dev.gtlae2ui.api.IAe2LayoutAccess;
import dev.gtlae2ui.api.IAe2PanelTabAccess;
import dev.gtlae2ui.tabs.Ae2CircuitTabProvider;
import dev.gtlae2ui.tabs.Ae2ConfiguratorPageTabProvider;
import dev.gtlae2ui.tabs.Ae2MultiblockStructureTabProvider;
import dev.gtlae2ui.tabs.CircuitTabProbe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Orchestrates the 3-Zone AE2 Spatial Layout across all GTCEu & GTL machines identically
 * on both Server and Client so container Slots and LDLib widget IDs stay 100% synchronized.
 */
@Mixin(value = FancyMachineUIWidget.class, remap = false)
public abstract class FancyMachineUIWidgetMixin extends WidgetGroup implements IAe2LayoutAccess {

    @Shadow
    @Final
    protected TitleBarWidget titleBar;

    @Shadow
    @Final
    protected VerticalTabsWidget sideTabsWidget;

    @Shadow
    @Final
    protected WidgetGroup pageContainer;

    @Shadow
    @Final
    protected ConfiguratorPanel configuratorPanel;

    @Shadow
    @Final
    protected TooltipsPanel tooltipsPanel;

    @Shadow
    @Final
    protected PlayerInventoryWidget playerInventory;

    @Shadow
    protected IFancyUIProvider currentPage;

    @Shadow
    protected IFancyUIProvider currentHomePage;

    @Shadow
    protected Deque<?> previousPages;

    @Unique
    private int gtlae2$baseWidth = 176;

    @Unique
    private int gtlae2$baseHeight = 166;

    // WidgetGroup uses 1 for a child update and 2 for initial data.
    @Unique
    private static final int gtlae2$PAGE_CHANGED = 3;

    @Unique
    private int gtlae2$pageRevision;

    @Unique
    private int gtlae2$incomingRevision;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void gtlae2$captureBaseDimensions(IFancyUIProvider mainPage, int width, int height, CallbackInfo ci) {
        this.gtlae2$baseWidth = width;
        this.gtlae2$baseHeight = height;
        if (this.titleBar != null) {
            this.titleBar.setVisible(false);
            this.titleBar.setActive(false);
        }
    }

    @Inject(method = "setupSideTabs", at = @At("TAIL"))
    private void gtlae2$promoteAndSortTopTabs(IFancyUIProvider provider, CallbackInfo ci) {
        if (this.sideTabsWidget == null || provider == null) return;

        List<IFancyUIProvider> subTabs = this.sideTabsWidget.getSubTabs();
        if (subTabs == null) return;

        // 1. Probe provider's configurators for CircuitFancyConfigurator / PatternCircuitConfigurator -> promote to Tab #2
        boolean alreadyHasCircuit = subTabs.stream().anyMatch(
                t -> t instanceof Ae2CircuitTabProvider || t instanceof Ae2ConfiguratorPageTabProvider);
        if (!alreadyHasCircuit) {
            IFancyUIProvider circuit = CircuitTabProbe.find(provider);
            if (circuit != null) subTabs.add(circuit);
        }

        // 2. Attach Multiblock Structure & Hatch Diagnostics as Tab #5 on IMultiController
        if (provider instanceof IMultiController controller) {
            boolean alreadyHasStructure = subTabs.stream().anyMatch(t -> t instanceof Ae2MultiblockStructureTabProvider);
            if (!alreadyHasStructure) {
                subTabs.add(new Ae2MultiblockStructureTabProvider(controller));
            }
        }

        // 3. Enforce strict left-to-right canonical AE2 Top Tab ordering:
        //    [Tab 2: Circuit] -> [Tab 3: Machine Mode / Extension] -> [Tab 4: Six-Face IO Wrench] -> [Tab 5: Multiblock Structure]
        List<IFancyUIProvider> sorted = new ArrayList<>(subTabs);
        sorted.sort(Comparator.comparingInt(FancyMachineUIWidgetMixin::gtlae2$tabOrderPriority));
        subTabs.clear();
        subTabs.addAll(sorted);

        int totalTabs = (this.sideTabsWidget.getMainTab() != null ? 1 : 0) + subTabs.size();
        this.sideTabsWidget.setSelfPosition(new Position(6, GtlAe2Palette.TOP_TAB_Y));
        this.sideTabsWidget.setSize(new Size(Math.max(24, totalTabs * GtlAe2Palette.TOP_TAB_STRIDE), GtlAe2Palette.TOP_TAB_HEIGHT));
    }

    // GTCEu 7.0.2 builds the home page before a subpage. LDLib sends initial data
    // for both trees, but the client has already discarded the first one when it arrives.
    @WrapWithCondition(method = "performNavigation", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/gui/fancy/FancyMachineUIWidget;setupFancyUI(Lcom/gregtechceu/gtceu/api/gui/fancy/IFancyUIProvider;)V"))
    private boolean gtlae2$buildOnlyDestination(FancyMachineUIWidget widget, IFancyUIProvider page) {
        return page == this.currentPage;
    }

    // ModularUI.setSize reinitializes the container screen. Commit only the final
    // dimensions in gtlae2$applyAe2ThreeZoneLayout, after adding our header and inventory gap.
    @WrapWithCondition(method = "setupFancyUI(Lcom/gregtechceu/gtceu/api/gui/fancy/IFancyUIProvider;Z)V", require = 0,
            at = @At(value = "INVOKE", target = "Lcom/lowdragmc/lowdraglib/gui/modular/ModularUI;setSize(II)V"))
    private boolean gtlae2$deferScreenResize(ModularUI gui, int width, int height) {
        return false;
    }

    @Inject(method = "setupFancyUI(Lcom/gregtechceu/gtceu/api/gui/fancy/IFancyUIProvider;Z)V", at = @At("HEAD"))
    private void gtlae2$beginPageBuild(IFancyUIProvider activePage, boolean showInventory, CallbackInfo ci) {
        // Local clicks can get ahead of the ordered LDLib updates. Mark each new
        // page before addWidget sends its initial data. The opening page is part of UI init.
        int revision = ++gtlae2$pageRevision;
        if (revision > 1 && !isRemote()) {
            writeUpdateInfo(gtlae2$PAGE_CHANGED, buf -> buf.writeVarInt(revision));
        }

        // Restore base dimensions so pages like CombinedDirectionalFancyConfigurator never accumulate extra height
        this.setSize(new Size(this.gtlae2$baseWidth, this.gtlae2$baseHeight));
    }

    @Inject(method = "setupFancyUI(Lcom/gregtechceu/gtceu/api/gui/fancy/IFancyUIProvider;Z)V", at = @At("TAIL"))
    private void gtlae2$applyAe2ThreeZoneLayout(IFancyUIProvider activePage, boolean showInventory, CallbackInfo ci) {
        if (this.titleBar != null) {
            this.titleBar.setVisible(false);
            this.titleBar.setActive(false);
        }

        Size pageSize = this.pageContainer.getSize();
        boolean hasInv = showInventory && this.playerInventory != null && this.playerInventory.isVisible();
        int invH = hasInv ? this.playerInventory.getSize().height : 0;
        int invGap = hasInv ? GtlAe2Palette.INV_HEADER_HEIGHT : 0;

        int finalWidth = Math.max(176, Math.max(this.getSize().width, pageSize.width));
        int finalHeight = GtlAe2Palette.HEADER_HEIGHT + pageSize.height + invGap + invH + 4;

        this.setSize(new Size(finalWidth, finalHeight));
        if (this.getGui() != null) {
            this.getGui().setSize(finalWidth, finalHeight);
        }

        this.pageContainer.setSelfPosition(new Position((finalWidth - pageSize.width) / 2, GtlAe2Palette.HEADER_HEIGHT));

        if (hasInv) {
            Size pSize = this.playerInventory.getSize();
            this.playerInventory.setSelfPosition(new Position(
                    (finalWidth - pSize.width) / 2,
                    finalHeight - pSize.height - 3
            ));
        }

        // Position Top Folder Tab Bar at (6, -21)
        if (this.sideTabsWidget != null) {
            int totalTabs = (this.sideTabsWidget.getMainTab() != null ? 1 : 0)
                    + (this.sideTabsWidget.getSubTabs() != null ? this.sideTabsWidget.getSubTabs().size() : 0);
            this.sideTabsWidget.setSelfPosition(new Position(6, GtlAe2Palette.TOP_TAB_Y));
            this.sideTabsWidget.setSize(new Size(Math.max(24, totalTabs * GtlAe2Palette.TOP_TAB_STRIDE), GtlAe2Palette.TOP_TAB_HEIGHT));
        }

        // Position Split ConfiguratorPanel (Left Button Bar + Right Side Dock) at (0, 0)
        if (this.configuratorPanel != null) {
            this.configuratorPanel.setSelfPosition(new Position(0, 0));
            if (this.configuratorPanel instanceof IAe2ConfiguratorPanelAccess panelAccess) {
                panelAccess.gtlae2$applyZonePositions();
            }
        }

        // Tuck Multiblock TooltipsPanel neatly below any collapsed right tabs so it never collides
        if (this.tooltipsPanel != null) {
            int rightTabs = 0;
            if (this.configuratorPanel != null) {
                for (ConfiguratorPanel.Tab t : this.configuratorPanel.getTabs()) {
                    if (t instanceof IAe2PanelTabAccess acc && acc.gtlae2$isRightDockTab()) {
                        rightTabs++;
                    }
                }
            }
            this.tooltipsPanel.setSelfPosition(new Position(finalWidth + 2, 12 + rightTabs * 24));
        }
    }

    @Unique
    private static int gtlae2$tabOrderPriority(IFancyUIProvider p) {
        if (p instanceof Ae2CircuitTabProvider || p instanceof Ae2ConfiguratorPageTabProvider) {
            return 10; // Tab 2: Programmed Circuit
        }
        if (p instanceof MachineModeFancyConfigurator) {
            return 20; // Tab 3: Recipe Mode / Parallel
        }
        if (p instanceof CombinedDirectionalFancyConfigurator) {
            return 40; // Tab 4: Six-Face Directional I/O & Covers (Certus Wrench)
        }
        if (p instanceof Ae2MultiblockStructureTabProvider) {
            return 50; // Tab 5: Multiblock Structure & Hatch Diagnostics (GT Terminal)
        }
        return 30; // Other machine/part sub-tabs
    }

    @Override
    public int gtlae2$getMainWidth() {
        return this.getSize().width;
    }

    @Override
    public int gtlae2$getMainHeight() {
        return this.getSize().height;
    }

    @Override
    public boolean gtlae2$hasBackNavigation() {
        return this.previousPages != null && !this.previousPages.isEmpty();
    }

    @Override
    public void readUpdateInfo(int id, RegistryFriendlyByteBuf buf) {
        if (id == gtlae2$PAGE_CHANGED) {
            gtlae2$incomingRevision = buf.readVarInt();
            return;
        }
        if (id == 1 && gtlae2$incomingRevision != 0 && gtlae2$incomingRevision != gtlae2$pageRevision) {
            // Only these three child groups are replaced by clearUI. Keep updates
            // for the persistent inventory and navigation widgets in flight.
            int start = buf.readerIndex();
            int index = buf.readVarInt();
            buf.readerIndex(start);
            if (index >= 0 && index < widgets.size()) {
                Widget child = widgets.get(index);
                if (child == pageContainer || child == configuratorPanel || child == tooltipsPanel) return;
            }
        }
        super.readUpdateInfo(id, buf);
    }

    @Override
    public IFancyUIProvider gtlae2$getActivePage() {
        return this.currentPage;
    }

    @Override
    public IFancyUIProvider gtlae2$getHomePage() {
        return this.currentHomePage;
    }
}
