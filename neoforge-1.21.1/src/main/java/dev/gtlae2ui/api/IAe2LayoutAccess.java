package dev.gtlae2ui.api;

import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;

public interface IAe2LayoutAccess {
    int gtlae2$getMainWidth();

    int gtlae2$getMainHeight();

    boolean gtlae2$hasBackNavigation();

    IFancyUIProvider gtlae2$getActivePage();

    IFancyUIProvider gtlae2$getHomePage();
}
