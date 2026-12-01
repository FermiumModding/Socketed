package socketed.mixin.vanilla;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import socketed.api.common.effectscache.EffectsCache;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.common.effectscache.IEffectsCacheHolder;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMixin implements IEffectsCacheHolder {

    @Unique
    private IEffectsCache socketed$effectsCache = null;

    @Override
    public IEffectsCache socketed$getEffectsCache() {
        if(this.socketed$effectsCache == null) this.socketed$effectsCache = new EffectsCache();
        return this.socketed$effectsCache;
    }
}
