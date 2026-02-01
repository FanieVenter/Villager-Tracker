package com.fanieventer.villagertracker;

/**
 * Plain data holder — one instance per tracked villager, rebuilt every tick.
 */
public record VillagerData(
        int    entityId,
        String name,            // custom name or "Villager"
        String profession,      // e.g. "Librarian", "Farmer", "Unemployed"
        int    level,           // 1-5 trade tier (0 = no trades yet)
        int    x, int y, int z, // block coords
        boolean isTradingNow    // currently has a player open its GUI
) {}