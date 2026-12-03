package com.emalter.creatediagram.client.pages;

import com.emalter.creatediagram.logic.DiagramNetworking;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PageNavView {
    private static final int NAV_BTN_W = 16;
    private static final int NAV_HEIGHT = 18;
    private static final int TOP_Y = 8;
    
    private static final int ACT_W = 13;
    private static final int ACT_H = 13;
    private static final int ACT_Y = TOP_Y + (NAV_HEIGHT - ACT_H) / 2;
    private static final int GROUP_GAP = 4;
    private static final int ACT_GAP = 2;

    private static final int ROW_H = 16;

    private int navBoxX, navBoxW;
    private int prevX, nextX, addX, delX, sendX;
    private int dropX, dropY, dropW, dropH;

    public void render(GuiGraphics graphics, Font font, int screenWidth, int mouseX, int mouseY, PageNavModel model, boolean readOnly) {
        String label = (model.getCurrentPage() + 1) + " / " + model.getPageCount();
        int labelW = font.width(label) + 12;

        boolean showWifi = !readOnly && model.isWifiEnabled();
        int extraButtons = readOnly ? 0 : (showWifi ? 3 : 2);

        this.navBoxW = NAV_BTN_W + labelW + NAV_BTN_W;
        int actionsTotalW = extraButtons > 0
                ? GROUP_GAP + extraButtons * ACT_W + (extraButtons - 1) * ACT_GAP
                : 0;

        this.navBoxX = (screenWidth - (navBoxW + actionsTotalW)) / 2;

        this.prevX = navBoxX;
        int labelX = prevX + NAV_BTN_W;
        this.nextX = labelX + labelW;

        this.addX = navBoxX + navBoxW + GROUP_GAP;
        this.delX = addX + ACT_W + ACT_GAP;
        this.sendX = delX + ACT_W + ACT_GAP;
        
        graphics.fill(navBoxX, TOP_Y, navBoxX + navBoxW, TOP_Y + NAV_HEIGHT, 0xCC1E1E1E);
        graphics.renderOutline(navBoxX, TOP_Y, navBoxW, NAV_HEIGHT, 0xFF555555);

        int navTextY = TOP_Y + (NAV_HEIGHT - font.lineHeight) / 2 + 1;
        graphics.drawCenteredString(font, "<-", prevX + NAV_BTN_W / 2, navTextY, model.canGoPrev() ? 0xFFFFFFFF : 0xFF666666);
        graphics.drawCenteredString(font, label, labelX + labelW / 2, navTextY, 0xFFE0E0E0);
        graphics.drawCenteredString(font, "->", nextX + NAV_BTN_W / 2, navTextY, model.canGoNext() ? 0xFFFFFFFF : 0xFF666666);
        
        if (model.hasUnreadPages()) {
            int dotX = navBoxX + navBoxW - 3;
            int dotY = TOP_Y - 2;
            graphics.fill(dotX - 1, dotY - 1, dotX + 5, dotY + 5, 0xFF141414);
            graphics.fill(dotX, dotY, dotX + 4, dotY + 4, 0xFFFF3B30);
            graphics.fill(dotX + 1, dotY + 1, dotX + 2, dotY + 2, 0xFFFF9E99);
        }

        if (!readOnly) {
            int actTextY = ACT_Y + (ACT_H - font.lineHeight) / 2 + 1;

            // Button "+"
            boolean canAdd = model.canAddPage();
            graphics.fill(addX, ACT_Y, addX + ACT_W, ACT_Y + ACT_H, canAdd ? 0xCC2A4D2A : 0xCC1E1E1E);
            graphics.renderOutline(addX, ACT_Y, ACT_W, ACT_H, canAdd ? 0xFF55AA55 : 0xFF444444);
            graphics.drawCenteredString(font, "+", addX + ACT_W / 2 + 1, actTextY, canAdd ? 0xFF55FF55 : 0xFF666666);

            // Button "-"
            boolean canDelete = model.canDeletePage();
            graphics.fill(delX, ACT_Y, delX + ACT_W, ACT_Y + ACT_H, canDelete ? 0xCC4D2A2A : 0xCC1E1E1E);
            graphics.renderOutline(delX, ACT_Y, ACT_W, ACT_H, canDelete ? 0xFFAA5555 : 0xFF444444);
            graphics.drawCenteredString(font, "-", delX + ACT_W / 2 + 1, actTextY, canDelete ? 0xFFFF5555 : 0xFF666666);

            // Button Wi-Fi Send "^"
            if (showWifi) {
                graphics.fill(sendX, ACT_Y, sendX + ACT_W, ACT_Y + ACT_H, 0xCC1F3B5C);
                graphics.renderOutline(sendX, ACT_Y, ACT_W, ACT_H, 0xFF5599FF);
                graphics.drawCenteredString(font, "^", sendX + ACT_W / 2 + 1, actTextY + 1, 0xFF77BBFF);

                if (model.isDropdownOpen()) {
                    renderDropdown(graphics, font, mouseX, mouseY, model);
                }
            }
        }
    }

    private void renderDropdown(GuiGraphics graphics, Font font, int mouseX, int mouseY, PageNavModel model) {
        List<DiagramNetworking.WifiTarget> targets = model.getTargets();
        Component emptyMsg = model.isLoadingTargets()
                ? Component.translatable("gui.creatediagram.wifi.loading")
                : Component.translatable("gui.creatediagram.wifi.empty");

        int maxW = font.width(emptyMsg) + 12;
        for (DiagramNetworking.WifiTarget t : targets) {
            maxW = Math.max(maxW, font.width(t.name()) + 12);
        }

        this.dropW = Math.max(96, maxW);
        this.dropX = Math.max(4, sendX + ACT_W - dropW);
        this.dropY = ACT_Y + ACT_H + 3;
        int rows = targets.isEmpty() ? 1 : targets.size();
        this.dropH = rows * ROW_H + 4;

        graphics.fill(dropX, dropY, dropX + dropW, dropY + dropH, 0xEE181818);
        graphics.renderOutline(dropX, dropY, dropW, dropH, 0xFF5599FF);

        if (targets.isEmpty()) {
            graphics.drawString(font, emptyMsg, dropX + 6, dropY + 5, 0xFFAAAAAA, false);
            return;
        }

        for (int i = 0; i < targets.size(); i++) {
            int rowTop = dropY + 2 + i * ROW_H;
            boolean hovered = inside(mouseX, mouseY, dropX + 1, rowTop, dropW - 2, ROW_H);
            if (hovered) {
                graphics.fill(dropX + 1, rowTop, dropX + dropW - 1, rowTop + ROW_H, 0x665599FF);
            }
            graphics.drawString(font, targets.get(i).name(), dropX + 6, rowTop + 4, hovered ? 0xFFFFFFFF : 0xFFDDDDDD, false);
        }
    }

    public DiagramNetworking.WifiTarget getClickedTarget(double mx, double my, PageNavModel model) {
        if (!model.isDropdownOpen() || model.getTargets().isEmpty()) return null;
        for (int i = 0; i < model.getTargets().size(); i++) {
            int rowTop = dropY + 2 + i * ROW_H;
            if (inside(mx, my, dropX + 1, rowTop, dropW - 2, ROW_H)) {
                return model.getTargets().get(i);
            }
        }
        return null;
    }

    public boolean isOverPrev(double mx, double my) { return inside(mx, my, prevX, TOP_Y, NAV_BTN_W, NAV_HEIGHT); }
    public boolean isOverNext(double mx, double my) { return inside(mx, my, nextX, TOP_Y, NAV_BTN_W, NAV_HEIGHT); }
    public boolean isOverAdd(double mx, double my, boolean readOnly) { return !readOnly && inside(mx, my, addX, ACT_Y, ACT_W, ACT_H); }
    public boolean isOverDelete(double mx, double my, boolean readOnly) { return !readOnly && inside(mx, my, delX, ACT_Y, ACT_W, ACT_H); }
    public boolean isOverSend(double mx, double my, boolean readOnly, boolean wifi) {
        return !readOnly && wifi && inside(mx, my, sendX, ACT_Y, ACT_W, ACT_H);
    }

    public boolean isOverWidget(double mx, double my, PageNavModel model, boolean readOnly) {
        boolean overNav = inside(mx, my, navBoxX, TOP_Y, navBoxW, NAV_HEIGHT);
        boolean overActions = !readOnly && (
                inside(mx, my, addX, ACT_Y, ACT_W, ACT_H)
                        || inside(mx, my, delX, ACT_Y, ACT_W, ACT_H)
                        || (model.isWifiEnabled() && inside(mx, my, sendX, ACT_Y, ACT_W, ACT_H))
        );
        boolean overDrop = model.isDropdownOpen() && inside(mx, my, dropX, dropY, dropW, dropH);
        return overNav || overActions || overDrop;
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}