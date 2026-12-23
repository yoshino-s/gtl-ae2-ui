package dev.gtlae2ui.api;

import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

public interface IAe2PanelTabAccess {
    boolean gtlae2$isRightDockTab();

    void gtlae2$setDockMeta(boolean rightDock, int index, int hostWidth);

    void gtlae2$clearAnim();

    int gtlae2$getSlotIndex();

    int gtlae2$getHostWidth();

    IFancyConfigurator gtlae2$getConfigurator();

    ButtonWidget gtlae2$getButton();

    WidgetGroup gtlae2$getView();
}
