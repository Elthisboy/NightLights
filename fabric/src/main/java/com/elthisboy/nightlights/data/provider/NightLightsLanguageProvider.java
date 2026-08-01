package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.LightCatalog;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.init.ItemGroupInit;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class NightLightsLanguageProvider extends FabricLanguageProvider {
    public NightLightsLanguageProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    private static void addText(@NotNull TranslationBuilder builder, @NotNull Component text, @NotNull String value){
        if (text.getContents() instanceof TranslatableContents translatableContents){
            builder.add(translatableContents.getKey(), value);
        } else {
            NightLights.LOGGER.warn("Failed to add translation for text {}", text.getString());
        }
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder translationBuilder) {
        addText(translationBuilder, ItemGroupInit.NIGHT_LIGHTS_TEXT, "Night Lights Mod");

        // Control: encender y apagar el area
        translationBuilder.add("item.nightlights.control.activated", "Lights on");
        translationBuilder.add("item.nightlights.control.deactivated", "Lights off");

        // Control: vincular luces a un switch
        translationBuilder.add("item.nightlights.control.switch_selected", "Switch selected at %s, %s, %s");
        translationBuilder.add("item.nightlights.control.no_switch",      "Select a wall switch first");
        translationBuilder.add("item.nightlights.control.switch_gone",    "That switch is gone");
        translationBuilder.add("item.nightlights.control.linked",         "Light linked (%s total)");
        translationBuilder.add("item.nightlights.control.unlinked",       "Light unlinked (%s left)");
        translationBuilder.add("item.nightlights.control.tip.use",       "Right-click air: toggle nearby lights");
        translationBuilder.add("item.nightlights.control.tip.link",      "Right-click a switch, then lights, to link them");
        translationBuilder.add("item.nightlights.control.tip.selected",  "Selected switch: %s, %s, %s");

        // Lineas de descripcion de los items
        translationBuilder.add("lore.nightlights.light_level",     "Light level %s");
        translationBuilder.add("lore.nightlights.toggle",          "Right-click to turn on or off");
        translationBuilder.add("lore.nightlights.switchable",      "Controlled by wall switches");
        translationBuilder.add("lore.nightlights.channel",         "Sneak-click to change its channel");
        translationBuilder.add("lore.nightlights.candle_light",    "Light it with flint and steel");
        translationBuilder.add("lore.nightlights.candle_ignores",  "Switches don't affect it");
        translationBuilder.add("lore.nightlights.switch_toggle",   "Right-click to toggle its lights");
        translationBuilder.add("lore.nightlights.switch_menu",     "Sneak-click to open its settings");
        translationBuilder.add("lore.nightlights.switch_link",     "Link lights to it with the Control");
        translationBuilder.add("lore.nightlights.dimmable_cycle",  "Right-click to step through 4 brightness levels");
        translationBuilder.add("lore.nightlights.dimmable_off",    "Sneak-click to turn it off");
        translationBuilder.add("lore.nightlights.emergency_auto",  "Turns itself on when hostile mobs come near");
        translationBuilder.add("lore.nightlights.emergency_mode",  "Sneak-click to switch to manual");
        translationBuilder.add("lore.nightlights.sensor_auto",     "Turns nearby lights on by itself");
        translationBuilder.add("lore.nightlights.sensor_mode",     "Sneak-click to switch between night and darkness");

        // Pantalla del wall switch
        translationBuilder.add("gui.nightlights.wall_switch.title",        "Wall switch");
        translationBuilder.add("gui.nightlights.wall_switch.channel",      "Channel");
        translationBuilder.add("gui.nightlights.wall_switch.channel_all",  "Controls every light in range");
        translationBuilder.add("gui.nightlights.wall_switch.channel_only", "Only lights on channel %s or 0");
        translationBuilder.add("gui.nightlights.wall_switch.radius",       "Range: %s blocks");
        translationBuilder.add("gui.nightlights.wall_switch.redstone",     "Redstone");
        translationBuilder.add("gui.nightlights.wall_switch.clear_links",  "Unlink all (%s)");
        translationBuilder.add("gui.nightlights.wall_switch.linked",       "%s lights linked, range ignored");
        translationBuilder.add("gui.nightlights.wall_switch.no_links",     "No linked lights, using %s block range");
        translationBuilder.add("gui.nightlights.wall_switch.redstone.follow", "Follow signal");
        translationBuilder.add("gui.nightlights.wall_switch.redstone.invert", "Invert signal");
        translationBuilder.add("gui.nightlights.wall_switch.redstone.ignore", "Ignore redstone");

        //.................................................ITEMS................................................
        translationBuilder.add(ItemInit.CONTROL, "Control");

        //.................................................BLOCKS................................................
        translationBuilder.add(BlockInit.WALL_SWITCH, "Wall Switch");

        // Las ~30 luces salen del catalogo, con el nombre derivado de la familia
        for (LightCatalog light : LightCatalog.values()) {
            translationBuilder.add(light.block(), light.displayName());
        }

        translationBuilder.add(BlockInit.MODERN_LIGHT_10, "Modern Light 10");

        translationBuilder.add(BlockInit.WOODEN_LAMP_GREEN, "Wooden Lamp Green");
        translationBuilder.add(BlockInit.WOODEN_LAMP_RED, "Wooden Lamp Red");
        translationBuilder.add(BlockInit.WOODEN_LAMP_BLUE, "Wooden Lamp Blue");

        translationBuilder.add(BlockInit.DIMMABLE_LIGHT, "Dimmable Light");
        translationBuilder.add(BlockInit.EMERGENCY_LIGHT, "Emergency Light");

        translationBuilder.add("block.nightlights.dimmable_light.off",     "Light turned off");
        translationBuilder.add("block.nightlights.dimmable_light.level_0", "Brightness: Off");
        translationBuilder.add("block.nightlights.dimmable_light.level_1", "Brightness: Low");
        translationBuilder.add("block.nightlights.dimmable_light.level_2", "Brightness: Medium");
        translationBuilder.add("block.nightlights.dimmable_light.level_3", "Brightness: Max");

        translationBuilder.add("block.nightlights.emergency_light.mode_auto",   "Mode: Automatic (detects mobs)");
        translationBuilder.add("block.nightlights.emergency_light.mode_manual", "Mode: Manual");

        // Channel messages
        translationBuilder.add("block.nightlights.channel.none", "Channel: All (no channel)");
        translationBuilder.add("block.nightlights.channel.set",  "Channel: %s");

        // Light sensor
        translationBuilder.add(BlockInit.LIGHT_SENSOR, "Light Sensor");
        translationBuilder.add("block.nightlights.light_sensor.mode_night", "Mode: Night (sky light)");
        translationBuilder.add("block.nightlights.light_sensor.mode_dark",  "Mode: Dark (any darkness)");

        // Lanterns
        translationBuilder.add(ItemInit.LANTERN, "Portable Lantern");
    }
}
