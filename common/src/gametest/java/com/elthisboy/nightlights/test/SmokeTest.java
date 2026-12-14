package com.elthisboy.nightlights.test;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.recipe.LightDyeRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Prueba en el juego para 1.21.1, la misma en Fabric y NeoForge (solo desarrollo;
 * cada loader la llama en cada tick del cliente). Crea un mundo plano nuevo,
 * coloca todas las luces encendidas y apagadas, corre las comprobaciones, saca
 * capturas de noche y de dia y cierra el juego. Resultados en
 * nightlights_gametest.txt y en el log con el prefijo [nightlights-test].
 */
public final class SmokeTest {

    static final String WORLD = "NightLightsTest";
    private static final int ROW = 12;
    private static final List<String> RESULTS = new ArrayList<>();
    private static boolean creating = false;
    private static int ticks = -1;
    private static int waiting = 0;
    private static int failures = 0;

    private SmokeTest() {}

    public static void tick(Minecraft mc, String loader) {
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
            Screen screen = mc.screen;
            if (!creating && screen instanceof TitleScreen) {
                creating = true;
                createWorld(mc, screen);
            }
            if (++waiting % 100 == 0) {
                String name = screen == null ? "none" : screen.getClass().getName() + " " + screen.getTitle().getString();
                NightLights.LOGGER.info("[nightlights-test] waiting for world, screen={}", name);
                // Error de carga de mods, o mas de 2 minutos sin mundo: falla y cierra
                if (name.contains("LoadingErrorScreen") || waiting >= 2400) {
                    check("game reaches the world", false, name);
                    finish(mc);
                }
            }
            return;
        }
        ticks++;
        MinecraftServer server = mc.getSingleplayerServer();
        if (Showcase.enabled()) { // -Pshowcase: solo la galeria, sin las comprobaciones
            if (Showcase.tick(mc, server, ticks)) finish(mc);
            return;
        }
        switch (ticks) {
            case 60 -> server.execute(() -> {
                run(server, "time set midnight");
                run(server, "gamerule doDaylightCycle false");
                run(server, "weather clear");
                run(server, "fill -3 99 -3 26 99 22 minecraft:smooth_stone");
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
            case 260 -> Screenshot.grab(mc.gameDirectory, "nightlights_" + loader + "_night.png",
                    mc.getMainRenderTarget(), msg -> {});
            case 200 -> server.execute(() -> energyStart(server));
            case 250 -> server.execute(() -> energyEnd(server));
            case 270 -> server.execute(() -> run(server, "time set noon"));
            case 300 -> viewerCheck();
            case 320 -> Screenshot.grab(mc.gameDirectory, "nightlights_" + loader + "_day.png",
                    mc.getMainRenderTarget(), msg -> {});
            case 330 -> {
                server.execute(() -> {
                    run(server, "item replace entity @p weapon.mainhand with nightlights:lantern");
                    run(server, "time set midnight");
                });
                mc.player.setXRot(25);
            }
            case 350 -> lanternCheck(mc);
            case 352 -> mc.setScreen(null);
            case 355 -> Screenshot.grab(mc.gameDirectory, "nightlights_" + loader + "_lantern.png",
                    mc.getMainRenderTarget(), msg -> {});
            case 360 -> mc.setScreen(new com.elthisboy.nightlights.client.ConfigScreen(null));
            case 363 -> {
                check("settings screen opens", mc.screen instanceof com.elthisboy.nightlights.client.ConfigScreen,
                        String.valueOf(mc.screen));
                Screenshot.grab(mc.gameDirectory, "nightlights_" + loader + "_config.png",
                        mc.getMainRenderTarget(), msg -> {});
            }
            case 366 -> {
                mc.setScreen(null);
                openGuide(mc);
            }
            case 385 -> {
                boolean book = mc.screen != null && mc.screen.getClass().getName().contains("patchouli");
                if (book || BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("patchouli", "guide_book"))) {
                    check("guide book opens", book, String.valueOf(mc.screen));
                    Screenshot.grab(mc.gameDirectory, "nightlights_" + loader + "_guide.png",
                            mc.getMainRenderTarget(), msg -> {});
                }
            }
            case 395 -> mc.setScreen(null);
            case 400 -> { if (!openPonder(mc, "wall_switch")) finish(mc); }
            case 480 -> ponderShot(mc, loader, "wall_switch");
            case 490 -> openPonder(mc, "modern_light_0");
            case 600 -> ponderShot(mc, loader, "dyeing");
            case 610 -> { mc.setScreen(null); finish(mc); }
            default -> { }
        }
    }

    /**
     * Linterna en la mano: sin LambDynamicLights el mod pone un bloque de luz donde
     * esta el jugador; con LDL (-Pldl) no hace falta y no debe ponerlo.
     */
    private static void lanternCheck(Minecraft mc) {
        boolean ldl = Boolean.getBoolean("nightlights.ldl");
        var at = mc.level.getBlockState(mc.player.blockPosition());
        boolean lightBlock = BuiltInRegistries.BLOCK.getKey(at.getBlock()).getPath().equals("light_source");
        check(ldl ? "lantern lights through LambDynamicLights (no light block)"
                  : "lantern places its fallback light block", ldl != lightBlock, at.toString());
    }

    /** Con -Pviewer=jei|emi|rei: el plugin de ese visor registro las recetas de ejemplo. */
    private static void viewerCheck() {
        String viewer = System.getProperty("nightlights.viewer", "");
        if (viewer.isEmpty()) return;
        String by = com.elthisboy.nightlights.compat.viewer.ViewerContent.registeredBy;
        int n = com.elthisboy.nightlights.compat.viewer.ViewerContent.registeredRecipes;
        check(viewer + " shows the example recipes", viewer.equals(by) && n > 100, by + " " + n + " recipes");
    }

    /** Mundo plano, creativo y pacifico; la tarea de Gradle borra el anterior antes de arrancar. */
    private static void createWorld(Minecraft mc, Screen parent) {
        LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL,
                true, new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(1234L, false, false),
                access -> access.registryOrThrow(Registries.WORLD_PRESET)
                        .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                parent);
    }

    /** Abre el libro guia si Patchouli esta (por reflexion: la prueba no depende de Patchouli). */
    private static void openGuide(Minecraft mc) {
        try {
            Class<?> api = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            Object inst = api.getMethod("get").invoke(null);
            inst.getClass().getMethod("openBookGUI", ResourceLocation.class).invoke(inst, NightLights.id("guide"));
        } catch (ClassNotFoundException e) {
            // sin Patchouli no hay libro
        } catch (ReflectiveOperationException e) {
            check("guide book opens", false, e.toString());
        }
    }

    /** Abre la escena de Ponder de un item, si Ponder esta (por reflexion). */
    private static boolean openPonder(Minecraft mc, String item) {
        try {
            Class<?> ui = Class.forName("net.createmod.ponder.foundation.ui.PonderUI");
            Object screen = ui.getMethod("of", ItemStack.class)
                    .invoke(null, new ItemStack(BuiltInRegistries.ITEM.get(NightLights.id(item))));
            Class.forName("net.createmod.catnip.gui.ScreenOpener").getMethod("open", Screen.class).invoke(null, screen);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (ReflectiveOperationException e) {
            check("Ponder scene opens: " + item, false, e.toString());
            return true;
        }
    }

    private static void ponderShot(Minecraft mc, String loader, String scene) {
        boolean open = mc.screen != null && mc.screen.getClass().getName().contains("ponder");
        check("Ponder scene opens: " + scene, open, String.valueOf(mc.screen));
        Screenshot.grab(mc.gameDirectory, "nightlights_" + loader + "_ponder_" + scene + ".png",
                mc.getMainRenderTarget(), msg -> {});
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

    // ── Energia opcional (requireEnergy) ────────────────────────────────────
    private static final BlockPos ENERGY_SWITCH = new BlockPos(24, 106, 30);
    private static final BlockPos ENERGY_LIGHT = new BlockPos(26, 106, 30);

    private static void energyStart(MinecraftServer server) {
        ServerLevel level = server.overworld();
        var cfg = com.elthisboy.nightlights.config.NightLightsConfig.get();
        cfg.requireEnergy = true;
        { String fence = com.elthisboy.nightlights.blocks.LightSupport.fenceCheck(level, new BlockPos(30, 110, 30)); check("lights stand on and hang under fence posts", "ok".equals(fence), fence); }
        Block light = BuiltInRegistries.BLOCK.get(NightLights.id("modern_light_0"));
        level.setBlock(ENERGY_LIGHT, light.defaultBlockState(), 3);
        level.setBlock(ENERGY_SWITCH, BuiltInRegistries.BLOCK.get(NightLights.id("wall_switch")).defaultBlockState(), 3);
        if (!(level.getBlockEntity(ENERGY_SWITCH) instanceof WallSwitchBlockEntity be)) {
            check("energy: switch has its block entity", false, "none");
            return;
        }
        be.toggleLink(ENERGY_LIGHT);
        check("energy: empty switch can't turn on",
                !com.elthisboy.nightlights.blocks.custom.WallSwitch.hasPower(level, ENERGY_SWITCH), "energy=" + be.energy());

        String api = insertEnergy(level, ENERGY_SWITCH, 1000);
        check("energy: switch takes energy (" + api + ")", be.energy() == 1000, "energy=" + be.energy());

        BlockState st = level.getBlockState(ENERGY_SWITCH);
        ((com.elthisboy.nightlights.blocks.custom.WallSwitch) st.getBlock()).switchTo(level, ENERGY_SWITCH, st, true);
        check("energy: powered switch lights up", level.getBlockState(ENERGY_LIGHT).toString().contains("activated=true"),
                level.getBlockState(ENERGY_LIGHT).toString());
        be.setEnergy(25); // poco mas de un segundo de luz: tiene que apagarse solo
    }

    private static void energyEnd(MinecraftServer server) {
        ServerLevel level = server.overworld();
        boolean switchOff = level.getBlockState(ENERGY_SWITCH).toString().contains("activated=false");
        boolean lightOff = level.getBlockState(ENERGY_LIGHT).toString().contains("activated=false");
        check("energy: switch turns off when empty", switchOff && lightOff,
                level.getBlockState(ENERGY_SWITCH) + " / " + level.getBlockState(ENERGY_LIGHT));
        com.elthisboy.nightlights.config.NightLightsConfig.get().requireEnergy = false;
    }

    /** Mete energia por la API del loader (por reflexion); si no hay, directo al BlockEntity. */
    private static String insertEnergy(ServerLevel level, BlockPos pos, int amount) {
        try {
            Class<?> caps = Class.forName("net.neoforged.neoforge.capabilities.Capabilities$EnergyStorage");
            Object cap = caps.getField("BLOCK").get(null);
            Object storage = level.getClass().getMethod("getCapability",
                            Class.forName("net.neoforged.neoforge.capabilities.BlockCapability"), BlockPos.class, Object.class)
                    .invoke(level, cap, pos, null);
            Class.forName("net.neoforged.neoforge.energy.IEnergyStorage")
                    .getMethod("receiveEnergy", int.class, boolean.class).invoke(storage, amount, false);
            return "NeoForge FE";
        } catch (ClassNotFoundException notNeo) {
            // Fabric
        } catch (ReflectiveOperationException e) {
            return "NeoForge error " + e;
        }
        try {
            Class<?> es = Class.forName("team.reborn.energy.api.EnergyStorage");
            Object lookup = es.getField("SIDED").get(null);
            Object storage = lookup.getClass().getMethod("find", net.minecraft.world.level.Level.class, BlockPos.class, Object.class)
                    .invoke(lookup, level, pos, null);
            Class<?> txc = Class.forName("net.fabricmc.fabric.api.transfer.v1.transaction.Transaction");
            Object tx = txc.getMethod("openOuter").invoke(null);
            Class<?> ctx = Class.forName("net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext");
            es.getMethod("insert", long.class, ctx).invoke(storage, (long) amount, tx);
            txc.getMethod("commit").invoke(tx);
            txc.getMethod("close").invoke(tx);
            return "Team Reborn Energy";
        } catch (ClassNotFoundException noTr) {
            if (level.getBlockEntity(pos) instanceof WallSwitchBlockEntity be) be.receiveEnergy(amount, false);
            return "no energy API, direct";
        } catch (ReflectiveOperationException e) {
            return "TR error " + e;
        }
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static int placeAllLights(MinecraftServer server) {
        ServerLevel level = server.overworld();
        int i = 0;
        DyeColor[] colors = DyeColor.values();
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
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
                .filter(r -> r.id().getNamespace().equals(NightLights.MOD_ID)).count();
        check("recipes loaded", recipes >= 40, recipes + " recipes");
        boolean patchouli = BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("patchouli", "guide_book"));
        boolean bookRecipe = server.getRecipeManager().byKey(NightLights.id("guide_book")).isPresent();
        check((patchouli ? "Patchouli loaded: " : "no Patchouli: ") + "guide book recipe only with Patchouli",
                bookRecipe == patchouli, "recipe=" + bookRecipe);

        // Ninguna luz nace inundada: el estado por defecto es el que usan /setblock y las estructuras
        List<String> wet = new ArrayList<>();
        for (Block b : BuiltInRegistries.BLOCK) {
            ResourceLocation bid = BuiltInRegistries.BLOCK.getKey(b);
            if (bid.getNamespace().equals(NightLights.MOD_ID) && !b.defaultBlockState().getFluidState().isEmpty()) {
                wet.add(bid.getPath());
            }
        }
        check("no light is waterlogged by default", wet.isEmpty(), wet.toString());

        Block light = BuiltInRegistries.BLOCK.get(NightLights.id("modern_light_0"));
        LightDyeRecipe recipe = new LightDyeRecipe(CraftingBookCategory.MISC);
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(light), new ItemStack(Items.RED_DYE)));
        var props = recipe.assemble(input, server.registryAccess()).get(DataComponents.BLOCK_STATE);
        check("dye recipe colours the item", recipe.matches(input, level)
                && props != null && props.toString().contains("red"), String.valueOf(props));

        java.nio.file.Path patch = java.nio.file.Path.of("config", "nightlights", "complementary-block.properties");
        check("shader patch is copied to config/nightlights", java.nio.file.Files.exists(patch), patch.toAbsolutePath().toString());
        // Un tinte de otro mod: la prueba pone la lana azul en el tag comun c:dyes/blue
        ItemStack modDye = new ItemStack(Items.BLUE_WOOL);
        CraftingInput modInput = CraftingInput.of(2, 1, List.of(new ItemStack(light), modDye));
        var modProps = recipe.assemble(modInput, server.registryAccess()).get(DataComponents.BLOCK_STATE);
        check("dyes from other mods (c:dyes tag)",
                com.elthisboy.nightlights.items.Dyes.colorOf(modDye) == DyeColor.BLUE
                        && modProps != null && modProps.toString().contains("blue"), String.valueOf(modProps));

        // Create (opcional): la llave levanta las luces y no mueve el bloque de luz invisible
        boolean create = BuiltInRegistries.BLOCK.containsKey(ResourceLocation.fromNamespaceAndPath("create", "wrench"))
                || BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("create", "wrench"));
        var wrench = net.minecraft.tags.TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("create", "wrench_pickup"));
        var fixed = net.minecraft.tags.TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("create", "non_movable"));
        Block source = BuiltInRegistries.BLOCK.get(NightLights.id("light_source"));
        check((create ? "Create loaded: " : "no Create: ") + "wrench picks up lights, light source stays",
                light.defaultBlockState().is(wrench)
                        && BuiltInRegistries.BLOCK.get(NightLights.id("wall_switch")).defaultBlockState().is(wrench)
                        && source.defaultBlockState().is(fixed), "create=" + create);

        BlockPos switchPos = new BlockPos(0, 100, 10);
        BlockPos lightPos = new BlockPos(2, 100, 10);
        level.setBlock(switchPos, Blocks.AIR.defaultBlockState(), 3); // sin enlaces viejos
        level.setBlock(lightPos, light.defaultBlockState(), 3);
        level.setBlock(switchPos, BuiltInRegistries.BLOCK.get(NightLights.id("wall_switch")).defaultBlockState(), 3);
        if (level.getBlockEntity(switchPos) instanceof WallSwitchBlockEntity be) {
            be.toggleLink(lightPos);
            check("switch keeps its link", be.isLinked(lightPos), be.linkedLights().toString());
            computerCheck(level, switchPos, lightPos);
        } else {
            check("switch has its block entity", false, "no block entity");
        }
        BlockState first = level.getBlockState(new BlockPos(0, 100, 0));
        check("lights give light", first.getLightEmission() > 0, first.toString());
    }

    /**
     * CC:Tweaked (opcional): el interruptor es un periferico que prende sus luces.
     * Todo por reflexion, la prueba compila sin CC:Tweaked.
     */
    private static void computerCheck(ServerLevel level, BlockPos switchPos, BlockPos lightPos) {
        Object peripheral;
        try {
            Class<?> cap;
            try {
                cap = Class.forName("dan200.computercraft.api.peripheral.PeripheralCapability"); // NeoForge
                Object c = cap.getMethod("get").invoke(null);
                peripheral = level.getClass().getMethod("getCapability",
                                Class.forName("net.neoforged.neoforge.capabilities.BlockCapability"), BlockPos.class, Object.class)
                        .invoke(level, c, switchPos, null);
            } catch (ClassNotFoundException notNeo) {
                cap = Class.forName("dan200.computercraft.api.peripheral.PeripheralLookup"); // Fabric
                Object lookup = cap.getMethod("get").invoke(null);
                peripheral = lookup.getClass().getMethod("find", net.minecraft.world.level.Level.class, BlockPos.class, Object.class)
                        .invoke(lookup, level, switchPos, null);
            }
        } catch (ClassNotFoundException e) {
            return; // sin CC:Tweaked
        } catch (ReflectiveOperationException e) {
            check("CC:Tweaked sees the switch", false, e.toString());
            return;
        }
        try {
            String type = (String) peripheral.getClass().getMethod("getType").invoke(peripheral);
            peripheral.getClass().getMethod("setOn", boolean.class).invoke(peripheral, true);
            boolean lit = level.getBlockState(lightPos).toString().contains("activated=true");
            peripheral.getClass().getMethod("setRange", int.class).invoke(peripheral, 12);
            int range = (int) peripheral.getClass().getMethod("getRange").invoke(peripheral);
            peripheral.getClass().getMethod("setOn", boolean.class).invoke(peripheral, false);
            check("CC:Tweaked computer switches the lights", "nightlights_switch".equals(type) && lit && range == 12,
                    type + " lit=" + lit + " range=" + range);
        } catch (Exception e) {
            check("CC:Tweaked computer switches the lights", false, String.valueOf(peripheral) + " " + e);
        }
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
