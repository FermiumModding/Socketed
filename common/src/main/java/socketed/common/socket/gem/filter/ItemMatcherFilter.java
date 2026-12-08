package socketed.common.socket.gem.filter;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import socketed.SocketedCommon;
import socketed.api.socket.gem.filter.GenericFilter;
import socketed.api.util.ItemMatcherList;
import socketed.api.util.ItemMatcherType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class ItemMatcherFilter extends GenericFilter {

    public static final String TYPE_NAME = "Item Matcher";

    @SerializedName("Item Matchers")
    @ItemMatcherList
    private final List<String> entries;

    private transient List<Predicate<Item>> matchers;

    public ItemMatcherFilter(List<String> entries) {
        super();
        this.entries = entries;
    }

    @Override
    public boolean matches(ItemStack input) {
        if(input == null || input.isEmpty()) return false;
        for(Predicate<Item> matcher : this.matchers) {
            if(matcher.test(input.getItem())) return true;
        }
        return false;
    }

    @Override
    public String getTypeName() {
        return TYPE_NAME;
    }

    /**
     * ItemMatchers: Required, entries as MATCHER;values or a plain item id, matches if any entry matches
     */
    @Override
    public boolean validate() {
        if(this.entries == null || this.entries.isEmpty()) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Filter, item matchers null or empty");
        else {
            this.matchers = new ArrayList<>();
            for(String entry : this.entries) {
                try {
                    this.matchers.add(ItemMatcherType.parseEntry(entry));
                }
                catch(IllegalArgumentException e) {
                    SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Filter entry, " + entry + ", " + e.getMessage());
                }
            }
            if(this.matchers.isEmpty()) SocketedCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Filter, no valid item matchers");
            else {
                if(this.matchers.size() != this.entries.size()) SocketedCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Filter, not all item matchers valid");
                return true;
            }
        }
        return false;
    }
}
