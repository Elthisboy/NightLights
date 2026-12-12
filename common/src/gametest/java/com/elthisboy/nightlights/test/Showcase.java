package com.elthisboy.nightlights.test;

import com.elthisboy.nightlights.NightLights;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;

/**
 * Galeria para CurseForge (solo desarrollo, -Pshowcase): arma escenas de noche en
 * el mundo plano de la prueba y saca una captura por escena, sin interfaz. Con
 * -Pshowcase el build de Fabric carga Iris + Sodium y el shader del estudio.
 */
final class Showcase {

    /** Una toma: comandos que arman la escena, y desde donde mira la camara. */
    record Shot(String name, List<String> build, double x, double y, double z, float yaw, float pitch) {}

    private static final int FIRST_WAIT = 600; // el shader compila y los chunks cargan
    private static final int WAIT = 160;
    private static final List<Shot> SHOTS = shots();
    private static int index = -1;
    private static int next = 80;
    private static int buildAt = -1;

    private Showcase() {}

    static boolean enabled() {
        return Boolean.getBoolean("nightlights.showcase");
    }

    /** Llamado cada tick con el mundo cargado; true cuando termino. */
    static boolean tick(Minecraft mc, MinecraftServer server, int ticks) {
        if (ticks == 40) {
            mc.options.hideGui = true;
            server.execute(() -> {
                run(server, "gamerule doDaylightCycle false");
                run(server, "gamerule doWeatherCycle false");
                run(server, "gamerule doMobSpawning false");
                run(server, "weather clear");
                run(server, "time set 18000");
            });
        }
        if (ticks == buildAt && index >= 0 && index < SHOTS.size()) {
            // la escena se arma con la camara ya ahi: sus chunks estan cargados
            Shot s = SHOTS.get(index);
            server.execute(() -> {
                s.build().forEach(c -> run(server, c));
                run(server, tp(s));
            });
            mc.player.setYRot(s.yaw());
            mc.player.setXRot(s.pitch());
        }
        if (ticks < next) return false;
        if (index >= 0) {
            Shot done = SHOTS.get(index);
            Screenshot.grab(mc.gameDirectory, "nightlights_showcase_" + done.name() + ".png",
                    mc.getMainRenderTarget(), msg -> {});
            NightLights.LOGGER.info("[nightlights-test] showcase shot {}", done.name());
        }
        index++;
        if (index >= SHOTS.size()) return true;
        Shot s = SHOTS.get(index);
        mc.player.getAbilities().flying = true; // no cae mientras la escena se arma
        server.execute(() -> run(server, tp(s)));
        mc.player.setYRot(s.yaw());
        mc.player.setXRot(s.pitch());
        buildAt = ticks + 20;
        next = ticks + (index == 0 ? FIRST_WAIT : WAIT);
        return false;
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private static String tp(Shot s) {
        return String.format(java.util.Locale.ROOT, "tp @p %.2f %.2f %.2f %.1f %.1f",
                s.x(), s.y(), s.z(), s.yaw(), s.pitch());
    }

    private static String light(String id, String facing, String color) {
        return "nightlights:" + id + "[activated=true,facing=" + facing + (color == null ? "" : ",color=" + color) + "]";
    }

    private static String set(int x, int y, int z, String state) {
        return "setblock " + x + " " + y + " " + z + " " + state;
    }

    private static List<Shot> shots() {
        List<Shot> out = new ArrayList<>();
        int g = 100; // suelo de las escenas (el mundo plano esta mas abajo)

        // 1. Living moderno: techo con luces teñidas, tiras LED y un foco
        List<String> a = new ArrayList<>();
        int ax = 0, az = 0;
        a.add("fill " + (ax - 1) + " " + (g - 1) + " " + (az - 1) + " " + (ax + 13) + " " + (g + 5) + " " + (az + 11) + " minecraft:light_gray_concrete");
        a.add("fill " + ax + " " + g + " " + az + " " + (ax + 12) + " " + (g + 4) + " " + (az + 10) + " minecraft:air");
        a.add("fill " + ax + " " + (g - 1) + " " + az + " " + (ax + 12) + " " + (g - 1) + " " + (az + 10) + " minecraft:oak_planks");
        a.add("fill " + (ax + 3) + " " + (g + 1) + " " + (az + 11) + " " + (ax + 9) + " " + (g + 3) + " " + (az + 11) + " minecraft:glass_pane");
        a.add("fill " + (ax + 4) + " " + g + " " + (az + 4) + " " + (ax + 8) + " " + g + " " + (az + 6) + " minecraft:white_carpet");
        a.add("fill " + (ax + 4) + " " + g + " " + (az + 9) + " " + (ax + 8) + " " + g + " " + (az + 9) + " minecraft:quartz_stairs[facing=south]");
        a.add(set(ax + 6, g, az + 6, "minecraft:white_carpet"));
        a.add(set(ax + 1, g, az + 9, "minecraft:bookshelf"));
        a.add(set(ax + 11, g, az + 9, "minecraft:bookshelf"));
        a.add(set(ax + 2, g, az + 2, "minecraft:potted_azalea_bush"));
        String[] ceil = {"light_blue", "white", "magenta", "white", "light_blue"};
        for (int i = 0; i < ceil.length; i++) {
            a.add(set(ax + 2 + i * 2, g + 4, az + 5, light("modern_light_" + (i % 2 == 0 ? 0 : 13), "down", ceil[i])));
        }
        for (int x = 1; x <= 11; x += 2) a.add(set(ax + x, g, az + 10, light("modern_light_11", "up", "cyan")));
        a.add(set(ax + 1, g + 4, az + 1, light("modern_light_12", "down", "orange")));
        a.add(set(ax + 11, g + 4, az + 1, light("modern_light_12", "down", "orange")));
        out.add(new Shot("modern_room", a, ax + 6.5, g + 1.4, az + 0.6, 0f, -12f));

        // 2. Salon medieval: piedra, vigas y las luces medievales
        List<String> m = new ArrayList<>();
        int mx = 40, mz = 0;
        m.add("fill " + (mx - 1) + " " + (g - 1) + " " + (mz - 1) + " " + (mx + 13) + " " + (g + 6) + " " + (mz + 11) + " minecraft:stone_bricks");
        m.add("fill " + mx + " " + g + " " + mz + " " + (mx + 12) + " " + (g + 5) + " " + (mz + 10) + " minecraft:air");
        m.add("fill " + mx + " " + (g - 1) + " " + mz + " " + (mx + 12) + " " + (g - 1) + " " + (mz + 10) + " minecraft:spruce_planks");
        m.add("fill " + mx + " " + (g + 5) + " " + (mz + 3) + " " + (mx + 12) + " " + (g + 5) + " " + (mz + 3) + " minecraft:dark_oak_log[axis=x]");
        m.add("fill " + mx + " " + (g + 5) + " " + (mz + 7) + " " + (mx + 12) + " " + (g + 5) + " " + (mz + 7) + " minecraft:dark_oak_log[axis=x]");
        m.add("fill " + (mx + 3) + " " + g + " " + (mz + 5) + " " + (mx + 9) + " " + g + " " + (mz + 5) + " minecraft:spruce_slab[type=top]");
        m.add(set(mx + 6, g, mz + 10, "minecraft:chest[facing=north]"));
        m.add(set(mx + 1, g, mz + 10, "minecraft:barrel[facing=up]"));
        m.add(set(mx + 11, g, mz + 10, "minecraft:barrel[facing=up]"));
        for (int i = 0; i < 7; i++) m.add(set(mx + 3 + i, g + 1, mz + 5, light("medieval_light_" + (i + 1), "up", null)));
        m.add(set(mx + 3, g + 4, mz + 3, light("medieval_light_8", "down", null)));
        m.add(set(mx + 9, g + 4, mz + 3, light("medieval_light_9", "down", null)));
        m.add(set(mx + 3, g + 4, mz + 7, light("medieval_light_10", "down", null)));
        m.add(set(mx + 9, g + 4, mz + 7, light("medieval_light_4", "down", null)));
        m.add(set(mx + 1, g + 1, mz + 10, light("medieval_light_11", "up", null)));
        m.add(set(mx + 11, g + 1, mz + 10, light("medieval_light_12", "up", null)));
        out.add(new Shot("medieval_hall", m, mx + 6.5, g + 2.0, mz + 0.6, 0f, 4f));

        // 3. Un aro de cada color sobre piedra negra, al aire libre
        List<String> r = new ArrayList<>();
        int rx = 80, rz = 0;
        r.add("fill " + (rx - 2) + " " + (g - 1) + " " + (rz - 2) + " " + (rx + 18) + " " + (g - 1) + " " + (rz + 6) + " minecraft:polished_blackstone");
        String[] colors = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
                "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
        for (int i = 0; i < colors.length; i++) {
            r.add(set(rx + (i % 8) * 2, g, rz + (i / 8) * 2, light("modern_light_13", "up", colors[i])));
        }
        out.add(new Shot("dye_colors", r, rx + 7.5, g + 5.0, rz - 4.0, 0f, 42f));

        // 4. Rincon de lectura con lamparas de madera y la luz regulable
        List<String> w = new ArrayList<>();
        int wx = 120, wz = 0;
        w.add("fill " + (wx - 1) + " " + (g - 1) + " " + (wz - 1) + " " + (wx + 9) + " " + (g + 4) + " " + (wz + 8) + " minecraft:spruce_planks");
        w.add("fill " + wx + " " + g + " " + wz + " " + (wx + 8) + " " + (g + 3) + " " + (wz + 7) + " minecraft:air");
        w.add("fill " + wx + " " + g + " " + (wz + 7) + " " + (wx + 8) + " " + (g + 2) + " " + (wz + 7) + " minecraft:bookshelf");
        w.add("fill " + (wx + 2) + " " + g + " " + (wz + 5) + " " + (wx + 6) + " " + g + " " + (wz + 5) + " minecraft:oak_slab[type=top]");
        w.add(set(wx + 4, g, wz + 3, "minecraft:red_carpet"));
        w.add(set(wx + 2, g + 1, wz + 5, light("wooden_lamp_red", "up", null)));
        w.add(set(wx + 4, g + 1, wz + 5, light("wooden_lamp_green", "up", null)));
        w.add(set(wx + 6, g + 1, wz + 5, light("wooden_lamp_blue", "up", null)));
        w.add(set(wx + 4, g + 3, wz + 3, "nightlights:dimmable_light[facing=down,light_level=2]"));
        w.add(set(wx + 1, g + 1, wz + 6, "nightlights:wall_switch[facing=north,activated=true]"));
        out.add(new Shot("reading_nook", w, wx + 4.5, g + 1.4, wz + 1.5, 0f, 12f));

        // 5. Las luces nuevas de la 1.5.0 en una pared oscura
        List<String> n = new ArrayList<>();
        int nx = 160, nz = 0;
        n.add("fill " + (nx - 1) + " " + (g - 1) + " " + (nz - 1) + " " + (nx + 11) + " " + (g - 1) + " " + (nz + 4) + " minecraft:polished_deepslate");
        n.add("fill " + (nx - 1) + " " + g + " " + (nz + 4) + " " + (nx + 11) + " " + (g + 4) + " " + (nz + 4) + " minecraft:deepslate_tiles");
        String[][] fresh = {{"modern_light_11", "red"}, {"modern_light_11", "lime"}, {"modern_light_12", "white"},
                {"modern_light_13", "purple"}, {"modern_light_12_dark", null}, {"modern_light_13_dark", null}};
        for (int i = 0; i < fresh.length; i++) {
            n.add(set(nx + i * 2, g + 2, nz + 3, light(fresh[i][0], "north", fresh[i][1])));
            n.add(set(nx + i * 2, g, nz + 2, light(fresh[i][0], "up", fresh[i][1])));
        }
        out.add(new Shot("new_lights", n, nx + 5.5, g + 1.8, nz - 2.0, 0f, 12f));

        // 6. Sala cerrada y oscura: un aro de cada color en la pared del fondo, para
        //    ver si el shader tiñe la luz que cae sobre las paredes y el piso
        List<String> k = new ArrayList<>();
        int kx = 200, kz = 0;
        k.add("fill " + (kx - 1) + " " + (g - 1) + " " + (kz - 1) + " " + (kx + 27) + " " + (g + 5) + " " + (kz + 21) + " minecraft:smooth_stone");
        k.add("fill " + kx + " " + g + " " + kz + " " + (kx + 26) + " " + (g + 4) + " " + (kz + 20) + " minecraft:air");
        String[] tints = {"white", "red", "orange", "yellow", "lime", "cyan", "blue", "purple", "pink"};
        for (int i = 0; i < tints.length; i++) {
            k.add(set(kx + 1 + i * 3, g + 2, kz + 20, light("modern_light_13", "north", tints[i])));
        }
        out.add(new Shot("shader_colors", k, kx + 13.5, g + 2.5, kz + 0.3, 0f, 6f));

        // 7. Habitacion blanca y oscura con luces de colores (para shaders con luz de colores)
        List<String> c = new ArrayList<>();
        int cx = 240, cz = 0;
        c.add("fill " + (cx - 1) + " " + (g - 1) + " " + (cz - 1) + " " + (cx + 13) + " " + (g + 5) + " " + (cz + 13) + " minecraft:white_concrete");
        c.add("fill " + cx + " " + (g - 1) + " " + cz + " " + (cx + 12) + " " + (g - 1) + " " + (cz + 12) + " minecraft:polished_diorite");
        c.add("fill " + cx + " " + g + " " + cz + " " + (cx + 12) + " " + (g + 4) + " " + (cz + 12) + " minecraft:air");
        String[] room = {"red", "orange", "yellow", "lime", "cyan", "light_blue", "blue", "purple", "magenta", "pink"};
        // aros en el techo, en dos filas
        for (int i = 0; i < 5; i++) {
            c.add(set(cx + 2 + i * 2, g + 4, cz + 4, light("modern_light_13", "down", room[i])));
            c.add(set(cx + 2 + i * 2, g + 4, cz + 9, light("modern_light_13", "down", room[5 + i])));
        }
        // tiras LED en el zocalo de la pared del fondo y focos en el piso
        for (int i = 0; i < 12; i++) {
            c.add(set(cx + i, g, cz + 12, light("modern_light_11", "north", room[i % room.length])));
        }
        c.add(set(cx + 3, g, cz + 7, light("modern_light_12", "up", "cyan")));
        c.add(set(cx + 9, g, cz + 7, light("modern_light_12", "up", "magenta")));
        out.add(new Shot("color_room", c, cx + 0.6, g + 2.6, cz + 0.6, -45f, 14f));

        // -Dnightlights.showcase.scenes=a,b deja solo esas escenas
        String only = System.getProperty("nightlights.showcase.scenes", "");
        if (!only.isBlank()) {
            List<String> keep = List.of(only.split(","));
            out.removeIf(s -> !keep.contains(s.name()));
        }
        return out;
    }
}
