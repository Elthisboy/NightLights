package com.elthisboy.nightlights.config;

import com.elthisboy.nightlights.NightLights;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Config del mod, en JSON plano.
 *
 * Fabric y NeoForge traen sistemas de config distintos e incompatibles, asi
 * que el mod usa el suyo: un JSON leido con el Gson que ya viene en vanilla.
 * Lo unico especifico de cada loader es de donde sale la carpeta de config,
 * que se pasa por {@link #load(Path)}.
 */
public final class NightLightsConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static NightLightsConfig instance = new NightLightsConfig();
    private static Path file;

    // ── Wall Switch ───────────────────────────────────────────────────────────

    /** Radio en bloques que alcanza un Wall Switch al encender o apagar. */
    public int wallSwitchRadius = 5;

    // ── Light Sensor ──────────────────────────────────────────────────────────

    /** Radio en bloques que alcanza un Light Sensor. */
    public int lightSensorRadius = 8;

    /** Cada cuantos ticks revisa el sensor si tiene que cambiar. 20 = 1 segundo. */
    public int lightSensorIntervalTicks = 40;

    /** Nivel de luz por debajo del cual el modo oscuridad enciende. */
    public int lightSensorDarkThreshold = 8;

    // ── Emergency Light ───────────────────────────────────────────────────────

    /** Radio en bloques donde la luz de emergencia busca mobs hostiles. */
    public int emergencyLightRadius = 16;

    // ── Control ───────────────────────────────────────────────────────────────

    /** Radio en bloques que alcanza el item Control. */
    public int controlRadius = 3;

    // ── Portable Lantern ──────────────────────────────────────────────────────

    /**
     * Fallback de luz de la linterna cuando LambDynamicLights no esta instalado.
     *
     * Coloca un bloque de luz invisible a los pies del jugador y lo mueve con el.
     * Funciona, pero escribe bloques en el mundo del cliente cada vez que el
     * jugador cambia de bloque, y cada escritura fuerza recalculo de iluminacion
     * y rebuild del chunk. Si notas tirones al caminar con la linterna en la
     * mano, apagalo: la linterna queda decorativa.
     *
     * Con LambDynamicLights instalado esto se ignora.
     */
    public boolean lanternBlockFallback = true;

    // ── Mensajes ──────────────────────────────────────────────────────────────

    /** Avisar por chat al entrar a un mundo si LambDynamicLights fue detectado. */
    public boolean showJoinMessage = false;

    /**
     * Mostrar un recuadro con el estado del bloque al apuntarlo.
     *
     * Se apaga solo si el jugador tiene Jade o The One Probe, que ya muestran
     * lo mismo por su cuenta.
     */
    public boolean showBlockInfo = true;

    /**
     * Opcional, para modpacks tecnicos: los interruptores necesitan energia
     * (FE en NeoForge, Team Reborn Energy en Fabric) para mantener sus luces
     * prendidas. Apagado por defecto: el mod funciona sin energia.
     */
    public boolean requireEnergy = false;

    /** FE por tick que gasta cada luz prendida por un interruptor. */
    public int energyPerLight = 1;

    /** Energia que guarda cada interruptor. */
    public int switchEnergyCapacity = 10000;

    // ── Carga ─────────────────────────────────────────────────────────────────

    public static NightLightsConfig get() {
        return instance;
    }

    /**
     * Lee la config de {@code <configDir>/nightlights.json}, creandola con los
     * valores por defecto si no existe. Si el archivo esta roto, avisa y sigue
     * con los valores por defecto en vez de tirar el arranque abajo.
     */
    public static void load(Path configDir) {
        file = configDir.resolve(NightLights.MOD_ID + ".json");
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    NightLightsConfig loaded = GSON.fromJson(reader, NightLightsConfig.class);
                    if (loaded != null) {
                        instance = loaded;
                    }
                }
            }
            instance.clamp();
            save(file);
        } catch (Exception e) {
            NightLights.LOGGER.error("[NightLights] No se pudo leer {}, se usan los valores por defecto",
                    file, e);
            instance = new NightLightsConfig();
        }
        ShaderPatch.export(configDir);
    }

    /** Evita que un valor absurdo en el JSON haga escanear medio mundo. */
    private void clamp() {
        wallSwitchRadius         = Math.clamp(wallSwitchRadius, 1, 32);
        lightSensorRadius        = Math.clamp(lightSensorRadius, 1, 32);
        lightSensorIntervalTicks = Math.clamp(lightSensorIntervalTicks, 5, 1200);
        lightSensorDarkThreshold = Math.clamp(lightSensorDarkThreshold, 0, 15);
        emergencyLightRadius     = Math.clamp(emergencyLightRadius, 1, 64);
        controlRadius            = Math.clamp(controlRadius, 1, 32);
        energyPerLight           = Math.clamp(energyPerLight, 1, 100);
        switchEnergyCapacity     = Math.clamp(switchEnergyCapacity, 1000, 1_000_000);
    }

    /** Guarda los valores actuales, por ejemplo al cerrar la pantalla de ajustes. */
    public static void save() {
        if (file == null) return;
        instance.clamp();
        try {
            save(file);
        } catch (IOException e) {
            NightLights.LOGGER.error("[NightLights] No se pudo guardar {}", file, e);
        }
    }

    private static void save(Path file) throws IOException {
        Files.createDirectories(file.getParent());
        try (Writer writer = Files.newBufferedWriter(file)) {
            GSON.toJson(instance, writer);
        }
    }
}
