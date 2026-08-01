package com.elthisboy.nightlights.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.Consumer;

/**
 * Puente entre el codigo compartido y las partes que solo existen en el cliente.
 *
 * Ninguna firma de aca menciona una clase de cliente, y los campos solo los
 * completa el inicializador de cliente de cada loader. En un servidor dedicado
 * quedan en su valor por defecto y no se carga nada de render.
 */
public final class ClientHooks {

    private ClientHooks() {}

    /** Abre la pantalla de configuracion del Wall Switch en esa posicion. */
    public static Consumer<BlockPos> openWallSwitchScreen = pos -> {};

    /** Manda un paquete al servidor. Lo completa cada loader con su API de red. */
    public static Consumer<CustomPacketPayload> sendToServer = payload -> {};
}
