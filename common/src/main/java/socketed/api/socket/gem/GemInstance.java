package socketed.api.socket.gem;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.util.ItemReference;
import socketed.api.util.SocketedUtil;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class GemInstance {

    private final ItemReference itemReference;
    private final GemType gemType;
    
    /**
     * Instantiated effects for actual usage
     */
    private final List<GenericGemEffect> effects = new ArrayList<>();
    
    /**
     * Instantiate a new instance from an ItemStack
     */
    public GemInstance(ItemStack stack) {
        this.itemReference = ItemReference.fromStack(stack);
        this.gemType = SocketedUtil.getGemTypeFromItemStack(stack);
        if(this.gemType != null) {
            for(GenericGemEffect effect : this.gemType.getEffects()) {
                this.effects.add(effect.instantiate());
            }
        }
    }
    
    /**
     * Instantiate a new instance from NBT
     */
    public GemInstance(CompoundTag nbt) {
        this.itemReference = ItemReference.fromNBT(nbt);
        this.gemType = SocketedUtil.getGemTypeFromName(nbt.getString("GemType"));
        if(this.gemType != null) {
            ListTag effectsNBT = nbt.getList("Effects", 10);
            //As effects are stored ordered, only read the effects if the stored NBT size is as expected
            //Otherwise re-instantiate effects as the configuration was changed
            //TODO: Handling for if effects are reordered in config/only ranges changed
            if(this.gemType.getEffects().size() == effectsNBT.size()) {
                for(int i = 0; i < this.gemType.getEffects().size(); i++) {
                    this.effects.add(this.gemType.getEffects().get(i).instantiate());
                    this.effects.get(i).readFromNBT((CompoundTag)effectsNBT.get(i));
                }
            }
            else {
                for(GenericGemEffect effect : this.gemType.getEffects()) {
                    this.effects.add(effect.instantiate());
                }
            }
        }
    }

    @Nonnull
    public ItemStack getItemStack() {
        return this.itemReference.createStack();
    }

    @Nonnull
    public List<GenericGemEffect> getGemEffects() {
        return this.effects;
    }
    
    @Nonnull
    public List<GenericGemEffect> getGemEffectsForStack(ItemStack stack) {
        List<GenericGemEffect> effectsForSlot = new ArrayList<>();
        
        for(GenericGemEffect effect : this.effects) {
            if(SocketedUtil.isStackValidForSlot(stack, effect.getSlotType())) {
                effectsForSlot.add(effect);
            }
        }
        return effectsForSlot;
    }

    @Nonnull
    public GemType getGemType() {
        return this.gemType;
    }
    
    /**
     * Attempts to validate this instance and caches the stored Item reference
     * @return false if any required value is invalid, which should result in discarding this instance
     */
    //TODO: Debug log output instead of warns like other validation, as warn may spam logs when existing worlds are loaded after updates?
    public boolean validate() {
        if(!this.itemReference.hasItemId()) return false;
        else if(!this.itemReference.isMetadataValid()) return false;
        //Gem Type does not need to be validated as it is a reference to an existing validated Gem Type from Json
        else if(this.gemType == null) return false;
        else if(this.effects.isEmpty()) return false;
        return this.itemReference.resolve();
    }
    
    /**
     * Writes this instance to NBT for storing on an ItemStack Capability
     */
    @Nonnull
    public CompoundTag writeToNBT() {
        CompoundTag nbt = new CompoundTag();

        this.itemReference.writeToNBT(nbt);
        nbt.putString("GemType", this.gemType.getName());
        
        ListTag effectsNBT = new ListTag();
        for(GenericGemEffect effect : this.effects) {
            effectsNBT.add(effect.writeToNBT());
        }
        nbt.put("Effects", effectsNBT);

        return nbt;
    }
}