package com.emalter.creatediagram.component;

import com.emalter.creatediagram.client.diagram.canvas.CanvasModel;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?}

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record DiagramData(
        List<DiagramNode> nodes,
        List<DiagramEdge> edges,
        List<CanvasModel.DiagramStroke> strokes,
        double offsetX,
        double offsetY,
        float zoom,
        Optional<String> updatedBy
) {

    public DiagramData(
            List<DiagramNode> nodes,
            List<DiagramEdge> edges,
            List<CanvasModel.DiagramStroke> strokes,
            double offsetX,
            double offsetY,
            float zoom
    ) {
        this(nodes, edges, strokes, offsetX, offsetY, zoom, Optional.empty());
    }

    public static DiagramData empty() {
        return new DiagramData(List.of(), List.of(), List.of(), 0.0, 0.0, 1.0f, Optional.empty());
    }

    public DiagramData withUpdatedBy(String senderName) {
        return new DiagramData(
                this.nodes,
                this.edges,
                this.strokes,
                this.offsetX,
                this.offsetY,
                this.zoom,
                Optional.ofNullable(senderName)
        );
    }

    private static final Codec<int[]> POINT_CODEC = Codec.INT.listOf().comapFlatMap(
            list -> list.size() == 2
                    ? DataResult.success(new int[]{list.get(0), list.get(1)})
                    : DataResult.error(() -> "Expected 2 coordinates, got " + list.size()),
            array -> List.of(array[0], array[1])
    );

    private static final Codec<CanvasModel.DiagramStroke> STROKE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(stroke -> stroke.id() != null ? stroke.id() : UUID.randomUUID()),
            Codec.INT.fieldOf("color").forGetter(CanvasModel.DiagramStroke::color),
            POINT_CODEC.listOf().fieldOf("points").forGetter(CanvasModel.DiagramStroke::points)
    ).apply(instance, CanvasModel.DiagramStroke::new));

    public static final Codec<DiagramData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DiagramNode.CODEC.listOf().fieldOf("nodes").forGetter(DiagramData::nodes),
            DiagramEdge.CODEC.listOf().fieldOf("edges").forGetter(DiagramData::edges),
            STROKE_CODEC.listOf().fieldOf("strokes").forGetter(DiagramData::strokes),
            Codec.DOUBLE.optionalFieldOf("offsetX").forGetter(d -> Optional.of(d.offsetX())),
            Codec.DOUBLE.optionalFieldOf("offsetY").forGetter(d -> Optional.of(d.offsetY())),
            Codec.FLOAT.optionalFieldOf("zoom").forGetter(d -> Optional.of(d.zoom())),
            Codec.STRING.optionalFieldOf("updatedBy").forGetter(DiagramData::updatedBy)
    ).apply(instance, (nodes, edges, strokes, offXOpt, offYOpt, zoomOpt, updatedByOpt) ->
            new DiagramData(
                    nodes,
                    edges,
                    strokes,
                    offXOpt.orElse(0.0),
                    offYOpt.orElse(0.0),
                    zoomOpt.orElse(1.0f),
                    updatedByOpt
            )
    ));

    //? if >=1.21 {
    public static final StreamCodec<RegistryFriendlyByteBuf, DiagramData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
    //?}
}