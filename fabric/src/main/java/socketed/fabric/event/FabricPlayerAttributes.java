package socketed.fabric.event;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import socketed.common.attributes.SocketedAttributes;
import socketed.fabric.mixin.AttributeSupplierAccessor;

import java.util.HashMap;
import java.util.Map;

public abstract class FabricPlayerAttributes {

    private static AttributeSupplier source = null;
    private static AttributeSupplier merged = null;

    /**
     * @return the given supplier with Socketed's attributes added, cached until the registered player supplier changes
     */
    public static synchronized AttributeSupplier withSocketedAttributes(AttributeSupplier original) {
        if(original == source && merged != null) return merged;

        Map<Attribute, AttributeInstance> instances = new HashMap<>(((AttributeSupplierAccessor)original).socketed$getInstances());
        for(Attribute attribute : SocketedAttributes.getAll()) {
            instances.computeIfAbsent(attribute, attr -> new AttributeInstance(attr, instance -> {}));
        }
        source = original;
        merged = new AttributeSupplier(instances);
        return merged;
    }
}
