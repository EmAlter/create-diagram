package com.emalter.creatediagram.item;

import com.emalter.creatediagram.CreateDiagram;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registry holder for mod items.
 * This class creates and registers item entries used by the mod.
 */
public class ModItems {
    
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateDiagram.MODID);

    /** DIAGRAM ITEM */
    public static final DeferredItem<Item> DIAGRAM = ITEMS.register("diagram",
            () -> new Diagram(new Item.Properties().stacksTo(1), false));

    public static final DeferredItem<Item> WIRELESS_DIAGRAM = ITEMS.register("wireless_diagram",
            () -> new Diagram(new Item.Properties().stacksTo(1), true));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
