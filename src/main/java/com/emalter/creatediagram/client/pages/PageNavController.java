package com.emalter.creatediagram.client.pages;

import com.emalter.creatediagram.client.diagram.DiagramMediator;
import com.emalter.creatediagram.client.diagram.canvas.save.CanvasSaveFactory;
import com.emalter.creatediagram.component.DiagramBookData;
import com.emalter.creatediagram.component.DiagramData;
import com.emalter.creatediagram.logic.DiagramNetworking;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public class PageNavController {
    private final PageNavModel model;
    private final PageNavView view;
    private final DiagramMediator mediator;

    public PageNavController(DiagramMediator mediator) {
        this.model = new PageNavModel();
        this.view = new PageNavView();
        this.mediator = mediator;
    }

    public void loadBook(DiagramBookData bookData, boolean hasWifi) {
        model.loadBook(bookData);
        model.setWifiEnabled(hasWifi && !mediator.isReadOnly());
    }

    public DiagramData getCurrentPageData() {
        return model.getCurrentPageData();
    }

    public void render(GuiGraphics graphics, Font font, int screenWidth, int mouseX, int mouseY) {
        view.render(graphics, font, screenWidth, mouseX, mouseY, model, mediator.isReadOnly());
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean readOnly = mediator.isReadOnly();

        if (model.isDropdownOpen()) {
            if (button == 0) {
                DiagramNetworking.WifiTarget chosen = view.getClickedTarget(mouseX, mouseY, model);
                if (chosen != null) {
                    DiagramData currentSnapshot = CanvasSaveFactory.create(mediator.getCanvas());
                    DiagramNetworking.sendPageToPlayer(chosen.uuid(), currentSnapshot, mediator.getHand());
                    model.setDropdownOpen(false);
                    return true;
                }
            }
            if (!view.isOverSend(mouseX, mouseY, readOnly, model.isWifiEnabled())) {
                model.setDropdownOpen(false);
                if (view.isOverWidget(mouseX, mouseY, model, mediator.isReadOnly())) return true;
            }
        }

        if (button != 0) return false;

        if (view.isOverPrev(mouseX, mouseY) && model.canGoPrev()) {
            DiagramData currentSnapshot = CanvasSaveFactory.create(mediator.getCanvas());
            DiagramData target = model.selectPage(model.getCurrentPage() - 1, currentSnapshot);
            if (target != null) mediator.onPageChanged(target);
            return true;
        }

        if (view.isOverNext(mouseX, mouseY) && model.canGoNext()) {
            DiagramData currentSnapshot = CanvasSaveFactory.create(mediator.getCanvas());
            DiagramData target = model.selectPage(model.getCurrentPage() + 1, currentSnapshot);
            if (target != null) mediator.onPageChanged(target);
            return true;
        }

        if (view.isOverAdd(mouseX, mouseY, readOnly) && model.canAddPage()) {
            DiagramData currentSnapshot = CanvasSaveFactory.create(mediator.getCanvas());
            DiagramData newPage = model.createAndSelectNewPage(currentSnapshot);
            if (newPage != null) mediator.onPageChanged(newPage);
            return true;
        }

        if (view.isOverDelete(mouseX, mouseY, readOnly) && model.canDeletePage()) {
            DiagramData nextPage = model.deleteCurrentPage();
            if (nextPage != null) mediator.onPageChanged(nextPage);
            return true;
        }

        if (view.isOverSend(mouseX, mouseY, readOnly, model.isWifiEnabled())) {
            boolean willOpen = !model.isDropdownOpen();
            model.setDropdownOpen(willOpen);
            if (willOpen) {
                model.setLoadingTargets(true);
                DiagramNetworking.requestWifiTargets();
            }
            return true;
        }

        return view.isOverWidget(mouseX, mouseY, model, mediator.isReadOnly());
    }

    public void onTargetsReceived(List<DiagramNetworking.WifiTarget> targets) {
        model.setTargets(targets);
    }

    public void onPageReceived(DiagramData pageData, int revision) {
        model.appendReceivedPage(pageData, revision);
    }

    public boolean isOverWidget(double mouseX, double mouseY) {
        return view.isOverWidget(mouseX, mouseY, model, mediator.isReadOnly());
    }

    public DiagramBookData buildSaveData(DiagramData currentCanvasSnapshot, boolean menuOpen) {
        return model.toBookData(currentCanvasSnapshot, menuOpen);
    }
}