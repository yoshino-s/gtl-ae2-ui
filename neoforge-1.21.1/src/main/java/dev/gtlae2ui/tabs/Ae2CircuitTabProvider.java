package dev.gtlae2ui.tabs;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import dev.gtlae2ui.GtlAe2Palette;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

/**
 * Top Tab #2: Full 9x4 (#0-#32) Programmed Circuit Matrix Page in Native AE2 Style (pair_03).
 */
public final class Ae2CircuitTabProvider implements IFancyUIProvider {
    private final ItemStackHandler circuitSlot;
    private int iconCircuit = -1;
    private IGuiTexture tabIcon;

    public Ae2CircuitTabProvider(ItemStackHandler circuitSlot) {
        this.circuitSlot = circuitSlot;
    }

    private int getCurrentCircuit() {
        ItemStack stack = circuitSlot.getStackInSlot(0);
        if (stack.isEmpty() || !IntCircuitBehaviour.isIntegratedCircuit(stack)) {
            return -1;
        }
        return IntCircuitBehaviour.getCircuitConfiguration(stack);
    }

    private void setCircuit(int value) {
        if (value < 0) {
            circuitSlot.setStackInSlot(0, ItemStack.EMPTY);
        } else {
            int clamped = Math.max(0, Math.min(IntCircuitBehaviour.CIRCUIT_MAX, value));
            circuitSlot.setStackInSlot(0, IntCircuitBehaviour.stack(clamped));
        }
    }

    private void stepCircuit(int delta) {
        int cur = getCurrentCircuit();
        if (cur < 0) {
            setCircuit(delta > 0 ? 1 : 0);
        } else {
            int next = (cur + delta) % (IntCircuitBehaviour.CIRCUIT_MAX + 1);
            if (next < 0) next += (IntCircuitBehaviour.CIRCUIT_MAX + 1);
            setCircuit(next);
        }
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        WidgetGroup page = new WidgetGroup(0, 0, 176, 98);

        // Top status & quick action row
        SlotWidget previewSlot = new SlotWidget(circuitSlot, 0, 7, 2, false, false);
        previewSlot.setBackground(GuiTextures.SLOT, GuiTextures.INT_CIRCUIT_OVERLAY);
        page.addWidget(previewSlot);

        LabelWidget currentLabel = new LabelWidget(29, 7, () -> {
            int c = getCurrentCircuit();
            return c < 0
                    ? Component.translatable("gtl_ae2_ui.circuit.none").getString()
                    : Component.translatable("gtl_ae2_ui.circuit.current", String.format("%02d", c)).getString();
        });
        currentLabel.setTextColor(GtlAe2Palette.OUTLINE).setDropShadow(false);
        page.addWidget(currentLabel);

        // -1 / +1 / Clear quick chip buttons
        page.addWidget(createTextActionButton(105, 4, 18, 14, "-1", () -> stepCircuit(-1),
                Component.literal("-1")));
        page.addWidget(createTextActionButton(125, 4, 18, 14, "+1", () -> stepCircuit(1),
                Component.literal("+1")));
        page.addWidget(createTextActionButton(145, 4, 24, 14, "×", () -> setCircuit(-1),
                Component.translatable("gtl_ae2_ui.circuit.clear")));

        // Full 9x4 33-Circuit LED Matrix (#0 .. #32) + [-5, +5, Clear]
        for (int i = 0; i <= IntCircuitBehaviour.CIRCUIT_MAX; i++) {
            final int cfg = i;
            int col = i % 9;
            int row = i / 9;
            int bx = 7 + col * 18;
            int by = 23 + row * 18;
            ItemStack iconStack = IntCircuitBehaviour.stack(cfg);
            ButtonWidget btn = new ButtonWidget(bx, by, 18, 18,
                    new GuiTextureGroup(GuiTextures.SLOT, new ItemStackTexture(iconStack)),
                    click -> setCircuit(cfg));
            btn.setHoverTooltips(Component.translatable("gtl_ae2_ui.circuit.current", String.format("%02d", cfg))
                    .withStyle(ChatFormatting.AQUA));
            page.addWidget(btn);
        }

        // Remaining 3 cells of row 3 (indices 33, 34, 35 -> cols 6, 7, 8)
        page.addWidget(createTextActionButton(7 + 6 * 18, 23 + 3 * 18, 18, 18, "-5", () -> stepCircuit(-5),
                Component.literal("-5")));
        page.addWidget(createTextActionButton(7 + 7 * 18, 23 + 3 * 18, 18, 18, "+5", () -> stepCircuit(5),
                Component.literal("+5")));
        page.addWidget(createTextActionButton(7 + 8 * 18, 23 + 3 * 18, 18, 18, "CLR", () -> setCircuit(-1),
                Component.translatable("gtl_ae2_ui.circuit.clear")));

        return page;
    }

    private ButtonWidget createTextActionButton(int x, int y, int w, int h, String label, Runnable action, Component tooltip) {
        TextTexture txt = new TextTexture(label).setColor(GtlAe2Palette.OUTLINE).setDropShadow(false);
        ButtonWidget btn = new ButtonWidget(x, y, w, h,
                new GuiTextureGroup(GuiTextures.BUTTON, txt),
                click -> action.run());
        btn.setHoverTooltips(tooltip);
        return btn;
    }

    @Override
    public IGuiTexture getTabIcon() {
        int c = Math.max(0, getCurrentCircuit());
        if (c != iconCircuit) {
            tabIcon = new ItemStackTexture(IntCircuitBehaviour.stack(c));
            iconCircuit = c;
        }
        return tabIcon;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gtl_ae2_ui.circuit.title");
    }

    @Override
    public List<Component> getTabTooltips() {
        int c = getCurrentCircuit();
        Component status = c < 0
                ? Component.translatable("gtl_ae2_ui.circuit.none").withStyle(ChatFormatting.GRAY)
                : Component.translatable("gtl_ae2_ui.circuit.current", String.valueOf(c)).withStyle(ChatFormatting.AQUA);
        return List.of(getTitle(), status);
    }

    @Override
    public boolean hasPlayerInventory() {
        return true;
    }
}
