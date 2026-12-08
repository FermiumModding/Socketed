package socketed.api.socket.gem;

import com.google.gson.annotations.SerializedName;
import net.minecraft.util.text.TextFormatting;
import socketed.SocketedCommon;
import socketed.api.util.SocketedUtil;
import socketed.api.socket.gem.effect.GenericGemEffect;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GemCombinationType {
    
    /**
     * Set prior to validation based on filename
     */
    protected transient String name = null;
    
    @SerializedName("Display Name")
    private final String displayName;
    
    @SerializedName("Text Color")
    private TextFormatting color;
    
    @SerializedName("Strict Order")
    private Boolean isStrictOrder;
    
    @SerializedName("Strict Count")
    private Boolean isStrictSocketCount;
    
    @SerializedName("Allows Wrapping")
    private Boolean allowsWrapping;
    
    @SerializedName("Replaces Original Effects")
    private Boolean replacesOriginalEffects;
    
    @SerializedName("Gem Types")
    private final List<String> gemTypes;
    
    @SerializedName("Effects")
    private List<GenericGemEffect> effects;

    public GemCombinationType(String displayName, TextFormatting color, Boolean isStrictOrder, Boolean isStrictSocketCount, Boolean allowsWrapping, Boolean replacesOriginalEffects, List<String> gemTypes, List<GenericGemEffect> effects) {
        this.displayName = displayName;
        this.color = color;
        this.isStrictOrder = isStrictOrder;
        this.isStrictSocketCount = isStrictSocketCount;
        this.allowsWrapping = allowsWrapping;
        this.replacesOriginalEffects = replacesOriginalEffects;
        this.gemTypes = gemTypes;
        this.effects = effects;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    @Nonnull
    public String getName() {
        return this.name;
    }
    
    @Nonnull
    public String getDisplayName() {
        return this.displayName;
    }
    
    @Nonnull
    public TextFormatting getColor() {
        return this.color;
    }
    
    public boolean getIsStrictOrder() {
        return this.isStrictOrder;
    }

    public boolean getIsStrictSocketCount() {
        return this.isStrictSocketCount;
    }
    
    public boolean getAllowsWrapping() {
        return this.allowsWrapping;
    }

    public boolean getReplacesEffects() {
        return this.replacesOriginalEffects == null || this.replacesOriginalEffects;
    }

    @Nonnull
    public List<String> getGemTypes() {
        return this.gemTypes;
    }
    
    @Nonnull
    public List<GenericGemEffect> getEffects() {
        return this.effects;
    }
    
    /**
     * Checks if the given list of type names matches for this Gem Combination Type
     * @return -1 for no matches, 0 for matches but non-strict order, index of first match for strict order
     */
    public int matches(List<String> input) {
        if(input == null || input.isEmpty()) return -1;
        if(input.size() < this.gemTypes.size()) return -1;
        if(this.isStrictSocketCount && input.size() != this.gemTypes.size()) return -1;
        
        List<String> inputCopy = new ArrayList<>(input);
        if(this.isStrictOrder) {
            if(this.allowsWrapping) {
                //Re-add all but last to allow for checking wrapped ordering
                inputCopy.addAll(input);
                inputCopy.remove(inputCopy.size() - 1);
            }
            return Collections.indexOfSubList(inputCopy, this.gemTypes);
        }
        else {
            for(String gemType : this.gemTypes) {
                if(!inputCopy.contains(gemType)) return -1;
                //Remove found gemTypes to allow for requiring multiple of the same type
                inputCopy.remove(gemType);
            }
            return 0;
        }
    }
    
    /**
     * DisplayName: Required
     * TextColor: Optional, default gray
     * StrictOrder: Optional, default false
     * StrictCount: Optional, default false
     * AllowsWrapping: Optional, default true
     * ReplacesOriginalEffects: Optional, default true
     * GemTypes: Required
     * Effects: Required, unless ReplacesOriginalEffects is false, which allows combinations that only enable gem effects requiring a combination
     */
    public boolean validate() {
        if(this.color == null) this.color = TextFormatting.GRAY;
        if(this.isStrictOrder == null) this.isStrictOrder = false;
        if(this.isStrictSocketCount == null) this.isStrictSocketCount = false;
        if(this.allowsWrapping == null) this.allowsWrapping = true;
        if(this.replacesOriginalEffects == null) this.replacesOriginalEffects = true;
        if(this.effects == null && !this.replacesOriginalEffects) this.effects = new ArrayList<>();
        
        if(this.name == null || this.name.isEmpty()) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, name null or empty");
        else if(this.displayName == null || this.displayName.isEmpty()) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, " + this.name + ", display name null or empty");
        else if(this.gemTypes == null) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, " + this.name + ", invalid gem types list");
        else if(this.effects == null) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, " + this.name + ", invalid effect list");
        else {
            List<GenericGemEffect> validEffects = new ArrayList<>();
            for(GenericGemEffect effect : this.effects) {
                if(effect.validate()) validEffects.add(effect);
            }
            int totalEffectsSize = this.effects.size();
            this.effects = validEffects;
            int validEffectsSize = this.effects.size();
            
            int totalGemsSize = 0;
            int validGemsSize = 0;
            for(String gemType : this.gemTypes) {
                totalGemsSize++;
                if(SocketedUtil.getGemTypeFromName(gemType) != null) validGemsSize++;
            }
            
            if(totalGemsSize == 0) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, " + this.name + ", no Gem Types provided");
            else if(validGemsSize != totalGemsSize) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, " + this.name + ", not all Gem Types valid");
            else if(validEffectsSize == 0 && this.replacesOriginalEffects) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, " + this.name + ", no valid effects, combinations without effects must not replace original effects");
            else if(validEffectsSize == 0 && totalEffectsSize > 0) SocketedCommon.LOGGER.warn("Invalid Gem Combination Type, " + this.name + ", no valid effects");
            else {
                SocketedCommon.LOGGER.info("Gem Combination Type Validating, Name: " + this.name +
                                             ", Display Name: " + this.displayName +
                                             ", Color: " + this.color.name() +
                                             ", Strict Order: " + this.isStrictOrder +
                                             ", Strict Socket Count: " + this.isStrictSocketCount +
                                             ", Allows Wrapping: " + this.allowsWrapping +
                                             ", Replaces Original Effects: " + this.replacesOriginalEffects +
                                             ", Valid Gem Types: " + validGemsSize + "/" + totalGemsSize +
                                             ", Valid Effects: " + validEffectsSize + "/" + totalEffectsSize);
                //Warn but don't invalidate
                if(validEffectsSize != totalEffectsSize) SocketedCommon.LOGGER.warn("Possible invalid Gem Combination Type, " + this.name + ", not all effects valid");
                return true;
            }
        }
        return false;
    }
}