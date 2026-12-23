package dev.gtlae2ui.mixin;

import com.gregtechceu.gtceu.api.machine.fancyconfigurator.CombinedDirectionalFancyConfigurator;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the generic cogwheel gear icon on Tab #4 (Directional I/O & Covers)
 * with AE2's Certus Quartz Wrench so there are never duplicate gear icons.
 */
@Mixin(value = CombinedDirectionalFancyConfigurator.class, remap = false)
public abstract class CombinedDirectionalFancyConfiguratorMixin {

    @Unique
    private IGuiTexture gtlae2$wrenchIcon;

    @Inject(method = "getTabIcon", at = @At("HEAD"), cancellable = true)
    private void gtlae2$useCertusWrenchTabIcon(CallbackInfoReturnable<IGuiTexture> cir) {
        if (gtlae2$wrenchIcon == null) {
            Item wrench = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ae2", "certus_quartz_wrench"));
            if (wrench == Items.AIR) return;
            gtlae2$wrenchIcon = new ItemStackTexture(wrench);
        }
        cir.setReturnValue(gtlae2$wrenchIcon);
    }
}
