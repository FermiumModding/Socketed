package socketed.api.common.effectscache;

/**
 * Implemented on EntityPlayer by mixin, use EffectsCacheHandler.get instead of this directly
 */
public interface IEffectsCacheHolder {

    IEffectsCache socketed$getEffectsCache();
}
