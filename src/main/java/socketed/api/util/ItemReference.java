package socketed.api.util;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import socketed.platform.Services;

import javax.annotation.Nullable;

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
        return new ItemReference(Services.PLATFORM.getItemId(stack.getItem()).toString(), stack.getMetadata());
    }

    public static ItemReference fromNBT(NBTTagCompound nbt) {
        return new ItemReference(nbt.getString("ItemId"), nbt.getInteger("Metadata"));
    }

    public void writeToNBT(NBTTagCompound nbt) {
        nbt.setString("ItemId", this.itemId);
        nbt.setInteger("Metadata", this.metadata);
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
        this.item = Services.PLATFORM.getItem(new ResourceLocation(this.itemId));
        return this.item != null;
    }

    @Nullable
    public Item getItem() {
        return this.item;
    }

    public ItemStack createStack() {
        return new ItemStack(this.item, 1, this.metadata);
    }

    /**
     * @param strict if the metadata also has to match
     */
    public boolean matches(ItemStack stack, boolean strict) {
        return this.item == stack.getItem() && (!strict || this.metadata == stack.getMetadata());
    }
}
