package socketed.common.attributes;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SocketedAttributes {
    private static final IAttribute DURABILITY = (new RangedAttribute(null, "socketed.durability", 1.0D, 0.0D, 1000.0)).setDescription("Durability").setShouldWatch(true);
    private static final IAttribute EXPERIENCE = (new RangedAttribute(null, "socketed.experience", 0.0D, -Double.MAX_VALUE, Double.MAX_VALUE)).setDescription("Experience").setShouldWatch(true);
    private static final IAttribute TRADE_COST = (new RangedAttribute(null, "socketed.tradecost", 0.0D, -Double.MAX_VALUE, Double.MAX_VALUE)).setDescription("Trade Costs").setShouldWatch(true);

    public static IAttribute durability() {
        return DURABILITY;
    }

    public static IAttribute experience() {
        return EXPERIENCE;
    }

    public static IAttribute tradeCost() {
        return TRADE_COST;
    }

    /**
     * @return all attributes added to players
     */
    public static List<IAttribute> getAll() {
        return Collections.unmodifiableList(Arrays.asList(DURABILITY, EXPERIENCE, TRADE_COST));
    }
}
