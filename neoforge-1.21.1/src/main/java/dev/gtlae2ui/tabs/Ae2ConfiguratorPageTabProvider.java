package dev.gtlae2ui.tabs;

import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Adapts any standalone IFancyConfigurator (such as GTLCore's PatternCircuitConfigurator)
 * into a first-class Top Tab page inside FancyMachineUIWidget.
 */
public final class Ae2ConfiguratorPageTabProvider implements IFancyUIProvider {
    private final IFancyConfigurator delegate;

    public Ae2ConfiguratorPageTabProvider(IFancyConfigurator delegate) {
        this.delegate = delegate;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        Widget inner = delegate.createConfigurator();
        int w = Math.max(176, inner.getSize().width + 8);
        int h = Math.max(88, inner.getSize().height + 8);
        WidgetGroup group = new WidgetGroup(0, 0, w, h);
        inner.setSelfPosition((w - inner.getSize().width) / 2, (h - inner.getSize().height) / 2);
        group.addWidget(inner);
        return group;
    }

    @Override
    public IGuiTexture getTabIcon() {
        return delegate.getIcon();
    }

    @Override
    public Component getTitle() {
        return delegate.getTitle();
    }

    @Override
    public List<Component> getTabTooltips() {
        return delegate.getTooltips();
    }

    @Override
    public boolean hasPlayerInventory() {
        return true;
    }
}
