package com.george.progreso;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import io.netty.buffer.ByteBuf;

/** Paquetes entre cliente y servidor. */
public final class Red {
    public record Pedir() implements CustomPacketPayload {
        public static final Type<Pedir> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("progreso", "pedir"));
        public static final StreamCodec<ByteBuf, Pedir> CODEC = StreamCodec.unit(new Pedir());
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Datos(CompoundTag tag) implements CustomPacketPayload {
        public static final Type<Datos> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("progreso", "datos"));
        public static final StreamCodec<ByteBuf, Datos> CODEC =
                StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Datos::tag, Datos::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    private Red() {}
}
