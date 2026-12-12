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

    /** Titulo y descripcion de un logro, que siempre van en par. */
    private static void advancement(@NotNull TranslationBuilder builder, @NotNull String name,
                                    @NotNull String title, @NotNull String description) {
        builder.add("advancements.nightlights." + name + ".title", title);
        builder.add("advancements.nightlights." + name + ".description", description);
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

        // Control: cada uno maneja su propia lista de luces
        translationBuilder.add("item.nightlights.control.activated",      "%s lights on");
        translationBuilder.add("item.nightlights.control.deactivated",    "%s lights off");
        translationBuilder.add("item.nightlights.control.nothing_linked", "This control has no lights yet");
        translationBuilder.add("item.nightlights.control.none_loaded",    "Its lights are too far away");
        translationBuilder.add("item.nightlights.control.linked",         "Light added (%s total)");
        translationBuilder.add("item.nightlights.control.unlinked",       "Light removed (%s left)");
        translationBuilder.add("item.nightlights.control.cleared",        "Control emptied");
        translationBuilder.add("item.nightlights.control.tip.count",      "Lights: %s");
        translationBuilder.add("item.nightlights.control.tip.use",        "Right-click to turn them on or off");
        translationBuilder.add("item.nightlights.control.tip.link",       "Sneak-click a light to add or remove it");
        translationBuilder.add("item.nightlights.control.tip.clear",      "Sneak-click the air to empty it");

        // Lo que se muestra al apuntar un bloque
        translationBuilder.add("info.nightlights.on",          "On");
        translationBuilder.add("info.nightlights.off",         "Off");
        translationBuilder.add("info.nightlights.circuit",     "Circuit %s");
        translationBuilder.add("info.nightlights.no_circuit",  "No circuit");
        translationBuilder.add("info.nightlights.wired_count", "%s wired lights");
        translationBuilder.add("info.nightlights.wired_to",    "Wired to %s switch(es)");
        translationBuilder.add("info.nightlights.range",       "Range %s blocks");
        translationBuilder.add("info.nightlights.brightness",  "Brightness %s of %s");
        translationBuilder.add("info.nightlights.hand_lit",    "Lit by hand");
        translationBuilder.add("info.nightlights.sequence",    "Sequence: %ss apart");
        translationBuilder.add("info.nightlights.on_at",       "Turns on at %s");
        translationBuilder.add("info.nightlights.off_at",      "Turns off at %s");

        // Los momentos del dia del temporizador
        translationBuilder.add("gui.nightlights.time.never",    "Never");
        translationBuilder.add("gui.nightlights.time.sunrise",  "Sunrise");
        translationBuilder.add("gui.nightlights.time.noon",     "Noon");
        translationBuilder.add("gui.nightlights.time.sunset",   "Sunset");
        translationBuilder.add("gui.nightlights.time.night",    "Night");
        translationBuilder.add("gui.nightlights.time.midnight", "Midnight");

        // Logros
        advancement(translationBuilder, "root",
                "Night Lights", "Get your hands on a light that isn't a torch");
        advancement(translationBuilder, "wall_switch",
                "Flip the Switch", "Craft a wall switch and stop punching your lamps");
        advancement(translationBuilder, "cable",
                "Wire It Up", "Craft a wiring cable and pick exactly which lights a switch controls");
        advancement(translationBuilder, "control",
                "Remote Control", "Craft a control and run your lights from across the room");
        advancement(translationBuilder, "light_sensor",
                "Sunset Duty", "Craft a light sensor and let it handle the night shift");
        advancement(translationBuilder, "emergency_light",
                "Something's Out There", "Craft an emergency light that reacts to hostile mobs");
        advancement(translationBuilder, "candles",
                "Old Ways", "Craft a candle light and keep the flint and steel handy");

        // Nombre del apartado del mod en la configuracion de Jade.
        //
        // Jade exige una traduccion por cada cosa que un plugin registre y, si
        // falta, corta la carga de resource packs con un AssertionError. La
        // clave sale del id del provider: nightlights:block_info.
        translationBuilder.add("config.jade.plugin_nightlights",            "Night Lights");
        translationBuilder.add("config.jade.plugin_nightlights.block_info", "Light and switch info");

        // Subtitulos de los sonidos, para quien juega con subtitulos activados
        translationBuilder.add("subtitles.nightlights.light_on",   "Light clicks");
        translationBuilder.add("subtitles.nightlights.switch_on",  "Switch flips on");
        translationBuilder.add("subtitles.nightlights.switch_off", "Switch flips off");

        // Mensajes sueltos
        translationBuilder.add("message.nightlights.dynamic_lights_found",
                "§a[Night Lights] §fLambDynamicLights detected — the lantern emits dynamic light.");

        // Lineas de descripcion de los items
        translationBuilder.add("lore.nightlights.light_level",     "Light level %s");
        translationBuilder.add("lore.nightlights.toggle",          "Right-click to turn on or off");
        translationBuilder.add("lore.nightlights.switchable",      "Controlled by wall switches");
        translationBuilder.add("lore.nightlights.channel",         "Sneak-click to change its channel");
        translationBuilder.add("lore.nightlights.dyeable",         "Click it with any dye to colour it");
        translationBuilder.add("lore.nightlights.dyeable_craft",   "Or dye it with any dye on a crafting table");
        translationBuilder.add("lore.nightlights.candle_light",    "Light it with flint and steel");
        translationBuilder.add("lore.nightlights.candle_ignores",  "Switches don't affect it");
        translationBuilder.add("lore.nightlights.switch_toggle",   "Right-click to toggle its lights");
        translationBuilder.add("lore.nightlights.switch_menu",     "Sneak-click to open its settings");
        translationBuilder.add("lore.nightlights.switch_link",     "Right-click it with a Cable to pick its lights");
        translationBuilder.add("lore.nightlights.switch_sequence", "Set a delay to light them one by one");
        translationBuilder.add("lore.nightlights.switch_schedule", "Give it a time of day to switch itself");
        translationBuilder.add("lore.nightlights.dimmable_cycle",  "Right-click to step through 4 brightness levels");
        translationBuilder.add("lore.nightlights.dimmable_off",    "Sneak-click to turn it off");
        translationBuilder.add("lore.nightlights.emergency_auto",  "Turns itself on when hostile mobs come near");
        translationBuilder.add("lore.nightlights.emergency_mode",  "Sneak-click to switch to manual");
        translationBuilder.add("lore.nightlights.sensor_auto",     "Turns nearby lights on by itself");
        translationBuilder.add("lore.nightlights.sensor_mode",     "Sneak-click to switch between night and darkness");

        // Libro guia (Patchouli, opcional)
        translationBuilder.add("book.nightlights.guide.name", "Night Lights Guide");
        translationBuilder.add("book.nightlights.guide.subtitle", "Lights for every build");
        translationBuilder.add("book.nightlights.guide.landing", "Welcome! This book shows every light, switch and sensor of Night Lights. Pick a chapter to start.");

        // Escenas de Ponder (opcional, NeoForge con Create)
        translationBuilder.add("nightlights.ponder.wall_switch.header", "Turning many lights on at once");
        translationBuilder.add("nightlights.ponder.wall_switch.text_1", "Right-click a Wall Switch to turn every light around it on or off");
        translationBuilder.add("nightlights.ponder.wall_switch.text_2", "Sneak-click it to set its range, channel and redstone mode");
        translationBuilder.add("nightlights.ponder.wall_switch.text_3", "To pick exactly which lights it controls, right-click it with a Wiring Cable, then click each light");
        translationBuilder.add("nightlights.ponder.dyeing.header", "Colouring lights");
        translationBuilder.add("nightlights.ponder.dyeing.text_1", "Click a modern light with any dye to colour it");
        translationBuilder.add("nightlights.ponder.dyeing.text_2", "Dyes from other mods work too, and you can also dye the light on a crafting table");
        translationBuilder.add("nightlights.ponder.dyeing.text_3", "With a shader pack that supports coloured light, the glow takes the colour too");

        // Pantalla de ajustes
        translationBuilder.add("config.nightlights.require_energy", "Switches need energy");
        translationBuilder.add("config.nightlights.require_energy.tooltip", "For tech modpacks: wall switches need FE (Team Reborn Energy on Fabric) to keep their lights on. Off: no energy needed.");
        translationBuilder.add("config.nightlights.energy_per_light", "Energy per light: %s FE/t");
        translationBuilder.add("config.nightlights.energy_per_light.tooltip", "Energy each lit light takes from its switch, per tick.");
        translationBuilder.add("block.nightlights.wall_switch.no_energy", "No energy: power the switch first");
        translationBuilder.add("config.nightlights.title", "Night Lights settings");
        translationBuilder.add("config.nightlights.wall_switch_radius", "Wall switch range: %s");
        translationBuilder.add("config.nightlights.wall_switch_radius.tooltip", "Default range of every wall switch without its own range.");
        translationBuilder.add("config.nightlights.control_radius", "Control range: %s");
        translationBuilder.add("config.nightlights.control_radius.tooltip", "How far the Control item reaches.");
        translationBuilder.add("config.nightlights.light_sensor_radius", "Sensor range: %s");
        translationBuilder.add("config.nightlights.light_sensor_radius.tooltip", "How far a light sensor switches lights.");
        translationBuilder.add("config.nightlights.light_sensor_threshold", "Darkness level: %s");
        translationBuilder.add("config.nightlights.light_sensor_threshold.tooltip", "Below this light level the sensor's darkness mode turns lights on.");
        translationBuilder.add("config.nightlights.light_sensor_interval", "Sensor check: %s ticks");
        translationBuilder.add("config.nightlights.light_sensor_interval.tooltip", "How often the sensor checks (20 ticks = 1 second).");
        translationBuilder.add("config.nightlights.emergency_radius", "Emergency range: %s");
        translationBuilder.add("config.nightlights.emergency_radius.tooltip", "How far the emergency light looks for hostile mobs.");
        translationBuilder.add("config.nightlights.lantern_fallback", "Lantern light");
        translationBuilder.add("config.nightlights.lantern_fallback.tooltip", "Without LambDynamicLights, the lantern places an invisible light block at your feet. Turn it off if walking stutters.");
        translationBuilder.add("config.nightlights.block_info", "Block info");
        translationBuilder.add("config.nightlights.block_info.tooltip", "Show the state of the light you look at (hidden when Jade or The One Probe is installed).");
        translationBuilder.add("config.nightlights.join_message", "Join message");
        translationBuilder.add("config.nightlights.join_message.tooltip", "Say in chat whether LambDynamicLights was found when you join a world.");

        // Pantalla del wall switch
        translationBuilder.add("gui.nightlights.wall_switch.title",        "Wall switch");
        translationBuilder.add("gui.nightlights.wall_switch.title_smart",  "Smart wall switch");
        translationBuilder.add("gui.nightlights.wall_switch.on_at",        "On: %s");
        translationBuilder.add("gui.nightlights.wall_switch.off_at",       "Off: %s");
        translationBuilder.add("gui.nightlights.wall_switch.channel",      "Channel");
        translationBuilder.add("gui.nightlights.wall_switch.channel_all",  "No circuit: any light in range");
        translationBuilder.add("gui.nightlights.wall_switch.channel_only", "Circuit %s: only lights on that channel");
        translationBuilder.add("gui.nightlights.wall_switch.radius",       "Range: %s blocks");
        translationBuilder.add("gui.nightlights.wall_switch.redstone",     "Redstone: %s");
        translationBuilder.add("gui.nightlights.wall_switch.sequence",     "Sequence: %ss between lights");
        translationBuilder.add("gui.nightlights.wall_switch.sequence_off", "Sequence: off (all at once)");
        translationBuilder.add("gui.nightlights.wall_switch.clear_links",  "Unlink all (%s)");
        translationBuilder.add("gui.nightlights.wall_switch.linked",       "%s wired lights: channel and range ignored");
        translationBuilder.add("gui.nightlights.wall_switch.no_links",     "No linked lights, using %s block range");
        translationBuilder.add("gui.nightlights.wall_switch.redstone.follow", "Follow signal");
        translationBuilder.add("gui.nightlights.wall_switch.redstone.invert", "Invert signal");
        translationBuilder.add("gui.nightlights.wall_switch.redstone.ignore", "Ignore redstone");

        //.................................................ITEMS................................................
        translationBuilder.add(ItemInit.CONTROL, "Control");
        translationBuilder.add(ItemInit.CABLE, "Wiring Cable");

        // Cable: conectar luces a un switch
        translationBuilder.add("item.nightlights.cable.mode_on",    "Wiring mode on: %s linked, reach %s blocks");
        translationBuilder.add("item.nightlights.cable.mode_off",   "Wiring mode off");
        translationBuilder.add("item.nightlights.cable.no_switch",  "Right-click a wall switch first");
        translationBuilder.add("item.nightlights.cable.switch_gone","That switch is gone");
        translationBuilder.add("item.nightlights.cable.too_far",    "Out of reach, the switch reaches %s blocks");
        translationBuilder.add("item.nightlights.cable.linked",     "Light wired (%s total)");
        translationBuilder.add("item.nightlights.cable.unlinked",   "Light unwired (%s left)");
        translationBuilder.add("item.nightlights.cable.tip.start",  "Right-click a wall switch to start wiring");
        translationBuilder.add("item.nightlights.cable.tip.active", "Wiring to the switch at %s, %s, %s");
        translationBuilder.add("item.nightlights.cable.tip.exit",   "Sneak-click to stop wiring");
        translationBuilder.add("item.nightlights.cable.tip.reach",  "Reach comes from the switch's own range");

        //.................................................BLOCKS................................................
        translationBuilder.add(BlockInit.WALL_SWITCH, "Wall Switch");
        translationBuilder.add(BlockInit.SMART_WALL_SWITCH, "Smart Wall Switch");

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
