package com.emalter.creatediagram.component;

import com.emalter.creatediagram.CreateDiagram;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    /**
     * Deferred register used to register custom data components for the mod.
     */
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateDiagram.MODID);

    // Register our custom data component
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DiagramData>> DIAGRAM_DATA =
            DATA_COMPONENTS.register("diagram_data", () ->
                    DataComponentType.<DiagramData>builder()
                            .persistent(DiagramData.CODEC)
                            .networkSynchronized(DiagramData.STREAM_CODEC)
                            .build()
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DiagramBookData>> DIAGRAM_BOOK =
            DATA_COMPONENTS.register("diagram_book", () ->
                    DataComponentType.<DiagramBookData>builder()
                            .persistent(DiagramBookData.CODEC)
                            .networkSynchronized(DiagramBookData.STREAM_CODEC)
                            .build()
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DiagramOwner>> DIAGRAM_OWNER =
            DATA_COMPONENTS.register("diagram_owner", () ->
                    DataComponentType.<DiagramOwner>builder()
                            .persistent(DiagramOwner.CODEC)
                            .networkSynchronized(DiagramOwner.STREAM_CODEC)
                            .build()
            );

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
