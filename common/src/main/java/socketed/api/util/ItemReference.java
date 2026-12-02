package socketed.api.util;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import socketed.platform.Services;

import javax.annotation.Nullable;

/**
 * Metadata is kept so configs and saved data stay compatible between versions, but is ignored on versions without item metadata
 */
public class ItemReference {

    private static final int MAX_METADATA = Short.MAX_VALUE;

    private final String itemId;
    private final int metadata;
    @Nullable
    private Item item = null;

    public ItemReference(String itemId, int metadata) {
        this.itemId = itemId;
        this.metadata = metadata;
    }

    public static ItemReference fromStack(ItemStack stack) {
        return new ItemReference(Services.PLATFORM.getItemId(stack.getItem()).toString(), 0);
    }

    public static ItemReference fromNBT(CompoundTag nbt) {
        return new ItemReference(nbt.getString("ItemId"), nbt.getInt("Metadata"));
    }

    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("ItemId", this.itemId);
        nbt.putInt("Metadata", this.metadata);
    }

    public String getItemId() {
        return this.itemId;
    }

    public boolean hasItemId() {
        return this.itemId != null && !this.itemId.isEmpty();
    }

    public boolean isMetadataValid() {
        return this.metadata >= 0 && this.metadata <= MAX_METADATA;
    }

    /**
     * Looks up and caches the referenced item
     * @return true if the item exists
     */
    public boolean resolve() {
        ResourceLocation id = this.hasItemId() ? ResourceLocation.tryParse(this.itemId) : null;
        this.item = id == null ? null : Services.PLATFORM.getItem(id);
        if(this.item == Items.AIR) this.item = null;
        return this.item != null;
    }

    @Nullable
    public Item getItem() {
        return this.item;
    }

    /**
     * @return an ItemStack representing the given block state, or ItemStack.EMPTY if the block has no item form
     */
    public static ItemStack stackForBlock(BlockState state) {
        Item item = state.getBlock().asItem();
        if(item == Items.AIR) return ItemStack.EMPTY;
        return new ItemStack(item);
    }

    public ItemStack createStack() {
        return this.item == null ? ItemStack.EMPTY : new ItemStack(this.item);
    }

    /**
     * @param strict ignored, items have no metadata on this version
     */
    public boolean matches(ItemStack stack, boolean strict) {
        return this.item != null && this.item == stack.getItem();
    }
}
