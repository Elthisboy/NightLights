package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.init.ItemGroupInit;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class NightLightsLanguageProvider extends FabricLanguageProvider {
    public NightLightsLanguageProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, "en_us", registryLookup);
    }

    private static void addText(@NotNull TranslationBuilder builder, @NotNull Text text, @NotNull String value){
        if(text.getContent() instanceof TranslatableTextContent translatableTextContent){
            builder.add(translatableTextContent.getKey(), value);
        }else{
            NightLights.LOGGER.warn("Failded to add translation for text {}", text.getString());
        }
    }

    @Override
    public void generateTranslations(RegistryWrapper.WrapperLookup registryLookup, TranslationBuilder translationBuilder) {
    addText(translationBuilder, ItemGroupInit.NIGHT_LIGHTS_TEXT, "Night Lights Mod");
    // Mensaje del Control cuando se usa

        translationBuilder.add("item.nightlights.control.activated", "You have turned on the blocks!");
        translationBuilder.add("item.nightlights.control.deactivated", "You have turned off the blocks!");
    //.................................................ITEMS................................................
    translationBuilder.add(ItemInit.CONTROL,"Control");



   //.................................................FOODS................................................

   //.................................................BLOCKS................................................
        //
    translationBuilder.add(BlockInit.WALL_SWITCH,"Wall Switch");


    translationBuilder.add(BlockInit.MODERN_LIGHT_0,"Modern Light 0");
    translationBuilder.add(BlockInit.MODERN_LIGHT_1,"Modern Light 1");
    translationBuilder.add(BlockInit.MODERN_LIGHT_2,"Modern Light 2");
    translationBuilder.add(BlockInit.MODERN_LIGHT_3,"Modern Light 3");
    translationBuilder.add(BlockInit.MODERN_LIGHT_4,"Modern Light 4");
    translationBuilder.add(BlockInit.MODERN_LIGHT_5,"Modern Light 5");
    translationBuilder.add(BlockInit.MODERN_LIGHT_6,"Modern Light 6");
    translationBuilder.add(BlockInit.MODERN_LIGHT_7,"Modern Light 7");
    translationBuilder.add(BlockInit.MODERN_LIGHT_8,"Modern Light 8");
    translationBuilder.add(BlockInit.MODERN_LIGHT_9,"Modern Light 9");
    translationBuilder.add(BlockInit.MODERN_LIGHT_10,"Modern Light 10");

    translationBuilder.add(BlockInit.MODERN_LIGHT_0_DARK,"Modern Light Dark 0");
    translationBuilder.add(BlockInit.MODERN_LIGHT_1_DARK,"Modern Light Dark 1");
    translationBuilder.add(BlockInit.MODERN_LIGHT_2_DARK,"Modern Light Dark 2");
    translationBuilder.add(BlockInit.MODERN_LIGHT_3_DARK,"Modern Light Dark 3");
    translationBuilder.add(BlockInit.MODERN_LIGHT_4_DARK,"Modern Light Dark 4");
    translationBuilder.add(BlockInit.MODERN_LIGHT_5_DARK,"Modern Light Dark 5");
    translationBuilder.add(BlockInit.MODERN_LIGHT_6_DARK,"Modern Light Dark 6");
    translationBuilder.add(BlockInit.MODERN_LIGHT_8_DARK,"Modern Light Dark 8");
    translationBuilder.add(BlockInit.MODERN_LIGHT_9_DARK,"Modern Light Dark 9");

    translationBuilder.add(BlockInit.WOODEN_LAMP_GREEN,"Wooden Lamp Green");
    translationBuilder.add(BlockInit.WOODEN_LAMP_RED,"Wooden Lamp Red");
    translationBuilder.add(BlockInit.WOODEN_LAMP_BLUE,"Wooden Lamp Blue");

    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_1,"Medieval Light 1");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_2,"Medieval Light 2");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_3,"Medieval Light 3");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_4,"Medieval Light 4");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_5,"Medieval Light 5");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_6,"Medieval Light 6");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_7,"Medieval Light 7");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_8,"Medieval Light 8");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_9,"Medieval Light 9");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_10,"Medieval Light 10");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_11,"Medieval Light 11");
    translationBuilder.add(BlockInit.MEDIEVAL_LIGHT_12,"Medieval Light 12");

    }
}
