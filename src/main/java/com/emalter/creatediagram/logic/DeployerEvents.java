package com.emalter.creatediagram.logic;

import com.emalter.creatediagram.CreateDiagram;
import com.emalter.creatediagram.item.ModItems;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Optional;

@EventBusSubscriber(modid = CreateDiagram.MODID)
public class DeployerEvents {

    private static final ResourceLocation DYNAMIC_UPGRADE_ID =
            ResourceLocation.fromNamespaceAndPath(CreateDiagram.MODID, "wireless_diagram_preserve_nbt");

    @SubscribeEvent
    public static void onDeployerRecipeSearch(DeployerRecipeSearchEvent event) {
        ItemStack baseStack = event.getInventory().getItem(0);
        ItemStack heldStack = event.getInventory().getItem(1);

        if (!baseStack.is(ModItems.DIAGRAM.get()) || !heldStack.is(AllItems.TRANSMITTER.get())) {
            return;
        }

        event.addRecipe(() -> {
            ItemStack resultStack = new ItemStack(ModItems.WIRELESS_DIAGRAM.get());
            resultStack.applyComponents(baseStack.getComponentsPatch());

            DeployerApplicationRecipe recipe = new ItemApplicationRecipe.Builder<>(
                    DeployerApplicationRecipe::new,
                    DYNAMIC_UPGRADE_ID
            )
                    .require(ModItems.DIAGRAM.get())
                    .require(AllItems.TRANSMITTER.get())
                    .output(resultStack)
                    .build();

            return Optional.of(new RecipeHolder<>(DYNAMIC_UPGRADE_ID, recipe));
        }, 200);
    }
}