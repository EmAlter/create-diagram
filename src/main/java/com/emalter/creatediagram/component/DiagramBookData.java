package com.emalter.creatediagram.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?}

import java.util.List;

public record DiagramBookData(
        List<DiagramData> pages,
        int currentPage,
        boolean menuOpen,
        int revision,
        List<Integer> unreadPages
) {

    public static final int MAX_PAGES = 25;

    public DiagramBookData(List<DiagramData> pages, int currentPage) {
        this(pages, currentPage, true, 0, List.of());
    }

    public DiagramBookData(List<DiagramData> pages, int currentPage, boolean menuOpen, int revision) {
        this(pages, currentPage, menuOpen, revision, List.of());
    }

    public static final Codec<DiagramBookData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DiagramData.CODEC.listOf().fieldOf("pages").forGetter(DiagramBookData::pages),
            Codec.INT.optionalFieldOf("current_page", 0).forGetter(DiagramBookData::currentPage),
            Codec.BOOL.optionalFieldOf("menu_open", true).forGetter(DiagramBookData::menuOpen),
            Codec.INT.optionalFieldOf("revision", 0).forGetter(DiagramBookData::revision),
            Codec.INT.listOf().optionalFieldOf("unread_pages", List.of()).forGetter(DiagramBookData::unreadPages)
    ).apply(instance, DiagramBookData::new));

    //? if >=1.21 {
    public static final StreamCodec<RegistryFriendlyByteBuf, DiagramBookData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodecWithRegistries(DiagramData.CODEC).apply(ByteBufCodecs.list()), DiagramBookData::pages,
            ByteBufCodecs.VAR_INT, DiagramBookData::currentPage,
            ByteBufCodecs.BOOL, DiagramBookData::menuOpen,
            ByteBufCodecs.VAR_INT, DiagramBookData::revision,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), DiagramBookData::unreadPages,
            DiagramBookData::new
    );
    //?}

    public static DiagramBookData singleEmpty() {
        return new DiagramBookData(List.of(DiagramData.empty()), 0, true, 0, List.of());
    }

    public int safeCurrentPage() {
        if (pages == null || pages.isEmpty()) return 0;
        return Math.max(0, Math.min(currentPage, pages.size() - 1));
    }

    public List<Integer> safeUnreadPages() {
        return unreadPages == null ? List.of() : unreadPages;
    }
}