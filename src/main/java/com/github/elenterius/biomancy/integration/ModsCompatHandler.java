package com.github.elenterius.biomancy.integration;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.integration.alexscaves.AlexsCavesCompat;
import com.github.elenterius.biomancy.integration.farmersdelight.FarmersDelightCompat;
import com.github.elenterius.biomancy.integration.iceandfire.IceAndFireCompat;
import com.github.elenterius.biomancy.integration.nerb.NerbCompat;
import com.github.elenterius.biomancy.integration.nerb.NerbHelper;
import com.github.elenterius.biomancy.integration.overweightfarming.OverweightFarmingHelper;
import com.github.elenterius.biomancy.integration.overweightfarming.OverweightFarmingIntegration;
import com.github.elenterius.biomancy.integration.pehkui.PehkuiHelper;
import com.github.elenterius.biomancy.integration.pehkui.PehkuiIntegration;
import com.github.elenterius.biomancy.integration.tetra.TetraCompat;
import com.github.elenterius.biomancy.integration.tetra.TetraHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public final class ModsCompatHandler {

	static final Marker LOG_MARKER = MarkerManager.getMarker(ModsCompatHandler.class.getSimpleName());

	static PehkuiHelper PEHKUI_HELPER = PehkuiHelper.EMPTY;
	static TetraHelper TETRA_HELPER = TetraHelper.EMPTY;
	static OverweightFarmingHelper OVERWEIGHT_FARMING_HELPER = OverweightFarmingHelper.createEmpty();
	static NerbHelper NERB_HELPER = NerbHelper.EMPTY;

	private ModsCompatHandler() {}

	public static void onBiomancyInit(final IEventBus eventBus) {
		if (ModList.get().isLoaded("pehkui")) {
			BiomancyMod.LOGGER.info(LOG_MARKER, "Initializing Pehkui Integration...");
			PehkuiIntegration.init(helper -> PEHKUI_HELPER = helper);
		}

		if (ModList.get().isLoaded("tetra")) {
			BiomancyMod.LOGGER.info(LOG_MARKER, "Initializing Tetra integration...");
			TetraCompat.init(helper -> TETRA_HELPER = helper);
		}

		if (ModList.get().isLoaded("overweight_farming")) {
			BiomancyMod.LOGGER.info(LOG_MARKER, "Initializing Overweight Farming integration...");
			OverweightFarmingIntegration.init(helper -> OVERWEIGHT_FARMING_HELPER = helper);
		}

		if (ModList.get().isLoaded("nerb")) {
			BiomancyMod.LOGGER.info(LOG_MARKER, "Initializing NERB compat...");
			NerbCompat.init(helper -> NERB_HELPER = helper);
		}
	}

	public static void onBiomancyCommonSetup(final FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			if (ModList.get().isLoaded("tetra")) {
				BiomancyMod.LOGGER.info(LOG_MARKER, "Setting up Tetra compat...");
				TetraCompat.onPostSetup();
			}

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

			if (ModList.get().isLoaded("overweight_farming")) {
				BiomancyMod.LOGGER.info(LOG_MARKER, "Setting up Overweight Farming compat...");
				OverweightFarmingIntegration.onPostSetup();
			}
		});
	}

	public static void onBiomancyClientSetup(final FMLClientSetupEvent event) {
	}

	public static PehkuiHelper getPehkuiHelper() {
		return PEHKUI_HELPER;
	}

	public static TetraHelper getTetraHelper() {
		return TETRA_HELPER;
	}

	public static OverweightFarmingHelper getOverweightFarmingHelper() {
		return OVERWEIGHT_FARMING_HELPER;
	}

	public static NerbHelper getNerbHelper() {
		return NERB_HELPER;
	}

}
