package com.emalter.creatediagram.item;

import com.emalter.creatediagram.component.DiagramBookData;
import com.emalter.creatediagram.component.DiagramOwner;
import com.emalter.creatediagram.component.ModDataComponents;
import com.emalter.creatediagram.client.ClientBridge;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class Diagram extends Item {
    private final boolean wireless;

    public Diagram(Properties properties, boolean wireless) {
        super(properties);
        this.wireless = wireless;
    }

    public boolean isWireless() {
        return this.wireless;
    }

    public static boolean hasWifi(ItemStack stack) {
        return stack.getItem() instanceof Diagram diagram && diagram.isWireless();
    }

    public static boolean canEdit(ItemStack stack, Player player) {
        DiagramOwner owner = ModDataComponents.getOwner(stack);
        return owner == null || owner.uuid().equals(player.getUUID());
    }
    
    public record WifiSlotMatch(ItemStack stack, Optional<InteractionHand> hand) {
        public static final WifiSlotMatch EMPTY = new WifiSlotMatch(ItemStack.EMPTY, Optional.empty());

        public boolean isEmpty() {
            return stack.isEmpty();
        }
    }

    public static boolean isBookFull(ItemStack stack) {
        DiagramBookData book = ModDataComponents.getBook(stack);
        return book != null && book.pages() != null && book.pages().size() >= DiagramBookData.MAX_PAGES;
    }

    public static boolean isEligibleWifiTarget(ItemStack stack, Player player) {
        return hasWifi(stack) && canEdit(stack, player) && !isBookFull(stack);
    }

    public static WifiSlotMatch findAvailableWifiDiagram(Player player) {
        ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (isEligibleWifiTarget(mainHand, player)) {
            return new WifiSlotMatch(mainHand, Optional.of(InteractionHand.MAIN_HAND));
        }

        ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
        if (isEligibleWifiTarget(offHand, player)) {
            return new WifiSlotMatch(offHand, Optional.of(InteractionHand.OFF_HAND));
        }

        int selectedSlot = player.getInventory().selected;
        var items = player.getInventory().items;
        for (int i = 0; i < items.size(); i++) {
            if (i == selectedSlot) continue;
            ItemStack stack = items.get(i);
            if (isEligibleWifiTarget(stack, player)) {
                return new WifiSlotMatch(stack, Optional.empty());
            }
        }

        return WifiSlotMatch.EMPTY;
    }

    public static boolean hasAnyEditableWifiDiagram(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (hasWifi(stack) && canEdit(stack, player)) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().items) {
            if (hasWifi(stack) && canEdit(stack, player)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DiagramOwner owner = ModDataComponents.getOwner(stack);
        boolean readOnly;

        if (owner == null) {
            readOnly = false;
            if (!level.isClientSide()) {
                ModDataComponents.setOwner(
                        stack,
                        new DiagramOwner(player.getUUID(), player.getGameProfile().getName())
                );
            }
        } else if (owner.uuid().equals(player.getUUID())) {
            readOnly = false;
            if (!level.isClientSide() && !owner.name().equals(player.getGameProfile().getName())) {
                ModDataComponents.setOwner(
                        stack,
                        new DiagramOwner(player.getUUID(), player.getGameProfile().getName())
                );
            }
        } else {
            readOnly = true;
        }

        if (level.isClientSide()) {
            ClientBridge.openDiagramScreen(stack, hand, readOnly);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    //? if >=1.21 {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
    //?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
    *///?}
        if (this.wireless) {
            tooltipComponents.add(
                    Component.translatable("tooltip.creatediagram.diagram.wireless.details")
                            .withStyle(ChatFormatting.DARK_GRAY)
            );
        }

        DiagramOwner owner = ModDataComponents.getOwner(stack);
        if (owner != null) {
            tooltipComponents.add(
                    Component.translatable("tooltip.creatediagram.diagram.owner", owner.name())
                            .withStyle(ChatFormatting.GOLD)
            );
        } else {
            tooltipComponents.add(
                    Component.translatable("tooltip.creatediagram.diagram.unclaimed")
                            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
            );
        }

        DiagramBookData book = ModDataComponents.getBook(stack);
        if (book != null && book.pages() != null) {
            tooltipComponents.add(
                    Component.translatable("tooltip.creatediagram.diagram.pages", book.pages().size())
                            .withStyle(ChatFormatting.DARK_GRAY)
            );
        } else if (ModDataComponents.hasData(stack)) {
            tooltipComponents.add(
                    Component.translatable("tooltip.creatediagram.diagram.pages", 1)
                            .withStyle(ChatFormatting.DARK_GRAY)
            );
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}