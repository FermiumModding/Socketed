package socketed.api.common.effectscache;

import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.slot.ISlotType;

import java.util.List;

public interface IEffectsCache {

    /**
     * Read only view of active effects
     */
    List<GenericGemEffect> getActiveEffects();

    /**
     * Cached active effects for given activator
     */
    List<ActivatableGemEffect> getEffectsForActivator(Class<? extends GenericActivator> activatorType);

    /**
     * Removes a single occurrence of each given effect instance, matched by identity
     * The same effect instance may be active from multiple sources (non-instantiated effects are shared), so other occurrences stay active
     * Pass the same instances that were added with addEffects
     */
    void removeEffects(List<GenericGemEffect> oldEffects);

    /**
     * Adds the given effects, each occurrence is tracked separately so they can be removed with removeEffects
     */
    void addEffects(List<GenericGemEffect> newEffects);

    /**
     * Replaces the effects cached for the given slot
     */
    void setSlotEffects(ISlotType slotType, List<GenericGemEffect> effects);
}