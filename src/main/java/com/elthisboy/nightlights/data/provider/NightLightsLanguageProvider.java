package com.elthisboy.nightlights.data.provider;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.init.ItemGroupInit;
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

   //.................................................ITEMS................................................



   //.................................................FOODS................................................

   //.................................................BLOCKS................................................

    translationBuilder.add(BlockInit.MODERN_LIGHT_0,"Modern Light 0");
    translationBuilder.add(BlockInit.MODERN_LIGHT_1,"Modern Light 1");
    translationBuilder.add(BlockInit.MODERN_LIGHT_2,"Modern Light 2");

    translationBuilder.add(BlockInit.MODERN_LIGHT_0_DARK,"Modern Light Dark 0");
    translationBuilder.add(BlockInit.MODERN_LIGHT_1_DARK,"Modern Light Dark 1");
    translationBuilder.add(BlockInit.MODERN_LIGHT_2_DARK,"Modern Light Dark 2");


    }
}
