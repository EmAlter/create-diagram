package com.emalter.creatediagram.datagen;

import com.emalter.creatediagram.CreateDiagram;
import com.emalter.creatediagram.item.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class ModAdvancementProvider extends AdvancementProvider {

    public ModAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries,
            ExistingFileHelper existingFileHelper
    ) {
        super(output, registries, existingFileHelper, List.of(new ModAdvancements()));
    }

    private static final class ModAdvancements implements AdvancementProvider.AdvancementGenerator {

        @Override
        public void generate(
                HolderLookup.Provider registries,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper
        ) {
            
            Advancement.Builder.advancement()
                    .display(
                            ModItems.WIRELESS_DIAGRAM.get(),
                            Component.translatable("advancement.creatediagram.wireless_diagram.title"),
                            Component.translatable("advancement.creatediagram.wireless_diagram.description"),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    )
                    .addCriterion(
                            "has_wireless_diagram",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WIRELESS_DIAGRAM.get())
                    )
                    .save(
                            saver,
                            ResourceLocation.fromNamespaceAndPath(CreateDiagram.MODID, "wireless_diagram"),
                            existingFileHelper
                    );
        }
    }
}