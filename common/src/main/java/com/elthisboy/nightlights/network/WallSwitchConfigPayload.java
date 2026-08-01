package com.elthisboy.nightlights.network;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.RedstoneMode;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lo que la pantalla del Wall Switch le manda al servidor cuando cambias algo.
 *
 * Va un solo paquete con toda la configuracion en vez de uno por control: es
 * mas simple y evita que queden estados a medio aplicar.
 *
 * {@link CustomPacketPayload} es de vanilla desde 1.20.5, asi que este record
 * se comparte entre los dos loaders; lo unico que cambia es el registro.
 */
public record WallSwitchConfigPayload(BlockPos pos, int channel, int radius,
                                      int redstoneMode, int sequenceDelay, boolean clearLinks)
        implements CustomPacketPayload {

    public static final Type<WallSwitchConfigPayload> TYPE =
            new Type<>(NightLights.id("wall_switch_config"));

    public static final StreamCodec<FriendlyByteBuf, WallSwitchConfigPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,  WallSwitchConfigPayload::pos,
                    ByteBufCodecs.VAR_INT,  WallSwitchConfigPayload::channel,
                    ByteBufCodecs.VAR_INT,  WallSwitchConfigPayload::radius,
                    ByteBufCodecs.VAR_INT,  WallSwitchConfigPayload::redstoneMode,
                    ByteBufCodecs.VAR_INT,  WallSwitchConfigPayload::sequenceDelay,
                    ByteBufCodecs.BOOL,     WallSwitchConfigPayload::clearLinks,
                    WallSwitchConfigPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Aplica la configuracion. Corre en el hilo del servidor.
     *
     * Valida todo de nuevo: un paquete llega de un cliente, asi que no se
     * confia ni en la posicion, ni en que ahi haya un switch, ni en los rangos.
     */
    public static void handle(ServerPlayer player, WallSwitchConfigPayload payload) {
        var level = player.serverLevel();
        BlockPos pos = payload.pos();

        // Solo chunks cargados y a distancia de alcance razonable
        if (!level.isLoaded(pos)) return;
        if (player.blockPosition().distSqr(pos) > 64 * 64) return;

        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof WallSwitch)) return;
        if (!(level.getBlockEntity(pos) instanceof WallSwitchBlockEntity be)) return;

        int channel = Math.clamp(payload.channel(), 0, 8);
        if (state.getValue(WallSwitch.CHANNEL) != channel) {
            level.setBlock(pos, state.setValue(WallSwitch.CHANNEL, channel), 3);
        }

        be.setRadius(payload.radius());

        RedstoneMode[] modes = RedstoneMode.values();
        be.setRedstoneMode(modes[Math.clamp(payload.redstoneMode(), 0, modes.length - 1)]);

        be.setSequenceDelay(payload.sequenceDelay());

        if (payload.clearLinks()) {
            be.clearLinks();
        }
    }
}
