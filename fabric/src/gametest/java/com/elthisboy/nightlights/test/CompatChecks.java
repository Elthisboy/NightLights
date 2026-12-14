package com.elthisboy.nightlights.test;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import com.elthisboy.nightlights.config.NightLightsConfig;
import com.elthisboy.nightlights.items.Dyes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pruebas de las compatibilidades de 1.6 (tintes de otros mods, tags, energia,
 * CC:Tweaked). Las de otros mods van por reflexion: la prueba compila sin ellos.
 */
final class CompatChecks {
    interface Check { void check(String name, boolean ok, String detail); }

    private CompatChecks() {}

    static void run(ServerLevel level, Check check) {
        java.nio.file.Path patch = java.nio.file.Path.of("config", "nightlights", "complementary-block.properties");
        check.check("shader patch is copied to config/nightlights", java.nio.file.Files.exists(patch), patch.toAbsolutePath().toString());
        { String fence = com.elthisboy.nightlights.blocks.LightSupport.fenceCheck(level, new net.minecraft.core.BlockPos(30, 110, 30)); check.check("lights stand on and hang under fence posts", "ok".equals(fence), fence); }
        // c:dyes: la prueba pone la lana azul en c:dyes/blue (gametest resources)
        check.check("dyes from other mods (c:dyes tag)",
                Dyes.colorOf(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("blue_wool")))) == DyeColor.BLUE, "blue_wool");

        Block light = BuiltInRegistries.BLOCK.getValue(NightLights.id("modern_light_0"));
        var lights = TagKey.create(Registries.BLOCK, NightLights.id("lights"));
        var wrench = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("create", "wrench_pickup"));
        check.check("modpack tags (nightlights:lights, create:wrench_pickup)",
                light.defaultBlockState().is(lights) && light.defaultBlockState().is(wrench), "");

        boolean patchouli = BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("patchouli", "guide_book"));
        boolean bookRecipe = level.getServer().getRecipeManager().getRecipes().stream()
                .anyMatch(r -> r.id().identifier().equals(NightLights.id("guide_book")));
        check.check((patchouli ? "Patchouli loaded: " : "no Patchouli: ") + "guide book recipe only with Patchouli",
                bookRecipe == patchouli, "recipe=" + bookRecipe);

        energy(level, light, check);
        computer(level, light, check);
    }

    private static void energy(ServerLevel level, Block light, Check check) {
        BlockPos sw = new BlockPos(24, 106, 30), lp = new BlockPos(26, 106, 30);
        NightLightsConfig cfg = NightLightsConfig.get();
        cfg.requireEnergy = true;
        try {
            level.setBlock(lp, light.defaultBlockState(), 3);
            level.setBlock(sw, BuiltInRegistries.BLOCK.getValue(NightLights.id("wall_switch")).defaultBlockState(), 3);
            if (!(level.getBlockEntity(sw) instanceof WallSwitchBlockEntity be)) {
                check.check("energy: switch has its block entity", false, "none");
                return;
            }
            be.toggleLink(lp);
            check.check("energy: empty switch can't turn on", !WallSwitch.hasPower(level, sw), "energy=" + be.energy());
            String api = insertEnergy(level, sw, 1000, be);
            check.check("energy: switch takes energy (" + api + ")", be.energy() == 1000, "energy=" + be.energy());
            BlockState st = level.getBlockState(sw);
            ((WallSwitch) st.getBlock()).switchTo(level, sw, st, true);
            check.check("energy: powered switch lights up", level.getBlockState(lp).toString().contains("activated=true"),
                    level.getBlockState(lp).toString());
            be.setEnergy(25);
            boolean first = be.payOneSecond(), second = be.payOneSecond();
            check.check("energy: runs out", first && !second && be.energy() == 0, "energy=" + be.energy());
            level.setBlock(sw, Blocks.AIR.defaultBlockState(), 3);
        } finally {
            cfg.requireEnergy = false;
        }
    }

    /** Mete energia por la API del loader (por reflexion); sin API, directo al BlockEntity. */
    private static String insertEnergy(ServerLevel level, BlockPos pos, int amount, WallSwitchBlockEntity be) {
        try { // NeoForge 21.9+: Capabilities.Energy + transacciones
            Object cap = Class.forName("net.neoforged.neoforge.capabilities.Capabilities$Energy").getField("BLOCK").get(null);
            Object handler = level.getClass().getMethod("getCapability",
                    Class.forName("net.neoforged.neoforge.capabilities.BlockCapability"), BlockPos.class, Object.class)
                    .invoke(level, cap, pos, null);
            Class<?> tx = Class.forName("net.neoforged.neoforge.transfer.transaction.Transaction");
            Object t = tx.getMethod("openRoot").invoke(null);
            Class.forName("net.neoforged.neoforge.transfer.energy.EnergyHandler")
                    .getMethod("insert", int.class, Class.forName("net.neoforged.neoforge.transfer.transaction.TransactionContext"))
                    .invoke(handler, amount, t);
            tx.getMethod("commit").invoke(t);
            tx.getMethod("close").invoke(t);
            return "NeoForge energy";
        } catch (ClassNotFoundException notNeo) {
            // Fabric
        } catch (ReflectiveOperationException e) {
            return "NeoForge error " + e;
        }
        try { // Fabric: Team Reborn Energy
            Class<?> es = Class.forName("team.reborn.energy.api.EnergyStorage");
            Object lookup = es.getField("SIDED").get(null);
            Object storage = lookup.getClass().getMethod("find", net.minecraft.world.level.Level.class, BlockPos.class, Object.class)
                    .invoke(lookup, level, pos, null);
            Class<?> txc = Class.forName("net.fabricmc.fabric.api.transfer.v1.transaction.Transaction");
            Object t = txc.getMethod("openOuter").invoke(null);
            es.getMethod("insert", long.class, Class.forName("net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext"))
                    .invoke(storage, (long) amount, t);
            txc.getMethod("commit").invoke(t);
            txc.getMethod("close").invoke(t);
            return "Team Reborn Energy";
        } catch (ClassNotFoundException noTr) {
            be.receiveEnergy(amount, false);
            return "no energy API, direct";
        } catch (ReflectiveOperationException e) {
            return "TR error " + e;
        }
    }

    private static void computer(ServerLevel level, Block light, Check check) {
        BlockPos sw = new BlockPos(24, 106, 34), lp = new BlockPos(26, 106, 34);
        level.setBlock(lp, light.defaultBlockState(), 3);
        level.setBlock(sw, BuiltInRegistries.BLOCK.getValue(NightLights.id("wall_switch")).defaultBlockState(), 3);
        if (level.getBlockEntity(sw) instanceof WallSwitchBlockEntity be) be.toggleLink(lp);
        Object peripheral;
        try {
            try {
                Object c = Class.forName("dan200.computercraft.api.peripheral.PeripheralCapability").getMethod("get").invoke(null);
                peripheral = level.getClass().getMethod("getCapability",
                                Class.forName("net.neoforged.neoforge.capabilities.BlockCapability"), BlockPos.class, Object.class)
                        .invoke(level, c, sw, null);
            } catch (ClassNotFoundException notNeo) {
                Object lookup = Class.forName("dan200.computercraft.api.peripheral.PeripheralLookup").getMethod("get").invoke(null);
                peripheral = lookup.getClass().getMethod("find", net.minecraft.world.level.Level.class, BlockPos.class, Object.class)
                        .invoke(lookup, level, sw, null);
            }
        } catch (ClassNotFoundException e) {
            return; // sin CC:Tweaked
        } catch (ReflectiveOperationException e) {
            check.check("CC:Tweaked computer switches the lights", false, e.toString());
            return;
        }
        try {
            String type = (String) peripheral.getClass().getMethod("getType").invoke(peripheral);
            peripheral.getClass().getMethod("setOn", boolean.class).invoke(peripheral, true);
            boolean lit = level.getBlockState(lp).toString().contains("activated=true");
            peripheral.getClass().getMethod("setOn", boolean.class).invoke(peripheral, false);
            check.check("CC:Tweaked computer switches the lights", "nightlights_switch".equals(type) && lit,
                    type + " lit=" + lit);
        } catch (Exception e) {
            check.check("CC:Tweaked computer switches the lights", false, peripheral + " " + e);
        }
    }
}
