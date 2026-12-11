package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import com.elthisboy.nightlights.init.BlockInit;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Genera los blockstates de las luces que siguen la regla de montaje por cara y
 * las definiciones de item ({@code assets/nightlights/items/*.json}).
 *
 * Escribe el JSON a mano en vez de usar los generadores de modelos de vanilla:
 * esa API cambia en cada version (1.21.4, 26.1, 26.4...) y el formato del
 * blockstate no. Asi el mismo provider sirve en todas las versiones.
 *
 * No genera modelos: los ~130 modelos de bloque e item son geometria hecha en
 * Blockbench, o sea arte, no boilerplate.
 */
public class NightLightsProvider implements DataProvider {

    private final PackOutput.PathProvider blockstates;
    private final PackOutput.PathProvider items;

    public NightLightsProvider(FabricDataOutput output) {
        this.blockstates = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates");
        this.items = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "items");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();

        for (LightCatalog light : LightCatalog.values()) {
            switch (light.modelStyle()) {
                case FACE_MOUNTED, FACE_MOUNTED_DARK ->
                        writes.add(save(cache, blockstates, light.block(), faceMounted(light.model(false), light.model(true))));
                case HORIZONTAL ->
                        writes.add(save(cache, blockstates, light.block(), horizontal(light.model(false), light.model(true))));
                case HANDWRITTEN -> { }
            }
        }
        // emergency_light tiene clase propia pero sigue la regla de montaje por cara
        writes.add(save(cache, blockstates, BlockInit.EMERGENCY_LIGHT, faceMounted("emergency_light_off", "emergency_light_on")));
        // Las lamparas de madera se apoyan en el piso, como las velas
        for (String color : List.of("red", "green", "blue")) {
            Block lamp = BuiltInRegistries.BLOCK.getValue(NightLights.id("wooden_lamp_" + color));
            writes.add(save(cache, blockstates, lamp, horizontal("wooden_lamp_" + color + "_off", "wooden_lamp_" + color + "_on")));
        }

        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(NightLights.MOD_ID)) continue;
            writes.add(DataProvider.saveStable(cache, itemDefinition(item, id), items.json(id)));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    /**
     * El item apunta a su modelo de siempre. Si es teñible, elige el color con
     * un select sobre la property "color" que guarda el item (BLOCK_STATE):
     * tintindex 0 y 2 toman ese color y el 1 (panel que brilla) queda blanco.
     * Todo es dato de vanilla, sin codigo de cliente en ningun loader.
     */
    private static JsonObject itemDefinition(Item item, Identifier id) {
        String modelId = id.getNamespace() + ":item/" + id.getPath();
        JsonObject model;
        if (item instanceof BlockItem blockItem && DyeableNightLightBlock.isDyeable(blockItem.getBlock())) {
            model = new JsonObject();
            model.addProperty("type", "minecraft:select");
            model.addProperty("property", "minecraft:block_state");
            model.addProperty("block_state_property", DyeableNightLightBlock.COLOR.getName());
            JsonArray cases = new JsonArray();
            for (DyeColor color : DyeColor.values()) {
                JsonObject c = new JsonObject();
                c.addProperty("when", color.getSerializedName());
                c.add("model", tinted(modelId, color));
                cases.add(c);
            }
            model.add("cases", cases);
            model.add("fallback", tinted(modelId, DyeableNightLightBlock.defaultColorOf(blockItem.getBlock())));
        } else {
            model = plain(modelId);
        }
        JsonObject root = new JsonObject();
        root.add("model", model);
        return root;
    }

    private static JsonObject plain(String modelId) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", modelId);
        return model;
    }

    private static JsonObject tinted(String modelId, DyeColor color) {
        JsonObject model = plain(modelId);
        JsonArray tints = new JsonArray();
        tints.add(constant(com.elthisboy.nightlights.compat.Mc.dyeColor(color)));
        tints.add(constant(-1));
        tints.add(constant(com.elthisboy.nightlights.compat.Mc.dyeColor(color)));
        model.add("tints", tints);
        return model;
    }

    private static JsonObject constant(int argb) {
        JsonObject tint = new JsonObject();
        tint.addProperty("type", "minecraft:constant");
        tint.addProperty("value", argb);
        return tint;
    }

    /**
     * Luz pegada a la cara donde hiciste click: UP sin rotar, DOWN x180,
     * NORTH x90, SOUTH x270, WEST x90+y270, EAST x90+y90.
     */
    private static JsonObject faceMounted(String off, String on) {
        JsonObject variants = new JsonObject();
        int[][] rot = {{0, 0}, {180, 0}, {90, 0}, {270, 0}, {90, 270}, {90, 90}};
        String[] faces = {"up", "down", "north", "south", "west", "east"};
        for (int i = 0; i < faces.length; i++) {
            variants.add("activated=false,facing=" + faces[i], variant(off, rot[i][0], rot[i][1]));
            variants.add("activated=true,facing=" + faces[i], variant(on, rot[i][0], rot[i][1]));
        }
        return withVariants(variants);
    }

    /**
     * Luz apoyada en el piso que mira al jugador (NORTH 0, EAST 90, SOUTH 180,
     * WEST 270). UP y DOWN no se pueden colocar, pero el validador de recursos
     * exige todos los estados: sin ellos eran 456 warnings por arranque.
     */
    private static JsonObject horizontal(String off, String on) {
        JsonObject variants = new JsonObject();
        String[] faces = {"north", "east", "south", "west", "up", "down"};
        int[] y = {0, 90, 180, 270, 0, 0};
        for (int i = 0; i < faces.length; i++) {
            variants.add("activated=false,facing=" + faces[i], variant(off, 0, y[i]));
            variants.add("activated=true,facing=" + faces[i], variant(on, 0, y[i]));
        }
        return withVariants(variants);
    }

    private static JsonObject variant(String model, int x, int y) {
        JsonObject v = new JsonObject();
        v.addProperty("model", NightLights.MOD_ID + ":block/" + model);
        if (x != 0) v.addProperty("x", x);
        if (y != 0) v.addProperty("y", y);
        return v;
    }

    private static JsonObject withVariants(JsonObject variants) {
        JsonObject root = new JsonObject();
        root.add("variants", variants);
        return root;
    }

    private static CompletableFuture<?> save(CachedOutput cache, PackOutput.PathProvider provider,
                                             Block block, JsonObject json) {
        Path path = provider.json(BuiltInRegistries.BLOCK.getKey(block));
        return DataProvider.saveStable(cache, json, path);
    }

    @Override
    public String getName() {
        return "Night Lights blockstates and item definitions";
    }
}
