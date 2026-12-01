package socketed.common.config;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

public abstract class VanillaItemTypes {

    public static Map<String, Predicate<Item>> create() {
        Map<String, Predicate<Item>> types = new LinkedHashMap<>();
        types.put("HELMET", v -> v instanceof ItemArmor && ((ItemArmor)v).armorType.equals(EntityEquipmentSlot.HEAD));
        types.put("CHESTPLATE", v -> v instanceof ItemArmor && ((ItemArmor)v).armorType.equals(EntityEquipmentSlot.CHEST));
        types.put("LEGGINGS", v -> v instanceof ItemArmor && ((ItemArmor)v).armorType.equals(EntityEquipmentSlot.LEGS));
        types.put("BOOTS", v -> v instanceof ItemArmor && ((ItemArmor)v).armorType.equals(EntityEquipmentSlot.FEET));
        types.put("SWORD", v -> v instanceof ItemSword);
        types.put("FISHING_ROD", v -> v instanceof ItemFishingRod);
        types.put("BOW", v -> v instanceof ItemBow);
        types.put("AXE", v -> v instanceof ItemAxe);
        types.put("PICKAXE", v -> v instanceof ItemPickaxe);
        types.put("HOE", v -> v instanceof ItemHoe);
        types.put("SHOVEL", v -> v instanceof ItemSpade);
        types.put("SHIELD", v -> v instanceof ItemShield);
        return types;
    }
}
