package dev.gtlae2ui;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(GtlAe2Palette.MOD_ID)
public final class GtlAe2UiMod {
    public static final Logger LOGGER = LoggerFactory.getLogger("GTL-AE2-UI");

    public GtlAe2UiMod() {
        LOGGER.info("[GTL-AE2-UI] Initialized Applied Energistics 2 Native UI & 3-Zone Spatial Layout Overhaul for 1.21.1 NeoForge.");
    }
}
