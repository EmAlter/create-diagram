package com.emalter.creatediagram.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >=1.21 {
import io.netty.buffer.ByteBuf;
//?}
import net.minecraft.core.UUIDUtil;
//? if >=1.21 {
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?}

import java.util.UUID;

public record DiagramOwner(UUID uuid, String name) {

    public static final Codec<DiagramOwner> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.STRING_CODEC.fieldOf("uuid").forGetter(DiagramOwner::uuid),
            Codec.STRING.fieldOf("name").forGetter(DiagramOwner::name)
    ).apply(instance, DiagramOwner::new));

    //? if >=1.21 {
    public static final StreamCodec<ByteBuf, DiagramOwner> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, DiagramOwner::uuid,
            ByteBufCodecs.STRING_UTF8, DiagramOwner::name,
            DiagramOwner::new
    );
    //?}
}