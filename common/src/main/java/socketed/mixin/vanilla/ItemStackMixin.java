package socketed.mixin.vanilla;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import socketed.api.common.socketable.ISocketable;
import socketed.api.common.socketable.ISocketableHolder;
import socketed.api.common.socketable.Socketable;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketed.common.attributes.SocketedAttributes;
import socketed.common.config.SocketedConfig;
import socketed.common.socket.gem.effect.AttributeGemEffect;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements ISocketableHolder {

    @Unique
    private Socketable socketed$socketable = null;
    @Unique
    private CompoundTag socketed$socketableSource = null;

    @Override
    public Socketable socketed$getSocketable() {
        return this.socketed$socketable;
    }

    @Override
    public CompoundTag socketed$getSocketableSource() {
        return this.socketed$socketableSource;
    }

    @Override
    public void socketed$setSocketable(Socketable socketable, CompoundTag source) {
        this.socketed$socketable = socketable;
        this.socketed$socketableSource = source;
    }

    @Shadow public abstract boolean isDamageableItem();
    @Shadow public abstract int getMaxDamage();

    @ModifyVariable(
            method = "hurt",
            at = @At(value = "HEAD"),
            argsOnly = true
    )
    private int socketed_vanillaItemStack_hurt(int amount, int amountArg, RandomSource rand, @Nullable ServerPlayer player) {
        if(player == null) return amount;
        if(!this.isDamageableItem()) return amount;
        
        AttributeInstance instance = player.getAttribute(SocketedAttributes.durability());
        if(instance == null) return amount;
        
        float durabilityAttribute = (float)instance.getValue();

        //Avoid math problems. With -100% durability and lower the item just breaks gg
        if(durabilityAttribute <= 0) return this.getMaxDamage();

        //With low integer values of amount (amount is always 1 for tools/weapons), this calc can fail bc of truncation
        float theoreticalNewAmount = (float)amount / durabilityAttribute;
        //Sanity check
        if(!Float.isFinite(theoreticalNewAmount)) return amount;
        int actualNewAmount = (int)theoreticalNewAmount;
        //So we just do some rng magic to fix it (same method as furnace xp calculation, way faster than what Unbreaking does)
        //(this is bernoulli, unbreaking does an approximately normal distribution)
        if(rand.nextFloat() < theoreticalNewAmount - actualNewAmount) {
            actualNewAmount++;
        }
        //Note: different to unbreaking we don't differentiate between armor and tools/weapons
        return Math.max(0, actualNewAmount);
    }
    
    /**
     * Handling for Damage/Speed/Reach Attributes for hand slots and Armor/Armor Toughness for body slots
     * Damage/Speed/Reach when socketed on either hand need to only apply modifiers to the Mainhand EquipmentSlot
     * In order to work around Vanilla handling of attacking and for compat with offhand attack mods
     * Technically makes it not possible to apply those attributes as "Mainhand Only" or "Offhand Only" but our abilities are limited for compat
     * "Mainhand Only" or "Offhand Only" for non-Damage/Speed/Reach attribute effects or non-attribute effects is still possible
     * Armor/Armor Toughness needs to be applied as attribute specific to the slot for compat with slot-specific mods
     */
    @ModifyReturnValue(
            method = "getAttributeModifiers",
            at = @At("RETURN")
    )
    private Multimap<Attribute, AttributeModifier> socketed_vanillaItemStack_getAttributeModifiers(Multimap<Attribute, AttributeModifier> original, EquipmentSlot slot) {
        ItemStack stack = (ItemStack)(Object)this;
        if(stack.isEmpty()) return original;

        boolean isHand = slot == EquipmentSlot.MAINHAND;
        boolean isBody = slot.getType() == EquipmentSlot.Type.ARMOR;
        if(!isHand && !isBody) return original;

        EquipmentSlot defaultSlot = LivingEntity.getEquipmentSlotForItem(stack);
        if(defaultSlot != slot) return original;

        ISocketable cap = SocketableHandler.get(stack);
        if(cap == null || cap.getGemCount() <= 0) return original;

        Multimap<Attribute, AttributeModifier> modified = HashMultimap.create(original);
        List<Attribute> allowedAttributes = isHand ? AttributeGemEffect.getHandAttributes() : AttributeGemEffect.getBodyAttributes();
        ISlotType slotType = isHand ? SocketedSlotTypes.HAND : SocketedSlotTypes.fromEquipmentSlot(slot);

        for(GenericGemEffect effect : cap.getAllActiveEffects(slotType)) {
            if(!(effect instanceof AttributeGemEffect)) continue;
            AttributeGemEffect attrEffect = (AttributeGemEffect)effect;
            AttributeModifier modifier = attrEffect.getModifier();
            Attribute attribute = attrEffect.getAttribute();
            if(modifier == null || attribute == null) continue;
            if(allowedAttributes.contains(attribute)) {
                modified.put(attribute, modifier);
            }
        }
        return modified;
    }

    @Inject(
            method = "isEnchantable",
            at = @At("HEAD"),
            cancellable = true
    )
    private void socketed_vanillaItemStack_isEnchantable(CallbackInfoReturnable<Boolean> cir) {
        if(SocketedConfig.enchantmentLock()) {
            if(((ItemStack)(Object)this).getMaxStackSize() == 1) {
                ISocketable cap = SocketableHandler.get((ItemStack)(Object)this);
                if(cap != null && cap.getSocketCount() > 0) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}