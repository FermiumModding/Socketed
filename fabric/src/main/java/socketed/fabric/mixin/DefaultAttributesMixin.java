package socketed.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import socketed.fabric.event.FabricPlayerAttributes;

/**
 * Adds Socketed's attributes on top of whatever player supplier is registered, instead of replacing it,
 * so mods that register their own player supplier don't drop our attributes or have theirs dropped
 * DefaultAttributes is built before mod init, so this is applied when entities are created instead
 */
@Mixin(DefaultAttributes.class)
public abstract class DefaultAttributesMixin {

    @ModifyReturnValue(
            method = "getSupplier",
            at = @At("RETURN")
    )
    private static AttributeSupplier socketed_fabricDefaultAttributes_getSupplier(AttributeSupplier original, EntityType<? extends LivingEntity> type) {
        if(type != EntityType.PLAYER || original == null) return original;
        return FabricPlayerAttributes.withSocketedAttributes(original);
    }
}
