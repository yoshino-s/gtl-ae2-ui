package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfiguratorButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = IFancyConfiguratorButton.Toggle.class, remap = false)
public interface ToggleButtonAccessor {
    @Accessor("isPressed")
    boolean gtlae2$isPressed();
}
