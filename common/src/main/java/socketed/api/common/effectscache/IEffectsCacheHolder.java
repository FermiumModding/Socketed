package socketed.api.common.effectscache;

/**
 * Implemented on Player by mixin, use EffectsCacheHandler.get instead of this directly
 */
public interface IEffectsCacheHolder {

    IEffectsCache socketed$getEffectsCache();
}
