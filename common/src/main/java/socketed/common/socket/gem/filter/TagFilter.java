package socketed.common.socket.gem.filter;

import com.google.gson.annotations.SerializedName;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import socketed.SocketedCommon;
import socketed.api.socket.gem.filter.GenericFilter;

import javax.annotation.Nonnull;

/**
 * Replaces the Ore Dictionary filter from 1.12, matches items in the given item tag
 */
public class TagFilter extends GenericFilter {

    public static final String TYPE_NAME = "Tag";

    @SerializedName("Tag Name")
    private final String tagName;

    private transient TagKey<Item> tagKey;

    public TagFilter(String name) {
        super();
        this.tagName = name;
    }

    @Nonnull
    public String getName() {
        return this.tagName;
    }

    @Override
    public boolean matches(ItemStack input) {
        if(input == null || input.isEmpty() || this.tagKey == null) return false;
        return input.is(this.tagKey);
    }

    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * TagName: Required
     */
    @Override
    public boolean validate() {
        if(this.tagName == null || this.tagName.isEmpty()) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Filter, tag name null or empty");
        else {
            String name = this.tagName.startsWith("#") ? this.tagName.substring(1) : this.tagName;
            ResourceLocation location = ResourceLocation.tryParse(name);
            if(location == null) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Filter, " + this.tagName + " is not a valid tag name");
            else {
                //Tags are loaded with datapacks after gems, so the tag can not be checked for existence here
                this.tagKey = TagKey.create(Registries.ITEM, location);
                return true;
            }
        }
        return false;
    }
}