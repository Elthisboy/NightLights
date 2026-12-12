package com.elthisboy.nightlights.config;

import com.elthisboy.nightlights.NightLights;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Deja el parche de shaders (luz de colores) en {@code config/nightlights/} para
 * que el jugador lo encuentre sin bajar nada. Se reescribe solo si cambio.
 */
public final class ShaderPatch {
    private static final String[] FILES = {"complementary-block.properties", "README.md"};

    private ShaderPatch() {
    }

    public static void export(Path configDir) {
        Path dir = configDir.resolve(NightLights.MOD_ID);
        for (String name : FILES) {
            try (InputStream in = ShaderPatch.class.getResourceAsStream(
                    "/assets/" + NightLights.MOD_ID + "/shaders/" + name)) {
                if (in == null) {
                    continue;
                }
                byte[] data = in.readAllBytes();
                Path out = dir.resolve(name);
                if (Files.exists(out) && Arrays.equals(Files.readAllBytes(out), data)) {
                    continue;
                }
                Files.createDirectories(dir);
                Files.write(out, data);
            } catch (Exception e) {
                NightLights.LOGGER.warn("[NightLights] No se pudo copiar el parche de shaders {}", name, e);
            }
        }
    }
}
