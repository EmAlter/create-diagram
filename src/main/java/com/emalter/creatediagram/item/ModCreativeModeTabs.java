package com.emalter.creatediagram.item;

import com.emalter.creatediagram.CreateDiagram;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
//?} else {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
*///?}

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateDiagram.MODID);

    public static final Supplier<CreativeModeTab> CREATE_DIAGRAM_TAB = CREATIVE_MODE_TABS.register("create_diagram",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.WIRELESS_DIAGRAM.get()))
                    .title(Component.translatable("itemGroup.creatediagram.create_diagram"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.DIAGRAM.get());
                        output.accept(ModItems.WIRELESS_DIAGRAM.get());
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}