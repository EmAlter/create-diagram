package com.emalter.creatediagram.client.diagram;

import com.emalter.creatediagram.client.diagram.canvas.CanvasController;
import com.emalter.creatediagram.client.pages.PageNavController;
import com.emalter.creatediagram.client.menu.MenuController;
import com.emalter.creatediagram.client.toolbar.ToolbarController;
import com.emalter.creatediagram.component.DiagramData;
import net.minecraft.world.InteractionHand;

/**
 * Interface to coordinate the Diagram controllers
 */
public interface DiagramMediator {
    CanvasController getCanvas();
    MenuController getPalette();
    ToolbarController getToolbar();
    PageNavController getPageNav();
    InteractionHand getHand();

    void onToolChanged();
    void onColorChanged();
    boolean isReadOnly();
    void onPageChanged(DiagramData newPageData);
}
