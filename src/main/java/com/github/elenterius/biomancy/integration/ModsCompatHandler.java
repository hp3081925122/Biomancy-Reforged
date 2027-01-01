package com.github.elenterius.biomancy.integration;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.integration.alexscaves.AlexsCavesCompat;
import com.github.elenterius.biomancy.integration.farmersdelight.FarmersDelightCompat;
import com.github.elenterius.biomancy.integration.iceandfire.IceAndFireCompat;
import com.github.elenterius.biomancy.integration.nerb.NerbCompat;
import com.github.elenterius.biomancy.integration.nerb.NerbHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public final class ModsCompatHandler {

	static final Marker LOG_MARKER = MarkerManager.getMarker(ModsCompatHandler.class.getSimpleName());

	static NerbHelper NERB_HELPER = NerbHelper.EMPTY;

	private ModsCompatHandler() {}

	public static void onBiomancyInit(final IEventBus eventBus) {
		if (ModList.get().isLoaded("nerb")) {
			BiomancyMod.LOGGER.info(LOG_MARKER, "Initializing NERB compat...");
			NerbCompat.init(helper -> NERB_HELPER = helper);
		}
	}

	public static void onBiomancyCommonSetup(final FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			if (ModList.get().isLoaded("farmersdelight")) {
				BiomancyMod.LOGGER.info(LOG_MARKER, "Setting up Farmer's Delight compat...");
				FarmersDelightCompat.onPostSetup();
			}

			if (ModList.get().isLoaded("alexscaves")) {
				BiomancyMod.LOGGER.info(LOG_MARKER, "Setting up Alex's Caves compat...");
				AlexsCavesCompat.onPostSetup();
			}

			if (ModList.get().isLoaded("iceandfire")) {
				BiomancyMod.LOGGER.info(LOG_MARKER, "Setting up Ice And Fire compat...");
				IceAndFireCompat.onPostSetup();
			}
		});
	}

	public static void onBiomancyClientSetup(final FMLClientSetupEvent event) {
	}

	public static NerbHelper getNerbHelper() {
		return NERB_HELPER;
	}

}
