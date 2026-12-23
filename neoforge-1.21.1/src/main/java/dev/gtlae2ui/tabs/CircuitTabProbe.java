package dev.gtlae2ui.tabs;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.machine.fancyconfigurator.CircuitFancyConfigurator;
import dev.gtlae2ui.mixin.CircuitFancyConfiguratorAccessor;

/** Inspect the provider without constructing a second set of tabs, views and animations. */
public final class CircuitTabProbe extends ConfiguratorPanel {
    private IFancyUIProvider circuit;

    private CircuitTabProbe() {
        super(0, 0);
    }

    public static IFancyUIProvider find(IFancyUIProvider provider) {
        CircuitTabProbe probe = new CircuitTabProbe();
        provider.attachConfigurators(probe);
        return probe.circuit;
    }

    public static boolean isPatternCircuit(IFancyConfigurator cfg) {
        return cfg != null && "org.gtlcore.gtlcore.api.gui.PatternCircuitConfigurator".equals(cfg.getClass().getName());
    }

    @Override
    public void attachConfigurators(IFancyConfigurator... configurators) {
        if (circuit != null) return;
        for (IFancyConfigurator cfg : configurators) {
            if (cfg instanceof CircuitFancyConfigurator cfc) {
                var slot = ((CircuitFancyConfiguratorAccessor) cfc).gtlae2$getCircuitSlot();
                if (slot == null) continue;
                circuit = new Ae2CircuitTabProvider(slot);
                return;
            }
            if (isPatternCircuit(cfg)) {
                circuit = new Ae2ConfiguratorPageTabProvider(cfg);
                return;
            }
        }
    }
}
