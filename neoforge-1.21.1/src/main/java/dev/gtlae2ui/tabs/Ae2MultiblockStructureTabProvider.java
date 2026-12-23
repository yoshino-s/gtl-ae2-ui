package dev.gtlae2ui.tabs;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Top Tab #5 (Multiblock Only): Structure & Bound Hatch Diagnostics in AE2 Dark Terminal Style (pair_06).
 */
public final class Ae2MultiblockStructureTabProvider implements IFancyUIProvider {
    private final IMultiController controller;
    private IGuiTexture tabIcon;

    public Ae2MultiblockStructureTabProvider(IMultiController controller) {
        this.controller = controller;
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        WidgetGroup page = new WidgetGroup(0, 0, 190, 108);
        DraggableScrollableWidgetGroup screen = new DraggableScrollableWidgetGroup(4, 3, 182, 102);
        screen.setBackground(GuiTextures.DISPLAY);
        screen.setYScrollBarWidth(6);

        ComponentPanelWidget panel = new ComponentPanelWidget(6, 6, list -> {
            boolean formed = controller.isFormed();
            BlockPos cPos = controller.self().getPos();
            list.add(Component.literal(formed ? "■ 结构状态: 已成型" : "■ 结构状态: 未成型")
                    .withStyle(formed ? ChatFormatting.GREEN : ChatFormatting.RED));
            list.add(Component.literal("主控坐标: " + cPos.getX() + ", " + cPos.getY() + ", " + cPos.getZ())
                    .withStyle(ChatFormatting.GRAY));
            List<IMultiPart> parts = controller.getParts();
            list.add(Component.literal("已绑定仓口 / 总线 (" + (parts == null ? 0 : parts.size()) + "):")
                    .withStyle(ChatFormatting.AQUA));
            if (parts != null && !parts.isEmpty()) {
                int idx = 1;
                for (IMultiPart part : parts) {
                    if (part == null || part.self() == null) continue;
                    BlockPos p = part.self().getPos();
                    Component blockName = part.self().getBlockState().getBlock().getName();
                    list.add(Component.literal(idx + ". ")
                            .withStyle(ChatFormatting.DARK_GRAY)
                            .append(blockName.copy().withStyle(ChatFormatting.WHITE))
                            .append(Component.literal(" [" + p.getX() + "," + p.getY() + "," + p.getZ() + "]")
                                    .withStyle(ChatFormatting.GRAY)));
                    idx++;
                }
            } else {
                list.add(Component.literal("  (暂无已绑定多方块部件)").withStyle(ChatFormatting.DARK_GRAY));
            }
        }).setMaxWidthLimit(168);

        screen.addWidget(panel);
        page.addWidget(screen);
        return page;
    }

    @Override
    public IGuiTexture getTabIcon() {
        if (tabIcon != null) return tabIcon;
        Item terminal = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("gtceu", "terminal"));
        if (terminal == Items.AIR) {
            terminal = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ae2", "network_tool"));
        }
        tabIcon = new ItemStackTexture(terminal == Items.AIR ? Items.COMPASS : terminal);
        return tabIcon;
    }

    @Override
    public Component getTitle() {
        return Component.literal("结构与仓口诊断");
    }

    @Override
    public List<Component> getTabTooltips() {
        boolean formed = controller.isFormed();
        int count = controller.getParts() == null ? 0 : controller.getParts().size();
        return List.of(
                Component.literal("结构与仓口诊断"),
                Component.literal(formed ? "状态: 已成型 (" + count + " 仓口)" : "状态: 未成型")
                        .withStyle(formed ? ChatFormatting.GREEN : ChatFormatting.RED)
        );
    }

    @Override
    public boolean hasPlayerInventory() {
        return true;
    }
}
