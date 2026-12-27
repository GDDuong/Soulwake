package org.gdduong.soulwake;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RitualScene(BlockPos altar, int duration, boolean rebirth) implements CustomPacketPayload {
    public static final Type<RitualScene> TYPE = CustomPacketPayload.createType("soulwake:ritual_scene");
    public static final StreamCodec<RegistryFriendlyByteBuf, RitualScene> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RitualScene::altar, ByteBufCodecs.VAR_INT, RitualScene::duration,
            ByteBufCodecs.BOOL, RitualScene::rebirth, RitualScene::new);

    @Override
    public Type<RitualScene> type() {
        return TYPE;
    }
}
