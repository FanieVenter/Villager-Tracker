package com.fanieventer.villagertracker;

import net.fabricmc.fabric.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VillagerTracker implements ModInitializer {
    public static final String MOD_ID = "villagertracker";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Villager Tracker (common) loaded.");
    }
}