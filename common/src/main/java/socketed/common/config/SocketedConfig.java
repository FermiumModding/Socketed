package socketed.common.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.minecraft.world.InteractionResult;

public abstract class SocketedConfig {

    private static SocketedConfigData CONFIG;

    public static void init() {
        if(CONFIG != null) return;
        ConfigHolder<SocketedConfigData> holder = AutoConfig.register(SocketedConfigData.class, JanksonConfigSerializer::new);
        CONFIG = holder.getConfig();
        holder.registerSaveListener((configHolder, config) -> {
            reset();
            return InteractionResult.SUCCESS;
        });
        holder.registerLoadListener((configHolder, config) -> {
            CONFIG = config;
            reset();
            return InteractionResult.SUCCESS;
        });
    }

    private static SocketedConfigData get() {
        if(CONFIG == null) init();
        return CONFIG;
    }

    //
    // Common
    //

    public static int maxSockets() {
        return get().common.maxSockets;
    }

    public static int maxSocketTier() {
        return get().common.maxSocketTier;
    }

    public static boolean gemsAreRemovable() {
        return get().common.gemsAreRemovable;
    }

    public static boolean destroyGemsOnRemoval() {
        return get().common.destroyGemsOnRemoval;
    }

    public static boolean enchantmentLock() {
        return get().common.enchantmentLock;
    }

    public static boolean onlyUseDefaults() {
        return get().common.onlyUseDefaults;
    }

    //
    // Socketable Items
    //

    public static String[] itemTypeDefinitions() {
        return get().socketableItems.itemTypesConfig.toArray(new String[0]);
    }

    public static boolean allowForcedItemTypes() {
        return get().socketableItems.allowForcedItemTypes;
    }

    //
    // Default Socket Acquisition
    //

    public static String[] socketRollCounts() {
        return get().addSockets.socketRollsConfig.toArray(new String[0]);
    }

    public static float socketRollBaseChance() {
        return get().addSockets.socketRollBaseChance;
    }

    public static float socketRollChancePerEnchantabilityTier() {
        return get().addSockets.socketRollChancePerEnchantabilityTier;
    }

    public static String[] socketRollChanceOverrides() {
        return get().addSockets.socketRollChanceByItemId.toArray(new String[0]);
    }

    public static float chanceOnMerchant() {
        return get().addSockets.chanceOnMerchant;
    }

    public static float chanceOnLootGen() {
        return get().addSockets.chanceOnLootGen;
    }

    public static float chanceOnMobDrop() {
        return get().addSockets.chanceOnMobDrop;
    }

    public static int maxSocketsOnMerchant() {
        return get().addSockets.maxSocketsOnMerchant;
    }

    public static int maxSocketsOnLootGen() {
        return get().addSockets.maxSocketsOnLootGen;
    }

    public static int maxSocketsOnMobDrop() {
        return get().addSockets.maxSocketsOnMobDrop;
    }

    public static int[] socketTierWeights() {
        return get().addSockets.socketTierWeights.stream().mapToInt(Integer::intValue).toArray();
    }

    public static boolean registerSocketItems() {
        return get().addSockets.registerSocketItems;
    }

    public static void reset() {
        SocketableConfig.reset();
        AddSocketsConfig.reset();
    }
}