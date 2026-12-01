package socketed.common.config;

import socketed.forge.config.ForgeConfig;

public abstract class SocketedConfig {

    //
    // Common
    //

    public static int maxSockets() {
        return ForgeConfig.COMMON.maxSockets;
    }

    public static int maxSocketTier() {
        return ForgeConfig.COMMON.maxSocketTier;
    }

    public static boolean gemsAreRemovable() {
        return ForgeConfig.COMMON.gemsAreRemovable;
    }

    public static boolean destroyGemsOnRemoval() {
        return ForgeConfig.COMMON.destroyGemsOnRemoval;
    }

    public static boolean enchantmentLock() {
        return ForgeConfig.COMMON.enchantmentLock;
    }

    public static boolean onlyUseDefaults() {
        return ForgeConfig.COMMON.onlyUseDefaults;
    }

    //
    // Socketable Items
    //

    public static String[] itemTypeDefinitions() {
        return ForgeConfig.SOCKETABLES.itemTypesConfig;
    }

    public static boolean allowForcedItemTypes() {
        return ForgeConfig.SOCKETABLES.allowForcedItemTypes;
    }

    //
    // Default Socket Acquisition
    //

    public static String[] socketRollCounts() {
        return ForgeConfig.ADD_SOCKETS.socketRollsConfig;
    }

    public static float socketRollBaseChance() {
        return ForgeConfig.ADD_SOCKETS.socketRollBaseChance;
    }

    public static float socketRollChancePerEnchantabilityTier() {
        return ForgeConfig.ADD_SOCKETS.socketRollChancePerEnchantabilityTier;
    }

    public static String[] socketRollChanceOverrides() {
        return ForgeConfig.ADD_SOCKETS.socketRollChanceByItemId;
    }

    public static float chanceOnMerchant() {
        return ForgeConfig.ADD_SOCKETS.chanceOnMerchant;
    }

    public static float chanceOnLootGen() {
        return ForgeConfig.ADD_SOCKETS.chanceOnLootGen;
    }

    public static float chanceOnMobDrop() {
        return ForgeConfig.ADD_SOCKETS.chanceOnMobDrop;
    }

    public static int maxSocketsOnMerchant() {
        return ForgeConfig.ADD_SOCKETS.maxSocketsOnMerchant;
    }

    public static int maxSocketsOnLootGen() {
        return ForgeConfig.ADD_SOCKETS.maxSocketsOnLootGen;
    }

    public static int maxSocketsOnMobDrop() {
        return ForgeConfig.ADD_SOCKETS.maxSocketsOnMobDrop;
    }

    public static int[] socketTierWeights() {
        return ForgeConfig.ADD_SOCKETS.socketTierWeights;
    }

    public static boolean registerSocketItems() {
        return ForgeConfig.ADD_SOCKETS.registerSocketItems;
    }

    public static void reset() {
        SocketableConfig.reset();
        AddSocketsConfig.reset();
    }
}