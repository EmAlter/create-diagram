package com.emalter.creatediagram.client.diagram.canvas.save;

import com.emalter.creatediagram.component.DiagramData;
import com.emalter.creatediagram.client.diagram.canvas.CanvasController;

import java.util.ArrayList;

public final class CanvasSaveFactory {
    private CanvasSaveFactory() {}

    public static DiagramData create(CanvasController canvas) {
        return new DiagramData(
                new ArrayList<>(canvas.getNodes()),
                new ArrayList<>(canvas.getEdges()),
                new ArrayList<>(canvas.getStrokes()),
                canvas.getOffsetX(),
                canvas.getOffsetY(),
                canvas.getZoom()
        );
    }
}
