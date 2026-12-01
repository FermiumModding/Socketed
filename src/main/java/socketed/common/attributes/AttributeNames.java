package socketed.common.attributes;

import java.util.HashMap;
import java.util.Map;

public abstract class AttributeNames {

    //Pairs of the 1.12 attribute name and the 1.20+ attribute id, shared between versions so either can be used in configs
    private static final String[][] NAMES = {
            {"generic.maxHealth", "minecraft:generic.max_health"},
            {"generic.followRange", "minecraft:generic.follow_range"},
            {"generic.knockbackResistance", "minecraft:generic.knockback_resistance"},
            {"generic.movementSpeed", "minecraft:generic.movement_speed"},
            {"generic.flyingSpeed", "minecraft:generic.flying_speed"},
            {"generic.attackDamage", "minecraft:generic.attack_damage"},
            {"generic.attackSpeed", "minecraft:generic.attack_speed"},
            {"generic.armor", "minecraft:generic.armor"},
            {"generic.armorToughness", "minecraft:generic.armor_toughness"},
            {"generic.luck", "minecraft:generic.luck"},
            {"horse.jumpStrength", "minecraft:horse.jump_strength"},
            {"zombie.spawnReinforcements", "minecraft:zombie.spawn_reinforcements"},
            {"generic.reachDistance", "forge:block_reach"},
            {"forge.swimSpeed", "forge:swim_speed"},
            {"socketed.durability", "socketed:durability"},
            {"socketed.experience", "socketed:experience"},
            {"socketed.tradecost", "socketed:trade_cost"}
    };

    private static final Map<String, String> RESOLVED = new HashMap<>();

    static {
        for(String[] pair : NAMES) {
            RESOLVED.put(pair[1], pair[0]);
            //Also accept vanilla ids without the namespace
            if(pair[1].startsWith("minecraft:")) RESOLVED.put(pair[1].substring("minecraft:".length()), pair[0]);
        }
    }

    /**
     * @return the attribute name used by this version for the given attribute name or id from any version, or the given name if unknown
     */
    public static String resolve(String name) {
        return RESOLVED.getOrDefault(name, name);
    }
}
