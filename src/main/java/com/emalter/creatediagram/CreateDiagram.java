package com.emalter.creatediagram;

import com.emalter.creatediagram.client.ClientBridge;
import com.emalter.creatediagram.component.ModDataComponents;
import com.emalter.creatediagram.datagen.DataGenerators;
import com.emalter.creatediagram.item.ModCreativeModeTabs;
import com.emalter.creatediagram.item.ModItems;
import com.emalter.creatediagram.logic.DiagramNetworking;
//? if >=1.21 {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(CreateDiagram.MODID)
public class CreateDiagram {
    public static final String MODID = "creatediagram";

    public CreateDiagram(IEventBus modEventBus) {
        modEventBus.addListener(DiagramNetworking::register);
        ModDataComponents.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        modEventBus.addListener(DataGenerators::gatherData);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(ClientBridge::onClientSetup);
        }
    }
}
//?} else {
/*import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(CreateDiagram.MODID)
public class CreateDiagram {
    public static final String MODID = "creatediagram";

    public CreateDiagram() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        DiagramNetworking.register();
        ModDataComponents.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        modEventBus.addListener(DataGenerators::gatherData);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(ClientBridge::onClientSetup);
        }
    }
}
*///?}
