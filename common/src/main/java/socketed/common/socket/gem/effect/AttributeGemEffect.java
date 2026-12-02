package socketed.common.socket.gem.effect;

import com.google.gson.annotations.SerializedName;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketed.api.socket.gem.util.RandomValueRange;
import socketed.common.attributes.AttributeNames;
import socketed.platform.Services;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class AttributeGemEffect extends GenericGemEffect {

    public static final String TYPE_NAME = "Attribute";
    public static final String MODIFIER_NAME = SocketedCommon.MODID + "GemEffect";
    
    @SerializedName("Attribute Name")
    private final String attributeName;

    @SerializedName("Modifier Amount")
    private final RandomValueRange amountRange;

    @SerializedName("Modifier Operation")
    private final Integer operation;
    
    private transient AttributeModifier modifier = null;
    private transient Attribute attribute = null;

    public AttributeGemEffect(ISlotType slotType, String attribute, RandomValueRange amountRange, int operation) {
        super(slotType);
        this.attributeName = attribute;
        this.amountRange = amountRange;
        this.operation = operation;
    }

    public AttributeGemEffect(AttributeGemEffect effect) {
        super(effect.getSlotType());
        this.attributeName = effect.attributeName;
        this.amountRange = effect.amountRange;
        this.operation = effect.operation;
        this.attribute = effect.attribute;

        //Only instantiated AttributeGemEffects have a valid modifier
        this.modifier = new AttributeModifier(UUID.randomUUID(), MODIFIER_NAME, this.amountRange.generateValue(), AttributeModifier.Operation.fromValue(this.operation));
    }
    
    /**
     * @return the attribute id for this version, configs can use the name or id from any version
     */
    @Nonnull
    public String getAttributeName() {
        return AttributeNames.resolve(this.attributeName);
    }
    
    /**
     * @return the registered attribute for this effect, or null if it does not exist
     */
    @Nullable
    public Attribute getAttribute() {
        if(this.attribute == null) {
            ResourceLocation id = ResourceLocation.tryParse(this.getAttributeName());
            if(id != null) this.attribute = BuiltInRegistries.ATTRIBUTE.get(id);
        }
        return this.attribute;
    }

    @Nonnull
    public RandomValueRange getAmountRange() {
        return this.amountRange;
    }

    public int getOperation() {
        return this.operation;
    }

    @Nullable
    public AttributeModifier getModifier() {
        return this.modifier;
    }
    
    @Nonnull
    @Override
    public Component getTooltip(boolean onItem) {
        //TODO: merge with RandomValueRange.getTooltip(operation)
        Attribute attr = this.getAttribute();
        Component attributeName = Component.translatable(attr == null ? this.getAttributeName() : attr.getDescriptionId());
        if(onItem) {
            AttributeModifier modifier = this.getModifier();
            if(modifier == null) return Component.empty();
            int operation = modifier.getOperation().toValue();
            double amount = modifier.getAmount() * (operation == 0 ? 1.0D : 100.0D);
            if(amount > 0.0D) return Component.translatable("attribute.modifier.plus." + operation, ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(amount), attributeName);
            else if(amount < 0.0D) return Component.translatable("attribute.modifier.take." + operation, ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(-amount), attributeName);
            else return Component.empty();
        }
        else {
            if(this.getAmountRange().getMax() == this.getAmountRange().getMin()) {
                double amount = this.getAmountRange().getMin() * (this.getOperation() == 0 ? 1.0D : 100.0D);
                if(amount > 0.0D) return Component.translatable("attribute.modifier.plus." + this.getOperation(), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(amount), attributeName);
                else if(amount < 0.0D) return Component.translatable("attribute.modifier.take." + this.getOperation(), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(-amount), attributeName);
                else return Component.empty();
            }
            else {
                double min = this.getAmountRange().getMin() * (this.getOperation() == 0 ? 1.0D : 100.0D);
                double max = this.getAmountRange().getMax() * (this.getOperation() == 0 ? 1.0D : 100.0D);
                if(min >= 0.0D) return Component.translatable("socketed.modifier.plus.plus." + this.getOperation(), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(min), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(max), attributeName);
                else if(max >= 0.0D) return Component.translatable("socketed.modifier.take.plus." + this.getOperation(), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(-min), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(max), attributeName);
                else return Component.translatable("socketed.modifier.take.take." + this.getOperation(), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(-min), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(-max), attributeName);
            }
        }
    }
    
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }
    
    @Override
    public AttributeGemEffect instantiate() {
        return new AttributeGemEffect(this);
    }

    private static List<Attribute> handSkipAttributes = null;
    private static final List<Attribute> bodySkipAttributes = Collections.unmodifiableList(Arrays.asList(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS));

    /**
     * @return attributes that are applied as item modifiers when socketed on a hand item
     */
    public static List<Attribute> getHandAttributes() {
        if(handSkipAttributes == null) {
            List<Attribute> attributes = new ArrayList<>(Arrays.asList(Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED));
            Attribute reach = Services.PLATFORM.getReachAttribute();
            if(reach != null) attributes.add(reach);
            handSkipAttributes = Collections.unmodifiableList(attributes);
        }
        return handSkipAttributes;
    }

    /**
     * @return attributes that are applied as item modifiers when socketed on an armor item
     */
    public static List<Attribute> getBodyAttributes() {
        return bodySkipAttributes;
    }

    @Override
    public void onEquip(Player player, ItemStack stack) {
        if(this.modifier == null) return;
        Attribute attr = this.getAttribute();
        if(attr == null) return;
        AttributeInstance attrInstance = player.getAttribute(attr);
        if(attrInstance == null) return;

        if(this.isAppliedByItem(attr, stack)) return;

        if(!attrInstance.hasModifier(this.modifier)) {
            attrInstance.addTransientModifier(this.modifier);
        }
    }

    @Override
    public void onUnequip(Player player, ItemStack stack) {
        if(this.modifier == null) return;
        Attribute attr = this.getAttribute();
        if(attr == null) return;
        AttributeInstance attrInstance = player.getAttribute(attr);
        if(attrInstance == null) return;

        if(this.isAppliedByItem(attr, stack)) return;

        if(attrInstance.hasModifier(this.modifier)) {
            attrInstance.removeModifier(this.modifier);
        }
    }

    /**
     * Damage/Speed/Reach Attributes on main hand items are applied by ItemStackMixin for proper handling/compat with offhand mods
     * Armor/Armor Toughness Attributes on armor are applied by ItemStackMixin for proper handling/compat with slot-specific mods
     * Anything else is applied here, such as attack damage on a helmet or a shield
     * @return if ItemStackMixin applies the given attribute for this effect on the given stack
     */
    private boolean isAppliedByItem(Attribute attribute, ItemStack stack) {
        EquipmentSlot stackSlot = LivingEntity.getEquipmentSlotForItem(stack);
        if(getHandAttributes().contains(attribute)) {
            return this.slotType.isSlotValid(SocketedSlotTypes.HAND) && stackSlot == EquipmentSlot.MAINHAND;
        }
        if(getBodyAttributes().contains(attribute)) {
            return this.slotType.isSlotValid(SocketedSlotTypes.BODY) && stackSlot.getType() == EquipmentSlot.Type.ARMOR;
        }
        return false;
    }

    /**
     * AttributeName: Required
     * AmountRage: Required
     * Operation: Required
     */
    @Override
    public boolean validate() {
        if(super.validate()) {
            if(this.attributeName == null || this.attributeName.isEmpty()) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, attribute name null or empty");
            else if(this.amountRange == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.attributeName + ", amount range invalid");
            else if(this.operation == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.attributeName + ", operation must be defined");
            else if(this.operation < 0 || this.operation > 2) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.attributeName + ", operation must be 0, 1, or 2");
            else if(this.getAttribute() == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, " + this.attributeName + ", attribute does not exist");
            else return true;
        }
        return false;
    }
    
    @Override
    public CompoundTag writeToNBT() {
        CompoundTag nbt = new CompoundTag();
        if(this.modifier != null) {
            nbt.putString("UUID", this.modifier.getId().toString());
            nbt.putDouble("Amount", this.modifier.getAmount());
        }
        return nbt;
    }
    
    @Override
    public void readFromNBT(CompoundTag nbt) {
        if(nbt.contains("UUID")) {
            this.modifier = new AttributeModifier(UUID.fromString(nbt.getString("UUID")), MODIFIER_NAME, nbt.getDouble("Amount"), AttributeModifier.Operation.fromValue(this.operation));
        }
    }
}
