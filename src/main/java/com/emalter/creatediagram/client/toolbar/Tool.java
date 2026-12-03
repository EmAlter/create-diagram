package com.emalter.creatediagram.client.toolbar;

import com.emalter.creatediagram.logic.integration.ModIntegration;
import dev.emi.emi.api.stack.EmiStack;

public enum Tool {
    PEN("create:super_glue", "P"),
    LINE("minecraft:blaze_rod", "L"),
    ERASER("create:dough", "E");

    private final String toolTypeID;
    private final String shortLabel;
    private final ModIntegration modIntegration = ModIntegration.get();

    Tool(String toolType, String shortLabel) {
        this.toolTypeID = toolType;
        this.shortLabel = shortLabel;
    }

    public String getShortLabel() { return this.shortLabel; }

    /*
    Returns the EmiStack associated with this tool, or null if it cannot be found.
     */
    public EmiStack getEmiStack() {
        try {
            return modIntegration.getStack(toolTypeID);
        } catch (Exception e) {
            return null;
        }
    }
}
