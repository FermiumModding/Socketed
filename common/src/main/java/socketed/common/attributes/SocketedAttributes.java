package socketed.common.attributes;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import socketed.common.init.RegistryEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SocketedAttributes {

    private static final List<RegistryEntry<? extends Attribute>> ATTRIBUTES = new ArrayList<>();

    private static final RegistryEntry<Attribute> DURABILITY = register("durability", () -> new RangedAttribute("attribute.name.socketed.durability", 1.0D, 0.0D, 1000.0D).setSyncable(true));
    private static final RegistryEntry<Attribute> EXPERIENCE = register("experience", () -> new RangedAttribute("attribute.name.socketed.experience", 0.0D, -Double.MAX_VALUE, Double.MAX_VALUE).setSyncable(true));
    private static final RegistryEntry<Attribute> TRADE_COST = register("trade_cost", () -> new RangedAttribute("attribute.name.socketed.tradecost", 0.0D, -Double.MAX_VALUE, Double.MAX_VALUE).setSyncable(true));

    private static RegistryEntry<Attribute> register(String name, java.util.function.Supplier<Attribute> factory) {
        RegistryEntry<Attribute> entry = new RegistryEntry<>(name, factory);
        ATTRIBUTES.add(entry);
        return entry;
    }

    public static Attribute durability() {
        return DURABILITY.get();
    }

    public static Attribute experience() {
        return EXPERIENCE.get();
    }

    public static Attribute tradeCost() {
        return TRADE_COST.get();
    }

    public static List<RegistryEntry<? extends Attribute>> getEntries() {
        return Collections.unmodifiableList(ATTRIBUTES);
    }

    /**
     * @return all attributes added to players
     */
    public static List<Attribute> getAll() {
        List<Attribute> list = new ArrayList<>();
        for(RegistryEntry<? extends Attribute> entry : ATTRIBUTES) list.add(entry.get());
        return list;
    }
}
