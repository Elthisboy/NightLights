package com.elthisboy.nightlights;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Constantes compartidas por los dos loaders.
 * El entrypoint de cada loader vive en su propio modulo:
 * {@code fabric/.../NightLightsFabric} y {@code neoforge/.../NightLightsNeoForge}.
 */
public final class NightLights {
    public static final String MOD_ID = "nightlights";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private NightLights() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
