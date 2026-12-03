package com.emalter.creatediagram.client.diagram.canvas.node;

import com.emalter.creatediagram.component.DiagramNode;

// Utility class for calculating the layout of output ports on a diagram node.
public final class OutputPortLayout {
    public static final int SIZE = 24;
    public static final int GAP = 2;
    public static final int STEP = SIZE + GAP;
    public static final int ICON_SIZE = 16;
    public static final int ICON_PADDING = (SIZE - ICON_SIZE) / 2;

    private OutputPortLayout() {}

    public static int x(DiagramNode node) {
        return node.x() + node.width() + 2;
    }

    public static int y(DiagramNode node, int index, int count) {
        int totalHeight = count == 0 ? 0 : count * STEP - GAP;
        int startY = node.y() + (node.height() - totalHeight) / 2;
        return startY + index * STEP;
    }

    public static int connectionX(DiagramNode node) {
        return x(node) + SIZE;
    }

    public static int connectionY(DiagramNode node, int index, int count) {
        return y(node, index, count) + SIZE / 2;
    }
}
