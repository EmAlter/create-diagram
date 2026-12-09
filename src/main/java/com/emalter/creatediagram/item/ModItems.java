package com.emalter.creatediagram.item;

import com.emalter.creatediagram.CreateDiagram;
import net.minecraft.world.item.Item;
//? if >=1.21 {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registry holder for mod items.
 * This class creates and registers item entries used by the mod.
 */
public class ModItems {
    
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateDiagram.MODID);

    public static final DeferredItem<Item> DIAGRAM = ITEMS.register("diagram",
            () -> new Diagram(new Item.Properties().stacksTo(1), false));

    public static final DeferredItem<Item> WIRELESS_DIAGRAM = ITEMS.register("wireless_diagram",
            () -> new Diagram(new Item.Properties().stacksTo(1), true));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
//?} else {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/^*
 * Registry holder for mod items.
 * This class creates and registers item entries used by the mod.
 ^/
public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreateDiagram.MODID);

    public static final RegistryObject<Item> DIAGRAM = ITEMS.register("diagram",
            () -> new Diagram(new Item.Properties().stacksTo(1), false));

    public static final RegistryObject<Item> WIRELESS_DIAGRAM = ITEMS.register("wireless_diagram",
            () -> new Diagram(new Item.Properties().stacksTo(1), true));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
*///?}
