package com.elthisboy.nightlights.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.function.BiConsumer;

/**
 * Utilidades para recorrer los Wall Switch de los chunks cargados.
 *
 * Recorrer block entities es barato: cada chunk guarda su mapa, asi que no hay
 * que mirar bloques. Por eso tanto el interruptor maestro como el Control
 * pasan por aca en vez de barrer posiciones.
 */
public final class SwitchNetwork {

    private SwitchNetwork() {}

    /** Cuantos chunks alrededor se consideran. Se acota a lo que el servidor tiene cargado. */
    public static int defaultChunkRadius(ServerLevel level) {
        return level.getServer().getPlayerList().getViewDistance();
    }

    /** Corre la accion sobre cada Wall Switch de los chunks cargados alrededor. */
    public static void forEachSwitch(ServerLevel level, BlockPos center, int chunkRadius,
                                     BiConsumer<BlockPos, WallSwitchBlockEntity> action) {
        ChunkPos origin = ChunkPos.containing(center);
        for (int cx = origin.x() - chunkRadius; cx <= origin.x() + chunkRadius; cx++) {
            for (int cz = origin.z() - chunkRadius; cz <= origin.z() + chunkRadius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                // Copia: la accion puede modificar el mundo
                for (var entry : java.util.List.copyOf(chunk.getBlockEntities().entrySet())) {
                    if (entry.getValue() instanceof WallSwitchBlockEntity be) {
                        action.accept(entry.getKey(), be);
                    }
                }
            }
        }
    }

    /**
     * Igual pero sirve tambien del lado del cliente, para lo que se dibuja al
     * apuntar un bloque. Usa hasChunk asi que nunca fuerza a cargar uno.
     */
    public static void forEachSwitchNearby(net.minecraft.world.level.Level level, BlockPos center, int chunkRadius,
                                           BiConsumer<BlockPos, WallSwitchBlockEntity> action) {
        ChunkPos origin = ChunkPos.containing(center);
        for (int cx = origin.x() - chunkRadius; cx <= origin.x() + chunkRadius; cx++) {
            for (int cz = origin.z() - chunkRadius; cz <= origin.z() + chunkRadius; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = level.getChunk(cx, cz);
                for (var entry : java.util.List.copyOf(chunk.getBlockEntities().entrySet())) {
                    if (entry.getValue() instanceof WallSwitchBlockEntity be) {
                        action.accept(entry.getKey(), be);
                    }
                }
            }
        }
    }

    /** Cuantos switches cercanos tienen cableada esa luz. */
    public static int wiredToCount(net.minecraft.world.level.Level level, BlockPos light) {
        int[] count = {0};
        forEachSwitchNearby(level, light, 4, (pos, be) -> {
            if (be.isLinked(light)) count[0]++;
        });
        return count[0];
    }

    /**
     * Que luces ya tiene cableadas algun switch, y en que canales estan esos
     * switches.
     *
     * Sirve para que un switch que trabaja por radio no se robe luces que ya
     * pertenecen al circuito de otro: solo puede accionarlas si comparte canal
     * con el switch que las cableo.
     */
    public static java.util.Map<BlockPos, java.util.Set<Integer>> claimedLights(
            ServerLevel level, BlockPos center, int chunkRadius) {

        java.util.Map<BlockPos, java.util.Set<Integer>> claimed = new java.util.HashMap<>();
        forEachSwitch(level, center, chunkRadius, (pos, be) -> {
            if (!be.hasLinks()) return;
            var state = level.getBlockState(pos);
            if (!state.hasProperty(com.elthisboy.nightlights.blocks.custom.WallSwitch.CHANNEL)) return;
            int channel = state.getValue(com.elthisboy.nightlights.blocks.custom.WallSwitch.CHANNEL);
            for (BlockPos light : be.linkedLights()) {
                claimed.computeIfAbsent(light, k -> new java.util.HashSet<>()).add(channel);
            }
        });
        return claimed;
    }

    /**
     * Corre la accion sobre cada luz vinculada a algun switch de los chunks
     * cargados. Una luz vinculada a dos switches se visita una sola vez.
     */
    public static void forEachLinkedLight(ServerLevel level, BlockPos center, int chunkRadius,
                                          java.util.function.Consumer<BlockPos> action) {
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        forEachSwitch(level, center, chunkRadius, (pos, be) -> {
            for (BlockPos light : be.linkedLights()) {
                if (seen.add(light)) {
                    action.accept(light);
                }
            }
        });
    }
}
