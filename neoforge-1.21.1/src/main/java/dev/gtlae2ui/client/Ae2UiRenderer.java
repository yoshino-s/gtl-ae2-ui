package dev.gtlae2ui.client;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.ITieredMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.steam.SteamMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import dev.gtlae2ui.GtlAe2Palette;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-only pixel-exact Applied Energistics 2 renderer implementing all visual primitives
 * from the approved 14-pair GTL -> AE2 overhaul specification.
 */
public final class Ae2UiRenderer {
    public static final ResourceLocation AE2_STATES_PNG =
            ResourceLocation.fromNamespaceAndPath("ae2", "textures/guis/states.png");
    public static final ResourceLocation AE2_INSCRIBER_PNG =
            ResourceLocation.fromNamespaceAndPath("ae2", "textures/guis/inscriber.png");

    private Ae2UiRenderer() {}

    /**
     * Authentic AE2 8-color Cool Lavender-Slate beveled main window panel.
     */
    public static void drawAePanelBox(GuiGraphics g, int x0, int y0, int w, int h) {
        if (w < 6 || h < 6) {
            g.fill(x0, y0, x0 + w, y0 + h, GtlAe2Palette.PANEL_FILL);
            return;
        }
        int x1 = x0 + w - 1;
        int y1 = y0 + h - 1;

        // Main fill (#cbccd4)
        g.fill(x0 + 1, y0 + 1, x1, y1, GtlAe2Palette.PANEL_FILL);

        // Top & Left 2px bevel highlight (#f2f2f2)
        g.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 3, GtlAe2Palette.HIGHLIGHT);
        g.fill(x0 + 1, y0 + 1, x0 + 3, y1 - 1, GtlAe2Palette.HIGHLIGHT);

        // Bottom & Right 2px bevel shadow (#9a9fb4)
        g.fill(x0 + 2, y1 - 2, x1, y1, GtlAe2Palette.PANEL_SHADOW);
        g.fill(x1 - 2, y0 + 2, x1, y1, GtlAe2Palette.PANEL_SHADOW);

        // 1px outer outline (#413f54) with clipped 2px corners
        g.fill(x0 + 2, y0, x1 - 1, y0 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x0 + 2, y1, x1 - 1, y1 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x0, y0 + 2, x0 + 1, y1 - 1, GtlAe2Palette.OUTLINE);
        g.fill(x1, y0 + 2, x1 + 1, y1 - 1, GtlAe2Palette.OUTLINE);

        // 4 diagonal corner AA pixels (#4d4d67)
        g.fill(x0 + 1, y0 + 1, x0 + 2, y0 + 2, GtlAe2Palette.CORNER_AA);
        g.fill(x1 - 1, y0 + 1, x1, y0 + 2, GtlAe2Palette.CORNER_AA);
        g.fill(x0 + 1, y1 - 1, x0 + 2, y1, GtlAe2Palette.CORNER_AA);
        g.fill(x1 - 1, y1 - 1, x1, y1, GtlAe2Palette.CORNER_AA);
    }

    /**
     * Authentic AE2 Dark Terminal Telemetry Screen Well (#212432) with subtle row bands.
     */
    public static void drawAeTerminalWell(GuiGraphics g, int x, int y, int w, int h) {
        if (w < 4 || h < 4) {
            g.fill(x, y, x + w, y + h, GtlAe2Palette.SCREEN_WELL_BG);
            return;
        }
        int x1 = x + w - 1;
        int y1 = y + h - 1;

        // Dark recessed interior (#212432)
        g.fill(x + 1, y + 1, x1, y1, GtlAe2Palette.SCREEN_WELL_BG);

        // Subtle telemetry scanline bands (#262a3a) every 18px when tall enough
        if (h >= 36 && w >= 48) {
            for (int ry = y + 14; ry + 9 < y1 - 2; ry += 18) {
                g.fill(x + 2, ry, x1 - 1, ry + 9, GtlAe2Palette.SCREEN_ROW_ALT);
            }
        }

        // Inner top & left deep shadow (#141620)
        g.fill(x + 1, y + 1, x1, y + 2, GtlAe2Palette.SCREEN_SHADOW);
        g.fill(x + 1, y + 1, x + 2, y1, GtlAe2Palette.SCREEN_SHADOW);

        // Outer recessed bevel: top & left #696d88, bottom & right #f2f2f2
        g.fill(x, y, x1, y + 1, GtlAe2Palette.SLOT_CORNER);
        g.fill(x, y, x + 1, y1, GtlAe2Palette.SLOT_CORNER);
        g.fill(x + 1, y1, x1 + 1, y1 + 1, GtlAe2Palette.HIGHLIGHT);
        g.fill(x1, y + 1, x1 + 1, y1 + 1, GtlAe2Palette.HIGHLIGHT);
    }

    /**
     * Authentic AE2 Recessed Item/Fluid Slot Well (#adb0c4 interior, #878fa5 top/left shadow, #f2f2f2 bottom/right highlight).
     */
    public static void drawAeSlotWell(GuiGraphics g, int x, int y, int w, int h) {
        if (w < 3 || h < 3) {
            g.fill(x, y, x + w, y + h, GtlAe2Palette.SLOT_FILL);
            return;
        }
        int x1 = x + w - 1;
        int y1 = y + h - 1;

        g.fill(x + 1, y + 1, x1, y1, GtlAe2Palette.SLOT_FILL);
        // Top & Left inner shadow (#878fa5)
        g.fill(x, y, x1, y + 1, GtlAe2Palette.SLOT_SHADOW);
        g.fill(x, y, x + 1, y1, GtlAe2Palette.SLOT_SHADOW);
        // Bottom & Right highlight (#f2f2f2)
        g.fill(x + 1, y1, x1 + 1, y1 + 1, GtlAe2Palette.HIGHLIGHT);
        g.fill(x1, y + 1, x1 + 1, y1 + 1, GtlAe2Palette.HIGHLIGHT);
        // Top-left deep corner (#696d88) & miters
        g.fill(x, y, x + 1, y + 1, GtlAe2Palette.SLOT_CORNER);
        g.fill(x1, y, x1 + 1, y + 1, GtlAe2Palette.PANEL_FILL);
        g.fill(x, y1, x + 1, y1 + 1, GtlAe2Palette.PANEL_FILL);
    }

    /**
     * Authentic AE2 Bevel Chip Button / Input Box.
     */
    public static void drawAeButton(GuiGraphics g, int x, int y, int w, int h, boolean hoveredOrActive) {
        if (w < 3 || h < 3) return;
        int x1 = x + w - 1;
        int y1 = y + h - 1;
        int fill = hoveredOrActive ? 0xFF7D93BE : GtlAe2Palette.PANEL_FILL;
        int border = hoveredOrActive ? GtlAe2Palette.SELECTION : GtlAe2Palette.OUTLINE;
        g.fill(x + 1, y + 1, x1, y1, fill);
        g.fill(x + 1, y + 1, x1, y + 2, GtlAe2Palette.HIGHLIGHT);
        g.fill(x + 1, y + 1, x + 2, y1, GtlAe2Palette.HIGHLIGHT);
        g.fill(x + 1, y1 - 1, x1, y1, GtlAe2Palette.SLOT_SHADOW);
        g.fill(x1 - 1, y + 1, x1, y1, GtlAe2Palette.SLOT_SHADOW);
        g.fill(x, y, x1 + 1, y + 1, border);
        g.fill(x, y1, x1 + 1, y1 + 1, border);
        g.fill(x, y, x + 1, y1 + 1, border);
        g.fill(x1, y, x1 + 1, y1 + 1, border);
    }

    /**
     * Unselected Top AE2 Folder Tab (22x19 at tx, topY + 2).
     */
    public static void drawAeTopTabUnselected(GuiGraphics g, int tx, int topY, IGuiTexture icon, int mouseX, int mouseY, boolean hovered) {
        int x0 = tx;
        int x1 = tx + GtlAe2Palette.TOP_TAB_WIDTH - 1; // +21
        int y0 = topY + 2;
        int y1 = topY + GtlAe2Palette.TOP_TAB_HEIGHT - 1; // oy - 1

        int fill = hovered ? 0xFFAEB3C8 : GtlAe2Palette.PANEL_SHADOW;
        g.fill(x0 + 1, y0 + 1, x1, y1 + 1, fill);
        g.fill(x0 + 2, y0 + 1, x1 - 1, y0 + 2, GtlAe2Palette.TAB_TOP_LIGHT);
        g.fill(x0 + 1, y0 + 2, x0 + 2, y1, GtlAe2Palette.TAB_TOP_LIGHT);
        g.fill(x1 - 1, y0 + 2, x1, y1 + 1, GtlAe2Palette.SLOT_SHADOW);
        g.fill(x0 + 1, y1, x1, y1 + 1, GtlAe2Palette.SLOT_CORNER);

        // Clipped 1px outline (#413f54)
        g.fill(x0 + 2, y0, x1 - 1, y0 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x0, y0 + 2, x0 + 1, y1 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x1, y0 + 2, x1 + 1, y1 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x0 + 1, y0 + 1, x0 + 2, y0 + 2, GtlAe2Palette.CORNER_AA);
        g.fill(x1 - 1, y0 + 1, x1, y0 + 2, GtlAe2Palette.CORNER_AA);

        if (icon != null) {
            icon.draw(g, mouseX, mouseY, x0 + 3, y0 + 2, 16, 16);
        }
    }

    /**
     * Selected Top AE2 Folder Tab (22x21 at tx, topY) with seamless #cbccd4 neck into main panel
     * and clean 1px #f2f2f2 top/left highlight (zero extra right shadow bar).
     */
    public static void drawAeTopTabSelected(GuiGraphics g, int tx, int topY, IGuiTexture icon, int mouseX, int mouseY) {
        int x0 = tx;
        int x1 = tx + GtlAe2Palette.TOP_TAB_WIDTH - 1; // +21
        int y0 = topY;
        int oy = topY + GtlAe2Palette.TOP_TAB_HEIGHT; // main panel top y

        // Seamless #cbccd4 fill extending 3px into main panel top bevel
        g.fill(x0 + 1, y0 + 1, x1, oy + 3, GtlAe2Palette.PANEL_FILL);

        // Clean 1px top & left #f2f2f2 highlight
        g.fill(x0 + 2, y0 + 1, x1 - 1, y0 + 2, GtlAe2Palette.HIGHLIGHT);
        g.fill(x0 + 1, y0 + 2, x0 + 2, oy + 2, GtlAe2Palette.HIGHLIGHT);

        // Smooth junction corners into main panel's 2px top highlight
        g.fill(x0, oy + 1, x0 + 2, oy + 3, GtlAe2Palette.HIGHLIGHT);
        g.fill(x1, oy + 1, x1 + 1, oy + 3, GtlAe2Palette.HIGHLIGHT);

        // Clipped 1px outline (#413f54)
        g.fill(x0 + 2, y0, x1 - 1, y0 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x0, y0 + 2, x0 + 1, oy + 1, GtlAe2Palette.OUTLINE);
        g.fill(x1, y0 + 2, x1 + 1, oy + 1, GtlAe2Palette.OUTLINE);
        g.fill(x0 + 1, y0 + 1, x0 + 2, y0 + 2, GtlAe2Palette.CORNER_AA);
        g.fill(x1 - 1, y0 + 1, x1, y0 + 2, GtlAe2Palette.CORNER_AA);

        if (icon != null) {
            icon.draw(g, mouseX, mouseY, x0 + 3, y0 + 3, 16, 16);
        }
    }

    /**
     * Left AE2 Vertical Button Bar Container seamlessly fused into x = panelX of the main panel.
     */
    public static void drawAeLeftButtonBar(GuiGraphics g, int panelX, int panelY, int buttonCount) {
        if (buttonCount <= 0) return;
        int barX = panelX - 21;
        int barW = 23;
        int barH = 3 + buttonCount * 20 + (buttonCount - 1) * 2 + 4;
        drawAePanelBox(g, barX, panelY, barW, barH);

        // Seamless neck fusion into main panel's left border
        g.fill(panelX - 1, panelY + 3, panelX + 3, panelY + barH - 3, GtlAe2Palette.PANEL_FILL);
        g.fill(panelX - 1, panelY, panelX + 3, panelY + 1, GtlAe2Palette.OUTLINE);
        g.fill(panelX - 1, panelY + 1, panelX + 3, panelY + 3, GtlAe2Palette.HIGHLIGHT);
    }

    /**
     * Draws an 18x20 AE2 Toolbar Button from states.png (normal / hover / focus steel-blue).
     */
    public static void drawAeToolbarButton(GuiGraphics g, int x, int y, boolean active, boolean hovered) {
        int u = active ? 194 : (hovered ? 212 : 176);
        int v = 128;
        g.blit(AE2_STATES_PNG, x, y, u, v, 18, 20, 256, 256);
    }

    /**
     * Seamless AE2 Recessed Right Collapsed Folder Tab (20x22 flush outside panel right border, zero white seam).
     */
    public static void drawAeRightCollapsedTab(GuiGraphics g, int x0, int y0, IGuiTexture icon, int mouseX, int mouseY, boolean hovered) {
        int rw = 20;
        int rh = 22;
        int x1 = x0 + rw - 1;
        int y1 = y0 + rh - 1;

        int fill = hovered ? 0xFFAEB3C8 : GtlAe2Palette.PANEL_SHADOW;
        g.fill(x0, y0 + 1, x1, y1, fill);
        // 1px top highlight + 1px bottom & right soft shadow
        g.fill(x0, y0 + 1, x1 - 1, y0 + 2, GtlAe2Palette.TAB_TOP_LIGHT);
        g.fill(x0, y1 - 1, x1 - 1, y1, GtlAe2Palette.SLOT_SHADOW);
        g.fill(x1 - 1, y0 + 2, x1, y1 - 1, GtlAe2Palette.SLOT_SHADOW);
        // 1px left cast shadow (#696d88) right against main panel's right #413f54 outline
        g.fill(x0, y0 + 1, x0 + 1, y1, GtlAe2Palette.SLOT_CORNER);
        // Clipped 1px #413f54 outline on top, bottom, right
        g.fill(x0, y0, x1 - 1, y0 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x0, y1, x1 - 1, y1 + 1, GtlAe2Palette.OUTLINE);
        g.fill(x1, y0 + 2, x1 + 1, y1 - 1, GtlAe2Palette.OUTLINE);
        g.fill(x1 - 1, y0 + 1, x1, y0 + 2, GtlAe2Palette.CORNER_AA);
        g.fill(x1 - 1, y1 - 1, x1, y1, GtlAe2Palette.CORNER_AA);

        if (icon != null) {
            icon.draw(g, mouseX, mouseY, x0 + 2, y0 + 3, 16, 16);
        }
    }

    /**
     * Expanded Right AE2 Side Dock seamlessly fused across main panel's right border (pair_02 / pair_09).
     */
    public static void drawAeRightSideDock(GuiGraphics g, int dockX, int dockY, int w, int h, Component dockTitle, boolean hoverCollapse) {
        drawAePanelBox(g, dockX, dockY, w, h);
        // Fuse left neck seamlessly into main panel
        g.fill(dockX - 2, dockY + 3, dockX + 3, dockY + h - 3, GtlAe2Palette.PANEL_FILL);
        g.fill(dockX - 1, dockY + 1, dockX + 3, dockY + 3, GtlAe2Palette.HIGHLIGHT);
        g.fill(dockX - 1, dockY + h - 3, dockX + 3, dockY + h - 1, GtlAe2Palette.PANEL_SHADOW);
        g.fill(dockX - 1, dockY, dockX + 3, dockY + 1, GtlAe2Palette.OUTLINE);
        g.fill(dockX - 1, dockY + h - 1, dockX + 3, dockY + h, GtlAe2Palette.OUTLINE);

        // '<' collapse chip button at top-right of side dock
        int bx = dockX + w - 18;
        int by = dockY + 3;
        drawAeButton(g, bx, by, 14, 14, hoverCollapse);
        Font font = Minecraft.getInstance().font;
        g.drawString(font, "<", bx + 5, by + 3, hoverCollapse ? 0xFFFFFFFF : GtlAe2Palette.OUTLINE, hoverCollapse);

        if (dockTitle != null) {
            String clean = ChatFormatting.stripFormatting(dockTitle.getString());
            if (clean != null && !clean.isEmpty()) {
                int avail = Math.max(16, (bx - 3) - (dockX + 5));
                g.pose().pushPose();
                g.pose().translate(dockX + 5, dockY + 6.0f, 0);
                g.pose().scale(0.75f, 0.75f, 1.0f);
                String clipped = font.plainSubstrByWidth(clean, Math.round(avail / 0.75f));
                g.drawString(font, clipped, 0, 0, GtlAe2Palette.OUTLINE, false);
                g.pose().popPose();
            }
        }
    }

    /**
     * Inline AE2 Header Bar (Title on left + Live Voltage/Online Status Pill on right + optional Back chip).
     */
    public static void drawInlineHeaderBar(
            GuiGraphics g,
            int panelX,
            int panelY,
            int panelW,
            IFancyUIProvider homePage,
            IFancyUIProvider activePage,
            boolean showBack,
            int mouseX,
            int mouseY
    ) {
        Font font = Minecraft.getInstance().font;
        IFancyUIProvider titleSource = activePage != null ? activePage : homePage;
        String rawTitle = titleSource != null && titleSource.getTitle() != null
                ? titleSource.getTitle().getString()
                : "";
        String title = ChatFormatting.stripFormatting(rawTitle);
        if (title == null) title = rawTitle;

        int rightLimit = panelX + panelW - 6;

        // Back chip button when navigated into a sub-page (e.g. cover settings)
        if (showBack) {
            int bx = rightLimit - 18;
            int by = panelY + 3;
            boolean hov = mouseX >= bx && mouseX < bx + 18 && mouseY >= by && mouseY < by + 12;
            drawAeButton(g, bx, by, 18, 12, hov);
            g.drawString(font, "←", bx + 5, by + 2, hov ? 0xFFFFFFFF : GtlAe2Palette.OUTLINE, hov);
            rightLimit = bx - 4;
        }

        // Compute live status pill from machine state
        StatusBadge badge = computeStatusBadge(homePage);
        if (badge != null) {
            g.pose().pushPose();
            float scale = 0.75f;
            int textW = Math.round(font.width(badge.text) * scale);
            int pillW = textW + 13;
            int pillX = rightLimit - pillW;
            int pillY = panelY + 4;
            int pillH = 10;

            g.fill(pillX, pillY, pillX + pillW, pillY + pillH, GtlAe2Palette.BADGE_BG);
            g.fill(pillX, pillY, pillX + pillW, pillY + 1, GtlAe2Palette.SLOT_SHADOW);
            g.fill(pillX, pillY + pillH - 1, pillX + pillW, pillY + pillH, GtlAe2Palette.SLOT_SHADOW);
            g.fill(pillX, pillY, pillX + 1, pillY + pillH, GtlAe2Palette.SLOT_SHADOW);
            g.fill(pillX + pillW - 1, pillY, pillX + pillW, pillY + pillH, GtlAe2Palette.SLOT_SHADOW);
            // Live 3x3 LED dot
            g.fill(pillX + 3, pillY + 3, pillX + 6, pillY + 6, badge.dotColor);
            g.pose().popPose();

            g.pose().pushPose();
            g.pose().translate(pillX + 9, pillY + 2.2f, 0);
            g.pose().scale(scale, scale, 1.0f);
            g.drawString(font, badge.text, 0, 0, GtlAe2Palette.SCREEN_VALUE, false);
            g.pose().popPose();

            rightLimit = pillX - 5;
        }

        // Truncate title cleanly if needed so it never collides with the status pill
        int maxTitleW = Math.max(40, rightLimit - (panelX + 8));
        String clipped = font.plainSubstrByWidth(title, maxTitleW);
        g.drawString(font, clipped, panelX + 8, panelY + 5, GtlAe2Palette.OUTLINE, false);
    }

    /**
     * Draws the AE2 Player Inventory etched bevel separator & localized "物品栏" / "Inventory" title.
     */
    public static void drawPlayerInventoryHeader(GuiGraphics g, int panelX, int panelW, int invX, int invY) {
        int sepY = invY - 7;
        g.fill(panelX + 7, sepY, panelX + panelW - 7, sepY + 1, GtlAe2Palette.PANEL_SHADOW);
        g.fill(panelX + 7, sepY + 1, panelX + panelW - 7, sepY + 2, GtlAe2Palette.HIGHLIGHT);

        Font font = Minecraft.getInstance().font;
        String invTitle = Component.translatable("gtl_ae2_ui.title.inventory").getString();
        g.pose().pushPose();
        g.pose().translate(invX + 5, invY - 4.5f, 0);
        g.pose().scale(0.85f, 0.85f, 1.0f);
        g.drawString(font, invTitle, 0, 0, GtlAe2Palette.OUTLINE, false);
        g.pose().popPose();
    }

    /**
     * Enhances fluid tanks with a 1px white surface meniscus and crisp AE2 gauge ticks.
     */
    public static void drawFluidTankEnhancements(GuiGraphics g, int x, int y, int w, int h, double fillRatio) {
        if (w < 8 || h < 8) return;
        int ih = h - 2;
        if (fillRatio > 0.001) {
            int fillH = Math.max(2, Math.min(ih, (int) Math.round(ih * Math.min(1.0, fillRatio))));
            int surfY = y + 1 + ih - fillH;
            // 1px bright liquid surface meniscus
            g.fill(x + 1, surfY, x + w - 1, surfY + 1, 0x78FFFFFF);
        }
        // Crisp left-edge AE2 gauge ticks
        for (int ty = y + 4; ty < y + h - 2; ty += 4) {
            int tlen = ((ty - y) % 8 == 0) ? 4 : 2;
            g.fill(x + 1, ty, x + 1 + tlen, ty + 1, 0x90FFFFFF);
        }
    }

    /**
     * Draws an AE2 Etched Progress Arrow / Bar with Fluix Cyan-Indigo-Violet fill, plus
     * an optional 6x18 AE2 Inscriber Fluix Crystal vertical gauge when horizontal.
     */
    public static void drawAeFluixProgress(GuiGraphics g, int x, int y, int w, int h, double progress, ProgressTexture.FillDirection dir) {
        double prog = Math.max(0.0, Math.min(1.0, progress));
        if (dir == ProgressTexture.FillDirection.DOWN_TO_UP || dir == ProgressTexture.FillDirection.UP_TO_DOWN || w <= 10) {
            // Vertical Fluix progress bar
            drawAeSlotWell(g, x, y, w, h);
            int ih = Math.max(0, h - 2);
            int fh = (int) Math.round(ih * prog);
            if (fh > 0 && w > 2) {
                int fy0 = (dir == ProgressTexture.FillDirection.UP_TO_DOWN) ? (y + 1) : (y + h - 1 - fh);
                g.fill(x + 1, fy0, x + w - 1, fy0 + fh, GtlAe2Palette.FLUIX_MID);
                if (w >= 4) {
                    g.fill(x + 1, fy0, x + 2, fy0 + fh, GtlAe2Palette.FLUIX_TOP);
                }
            }
            return;
        }

        // Horizontal etched AE2 recipe arrow
        int cy = y + h / 2;
        int headW = Math.min(6, Math.max(3, w / 3));
        int shaftEnd = x + w - headW;
        int fillX = (dir == ProgressTexture.FillDirection.RIGHT_TO_LEFT)
                ? (x + w - (int) Math.round(w * prog))
                : (x + (int) Math.round(w * prog));

        // Shaft (4px tall)
        for (int px = x; px < shaftEnd; px++) {
            boolean lit = (dir == ProgressTexture.FillDirection.RIGHT_TO_LEFT) ? (px >= fillX) : (px < fillX);
            if (lit) {
                g.fill(px, cy - 2, px + 1, cy - 1, GtlAe2Palette.FLUIX_TOP);
                g.fill(px, cy - 1, px + 1, cy + 1, GtlAe2Palette.FLUIX_MID);
                g.fill(px, cy + 1, px + 1, cy + 2, GtlAe2Palette.FLUIX_BOT);
            } else {
                g.fill(px, cy - 2, px + 1, cy + 2, GtlAe2Palette.SLOT_SHADOW);
            }
        }
        // Arrowhead (6px wide chevron)
        for (int dx = 0; dx < headW; dx++) {
            int px = shaftEnd + dx;
            int halfH = headW - 1 - dx;
            boolean lit = (dir == ProgressTexture.FillDirection.RIGHT_TO_LEFT) ? (px >= fillX) : (px < fillX);
            if (lit) {
                g.fill(px, cy - halfH, px + 1, cy + halfH + 1, GtlAe2Palette.FLUIX_MID);
                g.fill(px, cy - halfH, px + 1, cy - halfH + 1, GtlAe2Palette.FLUIX_TOP);
                g.fill(px, cy + halfH, px + 1, cy + halfH + 1, GtlAe2Palette.FLUIX_BOT);
            } else {
                g.fill(px, cy - halfH, px + 1, cy + halfH + 1, GtlAe2Palette.SLOT_SHADOW);
            }
        }
    }

    /**
     * Draws AE2's 6x18 Inscriber Fluix Crystal vertical gauge at (x, y).
     */
    public static void drawInscriberFluixGauge(GuiGraphics g, int x, int y, double progress) {
        double prog = Math.max(0.0, Math.min(1.0, progress));
        g.blit(AE2_INSCRIBER_PNG, x, y, 135, 39, 6, 18, 256, 256);
        int fh = (int) Math.round(18 * prog);
        if (fh > 0) {
            g.blit(AE2_INSCRIBER_PNG, x, y + 18 - fh, 176, 18 - fh, 6, fh, 256, 256);
        }
    }

    private record StatusBadge(String text, int dotColor) {}

    private static StatusBadge computeStatusBadge(IFancyUIProvider homePage) {
        if (homePage == null) return null;
        if (homePage instanceof IGridConnectedMachine gridMachine) {
            boolean online = gridMachine.isOnline();
            return new StatusBadge(online ? "ME 在线" : "ME 离线",
                    online ? GtlAe2Palette.STATUS_OK : GtlAe2Palette.STATUS_ERR);
        }
        if (homePage instanceof IMultiController controller) {
            boolean formed = controller.isFormed();
            String tierTxt = "";
            if (controller instanceof ITieredMachine tiered) {
                int t = tiered.getTier();
                if (t >= 0 && t < GTValues.VN.length) {
                    tierTxt = " · " + GTValues.VN[t];
                }
            }
            if (!formed) {
                return new StatusBadge("未成型", GtlAe2Palette.STATUS_ERR);
            }
            boolean active = !(controller instanceof IControllable ctrl) || ctrl.isWorkingEnabled();
            return new StatusBadge((active ? "在线" : "暂停") + tierTxt,
                    active ? GtlAe2Palette.STATUS_OK : GtlAe2Palette.STATUS_WARN);
        }
        if (homePage instanceof SteamMachine) {
            return new StatusBadge("STEAM", GtlAe2Palette.STATUS_WARN);
        }
        if (homePage instanceof ITieredMachine tiered) {
            int t = tiered.getTier();
            String vn = (t >= 0 && t < GTValues.VN.length) ? GTValues.VN[t] : "GT";
            boolean working = true;
            if (homePage instanceof IControllable ctrl) {
                working = ctrl.isWorkingEnabled();
            }
            boolean active = (homePage instanceof IRecipeLogicMachine rlm) && rlm.getRecipeLogic().isActive();
            int dot = !working ? GtlAe2Palette.STATUS_ERR : (active ? GtlAe2Palette.STATUS_OK : GtlAe2Palette.SELECTION);
            return new StatusBadge(vn, dot);
        }
        if (homePage instanceof MetaMachine) {
            return new StatusBadge("AE2", GtlAe2Palette.STATUS_OK);
        }
        return null;
    }
}
