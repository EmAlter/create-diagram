package com.emalter.creatediagram.logic;

import com.emalter.creatediagram.CreateDiagram;
import com.emalter.creatediagram.client.ClientBridge;
import com.emalter.creatediagram.component.DiagramBookData;
import com.emalter.creatediagram.component.DiagramData;
import com.emalter.creatediagram.component.DiagramOwner;
import com.emalter.creatediagram.component.ModDataComponents;
import com.emalter.creatediagram.item.Diagram;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.NotNull;
//?} else {
/*import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DiagramNetworking {

    //? if <1.21 {
    /*private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel channel;
    *///?}

    //? if >=1.21 {
    public static void register(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("creatediagram");

        registrar.playToServer(
                SaveDiagramPayload.ID,
                SaveDiagramPayload.CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        handleSaveDiagram(payload, context.player())
                )
        );

        registrar.playToServer(
                RequestWifiTargetsPayload.ID,
                RequestWifiTargetsPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sender) {
                        handleRequestWifiTargets(sender);
                    }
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
                    if (context.player() instanceof ServerPlayer sender) {
                        handleSendPage(payload, sender);
                    }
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
    //?} else {
    /*public static void register() {
        channel = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(CreateDiagram.MODID, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals
        );

        int id = 0;

        channel.messageBuilder(SaveDiagramPayload.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> {
                    buf.writeWithCodec(NbtOps.INSTANCE, DiagramBookData.CODEC, msg.bookData());
                    buf.writeEnum(msg.hand());
                })
                .decoder(buf -> new SaveDiagramPayload(
                        buf.readWithCodec(NbtOps.INSTANCE, DiagramBookData.CODEC),
                        buf.readEnum(InteractionHand.class)
                ))
                .consumerMainThread((msg, ctx) -> {
                    ServerPlayer sender = ctx.get().getSender();
                    if (sender != null) {
                        handleSaveDiagram(msg, sender);
                    }
                })
                .add();

        channel.messageBuilder(RequestWifiTargetsPayload.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> {})
                .decoder(buf -> RequestWifiTargetsPayload.INSTANCE)
                .consumerMainThread((msg, ctx) -> {
                    ServerPlayer sender = ctx.get().getSender();
                    if (sender != null) {
                        handleRequestWifiTargets(sender);
                    }
                })
                .add();

        channel.messageBuilder(WifiTargetsResponsePayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> buf.writeCollection(msg.targets(), (b, target) -> {
                    b.writeUUID(target.uuid());
                    b.writeUtf(target.name());
                }))
                .decoder(buf -> new WifiTargetsResponsePayload(
                        buf.readList(b -> new WifiTarget(b.readUUID(), b.readUtf()))
                ))
                .consumerMainThread((msg, ctx) -> DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT,
                        () -> () -> ClientBridge.onWifiTargetsReceived(msg.targets())
                ))
                .add();

        channel.messageBuilder(SendPagePayload.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> {
                    buf.writeUUID(msg.targetPlayerId());
                    buf.writeWithCodec(NbtOps.INSTANCE, DiagramData.CODEC, msg.pageData());
                    buf.writeEnum(msg.senderHand());
                })
                .decoder(buf -> new SendPagePayload(
                        buf.readUUID(),
                        buf.readWithCodec(NbtOps.INSTANCE, DiagramData.CODEC),
                        buf.readEnum(InteractionHand.class)
                ))
                .consumerMainThread((msg, ctx) -> {
                    ServerPlayer sender = ctx.get().getSender();
                    if (sender != null) {
                        handleSendPage(msg, sender);
                    }
                })
                .add();

        channel.messageBuilder(ReceivePagePayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> {
                    buf.writeWithCodec(NbtOps.INSTANCE, DiagramData.CODEC, msg.pageData());
                    buf.writeVarInt(msg.revision());
                    buf.writeOptional(msg.targetHand(), FriendlyByteBuf::writeEnum);
                })
                .decoder(buf -> new ReceivePagePayload(
                        buf.readWithCodec(NbtOps.INSTANCE, DiagramData.CODEC),
                        buf.readVarInt(),
                        buf.readOptional(b -> b.readEnum(InteractionHand.class))
                ))
                .consumerMainThread((msg, ctx) -> DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT,
                        () -> () -> ClientBridge.onPageReceived(msg.pageData(), msg.revision(), msg.targetHand())
                ))
                .add();
    }
    *///?}

    private static void handleSaveDiagram(SaveDiagramPayload payload, Player player) {
        ItemStack heldItem = player.getItemInHand(payload.hand());

        if (!(heldItem.getItem() instanceof Diagram) || !Diagram.canEdit(heldItem, player)) {
            return;
        }

        DiagramBookData clientBook = payload.bookData();
        DiagramBookData serverBook = ModDataComponents.getBook(heldItem);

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

        ModDataComponents.setBook(
                heldItem,
                new DiagramBookData(List.copyOf(mergedPages), safePage, clientBook.menuOpen(), finalRevision, cleanUnread)
        );
        ModDataComponents.removeData(heldItem);
    }

    private static void handleRequestWifiTargets(ServerPlayer sender) {
        var server = sender.getServer();
        if (server == null) return;

        List<WifiTarget> targets = new ArrayList<>();
        for (ServerPlayer candidate : server.getPlayerList().getPlayers()) {
            if (candidate.getUUID().equals(sender.getUUID())) continue;
            if (Diagram.hasAnyEditableWifiDiagram(candidate)) {
                targets.add(new WifiTarget(candidate.getUUID(), candidate.getGameProfile().getName()));
            }
        }
        sendToPlayer(sender, new WifiTargetsResponsePayload(targets));
    }

    private static void handleSendPage(SendPagePayload payload, ServerPlayer sender) {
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

        if (!ModDataComponents.hasOwner(targetStack)) {
            ModDataComponents.setOwner(
                    targetStack,
                    new DiagramOwner(targetPlayer.getUUID(), targetPlayer.getGameProfile().getName())
            );
        }

        DiagramBookData existingBook = ModDataComponents.getBook(targetStack);
        if (existingBook == null) {
            DiagramData legacy = ModDataComponents.getData(targetStack);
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

        ModDataComponents.setBook(
                targetStack,
                new DiagramBookData(
                        updatedPages,
                        existingBook.safeCurrentPage(),
                        existingBook.menuOpen(),
                        nextRevision,
                        List.copyOf(updatedUnread)
                )
        );
        ModDataComponents.removeData(targetStack);

        sendToPlayer(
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
    }

    private static void sendToPlayer(ServerPlayer player, Object packet) {
        //? if >=1.21 {
        PacketDistributor.sendToPlayer(player, (CustomPacketPayload) packet);
        //?} else {
        /*channel.send(PacketDistributor.PLAYER.with(() -> player), packet);
        *///?}
    }

    public static void sendSavePacket(DiagramBookData bookData, InteractionHand hand) {
        //? if >=1.21 {
        PacketDistributor.sendToServer(new SaveDiagramPayload(bookData, hand));
        //?} else {
        /*channel.sendToServer(new SaveDiagramPayload(bookData, hand));
        *///?}
    }

    public static void requestWifiTargets() {
        //? if >=1.21 {
        PacketDistributor.sendToServer(RequestWifiTargetsPayload.INSTANCE);
        //?} else {
        /*channel.sendToServer(RequestWifiTargetsPayload.INSTANCE);
        *///?}
    }

    public static void sendPageToPlayer(UUID targetPlayerId, DiagramData pageData, InteractionHand senderHand) {
        //? if >=1.21 {
        PacketDistributor.sendToServer(new SendPagePayload(targetPlayerId, pageData, senderHand));
        //?} else {
        /*channel.sendToServer(new SendPagePayload(targetPlayerId, pageData, senderHand));
        *///?}
    }

    public record WifiTarget(UUID uuid, String name) {
        //? if >=1.21 {
        public static final StreamCodec<ByteBuf, WifiTarget> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, WifiTarget::uuid,
                ByteBufCodecs.STRING_UTF8, WifiTarget::name,
                WifiTarget::new
        );
        //?}
    }

    //? if >=1.21 {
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
    //?} else {
    /*public record SaveDiagramPayload(DiagramBookData bookData, InteractionHand hand) {}

    public record RequestWifiTargetsPayload() {
        public static final RequestWifiTargetsPayload INSTANCE = new RequestWifiTargetsPayload();
    }

    public record WifiTargetsResponsePayload(List<WifiTarget> targets) {}

    public record SendPagePayload(UUID targetPlayerId, DiagramData pageData, InteractionHand senderHand) {}

    public record ReceivePagePayload(DiagramData pageData, int revision, Optional<InteractionHand> targetHand) {}
    *///?}
}