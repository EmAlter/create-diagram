package com.emalter.creatediagram.component;

import com.emalter.creatediagram.CreateDiagram;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateDiagram.MODID);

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

    public static DiagramBookData getBook(ItemStack stack) {
        return stack.get(DIAGRAM_BOOK.get());
    }

    public static void setBook(ItemStack stack, DiagramBookData book) {
        stack.set(DIAGRAM_BOOK.get(), book);
    }

    public static DiagramData getData(ItemStack stack) {
        return stack.get(DIAGRAM_DATA.get());
    }

    public static boolean hasData(ItemStack stack) {
        return stack.has(DIAGRAM_DATA.get());
    }

    public static void removeData(ItemStack stack) {
        stack.remove(DIAGRAM_DATA.get());
    }

    public static DiagramOwner getOwner(ItemStack stack) {
        return stack.get(DIAGRAM_OWNER.get());
    }

    public static void setOwner(ItemStack stack, DiagramOwner owner) {
        stack.set(DIAGRAM_OWNER.get(), owner);
    }

    public static boolean hasOwner(ItemStack stack) {
        return stack.has(DIAGRAM_OWNER.get());
    }
}
//?} else {
/*import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraftforge.eventbus.api.IEventBus;

public class ModDataComponents {
    private static final String KEY_DIAGRAM_DATA = "diagram_data";
    private static final String KEY_DIAGRAM_BOOK = "diagram_book";
    private static final String KEY_DIAGRAM_OWNER = "diagram_owner";

    public static void register(IEventBus eventBus) {
        // Data Components do not exist in 1.20.1; ItemStack NBT is used instead.
    }

    private static <T> T readNbt(ItemStack stack, String key, Codec<T> codec) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(key)) return null;
        Tag tag = root.get(key);
        if (tag == null) return null;
        return codec.parse(NbtOps.INSTANCE, tag).result().orElse(null);
    }

    private static <T> void writeNbt(ItemStack stack, String key, Codec<T> codec, T value) {
        if (value == null) {
            removeNbt(stack, key);
            return;
        }
        codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(encoded ->
                stack.getOrCreateTag().put(key, encoded)
        );
    }

    private static void removeNbt(ItemStack stack, String key) {
        CompoundTag root = stack.getTag();
        if (root != null) {
            root.remove(key);
            if (root.isEmpty()) {
                stack.setTag(null);
            }
        }
    }

    public static DiagramBookData getBook(ItemStack stack) {
        return readNbt(stack, KEY_DIAGRAM_BOOK, DiagramBookData.CODEC);
    }

    public static void setBook(ItemStack stack, DiagramBookData book) {
        writeNbt(stack, KEY_DIAGRAM_BOOK, DiagramBookData.CODEC, book);
    }

    public static DiagramData getData(ItemStack stack) {
        return readNbt(stack, KEY_DIAGRAM_DATA, DiagramData.CODEC);
    }

    public static boolean hasData(ItemStack stack) {
        CompoundTag root = stack.getTag();
        return root != null && root.contains(KEY_DIAGRAM_DATA);
    }

    public static void removeData(ItemStack stack) {
        removeNbt(stack, KEY_DIAGRAM_DATA);
    }

    public static DiagramOwner getOwner(ItemStack stack) {
        return readNbt(stack, KEY_DIAGRAM_OWNER, DiagramOwner.CODEC);
    }

    public static void setOwner(ItemStack stack, DiagramOwner owner) {
        writeNbt(stack, KEY_DIAGRAM_OWNER, DiagramOwner.CODEC, owner);
    }

    public static boolean hasOwner(ItemStack stack) {
        CompoundTag root = stack.getTag();
        return root != null && root.contains(KEY_DIAGRAM_OWNER);
    }
}
*///?}
