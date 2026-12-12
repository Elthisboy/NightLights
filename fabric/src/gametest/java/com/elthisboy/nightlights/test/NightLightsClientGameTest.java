package com.elthisboy.nightlights.test;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Prueba en el juego de la etapa "test" del pipeline mod_update del estudio.
 *
 * Crea un mundo, coloca todas las luces encendidas (las teñibles en colores
 * distintos) de noche, saca capturas y revisa lo que se puede revisar en
 * codigo: recetas cargadas, tinte por receta, cableado del switch. Escribe
 * los resultados en nightlights_gametest.txt dentro del directorio de la
 * corrida y falla si alguna comprobacion falla.
 */
public class NightLightsClientGameTest implements FabricClientGameTest {

    private static final int ROW = 12;
    private final List<String> results = new ArrayList<>();
    private int failures = 0;

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
            ctx.waitTicks(40); // waitForChunksRender cambia de lugar entre versiones del gametest API
            sp.getServer().runCommand("time set midnight");
            sp.getServer().runCommand("gamerule advance_time false");
            sp.getServer().runCommand("gamerule doDaylightCycle false");
            sp.getServer().runCommand("weather clear");
            sp.getServer().runCommand("fill -3 99 -3 26 99 22 minecraft:smooth_stone");
            sp.getServer().runCommand("gamemode creative @a");
            sp.getServer().runCommand("fill 10 115 -5 13 115 -3 minecraft:barrier");

            int placed = sp.getServer().computeOnServer(this::placeAllLights);
            check("placed every light block", placed >= 40, placed + " blocks");
            sp.getServer().runOnServer(this::serverChecks);

            sp.getServer().runCommand("tp @p 11.5 116 -4 0 55");
            giveDyedItems(sp);
            ctx.waitTicks(20);
            // La rotacion del tp no siempre llega al cliente a tiempo: se fija tambien ahi
            ctx.runOnClient(mc -> {
                mc.player.setYRot(0);
                mc.player.setXRot(55);
            });
            ctx.waitTicks(140); // que se vayan los avisos de logros y recetas
            ctx.waitTicks(40); // waitForChunksRender cambia de lugar entre versiones del gametest API
            ctx.takeScreenshot("nightlights_night");

            sp.getServer().runCommand("time set noon");
            ctx.waitTicks(20);
            ctx.takeScreenshot("nightlights_day");
        }
        writeResults();
        if (failures > 0) {
            throw new AssertionError(failures + " Night Lights check(s) failed, see nightlights_gametest.txt");
        }
    }

    /** Todas las luces del mod en una grilla, encendidas; las teñibles, cada una de un color. */
    private int placeAllLights(MinecraftServer server) {
        ServerLevel level = server.overworld();
        int i = 0;
        DyeColor[] colors = DyeColor.values();
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(NightLights.MOD_ID) || id.getPath().equals("light_source")) continue;
            BlockState state = block.defaultBlockState();
            state = with(state, "activated", true);
            state = withColor(state, colors[i % colors.length]);
            BlockPos pos = new BlockPos((i % ROW) * 2, 100, (i / ROW) * 2);
            level.setBlock(pos, state, 3);
            level.setBlock(pos.offset(0, 0, 14), with(state, "activated", false), 3); // copia apagada
            i++;
        }
        return i;
    }

    private void serverChecks(MinecraftServer server) {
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

        // Tinte por receta: luz + tinte rojo da la misma luz en rojo
        Block light = BuiltInRegistries.BLOCK.getValue(NightLights.id("modern_light_0"));
        ItemStack lightStack = new ItemStack(light);
        ItemStack red = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("red_dye")));
        CraftingInput input = CraftingInput.of(2, 1, List.of(lightStack, red));
        boolean matches = LightDyeRecipe.INSTANCE.matches(input, level);
        ItemStack result = LightDyeRecipe.INSTANCE.assemble(input, level.registryAccess());
        var props = result.get(DataComponents.BLOCK_STATE);
        check("dye recipe colours the item", matches && props != null
                && props.toString().contains("red"), String.valueOf(props));

        // Switch cableado: encender el switch prende la luz enlazada
        BlockPos switchPos = new BlockPos(0, 100, 10);
        BlockPos lightPos = new BlockPos(2, 100, 10);
        Block wallSwitch = BuiltInRegistries.BLOCK.getValue(NightLights.id("wall_switch"));
        level.setBlock(switchPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); // sin enlaces viejos
        level.setBlock(lightPos, light.defaultBlockState(), 3);
        level.setBlock(switchPos, wallSwitch.defaultBlockState(), 3);
        if (level.getBlockEntity(switchPos) instanceof WallSwitchBlockEntity be) {
            be.toggleLink(lightPos);
            check("switch keeps its link", be.isLinked(lightPos), be.linkedLights().toString());
        } else {
            check("switch has its block entity", false, "no block entity");
        }
        check("lights give light", level.getBlockState(new BlockPos(0, 100, 0)).getLightEmission() > 0,
                level.getBlockState(new BlockPos(0, 100, 0)).toString());
        CompatChecks.run(level, this::check);
    }

    private static void giveDyedItems(TestSingleplayerContext sp) {
        for (String color : List.of("red", "lime", "light_blue", "magenta")) {
            sp.getServer().runCommand("give @p nightlights:modern_light_0[block_state={color:\"" + color + "\"}]");
        }
        sp.getServer().runCommand("give @p nightlights:smart_wall_switch");
        sp.getServer().runCommand("give @p nightlights:medieval_light_1");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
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

    private void check(String name, boolean ok, String detail) {
        if (!ok) failures++;
        results.add((ok ? "PASS " : "FAIL ") + name + " (" + detail + ")");
        NightLights.LOGGER.info("[nightlights-test] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
    }

    private void writeResults() {
        try {
            Files.write(Path.of("nightlights_gametest.txt"), results);
        } catch (java.io.IOException e) {
            NightLights.LOGGER.error("could not write test results", e);
        }
    }
}
