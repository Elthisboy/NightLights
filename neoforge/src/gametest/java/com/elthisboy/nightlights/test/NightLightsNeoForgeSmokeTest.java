package com.elthisboy.nightlights.test;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Prueba en el juego para NeoForge (solo en desarrollo; NeoForge no tiene un
 * client gametest como Fabric). Se arranca con quick play en un mundo, coloca
 * todas las luces de noche, corre las mismas comprobaciones que el test de
 * Fabric, saca capturas y cierra el juego. Resultados en
 * nightlights_gametest.txt; las capturas en screenshots/.
 */
@Mod(value = "nightlights_test", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "nightlights_test", value = Dist.CLIENT)
public final class NightLightsNeoForgeSmokeTest {

    private static final int ROW = 12;
    private static final List<String> RESULTS = new CopyOnWriteArrayList<>();
    private static int ticks = -1;
    private static int failures = 0;
    private static int waiting = 0;

    public NightLightsNeoForgeSmokeTest() {}

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            // Diagnostico: que pantalla frena el quick play
            if (++waiting % 100 == 0) {
                var screen = com.elthisboy.nightlights.compat.Mc.screen(mc);
                String name = screen == null ? "none" : screen.getClass().getName() + " " + screen.getTitle().getString();
                NightLights.LOGGER.info("[nightlights-test] waiting for world, screen={}", name);
                // El mundo de prueba viene de una version anterior: acepta el aviso de actualizacion
                if (screen != null && (name.contains("BackupConfirmScreen") || name.contains("Upgrad"))) {
                    acceptUpgrade(screen);
                    return;
                }
                // Error o aviso de carga de mods, o mas de 2 minutos sin mundo: falla y cierra
                if (name.contains("LoadingErrorScreen") || waiting >= 2400) {
                    check("game reaches the world", false, name);
                    finish(mc);
                }
            }
            return;
        }
        ticks++;
        MinecraftServer server = mc.getSingleplayerServer();
        switch (ticks) {
            case 60 -> server.execute(() -> {
                run(server, "time set midnight");
                run(server, "gamerule advance_time false");
                run(server, "weather clear");
                run(server, "fill -3 99 -3 26 99 22 minecraft:smooth_stone");
                run(server, "gamemode creative @a");
                run(server, "fill 10 115 -5 13 115 -3 minecraft:barrier");
                int placed = placeAllLights(server);
                check("placed every light block", placed >= 40, placed + " blocks");
                serverChecks(server);
                run(server, "tp @p 11.5 116 -4 0 55");
                for (String color : List.of("red", "lime", "light_blue", "magenta")) {
                    run(server, "give @p nightlights:modern_light_0[block_state={color:\"" + color + "\"}]");
                }
                run(server, "give @p nightlights:smart_wall_switch");
            });
            case 100 -> {
                mc.player.setYRot(0);
                mc.player.setXRot(55);
            }
            case 260 -> Screenshot.grab(mc.gameDirectory, "nightlights_neoforge_night.png",
                    com.elthisboy.nightlights.compat.Mc.mainRenderTarget(mc), 1, msg -> {});
            case 270 -> server.execute(() -> run(server, "time set noon"));
            case 320 -> Screenshot.grab(mc.gameDirectory, "nightlights_neoforge_day.png",
                    com.elthisboy.nightlights.compat.Mc.mainRenderTarget(mc), 1, msg -> {});
            case 340 -> {
                finish(mc);
            }
            default -> { }
        }
    }

    /** Pulsa el primer boton que no sea Cancelar (cargar / seguir). Por reflexion: onPress cambia de firma. */
    private static void acceptUpgrade(net.minecraft.client.gui.screens.Screen screen) {
        for (var child : screen.children()) {
            if (!(child instanceof net.minecraft.client.gui.components.AbstractButton button)) continue;
            String text = button.getMessage().getString().toLowerCase(java.util.Locale.ROOT);
            if (text.contains("cancel") || text.contains("back")) continue;
            for (var m : net.minecraft.client.gui.components.AbstractButton.class.getMethods()) {
                if (!m.getName().equals("onPress")) continue;
                try {
                    m.invoke(button, new Object[m.getParameterCount()]);
                    NightLights.LOGGER.info("[nightlights-test] pressed '{}' on {}", text, screen.getClass().getSimpleName());
                    return;
                } catch (ReflectiveOperationException e) {
                    NightLights.LOGGER.warn("[nightlights-test] could not press '{}'", text, e);
                }
            }
        }
    }

    private static void finish(Minecraft mc) {
        try {
            Files.write(Path.of("nightlights_gametest.txt"), RESULTS);
        } catch (java.io.IOException e) {
            NightLights.LOGGER.error("could not write test results", e);
        }
        NightLights.LOGGER.info("[nightlights-test] DONE {} failure(s)", failures);
        mc.stop();
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static int placeAllLights(MinecraftServer server) {
        ServerLevel level = server.overworld();
        int i = 0;
        DyeColor[] colors = DyeColor.values();
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(NightLights.MOD_ID) || id.getPath().equals("light_source")) continue;
            BlockState state = with(block.defaultBlockState(), "activated", true);
            state = withColor(state, colors[i % colors.length]);
            BlockPos pos = new BlockPos((i % ROW) * 2, 100, (i / ROW) * 2);
            level.setBlock(pos, state, 3);
            level.setBlock(pos.offset(0, 0, 14), with(state, "activated", false), 3); // copia apagada
            i++;
        }
        return i;
    }

    private static void serverChecks(MinecraftServer server) {
        ServerLevel level = server.overworld();
        long recipes = server.getRecipeManager().getRecipes().stream()
                .filter(r -> r.id().identifier().getNamespace().equals(NightLights.MOD_ID)).count();
        check("recipes loaded", recipes >= 40, recipes + " recipes");
        // Recetas de teñido comunes (visibles en JEI/EMI/REI): 15 colores por luz teñible
        long dyes = server.getRecipeManager().getRecipes().stream()
                .filter(r -> r.id().identifier().getNamespace().equals(NightLights.MOD_ID)
                        && r.id().identifier().getPath().startsWith("dye/")).count();
        check("dye recipes for viewers", dyes >= 200, dyes + " recipes");

        // Ninguna luz nace inundada: el estado por defecto es el que usan /setblock y las estructuras
        List<String> wet = new java.util.ArrayList<>();
        for (Block b : BuiltInRegistries.BLOCK) {
            Identifier bid = BuiltInRegistries.BLOCK.getKey(b);
            if (bid.getNamespace().equals(NightLights.MOD_ID) && !b.defaultBlockState().getFluidState().isEmpty()) {
                wet.add(bid.getPath());
            }
        }
        check("no light is waterlogged by default", wet.isEmpty(), wet.toString());

        Block light = BuiltInRegistries.BLOCK.getValue(NightLights.id("modern_light_0"));
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(light), new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("red_dye")))));
        var props = LightDyeRecipe.INSTANCE.assemble(input).get(DataComponents.BLOCK_STATE);
        check("dye recipe colours the item", LightDyeRecipe.INSTANCE.matches(input, level)
                && props != null && props.toString().contains("red"), String.valueOf(props));

        BlockPos switchPos = new BlockPos(0, 100, 10);
        BlockPos lightPos = new BlockPos(2, 100, 10);
        level.setBlock(switchPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); // sin enlaces viejos
        level.setBlock(lightPos, light.defaultBlockState(), 3);
        level.setBlock(switchPos, BuiltInRegistries.BLOCK.getValue(NightLights.id("wall_switch")).defaultBlockState(), 3);
        if (level.getBlockEntity(switchPos) instanceof WallSwitchBlockEntity be) {
            be.toggleLink(lightPos);
            check("switch keeps its link", be.isLinked(lightPos), be.linkedLights().toString());
        } else {
            check("switch has its block entity", false, "no block entity");
        }
        BlockState first = level.getBlockState(new BlockPos(0, 100, 0));
        check("lights give light", first.getLightEmission() > 0, first.toString());
        CompatChecks.run(server.overworld(), NightLightsNeoForgeSmokeTest::check);
    }

    private static BlockState with(BlockState state, String name, boolean value) {
        for (Property<?> p : state.getProperties()) {
            if (p.getName().equals(name) && p instanceof BooleanProperty bp) return state.setValue(bp, value);
        }
        return state;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState withColor(BlockState state, DyeColor color) {
        for (Property<?> p : state.getProperties()) {
            if (p.getName().equals("color") && p instanceof EnumProperty ep && ep.getPossibleValues().contains(color)) {
                return state.setValue(ep, color);
            }
        }
        return state;
    }

    private static void check(String name, boolean ok, String detail) {
        if (!ok) failures++;
        RESULTS.add((ok ? "PASS " : "FAIL ") + name + " (" + detail + ")");
        NightLights.LOGGER.info("[nightlights-test] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
    }
}
