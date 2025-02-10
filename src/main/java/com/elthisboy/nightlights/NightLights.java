package com.elthisboy.nightlights;

import com.elthisboy.nightlights.init.BlockInit;
import com.elthisboy.nightlights.init.ItemGroupInit;
import com.elthisboy.nightlights.init.ItemInit;
import net.fabricmc.api.ModInitializer;

import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NightLights implements ModInitializer {
	public static final String MOD_ID = "nightlights";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		LOGGER.info("Loading...");
		ItemInit.load();
		BlockInit.load();
		ItemGroupInit.load();

		LOGGER.info("");

	}


	public static Identifier id(String path){
		return Identifier.of(MOD_ID,path);
	}
}
