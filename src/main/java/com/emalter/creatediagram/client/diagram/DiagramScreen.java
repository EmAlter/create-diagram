package com.emalter.creatediagram.client.diagram;

import com.emalter.creatediagram.client.diagram.canvas.CanvasController;
import com.emalter.creatediagram.client.diagram.canvas.node.DiagramNodeFactory;
import com.emalter.creatediagram.client.diagram.canvas.save.CanvasSaveFactory;
import com.emalter.creatediagram.client.menu.MenuController;
import com.emalter.creatediagram.client.pages.PageNavController;
import com.emalter.creatediagram.client.toolbar.ToolbarController;
import com.emalter.creatediagram.component.DiagramBookData;
import com.emalter.creatediagram.component.DiagramData;
import com.emalter.creatediagram.component.DiagramOwner;
import com.emalter.creatediagram.component.ModDataComponents;
import com.emalter.creatediagram.item.Diagram;
import com.emalter.creatediagram.logic.DiagramNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public class DiagramScreen extends Screen implements DiagramMediator {
    private ItemStack blueprintStack;
    private final InteractionHand hand;
    private final boolean readOnly;
    private boolean initialized = false;

    // UI components
    private CanvasController canvas;
    private MenuController palette;
    private ToolbarController toolbar;
    private PageNavController pageNav;

    public DiagramScreen(ItemStack stack, InteractionHand hand, boolean readOnly) {
        super(Component.literal("Create Diagram Editor"));
        this.blueprintStack = stack;
        this.hand = hand;
        this.readOnly = readOnly;
    }

    @Override
    protected void init() {
        super.init();

        if (!initialized) {
            initialized = true;
            this.canvas = new CanvasController(this.font, this, this.readOnly);
            this.palette = new MenuController(this.height, this.font);
            this.toolbar = new ToolbarController(this);
            this.pageNav = new PageNavController(this);
            this.palette.init();

            DiagramBookData bookData = ModDataComponents.getBook(blueprintStack);
            if (bookData == null) {
                DiagramData legacy = ModDataComponents.getData(blueprintStack);
                bookData = (legacy != null) ? new DiagramBookData(List.of(legacy), 0) : DiagramBookData.singleEmpty();
            }

            this.palette.setInitialState(bookData.menuOpen());
            this.pageNav.loadBook(bookData, Diagram.hasWifi(this.blueprintStack));
            this.canvas.loadPage(this.pageNav.getCurrentPageData());
        } else {
            this.palette.onResize(this.height);
        }
    }

    //? if >=1.21 {
    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {}
    //?} else {
    /*@Override
    public void renderBackground(GuiGraphics guiGraphics) {}
    *///?}

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.canvas.render(guiGraphics, mouseX, mouseY, partialTick, this.width, this.height);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, ZLayers.PAGES_MENU);
        this.pageNav.render(guiGraphics, this.font, this.width, mouseX, mouseY);
        guiGraphics.pose().popPose();

        DiagramData activePageData = this.pageNav.getCurrentPageData();
        Optional<String> updatedBy = activePageData != null ? activePageData.updatedBy() : Optional.empty();

        if (this.readOnly || updatedBy.isPresent()) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0, 0, ZLayers.READ_ONLY);

            int currentY = 10;
            int lineStep = this.font.lineHeight + 2;

            if (this.readOnly) {
                Component readOnlyText = Component.translatable("gui.creatediagram.read_only");
                int textWidth = this.font.width(readOnlyText);
                guiGraphics.drawString(
                        this.font,
                        readOnlyText,
                        this.width - textWidth - 10,
                        currentY,
                        0xFFAAAAAA,
                        true
                );
                currentY += lineStep;

                DiagramOwner owner = ModDataComponents.getOwner(this.blueprintStack);
                if (owner != null) {
                    Component ownerText = Component.translatable("gui.creatediagram.owner", owner.name());
                    int ownerWidth = this.font.width(ownerText);
                    guiGraphics.drawString(
                            this.font,
                            ownerText,
                            this.width - ownerWidth - 10,
                            currentY,
                            0xFF55FF55,
                            true
                    );
                    currentY += lineStep;
                }
            }

            if (updatedBy.isPresent()) {
                Component updatedText = Component.translatable("gui.creatediagram.updated_by", updatedBy.get());
                int updatedWidth = this.font.width(updatedText);
                guiGraphics.drawString(
                        this.font,
                        updatedText,
                        this.width - updatedWidth - 10,
                        currentY,
                        0xFF77BBFF,
                        true
                );
            }

            guiGraphics.pose().popPose();
            if (this.readOnly) {
                return;
            }
        }

        int currentPaletteWidth = this.palette.getIsOpen() ? 150 : 0;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, ZLayers.ZOOM);
        this.toolbar.render(guiGraphics, mouseX, mouseY, this.width, this.height, currentPaletteWidth, this.font);
        guiGraphics.pose().popPose();

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, ZLayers.SIDE_MENU);
        this.palette.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.pageNav.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (this.readOnly) {
            boolean handled = this.canvas.mouseClicked(mouseX, mouseY, button);
            if (handled) this.setDragging(true);
            return handled;
        }

        double commentMouseX = mouseX;
        if (button == 1 && hasShiftDown() && this.palette.getIsOpen() && mouseX <= this.palette.getWidth() + 15) {
            commentMouseX = this.palette.getWidth() + 20;
        }

        if (button == 1 && hasShiftDown()) {
            this.canvas.addTextComment((int) this.canvas.getWorldX(commentMouseX), (int) this.canvas.getWorldY(mouseY));
            this.palette.unfocusSearch();
            return true;
        }

        if (this.toolbar.mouseClicked(mouseX, mouseY, this.width, this.height, this.palette.getIsOpen() ? 150 : 0)) {
            return true;
        }

        if (this.palette.isMouseOverPanel(mouseX, mouseY)) {
            return this.palette.mouseClicked(mouseX, mouseY, button);
        } else {
            this.palette.unfocusSearch();
            boolean handled = this.canvas.mouseClicked(mouseX, mouseY, button);
            if (handled) this.setDragging(true);
            return handled;
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!this.readOnly && this.palette.isScrolling()) {
            this.palette.mouseDragged(mouseX, mouseY, button, dragX, dragY);
            return true;
        }
        return this.canvas.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.readOnly) {
            this.canvas.mouseReleased(mouseX, mouseY, button);
            return super.mouseReleased(mouseX, mouseY, button);
        }

        this.palette.setScrolling(false);

        if (this.toolbar.mouseReleased(mouseX, mouseY, this.width, this.height, this.palette.getIsOpen() ? 150 : 0)) {
            return true;
        }

        if (button == 0 && this.palette.getDraggingItemId() != null) {
            if (!this.palette.isMouseOverPanel(mouseX, mouseY)) {
                double worldX = canvas.getWorldX(mouseX) - 20;
                double worldY = canvas.getWorldY(mouseY) - 20;

                int snappedX = Math.round((float) worldX / 20.0f) * 20;
                int snappedY = Math.round((float) worldY / 20.0f) * 20;

                String itemId = this.palette.getDraggingItemId();
                int targetW = canvas.getNodeWidth(itemId);
                int targetH = canvas.getNodeHeight(itemId);

                while (!canvas.isPositionValid(snappedX, snappedY, targetW, targetH, null)) {
                    snappedX += 20;
                    snappedY += 20;
                }

                DiagramNodeFactory.NodeCategory category = canvas.isMachine(itemId) ?
                        DiagramNodeFactory.NodeCategory.MACHINE :
                        DiagramNodeFactory.NodeCategory.INPUT;

                this.canvas.addNode(DiagramNodeFactory.createNode(
                        category, itemId, snappedX, snappedY, targetW, targetH
                ));
            }
            this.palette.setDraggingItem(null);
            return true;
        }

        if (button == 0 && this.palette.isMouseOverPanel(mouseX, mouseY)) {
            this.canvas.cancelDrag();
        }

        this.canvas.mouseReleased(mouseX, mouseY, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    //? if >=1.21 {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    //?} else {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
    *///?}
        if (!this.readOnly && palette.getIsOpen() && mouseX < palette.getWidth()) {
            return this.palette.mouseScrolled(mouseX, mouseY, scrollY);
        } else {
            return this.canvas.mouseScrolled(mouseX, mouseY, scrollY);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.readOnly) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (this.palette.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (this.canvas.keyPressed(keyCode, scanCode, modifiers)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.readOnly) {
            return super.charTyped(codePoint, modifiers);
        }
        if (this.palette.charTyped(codePoint, modifiers)) return true;
        if (this.canvas.charTyped(codePoint, modifiers)) return true;
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean isReadOnly() { return this.readOnly; }

    @Override
    public CanvasController getCanvas() { return canvas; }

    @Override
    public MenuController getPalette() { return palette; }

    @Override
    public ToolbarController getToolbar() { return toolbar; }

    @Override
    public PageNavController getPageNav() { return pageNav; }

    @Override
    public void onToolChanged() {
        if (this.canvas != null && this.toolbar != null) {
            this.canvas.setCurrentTool(this.toolbar.getCurrentTool());
        }
    }

    @Override
    public void onColorChanged() {
        if (this.canvas != null && this.toolbar != null) {
            this.canvas.setCurrentColor(this.toolbar.getCurrentColor());
        }
    }

    @Override
    public void onPageChanged(DiagramData newPageData) {
        if (this.canvas != null) {
            this.canvas.loadPage(newPageData);
        }
    }

    @Override
    public void removed() {
        super.removed();
        if (!this.readOnly) {
            DiagramData currentSnapshot = CanvasSaveFactory.create(this.canvas);
            DiagramBookData bookToSave = this.pageNav.buildSaveData(currentSnapshot, this.palette.getIsOpen());
            DiagramNetworking.sendSavePacket(bookToSave, this.hand);
        }
    }

    @Override
    public InteractionHand getHand() {
        return this.hand;
    }

    public boolean isWireless() {
        return !this.readOnly && Diagram.hasWifi(this.blueprintStack);
    }

    public void onPageReceived(DiagramData pageData, int revision, Optional<InteractionHand> targetHand) {
        if (targetHand.isEmpty() || targetHand.get() != this.hand) {
            return;
        }

        if (this.minecraft != null && this.minecraft.player != null) {
            ItemStack updated = this.minecraft.player.getItemInHand(this.hand);
            if (!Diagram.hasWifi(updated) || !Diagram.canEdit(updated, this.minecraft.player)) {
                return;
            }
            this.blueprintStack = updated;
        }

        this.pageNav.onPageReceived(pageData, revision);
    }
}