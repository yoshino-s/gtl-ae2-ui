package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.machine.fancyconfigurator.CircuitFancyConfigurator;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = CircuitFancyConfigurator.class, remap = false)
public interface CircuitFancyConfiguratorAccessor {
    @Accessor("circuitSlot")
    ItemStackHandler gtlae2$getCircuitSlot();
}
