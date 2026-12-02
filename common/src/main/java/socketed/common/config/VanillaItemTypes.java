package socketed.common.config;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

public abstract class VanillaItemTypes {

    public static Map<String, Predicate<Item>> create() {
        Map<String, Predicate<Item>> types = new LinkedHashMap<>();
        types.put("HELMET", v -> v instanceof ArmorItem && ((ArmorItem)v).getEquipmentSlot() == EquipmentSlot.HEAD);
        types.put("CHESTPLATE", v -> v instanceof ArmorItem && ((ArmorItem)v).getEquipmentSlot() == EquipmentSlot.CHEST);
        types.put("LEGGINGS", v -> v instanceof ArmorItem && ((ArmorItem)v).getEquipmentSlot() == EquipmentSlot.LEGS);
        types.put("BOOTS", v -> v instanceof ArmorItem && ((ArmorItem)v).getEquipmentSlot() == EquipmentSlot.FEET);
        types.put("SWORD", v -> v instanceof SwordItem);
        types.put("FISHING_ROD", v -> v instanceof FishingRodItem);
        types.put("BOW", v -> v instanceof BowItem);
        types.put("AXE", v -> v instanceof AxeItem);
        types.put("PICKAXE", v -> v instanceof PickaxeItem);
        types.put("HOE", v -> v instanceof HoeItem);
        types.put("SHOVEL", v -> v instanceof ShovelItem);
        types.put("SHIELD", v -> v instanceof ShieldItem);
        return types;
    }
}
