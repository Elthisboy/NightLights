package com.elthisboy.nightlights;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import com.elthisboy.nightlights.data.provider.*;

public class NightLightsDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {

		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(NightLightsBlockTableProvider::new);
		pack.addProvider(NightLightsLanguageProvider::new);
		pack.addProvider(NightLightsBlockTagProvider::new);
		pack.addProvider(NightLightsItemTagProvider::new);
		pack.addProvider(NightLightsProvider::new);
		pack.addProvider(NightLightsRecipeProvider::new);
		pack.addProvider(NightLightsAdvancementProvider::new);
	}
}
