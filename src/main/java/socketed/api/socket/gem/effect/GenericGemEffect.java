package socketed.api.socket.gem.effect;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.ITextComponent;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.util.ItemMatcherList;
import socketed.api.util.ItemMatcherType;
import socketed.api.util.SocketedUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public abstract class GenericGemEffect {
    
    public static final String TYPE_FIELD = "Effect Type";

    @SerializedName(TYPE_FIELD)
    protected final String type = this.getTypeName();
    
    @SerializedName("Equipment Slot Type")
    protected final ISlotType slotType;
    
    @SerializedName("Slot Tooltip Key")
    private String slotTooltipKey;

    @SerializedName("Socketable Items")
    @ItemMatcherList
    private List<String> socketableItems;

    @SerializedName("Requires Combination")
    private Boolean requiresCombination;

    private transient List<Predicate<Item>> socketableMatchers;

    protected GenericGemEffect(ISlotType slotType) {
        this.slotType = slotType;
    }

    @Nonnull
    public ISlotType getSlotType() {
        return this.slotType;
    }

    /**
     * @return the tooltip key replacing the slot type, Socketable Items and Requires Combination tooltips, null if not overridden, empty to hide them
     */
    @Nullable
    public String getSlotTooltipKey() {
        return this.slotTooltipKey;
    }

    public void setSlotTooltipKey(@Nullable String slotTooltipKey) {
        this.slotTooltipKey = slotTooltipKey;
    }

    /**
     * @return true if this effect is only active while its socket is part of an active gem combination
     */
    public boolean requiresCombination() {
        return this.requiresCombination != null && this.requiresCombination;
    }

    public void setRequiresCombination(boolean requiresCombination) {
        this.requiresCombination = requiresCombination;
    }

    @Nonnull
    public List<String> getSocketableItems() {
        return this.socketableItems == null ? Collections.emptyList() : this.socketableItems;
    }

    public void setSocketableItems(List<String> socketableItems) {
        this.socketableItems = socketableItems;
        this.socketableMatchers = null;
    }

    public boolean hasSocketableItems() {
        return this.socketableMatchers != null && !this.socketableMatchers.isEmpty();
    }

    /**
     * @return true if the stack matches this effect's Socketable Items, or if it has none
     */
    public boolean isSocketableItem(ItemStack stack) {
        if(stack.isEmpty()) return false;
        if(!this.hasSocketableItems()) return true;
        for(Predicate<Item> matcher : this.socketableMatchers) {
            if(matcher.test(stack.getItem())) return true;
        }
        return false;
    }

    /**
     * @return true if this effect applies to the given stack, checking both its slot type and Socketable Items
     */
    public boolean isValidForStack(ItemStack stack) {
        return SocketedUtil.isStackValidForSlot(stack, this.slotType) && this.isSocketableItem(stack);
    }
    
    @Nonnull
    public abstract ITextComponent getTooltip(boolean onItem);
    
    /**
     * @return the user readable type name for the subclass used for deserialization
     */
    public abstract String getTypeName();
    
    /**
     * Instantiates this effect for application to sockets
     * Allows for storing variable values such as RandomValueRange if needed
     * @return an instantiated copy of this, or this itself if instantiation is not needed
     */
    public GenericGemEffect instantiate() {
        return this;
    }

    /**
     * Instantiates this effect, carrying over values handled by GenericGemEffect such as Socketable Items
     * Use this instead of calling instantiate directly
     */
    public final GenericGemEffect createInstance() {
        GenericGemEffect instance = this.instantiate();
        instance.slotTooltipKey = this.slotTooltipKey;
        instance.requiresCombination = this.requiresCombination;
        instance.socketableItems = this.socketableItems;
        instance.socketableMatchers = this.socketableMatchers;
        return instance;
    }

    /**
     * Is called when the stack with this effect is equipped to the players equipment slots
     * Use this to add various temporary changes
     */
    public void onEquip(EntityPlayer player, ItemStack stack) {}

    /**
     * Is called when the stack with this effect is unequipped from the players equipment slots
     * Use this to remove various temporary changes that were added by this gem effect
     */
    public void onUnequip(EntityPlayer player, ItemStack stack) {}
    
    /**
     * Attempts to validate this effect and setup caches from parsed values, such as Potion references
     * @return false if any required value is invalid, which should result in discarding this effect
     *
     * SlotType: Required
     * SlotTooltipKey: Optional, default uses the slot type, Socketable Items and Requires Combination tooltips
     * RequiresCombination: Optional, default false, ignored on gem combination effects
     * SocketableItems: Optional, default empty (unrestricted), entries as MATCHER;values or a plain item id
     */
    public boolean validate() {
        if(this.slotType == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, invalid slot type");
        else {
            List<Predicate<Item>> matchers = new ArrayList<>();
            for(String entry : this.getSocketableItems()) {
                try {
                    matchers.add(ItemMatcherType.parseEntry(entry));
                }
                catch(IllegalArgumentException e) {
                    SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect Socketable Item, " + entry + ", " + e.getMessage());
                }
            }
            this.socketableMatchers = matchers;
            if(!this.getSocketableItems().isEmpty() && matchers.isEmpty()) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, no valid socketable items");
            else return true;
        }
        return false;
    }
    
    /**
     * Writes this effect to NBT to allow for storing values from instantiated effects
     * @return null if this effect is non-instantiated
     */
    public NBTTagCompound writeToNBT() {
        return new NBTTagCompound();
    }
    
    /**
     * Reads this effect from NBT to allow for storing values from instantiated effects
     */
    public void readFromNBT(NBTTagCompound nbt) {
        /*noop*/
    }
}
