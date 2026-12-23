package dev.gtlae2ui.mixin.client;

import com.gregtechceu.gtceu.api.gui.fancy.TitleBarWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TitleBarWidget.class, remap = false)
public interface TitleBarWidgetAccessor {
    @Accessor("backButton")
    Widget gtlae2$getBackButton();
}
