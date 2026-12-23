package dev.gtlae2ui.mixin.client;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.TitleBarWidget;
import com.gregtechceu.gtceu.api.gui.fancy.VerticalTabsWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.custom.PlayerInventoryWidget;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import dev.gtlae2ui.api.IAe2LayoutAccess;
import dev.gtlae2ui.api.IAe2PanelTabAccess;
import dev.gtlae2ui.client.Ae2UiRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

/**
 * Renders the Inline AE2 Header Bar, Live Status Pill, Player Inventory Bevel Separator,
 * Back Navigation Chip, and JEI Exclusion Zones for Top Tabs / Left Bar / Right Side Dock.
 */
@Mixin(value = FancyMachineUIWidget.class, remap = false)
public abstract class FancyMachineUIWidgetClientMixin extends WidgetGroup {

    @Shadow
    @Final
    protected TitleBarWidget titleBar;

    @Shadow
    @Final
    protected VerticalTabsWidget sideTabsWidget;

    @Shadow
    @Final
    protected ConfiguratorPanel configuratorPanel;

    @Shadow
    @Final
    protected PlayerInventoryWidget playerInventory;

    @Shadow
    @Final
    protected WidgetGroup pageContainer;

    @Override
    public void drawInBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.drawInBackground(graphics, mouseX, mouseY, partialTicks);
        if (!(this instanceof IAe2LayoutAccess layout)) return;

        Position pos = this.getPosition();
        Size size = this.getSize();

        // Inline AE2 Header Bar + Live Status Pill
        Ae2UiRenderer.drawInlineHeaderBar(
                graphics,
                pos.x,
                pos.y,
                size.width,
                layout.gtlae2$getHomePage(),
                layout.gtlae2$getActivePage(),
                layout.gtlae2$hasBackNavigation(),
                mouseX,
                mouseY
        );

        // Player Inventory Etched Bevel Separator & "物品栏" Title
        if (this.playerInventory != null && this.playerInventory.isVisible()) {
            Position invPos = this.playerInventory.getPosition();
            Ae2UiRenderer.drawPlayerInventoryHeader(graphics, pos.x, size.width, invPos.x, invPos.y);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this instanceof IAe2LayoutAccess layout && layout.gtlae2$hasBackNavigation()) {
            Position pos = this.getPosition();
            Size size = this.getSize();
            int bx = pos.x + size.width - 6 - 18;
            int by = pos.y + 3;
            if (mouseX >= bx && mouseX < bx + 18 && mouseY >= by && mouseY < by + 12) {
                // The real button also sends the back action to the server.
                Widget back = ((TitleBarWidgetAccessor) titleBar).gtlae2$getBackButton();
                Position buttonPos = back.getPosition();
                return back.mouseClicked(buttonPos.x + 1, buttonPos.y + 1, button);
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public List<Rect2i> getGuiExtraAreas(Rect2i guiRect, List<Rect2i> list) {
        List<Rect2i> result = super.getGuiExtraAreas(guiRect, list);
        Position pos = this.getPosition();
        Size size = this.getSize();

        // 1. Top AE2 Folder Tab Bar exclusion zone
        if (this.sideTabsWidget != null && this.sideTabsWidget.isVisible()) {
            Position tp = this.sideTabsWidget.getPosition();
            Size ts = this.sideTabsWidget.getSize();
            result.add(new Rect2i(tp.x, tp.y, ts.width, ts.height));
        }

        // 2. Left Vertical Button Bar & Right Collapsed/Expanded Side Dock exclusion zones
        if (this.configuratorPanel != null && this.configuratorPanel.getTabs() != null) {
            int leftCount = 0;
            for (ConfiguratorPanel.Tab tab : this.configuratorPanel.getTabs()) {
                if (!tab.isVisible()) continue;
                if (tab instanceof IAe2PanelTabAccess acc && !acc.gtlae2$isRightDockTab()) {
                    leftCount++;
                } else {
                    Position rp = tab.getPosition();
                    Size rs = tab.getSize();
                    result.add(new Rect2i(rp.x, rp.y, rs.width, rs.height));
                }
            }
            if (leftCount > 0) {
                int barH = 3 + leftCount * 20 + (leftCount - 1) * 2 + 4;
                result.add(new Rect2i(pos.x - 21, pos.y, 23, barH));
            }
        }

        // 3. Any out-of-bounds dock inside pageContainer (e.g. GTL MEPatternCatalystUIManager)
        if (this.pageContainer != null) {
            for (Widget child : this.pageContainer.widgets) {
                if (!child.isVisible()) continue;
                if (child instanceof WidgetGroup wg) {
                    for (Widget sub : wg.widgets) {
                        if (sub.isVisible() && sub.getPosition().x + sub.getSize().width > pos.x + size.width) {
                            result.add(new Rect2i(sub.getPosition().x, sub.getPosition().y, sub.getSize().width, sub.getSize().height));
                        }
                    }
                }
            }
        }
        return result;
    }
}
