package com.emalter.creatediagram.datagen;

import com.emalter.creatediagram.CreateDiagram;
import com.emalter.creatediagram.item.ModItems;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
//? if >=1.21 {
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.minecraft.data.recipes.RecipeOutput;
//?} else {
/*import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import net.minecraft.data.recipes.FinishedRecipe;
import java.util.function.Consumer;
*///?}

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    //? if >=1.21 {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput recipeOutput) {
        new StandardProcessingRecipe.Builder<>(CompactingRecipe::new, id("diagram"))
                .require(AllItems.SCHEMATIC_AND_QUILL.get())
                .require(AllItems.PRECISION_MECHANISM.get())
                .output(ModItems.DIAGRAM.get())
                .build(recipeOutput);

        new ItemApplicationRecipe.Builder<>(DeployerApplicationRecipe::new, id("wireless_diagram"))
                .require(ModItems.DIAGRAM.get())
                .require(AllItems.TRANSMITTER.get())
                .output(ModItems.WIRELESS_DIAGRAM.get())
                .build(recipeOutput);
    }

    private ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(CreateDiagram.MODID, name);
    }
    //?} else {
    /*public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> recipeOutput) {
        new ProcessingRecipeBuilder<>(CompactingRecipe::new, id("diagram"))
                .require(AllItems.SCHEMATIC_AND_QUILL.get())
                .require(AllItems.PRECISION_MECHANISM.get())
                .output(ModItems.DIAGRAM.get())
                .build(recipeOutput);

        new ProcessingRecipeBuilder<>(DeployerApplicationRecipe::new, id("wireless_diagram"))
                .require(ModItems.DIAGRAM.get())
                .require(AllItems.TRANSMITTER.get())
                .output(ModItems.WIRELESS_DIAGRAM.get())
                .build(recipeOutput);
    }

    private ResourceLocation id(String name) {
        return new ResourceLocation(CreateDiagram.MODID, name);
    }
    *///?}
}
