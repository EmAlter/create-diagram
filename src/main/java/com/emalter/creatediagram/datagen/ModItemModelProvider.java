package com.emalter.creatediagram.datagen;

import com.emalter.creatediagram.CreateDiagram;
import com.emalter.creatediagram.item.ModItems;
import net.minecraft.data.PackOutput;
//? if >=1.21 {
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
//?} else {
/*import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
*///?}

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, CreateDiagram.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.DIAGRAM.get());
        basicItem(ModItems.WIRELESS_DIAGRAM.get());
    }
}