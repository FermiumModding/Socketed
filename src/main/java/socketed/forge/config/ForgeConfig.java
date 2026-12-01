package socketed.forge.config;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import socketed.Socketed;
import socketed.SocketedCommon;
import socketed.common.config.SocketedConfig;

@Config(modid = SocketedCommon.MODID, name = SocketedCommon.MODNAME, category = "")
public class ForgeConfig {

    @Config.Name("Common")
    public static Common COMMON = new Common();

    @Config.Name("Client")
    public static Client CLIENT = new Client();

    @Config.Name("Socketable Items")
    public static SocketableItems SOCKETABLES = new SocketableItems();

    @Config.Name("Default Socket Acquisition")
    public static AddSockets ADD_SOCKETS = new AddSockets();

    public static class Common {

        @Config.Comment(
                "Maximum amount of sockets any item can have" + "\n" +
                "Warning: Lowering this value can cause already existing items to lose excess sockets")
        @Config.Name("Max Sockets")
        @Config.RangeInt(min = 1, max = 8)
        @Config.RequiresMcRestart
        public int maxSockets = 8;

        @Config.Comment(
                "Maximum tier possible for tiered sockets" + "\n" +
                "Warning: If you change this value from default you will want to supply your own textures and language files")
        @Config.Name("Max Socket Tier")
        @Config.RangeInt(min = 0, max = 5)
        @Config.RequiresMcRestart
        public int maxSocketTier = 3;

        @Config.Comment("If set to false, gems can only be placed into sockets, not removed")
        @Config.Name("Removable Gems")
        public boolean gemsAreRemovable = true;

        @Config.Comment("If Removable Gems is enabled, destroys the gem on removal instead of returning it to the player")
        @Config.Name("Destructive Gem Removal")
        public boolean destroyGemsOnRemoval = false;

        @Config.Comment("If enabled, Socketed will attempt to prevent items with sockets from being enchanted, and enchanted items from getting sockets")
        @Config.Name("Enchantment Lock")
        public boolean enchantmentLock = false;

        @Config.Comment("Only loads gem effects from built-in default effects including from addons, disable this when creating your own effects")
        @Config.Name("Only Use Default Effects")
        public boolean onlyUseDefaults = true;
    }

    public static class Client {
        //Unused currently
    }

    public static class SocketableItems {

        @Config.Comment(
                "Defaults are predefined item types that can receive sockets, remove the entry to disable" + "\n" +
                "Additional item types can be defined to allow for socketing other items" + "\n" +
                "Additional Types Pattern: <TYPENAME>;<MATCHER>;<Values>" + "\n" +
                "Available Matchers:" + "\n" +
                "  ITEMID: matches exact item ids, comma separated, such as minecraft:stick,minecraft:blaze_rod" + "\n" +
                "  MODID: matches all items from the given mod ids, comma separated, such as spartanweaponry,spartanfire" + "\n" +
                "  CLASS: matches items that are an instance of the given classes, comma separated, such as net.minecraft.item.ItemTool" + "\n" +
                "  REGEX: matches item ids against a single regex, use | for alternatives" + "\n" +
                "If an item matches multiple entries, the first one in this list is used")
        @Config.Name("Socketable Item Type Definitions")
        public String[] itemTypesConfig = {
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
                "SHIELD",
                //"BATTLEAXE;REGEX;(mujmajnkraftsbettersurvival\\:item.*battleaxe)|(spartan(defiled|fire|weaponry)\\:battleaxe.*)",
                //"BS_WEAPON;REGEX;mujmajnkraftsbettersurvival\\:item.*(dagger|nunchaku|hammer|battleaxe)",
                //"SW_CROSSBOW;REGEX;spartan(defiled|fire|weaponry)\\:crossbow.*"
        };

        @Config.Comment("If socketable item type definitions added by addon mods should be used")
        @Config.Name("Allow Forced Socketable Item Types")
        public boolean allowForcedItemTypes = true;
    }

    public static class AddSockets {

        @Config.Comment(
                "Default amount of rolls for item types defined in Socketable Items config" + "\n" +
                "Format: <TYPENAME>,<Rolls>")
        @Config.Name("Socketable Item Type Rolls")
        public String[] socketRollsConfig = {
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
        };

        @Config.Comment("Base chance when rolling sockets")
        @Config.Name("Socket Rolls Base Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public float socketRollBaseChance = 0.2F;

        @Config.Comment(
                "Minecraft uses Material Enchantability to determine EnchantabilityTier to roll enchantments" + "\n" +
                "EnchantabilityTier (0-7) = MaterialEnchantability / 4" + "\n" +
                "Socket roll chance = Base Chance + EnchantabilityTier * Tier Chance Multiplier")
        @Config.Name("Socket Rolls Tier Chance Multiplier")
        @Config.RangeDouble(min = 0, max = 1)
        public float socketRollChancePerEnchantabilityTier = 0.08F;

        @Config.Comment(
                "Define items here to override the roll chance calculation determined by material enchantability" + "\n" +
                "Format: <MODID:ItemID>,<RollChance>")
        @Config.Name("Socket Rolls Chance Overrides")
        public String[] socketRollChanceByItemId = {
                "iceandfire:armor_silver_metal_helmet, 0.2",
                "iceandfire:armor_silver_metal_chestplate, 0.2",
                "iceandfire:armor_silver_metal_leggings, 0.2",
                "iceandfire:armor_silver_metal_boots, 0.2"
        };

        @Config.Comment("Base chance for items sold by villagers to attempt to roll with sockets")
        @Config.Name("Merchant Socket Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public float chanceOnMerchant = 0.2F;

        @Config.Comment("Base chance for items generated by general loot pools (excluding pre-defined socketed items) to attempt to roll with sockets")
        @Config.Name("General Loot Socket Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public float chanceOnLootGen = 0.2F;

        @Config.Comment("Base chance for items generated by mob loot pools to attempt to roll with sockets")
        @Config.Name("Mob Loot Socket Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public float chanceOnMobDrop = 0.2F;

        @Config.Comment("How many sockets an item sold by villagers can roll at maximum")
        @Config.Name("Merchant Max Sockets")
        @Config.RangeInt(min = 0)
        public int maxSocketsOnMerchant = 2;

        @Config.Comment("How many sockets an item generated by general loot pools (excluding pre-defined socketed items) can roll at maximum")
        @Config.Name("General Loot Max Sockets")
        @Config.RangeInt(min = 0)
        public int maxSocketsOnLootGen = 4;

        @Config.Comment("How many sockets an item generated by mob loot pools can roll at maximum")
        @Config.Name("Mob Loot Max Sockets")
        @Config.RangeInt(min = 0)
        public int maxSocketsOnMobDrop = 6;

        @Config.Comment("Weighted chance for each tier of sockets to be picked when rolling on items (0, 1, 2, 3)")
        @Config.Name("Socket Tier Weights")
        public int[] socketTierWeights = {3, 5, 2, 1};

        @Config.Comment("Registers Socket items and recipes to allow adding sockets to existing items")
        @Config.Name("Register Socket Items")
        public boolean registerSocketItems = true;
    }

    @Mod.EventBusSubscriber(modid = SocketedCommon.MODID)
    private static class EventHandler {

        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if(event.getModID().equals(SocketedCommon.MODID)) {
                ConfigManager.sync(SocketedCommon.MODID, Config.Type.INSTANCE);
                SocketedConfig.reset();
            }
        }
    }
}