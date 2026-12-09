package com.emalter.creatediagram.client;

import com.emalter.creatediagram.client.diagram.DiagramScreen;
import com.emalter.creatediagram.component.DiagramData;
import com.emalter.creatediagram.item.Diagram;
import com.emalter.creatediagram.item.ModItems;
import com.emalter.creatediagram.logic.DiagramNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
//?} else {
/*import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
*///?}

import java.util.List;
import java.util.Optional;

public class ClientBridge {
    /*
     * Client-only bridge utilities.
     * This class contains methods that must be executed on the client side only.
     */
    
    
    /**
     * Opens the diagram UI for the given item stack and hand.
     * This is executed on the client and sets the active screen to a new DiagramScreen.
     * @param stack The item stack used to populate the diagram screen
     * @param hand  The hand the player is holding the item with
     * @param readOnly Whether the diagram is read-only or not (based on ownership)
     */
    public static void openDiagramScreen(ItemStack stack, InteractionHand hand, boolean readOnly) {
        Minecraft.getInstance().setScreen(new DiagramScreen(stack, hand, readOnly));
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItems.DIAGRAM.get(),
                    //? if >=1.21 {
                    ResourceLocation.parse("creatediagram:wireless"),
                    //?} else {
                    /*new ResourceLocation("creatediagram", "wireless"),
                    *///?}
                    (stack, level, entity, seed) -> Diagram.hasWifi(stack) ? 1.0F : 0.0F
            );
        });
    }

    public static void onWifiTargetsReceived(List<DiagramNetworking.WifiTarget> targets) {
        if (Minecraft.getInstance().screen instanceof DiagramScreen screen) {
            screen.getPageNav().onTargetsReceived(targets);
        }
    }

    public static void onPageReceived(DiagramData pageData, int revision, Optional<InteractionHand> targetHand) {
        if (Minecraft.getInstance().screen instanceof DiagramScreen screen && screen.isWireless()) {
            screen.onPageReceived(pageData, revision, targetHand);
        }
    }
}
