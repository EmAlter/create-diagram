package com.emalter.creatediagram.logic;

import com.emalter.creatediagram.CreateDiagram;
import com.emalter.creatediagram.client.ClientBridge;
import com.emalter.creatediagram.component.DiagramBookData;
import com.emalter.creatediagram.component.DiagramData;
import com.emalter.creatediagram.component.DiagramOwner;
import com.emalter.creatediagram.component.ModDataComponents;
import com.emalter.creatediagram.item.Diagram;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DiagramNetworking {

    public record SaveDiagramPayload(DiagramBookData bookData, InteractionHand hand) implements CustomPacketPayload {
        public static final Type<SaveDiagramPayload> ID = new Type<>(ResourceLocation.parse("creatediagram:save_diagram"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SaveDiagramPayload> CODEC = StreamCodec.composite(
                DiagramBookData.STREAM_CODEC, SaveDiagramPayload::bookData,
                NeoForgeStreamCodecs.enumCodec(InteractionHand.class), SaveDiagramPayload::hand,
                SaveDiagramPayload::new
        );

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() {
            return ID;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("creatediagram");

        registrar.playToServer(
                SaveDiagramPayload.ID,
                SaveDiagramPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    var player = context.player();
                    ItemStack heldItem = player.getItemInHand(payload.hand());

                    if (!(heldItem.getItem() instanceof Diagram) || !Diagram.canEdit(heldItem, player)) {
                        return;
                    }

                    DiagramBookData clientBook = payload.bookData();
                    DiagramBookData serverBook = heldItem.get(ModDataComponents.DIAGRAM_BOOK.get());

                    List<DiagramData> mergedPages = new ArrayList<>(clientBook.pages());
                    java.util.Set<Integer> mergedUnread = new java.util.HashSet<>(clientBook.safeUnreadPages());
                    int finalRevision = clientBook.revision();

                    if (serverBook != null && serverBook.revision() > clientBook.revision()) {
                        int missedCount = Math.min(
                                serverBook.revision() - clientBook.revision(),
                                serverBook.pages().size()
                        );
                        int startIdx = serverBook.pages().size() - missedCount;
                        for (int i = startIdx; i < serverBook.pages().size(); i++) {
                            if (mergedPages.size() < DiagramBookData.MAX_PAGES) {
                                int appendedIdx = mergedPages.size();
                                mergedPages.add(serverBook.pages().get(i));
                                mergedUnread.add(appendedIdx);
                            }
                        }
                        finalRevision = serverBook.revision();
                    }

                    if (mergedPages.size() > DiagramBookData.MAX_PAGES) {
                        mergedPages = new ArrayList<>(mergedPages.subList(0, DiagramBookData.MAX_PAGES));
                    }

                    final int totalPages = mergedPages.size();
                    List<Integer> cleanUnread = mergedUnread.stream()
                            .filter(idx -> idx >= 0 && idx < totalPages)
                            .sorted()
                            .toList();

                    int safePage = mergedPages.isEmpty()
                            ? 0
                            : Math.max(0, Math.min(clientBook.currentPage(), mergedPages.size() - 1));

                    heldItem.set(
                            ModDataComponents.DIAGRAM_BOOK.get(),
                            new DiagramBookData(List.copyOf(mergedPages), safePage, clientBook.menuOpen(), finalRevision, cleanUnread)
                    );
                    heldItem.remove(ModDataComponents.DIAGRAM_DATA.get());
                })
        );

        registrar.playToServer(
                RequestWifiTargetsPayload.ID,
                RequestWifiTargetsPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (!(context.player() instanceof ServerPlayer sender)) return;
                    var server = sender.getServer();
                    if (server == null) return;

                    List<WifiTarget> targets = new ArrayList<>();
                    for (ServerPlayer candidate : server.getPlayerList().getPlayers()) {
                        if (candidate.getUUID().equals(sender.getUUID())) continue;
                        if (Diagram.hasAnyEditableWifiDiagram(candidate)) {
                            targets.add(new WifiTarget(candidate.getUUID(), candidate.getGameProfile().getName()));
                        }
                    }
                    PacketDistributor.sendToPlayer(sender, new WifiTargetsResponsePayload(targets));
                })
        );

        registrar.playToClient(
                WifiTargetsResponsePayload.ID,
                WifiTargetsResponsePayload.CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        ClientBridge.onWifiTargetsReceived(payload.targets())
                )
        );

        registrar.playToServer(
                SendPagePayload.ID,
                SendPagePayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (!(context.player() instanceof ServerPlayer sender)) return;
                    var server = sender.getServer();
                    if (server == null) return;

                    ItemStack senderStack = sender.getItemInHand(payload.senderHand());
                    if (!Diagram.hasWifi(senderStack) || !Diagram.canEdit(senderStack, sender)) {
                        return;
                    }

                    ServerPlayer targetPlayer = server.getPlayerList().getPlayer(payload.targetPlayerId());
                    if (targetPlayer == null) {
                        sender.displayClientMessage(Component.translatable("message.creatediagram.target_offline"), true);
                        return;
                    }

                    Diagram.WifiSlotMatch match = Diagram.findAvailableWifiDiagram(targetPlayer);
                    if (match.isEmpty()) {
                        if (Diagram.hasAnyEditableWifiDiagram(targetPlayer)) {
                            sender.displayClientMessage(
                                    Component.translatable(
                                            "message.creatediagram.target_full",
                                            targetPlayer.getGameProfile().getName(),
                                            DiagramBookData.MAX_PAGES
                                    ),
                                    true
                            );
                        } else {
                            sender.displayClientMessage(Component.translatable("message.creatediagram.target_no_wifi"), true);
                        }
                        return;
                    }

                    ItemStack targetStack = match.stack();

                    if (!targetStack.has(ModDataComponents.DIAGRAM_OWNER.get())) {
                        targetStack.set(
                                ModDataComponents.DIAGRAM_OWNER.get(),
                                new DiagramOwner(targetPlayer.getUUID(), targetPlayer.getGameProfile().getName())
                        );
                    }

                    DiagramBookData existingBook = targetStack.get(ModDataComponents.DIAGRAM_BOOK.get());
                    if (existingBook == null) {
                        DiagramData legacy = targetStack.get(ModDataComponents.DIAGRAM_DATA.get());
                        existingBook = (legacy != null)
                                ? new DiagramBookData(List.of(legacy), 0, true, 0)
                                : DiagramBookData.singleEmpty();
                    }

                    DiagramData stampedPage = payload.pageData().withUpdatedBy(sender.getGameProfile().getName());

                    List<DiagramData> updatedPages = new ArrayList<>(existingBook.pages());
                    int newPageIndex = updatedPages.size();
                    updatedPages.add(stampedPage);

                    List<Integer> updatedUnread = new ArrayList<>(existingBook.safeUnreadPages());
                    if (!updatedUnread.contains(newPageIndex)) {
                        updatedUnread.add(newPageIndex);
                    }
                    int nextRevision = existingBook.revision() + 1;

                    targetStack.set(
                            ModDataComponents.DIAGRAM_BOOK.get(),
                            new DiagramBookData(
                                    updatedPages,
                                    existingBook.safeCurrentPage(),
                                    existingBook.menuOpen(),
                                    nextRevision,
                                    List.copyOf(updatedUnread)
                            )
                    );
                    targetStack.remove(ModDataComponents.DIAGRAM_DATA.get());

                    PacketDistributor.sendToPlayer(
                            targetPlayer,
                            new ReceivePagePayload(stampedPage, nextRevision, match.hand())
                    );

                    sender.displayClientMessage(
                            Component.translatable("message.creatediagram.page_sent", targetPlayer.getGameProfile().getName()),
                            true
                    );
                    targetPlayer.displayClientMessage(
                            Component.translatable("message.creatediagram.page_received", sender.getGameProfile().getName()),
                            true
                    );
                })
        );

        registrar.playToClient(
                ReceivePagePayload.ID,
                ReceivePagePayload.CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        ClientBridge.onPageReceived(payload.pageData(), payload.revision(), payload.targetHand())
                )
        );
    }

    public static void sendSavePacket(DiagramBookData bookData, InteractionHand hand) {
        PacketDistributor.sendToServer(new SaveDiagramPayload(bookData, hand));
    }

    public record WifiTarget(UUID uuid, String name) {
        public static final StreamCodec<ByteBuf, WifiTarget> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, WifiTarget::uuid,
                ByteBufCodecs.STRING_UTF8, WifiTarget::name,
                WifiTarget::new
        );
    }

    public record RequestWifiTargetsPayload() implements CustomPacketPayload {
        public static final RequestWifiTargetsPayload INSTANCE = new RequestWifiTargetsPayload();
        public static final Type<RequestWifiTargetsPayload> ID =
                new Type<>(ResourceLocation.fromNamespaceAndPath(CreateDiagram.MODID, "request_wifi_targets"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestWifiTargetsPayload> CODEC =
                StreamCodec.unit(INSTANCE);

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public record WifiTargetsResponsePayload(List<WifiTarget> targets) implements CustomPacketPayload {
        public static final Type<WifiTargetsResponsePayload> ID =
                new Type<>(ResourceLocation.fromNamespaceAndPath(CreateDiagram.MODID, "wifi_targets_response"));
        public static final StreamCodec<RegistryFriendlyByteBuf, WifiTargetsResponsePayload> CODEC = StreamCodec.composite(
                WifiTarget.STREAM_CODEC.apply(ByteBufCodecs.list()), WifiTargetsResponsePayload::targets,
                WifiTargetsResponsePayload::new
        );

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public record SendPagePayload(UUID targetPlayerId, DiagramData pageData, InteractionHand senderHand) implements CustomPacketPayload {
        public static final Type<SendPagePayload> ID =
                new Type<>(ResourceLocation.fromNamespaceAndPath(CreateDiagram.MODID, "send_page"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SendPagePayload> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, SendPagePayload::targetPlayerId,
                ByteBufCodecs.fromCodecWithRegistries(DiagramData.CODEC), SendPagePayload::pageData,
                NeoForgeStreamCodecs.enumCodec(InteractionHand.class), SendPagePayload::senderHand,
                SendPagePayload::new
        );

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public record ReceivePagePayload(
            DiagramData pageData,
            int revision,
            Optional<InteractionHand> targetHand
    ) implements CustomPacketPayload {
        public static final Type<ReceivePagePayload> ID =
                new Type<>(ResourceLocation.fromNamespaceAndPath(CreateDiagram.MODID, "receive_page"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ReceivePagePayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.fromCodecWithRegistries(DiagramData.CODEC), ReceivePagePayload::pageData,
                ByteBufCodecs.VAR_INT, ReceivePagePayload::revision,
                ByteBufCodecs.optional(NeoForgeStreamCodecs.enumCodec(InteractionHand.class)), ReceivePagePayload::targetHand,
                ReceivePagePayload::new
        );

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() { return ID; }
    }

    public static void requestWifiTargets() {
        PacketDistributor.sendToServer(RequestWifiTargetsPayload.INSTANCE);
    }

    public static void sendPageToPlayer(UUID targetPlayerId, DiagramData pageData, InteractionHand senderHand) {
        PacketDistributor.sendToServer(new SendPagePayload(targetPlayerId, pageData, senderHand));
    }
}