package socketed.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.common.socket.gem.effect.activatable.activator.MultiEffectActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class MultiEffectGemEffect extends ActivatableGemEffect {
    
    public static final String TYPE_NAME = "Multi Effect";
    
    @SerializedName("Sub-Effects")
    private final List<GenericGemEffect> effects;
    
    public MultiEffectGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, List<GenericGemEffect> effects, String tooltipKey) {
        super(slotType, activator, targets, tooltipKey);
        this.effects = effects;
    }

    public MultiEffectGemEffect(MultiEffectGemEffect multiEffect) {
        super(multiEffect.getSlotType(), multiEffect.getActivator(), multiEffect.getTargets(), multiEffect.getTooltipKey());
        this.effects = new ArrayList<>();
        for(GenericGemEffect effect : multiEffect.effects) {
            this.effects.add(effect.instantiate());
        }
    }
    
    @Nonnull
    @Override
    public ITextComponent getTooltip(boolean onItem) {
        if(this.getTooltipKey() != null) return new TextComponentTranslation(this.getTooltipKey());
        ITextComponent tooltip = new TextComponentString("");
        for(GenericGemEffect effect : this.effects) {
            tooltip.appendSibling(effect.getTooltip(onItem)).appendText(" ");
        }
        return tooltip;
    }

    @Override
    public ITextComponent getTooltipComponent() {
        return new TextComponentString("");
    }

    @Override
    public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
        if(playerSource != null && effectTarget != null && !playerSource.world.isRemote) {
            for(GenericGemEffect effect : this.effects) {
                //Shouldn't be possible after validation, but sanity check
                if(!(effect instanceof ActivatableGemEffect)) continue;
                if(!(((ActivatableGemEffect)effect).getActivator() instanceof MultiEffectActivator)) continue;
                ((MultiEffectActivator)((ActivatableGemEffect)effect).getActivator()).attemptMultiEffectActivation((ActivatableGemEffect)effect, callback, playerSource, effectTarget);
            }
        }
    }
    
    @Override
    public void onEquip(EntityPlayer player, ItemStack stack) {
        for(GenericGemEffect effect : this.effects) {
            effect.onEquip(player, stack);
        }
    }
    
    @Override
    public void onUnequip(EntityPlayer player, ItemStack stack) {
        for(GenericGemEffect effect : this.effects) {
            effect.onUnequip(player, stack);
        }
    }
    
    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }
    
    @Override
    public MultiEffectGemEffect instantiate() {
        return new MultiEffectGemEffect(this);
    }

    /**
     * Effects: Required, atleast two, must use MultiEffectActivator for activators and ALL for ISlotType
     */
    @Override
    public boolean validate() {
        if(super.validate()) {
            if(this.effects == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, sub-effects list invalid");
            else if(this.effects.size() < 2) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, must have at least two sub-effects");
            else {
                for(GenericGemEffect effect : this.effects) {
                    if(effect == null || !effect.validate()) {
                        SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, sub-effect invalid");
                        return false;
                    }
                    else if(!(effect instanceof ActivatableGemEffect)) {
                        SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, sub-effect must be activatable");
                        return false;
                    }
                    else if(!(((ActivatableGemEffect)effect).getActivator() instanceof MultiEffectActivator)) {
                        SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, sub-effect activator must be a Multi Effect activator");
                        return false;
                    }
                    else if(effect.getSlotType() != SocketedSlotTypes.ALL) {
                        SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, sub-effect slot type must be ALL");
                        return false;
                    }
                    else if(!effect.getSocketableItems().isEmpty()) {
                        SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, sub-effect can not have socketable items, set them on the Multi Effect instead");
                        return false;
                    }
                    else if(effect.requiresCombination()) {
                        SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, sub-effect can not require a combination, set it on the Multi Effect instead");
                        return false;
                    }
                }
                if("Death Totem Check".equals(this.getActivator().getTypeName()) &&
                   this.effects.stream().anyMatch(effect -> "Undying Totem".equals(effect.getTypeName())) &&
                   this.effects.stream().noneMatch(effect -> effect instanceof CancelEventGemEffect)) {
                    SocketedCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Effect, Undying Totem sub-effect does not prevent death without a " + CancelEventGemEffect.TYPE_NAME + " sub-effect");
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public NBTTagCompound writeToNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        NBTTagList effectList = new NBTTagList();
        if (!this.effects.isEmpty()) {
            for (GenericGemEffect effect : this.effects)
                effectList.appendTag(effect.writeToNBT());
            nbt.setTag("Sub-Effects", effectList);
        }
        return nbt;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        if (nbt.hasKey("Sub-Effects")) {
            NBTTagList effectList = nbt.getTagList("Sub-Effects", 10);
            //todo: somewhat lazy check, will reroll any instantiation if somehow the saving/reading fails due to for example config changes
            //SocketedCommon.LOGGER.info("this effects size {}, nbt size {}", this.effects.size(), effectList.tagCount());
            if(this.effects.size() == effectList.tagCount())
                for (int i = 0; i < effectList.tagCount(); i++)
                    this.effects.get(i).readFromNBT(effectList.getCompoundTagAt(i));
        }
    }
}