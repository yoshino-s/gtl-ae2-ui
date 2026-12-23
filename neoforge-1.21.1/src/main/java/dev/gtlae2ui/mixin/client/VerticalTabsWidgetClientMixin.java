package dev.gtlae2ui.mixin.client;

import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.gui.fancy.VerticalTabsWidget;
import com.lowdragmc.lowdraglib.utils.Position;
import dev.gtlae2ui.GtlAe2Palette;
import dev.gtlae2ui.client.Ae2UiRenderer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.function.Consumer;

/**
 * Renders the horizontal AE2 Top Folder Tab Bar: unselected recessed slate tabs and
 * the seamless #cbccd4 selected folder tab bridging into the main panel bevel.
 */
@Mixin(value = VerticalTabsWidget.class, remap = false)
public abstract class VerticalTabsWidgetClientMixin extends TabsWidget {

    protected VerticalTabsWidgetClientMixin(Consumer<IFancyUIProvider> onTabClick) {
        super(onTabClick);
    }

    /**
     * @author GTL-AE2-UI
     * @reason Render authentic horizontal AE2 top folder tabs instead of vanilla left vertical tabs.
     */
    @Overwrite
    public void drawInBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Position pos = getPosition();
        int total = (mainTab != null ? 1 : 0) + (subTabs != null ? subTabs.size() : 0);
        if (total <= 0) return;

        IFancyUIProvider hovered = getHoveredTab(mouseX, mouseY);

        // Pass 1: Unselected tabs
        for (int i = 0; i < total; i++) {
            IFancyUIProvider tab = (i == 0) ? mainTab : subTabs.get(i - 1);
            if (tab == null || tab == selectedTab) continue;
            int tx = pos.x + i * GtlAe2Palette.TOP_TAB_STRIDE;
            Ae2UiRenderer.drawAeTopTabUnselected(graphics, tx, pos.y, tab.getTabIcon(), mouseX, mouseY, tab == hovered);
        }

        // Pass 2: Selected tab (seamless neck bridging across main panel's top bevel)
        for (int i = 0; i < total; i++) {
            IFancyUIProvider tab = (i == 0) ? mainTab : subTabs.get(i - 1);
            if (tab != null && tab == selectedTab) {
                int tx = pos.x + i * GtlAe2Palette.TOP_TAB_STRIDE;
                Ae2UiRenderer.drawAeTopTabSelected(graphics, tx, pos.y, tab.getTabIcon(), mouseX, mouseY);
            }
        }
    }
}
