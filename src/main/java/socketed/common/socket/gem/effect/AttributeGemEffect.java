package socketed.common.socket.gem.effect;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import socketed.SocketedCommon;
import socketed.common.attributes.AttributeNames;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketed.api.socket.gem.util.RandomValueRange;
import socketed.platform.Services;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class AttributeGemEffect extends GenericGemEffect {

    public static final String TYPE_NAME = "Attribute";
    
    @SerializedName("Attribute Name")
    private final String attributeName;

    @SerializedName("Modifier Amount")
    private final RandomValueRange amountRange;

    @SerializedName("Modifier Operation")
    private final Integer operation;
    
    private transient AttributeModifier modifier = null;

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

        //Only instantiated AttributeGemEffects have a valid modifier
        this.modifier = new AttributeModifier(UUID.randomUUID(), SocketedCommon.MODID + "GemEffect", this.amountRange.generateValue(), this.operation);
    }
    
    /**
     * @return the attribute name for this version, configs can use the name or id from any version
     */
    @Nonnull
    public String getAttribute() {
        return AttributeNames.resolve(this.attributeName);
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
    public ITextComponent getTooltip(boolean onItem) {
        //TODO: merge with RandomValueRange.getTooltip(operation)
        ITextComponent attributeName = new TextComponentTranslation("attribute.name." + this.getAttribute());
        if(onItem) {
            AttributeModifier modifier = this.getModifier();
            if(modifier == null) return new TextComponentString("");
            double amount = modifier.getAmount() * (modifier.getOperation() == 0 ? 1.0D : 100.0D);
            if(amount > 0.0D) return new TextComponentTranslation("attribute.modifier.plus." + modifier.getOperation(), ItemStack.DECIMALFORMAT.format(amount), attributeName);
            else if (amount < 0.0D) return new TextComponentTranslation("attribute.modifier.take." + modifier.getOperation(), ItemStack.DECIMALFORMAT.format(-amount), attributeName);
            else return new TextComponentString("");
        }
        else {
            if(this.getAmountRange().getMax() == this.getAmountRange().getMin()) {
                double amount = this.getAmountRange().getMin() * (this.getOperation() == 0 ? 1.0D : 100.0D);
                if(amount > 0.0D) return new TextComponentTranslation("attribute.modifier.plus." + this.getOperation(), ItemStack.DECIMALFORMAT.format(amount), attributeName);
                else if(amount < 0.0D) return new TextComponentTranslation("attribute.modifier.take." + this.getOperation(), ItemStack.DECIMALFORMAT.format(-amount), attributeName);
                else return new TextComponentString("");
            }
            else {
                double min = this.getAmountRange().getMin() * (this.getOperation() == 0 ? 1.0D : 100.0D);
                double max = this.getAmountRange().getMax() * (this.getOperation() == 0 ? 1.0D : 100.0D);
                if(min >= 0.0D) return new TextComponentTranslation("socketed.modifier.plus.plus." + this.getOperation(), ItemStack.DECIMALFORMAT.format(min), ItemStack.DECIMALFORMAT.format(max), attributeName);
                else if(min < 0.0D && max >=0.0D) return new TextComponentTranslation("socketed.modifier.take.plus." + this.getOperation(), ItemStack.DECIMALFORMAT.format(-min), ItemStack.DECIMALFORMAT.format(max), attributeName);
                else if(min < 0.0D && max < 0.0D) return new TextComponentTranslation("socketed.modifier.take.take." + this.getOperation(), ItemStack.DECIMALFORMAT.format(-min), ItemStack.DECIMALFORMAT.format(-max), attributeName);
                return new TextComponentString("");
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

    private static final List<IAttribute> handSkipAttributes = createHandAttributes();
    private static final List<IAttribute> bodySkipAttributes = Collections.unmodifiableList(Arrays.asList(SharedMonsterAttributes.ARMOR, SharedMonsterAttributes.ARMOR_TOUGHNESS));
    private static final List<String> handSkipAttributeNames = getNames(handSkipAttributes);
    private static final List<String> bodySkipAttributeNames = getNames(bodySkipAttributes);

    private static List<IAttribute> createHandAttributes() {
        List<IAttribute> attributes = new ArrayList<>(Arrays.asList(SharedMonsterAttributes.ATTACK_DAMAGE, SharedMonsterAttributes.ATTACK_SPEED));
        IAttribute reach = Services.PLATFORM.getReachAttribute();
        if(reach != null) attributes.add(reach);
        return Collections.unmodifiableList(attributes);
    }

    private static List<String> getNames(List<IAttribute> attributes) {
        return Collections.unmodifiableList(attributes.stream().map(IAttribute::getName).collect(Collectors.toList()));
    }

    public static List<String> getHandAttributeNames() {
        return handSkipAttributeNames;
    }

    public static List<String> getBodyAttributeNames() {
        return bodySkipAttributeNames;
    }

    @Override
    public void onEquip(EntityPlayer player, ItemStack stack) {
        if(modifier == null) return;

        String attribute = this.getAttribute();
        IAttributeInstance attrInstance = player.getAttributeMap().getAttributeInstanceByName(attribute);
        if(attrInstance == null) return;

        if(this.isAppliedByItem(attrInstance.getAttribute(), stack)) return;

        if(!attrInstance.hasModifier(modifier)) {
            attrInstance.applyModifier(modifier);
        }
    }

    @Override
    public void onUnequip(EntityPlayer player, ItemStack stack) {
        if(modifier == null) return;

        String attribute = this.getAttribute();
        IAttributeInstance attrInstance = player.getAttributeMap().getAttributeInstanceByName(attribute);
        if(attrInstance == null) return;

        if(this.isAppliedByItem(attrInstance.getAttribute(), stack)) return;

        if(attrInstance.hasModifier(modifier)) {
            attrInstance.removeModifier(modifier);
        }
    }

    /**
     * Damage/Speed/Reach Attributes on main hand items are applied by ItemStackMixin for proper handling/compat with offhand mods like RLCombat
     * Armor/Armor Toughness Attributes on armor are applied by ItemStackMixin for proper handling/compat with slot-specific mods like FirstAid
     * Anything else is applied here, such as attack damage on a helmet or a shield
     * @return if ItemStackMixin applies the given attribute for this effect on the given stack
     */
    private boolean isAppliedByItem(IAttribute attribute, ItemStack stack) {
        EntityEquipmentSlot stackSlot = EntityLiving.getSlotForItemStack(stack);
        if(handSkipAttributes.contains(attribute)) {
            return slotType.isSlotValid(SocketedSlotTypes.HAND) && stackSlot == EntityEquipmentSlot.MAINHAND;
        }
        if(bodySkipAttributes.contains(attribute)) {
            return slotType.isSlotValid(SocketedSlotTypes.BODY) && stackSlot.getSlotType() == EntityEquipmentSlot.Type.ARMOR;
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
            else return true;
        }
        return false;
    }
    
    @Override
    public NBTTagCompound writeToNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        if(this.modifier != null) {
            nbt.setString("UUID", this.modifier.getID().toString());
            nbt.setDouble("Amount", this.modifier.getAmount());
        }
        return nbt;
    }
    
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        if(nbt.hasKey("UUID")) {
            this.modifier = new AttributeModifier(UUID.fromString(nbt.getString("UUID")),SocketedCommon.MODID + "GemEffect", nbt.getDouble("Amount"), this.operation);
        }
    }
}
