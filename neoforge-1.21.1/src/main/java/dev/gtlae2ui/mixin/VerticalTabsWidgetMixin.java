package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.gui.fancy.VerticalTabsWidget;
import com.lowdragmc.lowdraglib.utils.Position;
import dev.gtlae2ui.GtlAe2Palette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.function.Consumer;

/**
 * Converts GTCEu's VerticalTabsWidget into the unified horizontal AE2 Top Folder Tab Bar
 * at (6, -21) while preserving 100% of TabsWidget's built-in client/server packet sync.
 */
@Mixin(value = VerticalTabsWidget.class, remap = false)
public abstract class VerticalTabsWidgetMixin extends TabsWidget {

    protected VerticalTabsWidgetMixin(Consumer<IFancyUIProvider> onTabClick) {
        super(onTabClick);
    }

    /**
     * @author GTL-AE2-UI
     * @reason Horizontal AE2 top folder tab hit-testing matching exact 22px tabs on 24px stride.
     */
    @Overwrite
    public IFancyUIProvider getHoveredTab(double mouseX, double mouseY) {
        Position pos = getPosition();
        int total = (mainTab != null ? 1 : 0) + (subTabs != null ? subTabs.size() : 0);
        if (total == 0) return null;

        for (int i = 0; i < total; i++) {
            IFancyUIProvider tab = (i == 0) ? mainTab : subTabs.get(i - 1);
            if (tab == null) continue;
            boolean selected = (tab == selectedTab);
            int tx = pos.x + i * GtlAe2Palette.TOP_TAB_STRIDE;
            int ty = selected ? pos.y : (pos.y + 2);
            int tw = GtlAe2Palette.TOP_TAB_WIDTH;
            int th = selected ? GtlAe2Palette.TOP_TAB_HEIGHT : (GtlAe2Palette.TOP_TAB_HEIGHT - 2);
            if (mouseX >= tx && mouseX < tx + tw && mouseY >= ty && mouseY < ty + th) {
                return tab;
            }
        }
        return null;
    }
}
