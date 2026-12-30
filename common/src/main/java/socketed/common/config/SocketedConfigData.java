package socketed.common.config;

import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.JsonArray;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.JsonObject;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.annotation.Deserializer;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.impl.POJODeserializer;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import socketed.SocketedCommon;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

@Config(name = SocketedCommon.MODID)
public class SocketedConfigData implements ConfigData {

    @ConfigEntry.Gui.CollapsibleObject(startExpanded = true)
    public Common common = new Common();

    @ConfigEntry.Gui.CollapsibleObject
    public SocketableItems socketableItems = new SocketableItems();

    @ConfigEntry.Gui.CollapsibleObject
    public AddSockets addSockets = new AddSockets();

    public static class Common {

        @Comment("Maximum amount of sockets any item can have\n" +
                "Warning: Lowering this value can cause already existing items to lose excess sockets\n" +
                "Requires a restart")
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.Gui.RequiresRestart
        @ConfigEntry.BoundedDiscrete(min = 1, max = 8)
        public int maxSockets = 8;

        @Comment("Maximum tier possible for tiered sockets\n" +
                "Warning: If you change this value from default you will want to supply your own textures and language files\n" +
                "Requires a restart")
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.Gui.RequiresRestart
        @ConfigEntry.BoundedDiscrete(min = 0, max = 5)
        public int maxSocketTier = 3;

        @Comment("If set to false, gems can only be placed into sockets, not removed")
        @ConfigEntry.Gui.Tooltip
        public boolean gemsAreRemovable = true;

        @Comment("If Removable Gems is enabled, destroys the gem on removal instead of returning it to the player")
        @ConfigEntry.Gui.Tooltip
        public boolean destroyGemsOnRemoval = false;

        @Comment("If enabled, Socketed will attempt to prevent items with sockets from being enchanted, and enchanted items from getting sockets")
        @ConfigEntry.Gui.Tooltip
        public boolean enchantmentLock = false;

        @Comment("Only loads gem effects from built-in default effects including from addons, disable this when creating your own effects")
        @ConfigEntry.Gui.Tooltip
        public boolean onlyUseDefaults = true;
    }

    public static class SocketableItems {

        @Comment("Defaults are predefined item types that can receive sockets, remove the entry to disable\n" +
                "Additional item types can be defined to allow for socketing other items\n" +
                "Additional Types Pattern: <TYPENAME>;<MATCHER>;<Values>\n" +
                "Available Matchers:\n" +
                "  ITEMID: matches exact item ids, comma separated, such as minecraft:stick,minecraft:blaze_rod\n" +
                "  MODID: matches all items from the given mod ids, comma separated, such as spartanweaponry,spartanfire\n" +
                "  CLASS: matches items that are an instance of the given classes, comma separated, such as net.minecraft.world.item.DiggerItem\n" +
                "  REGEX: matches item ids against a single regex, use | for alternatives\n" +
                "If an item matches multiple entries, the first one in this list is used")
        @ConfigEntry.Gui.Tooltip
        public List<String> itemTypesConfig = new ArrayList<>(Arrays.asList(
                "HELMET",
                "CHESTPLATE",
                "LEGGINGS",
                "BOOTS",
                "SWORD",
                "FISHING_ROD",
                "BOW",
                "AXE",
                "PICKAXE",
                "HOE",
                "SHOVEL",
                "SHIELD"
        ));

        @Comment("If socketable item type definitions added by addon mods should be used")
        @ConfigEntry.Gui.Tooltip
        public boolean allowForcedItemTypes = true;

        @Deserializer
        public static SocketableItems deserialize(JsonObject json) {
            return unpackReplacingLists(new SocketableItems(), json);
        }
    }

    public static class AddSockets {

        @Comment("Default amount of rolls for item types defined in Socketable Items config\n" +
                "Format: <TYPENAME>,<Rolls>")
        @ConfigEntry.Gui.Tooltip
        public List<String> socketRollsConfig = new ArrayList<>(Arrays.asList(
                "HELMET, 5",
                "CHESTPLATE, 5",
                "LEGGINGS, 5",
                "BOOTS, 5",
                "SWORD, 5",
                "BOW, 1",
                "AXE, 3",
                "PICKAXE, 1",
                "SHOVEL, 1",
                "SHIELD, 5"
        ));

        @Comment("Base chance when rolling sockets (0.0 - 1.0)")
        @ConfigEntry.Gui.Tooltip
        public float socketRollBaseChance = 0.2F;

        @Comment("Minecraft uses Material Enchantability to determine EnchantabilityTier to roll enchantments\n" +
                "EnchantabilityTier (0-7) = MaterialEnchantability / 4\n" +
                "Socket roll chance = Base Chance + EnchantabilityTier * Tier Chance Multiplier (0.0 - 1.0)")
        @ConfigEntry.Gui.Tooltip
        public float socketRollChancePerEnchantabilityTier = 0.08F;

        @Comment("Define items here to override the roll chance calculation determined by material enchantability\n" +
                "Format: <MODID:ItemID>,<RollChance>")
        @ConfigEntry.Gui.Tooltip
        public List<String> socketRollChanceByItemId = new ArrayList<>(Arrays.asList(
                "iceandfire:armor_silver_metal_helmet, 0.2",
                "iceandfire:armor_silver_metal_chestplate, 0.2",
                "iceandfire:armor_silver_metal_leggings, 0.2",
                "iceandfire:armor_silver_metal_boots, 0.2"
        ));

        @Comment("Base chance for items sold by villagers to attempt to roll with sockets (0.0 - 1.0)")
        @ConfigEntry.Gui.Tooltip
        public float chanceOnMerchant = 0.2F;

        @Comment("Base chance for items generated by general loot pools (excluding pre-defined socketed items) to attempt to roll with sockets (0.0 - 1.0)")
        @ConfigEntry.Gui.Tooltip
        public float chanceOnLootGen = 0.2F;

        @Comment("Base chance for items generated by mob loot pools to attempt to roll with sockets (0.0 - 1.0)")
        @ConfigEntry.Gui.Tooltip
        public float chanceOnMobDrop = 0.2F;

        @Comment("How many sockets an item sold by villagers can roll at maximum")
        @ConfigEntry.Gui.Tooltip
        public int maxSocketsOnMerchant = 2;

        @Comment("How many sockets an item generated by general loot pools (excluding pre-defined socketed items) can roll at maximum")
        @ConfigEntry.Gui.Tooltip
        public int maxSocketsOnLootGen = 4;

        @Comment("How many sockets an item generated by mob loot pools can roll at maximum")
        @ConfigEntry.Gui.Tooltip
        public int maxSocketsOnMobDrop = 6;

        @Comment("Weighted chance for each tier of sockets to be picked when rolling on items (0, 1, 2, 3)")
        @ConfigEntry.Gui.Tooltip
        public List<Integer> socketTierWeights = new ArrayList<>(Arrays.asList(3, 5, 2, 1));

        @Comment("Registers Socket items and recipes to allow adding sockets to existing items\n" +
                "Requires a restart")
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.Gui.RequiresRestart
        public boolean registerSocketItems = true;

        @Deserializer
        public static AddSockets deserialize(JsonObject json) {
            return unpackReplacingLists(new AddSockets(), json);
        }
    }

    /**
     * Jankson adds a list's entries from the file to the ones the field already has instead of replacing them.
     * With defaults in the field every load put them in front of the file's entries again, so the lists grew on every start,
     * and removing or changing a default entry in the file did nothing.
     * Clearing the lists the file has before unpacking makes the file's entries the only ones, lists missing in the file keep their defaults.
     */
    private static <T> T unpackReplacingLists(T config, JsonObject json) {
        for(Field field : config.getClass().getFields()) {
            if(!List.class.isAssignableFrom(field.getType()) || !(json.get(field.getName()) instanceof JsonArray)) continue;
            try {
                ((List<?>)field.get(config)).clear();
            }
            catch(IllegalAccessException exception) {
                SocketedCommon.LOGGER.warn("Socketed config can't clear defaults of list {}", field.getName(), exception);
            }
        }
        POJODeserializer.unpackObject(config, json);
        return config;
    }

    @Override
    public void validatePostLoad() {
        this.common.maxSockets = Math.max(1, Math.min(8, this.common.maxSockets));
        this.common.maxSocketTier = Math.max(0, Math.min(5, this.common.maxSocketTier));
        this.addSockets.socketRollBaseChance = clamp01(this.addSockets.socketRollBaseChance);
        this.addSockets.socketRollChancePerEnchantabilityTier = clamp01(this.addSockets.socketRollChancePerEnchantabilityTier);
        this.addSockets.chanceOnMerchant = clamp01(this.addSockets.chanceOnMerchant);
        this.addSockets.chanceOnLootGen = clamp01(this.addSockets.chanceOnLootGen);
        this.addSockets.chanceOnMobDrop = clamp01(this.addSockets.chanceOnMobDrop);
        this.addSockets.maxSocketsOnMerchant = Math.max(0, this.addSockets.maxSocketsOnMerchant);
        this.addSockets.maxSocketsOnLootGen = Math.max(0, this.addSockets.maxSocketsOnLootGen);
        this.addSockets.maxSocketsOnMobDrop = Math.max(0, this.addSockets.maxSocketsOnMobDrop);
        if(this.addSockets.socketTierWeights == null) this.addSockets.socketTierWeights = new ArrayList<>();
        this.addSockets.socketTierWeights.replaceAll(weight -> weight == null ? 0 : Math.max(0, weight));
        this.cleanRepeatedEntries();
    }

    /**
     * Config files written before lists were loaded correctly have the defaults repeated in front of the actual entries, clean those up
     */
    private void cleanRepeatedEntries() {
        removeDuplicates(this.socketableItems.itemTypesConfig);
        removeDuplicates(this.addSockets.socketRollsConfig);
        removeDuplicates(this.addSockets.socketRollChanceByItemId);

        //One weight per tier, any more would all count as the highest tier
        List<Integer> weights = this.addSockets.socketTierWeights;
        List<Integer> defaults = new AddSockets().socketTierWeights;
        int tiers = this.common.maxSocketTier + 1;
        while(weights.size() > tiers && weights.size() > defaults.size() && weights.subList(0, defaults.size()).equals(defaults)) {
            weights.subList(0, defaults.size()).clear();
        }
        if(weights.size() > tiers) weights.subList(0, weights.size() - tiers).clear();
    }

    private static void removeDuplicates(List<String> list) {
        if(list == null) return;
        List<String> unique = new ArrayList<>(new LinkedHashSet<>(list));
        list.clear();
        list.addAll(unique);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}