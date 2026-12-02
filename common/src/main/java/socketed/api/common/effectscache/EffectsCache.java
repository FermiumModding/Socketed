package socketed.api.common.effectscache;

import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.slot.ISlotType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EffectsCache implements IEffectsCache {
    private final List<GenericGemEffect> activeEffects = new ArrayList<>();
    private final List<GenericGemEffect> activeEffectsView = Collections.unmodifiableList(this.activeEffects);
    private final Map<ISlotType, List<GenericGemEffect>> slotEffects = new HashMap<>();
    private final Map<Class<? extends GenericActivator>, List<ActivatableGemEffect>> effectsByActivator = new HashMap<>();

    public EffectsCache(){
    }

    @Override
    public List<GenericGemEffect> getActiveEffects() {
        return activeEffectsView;
    }

    @Override
    public List<ActivatableGemEffect> getEffectsForActivator(Class<? extends GenericActivator> activatorType) {
        List<ActivatableGemEffect> effects = effectsByActivator.get(activatorType);
        if(effects == null) {
            effects = new ArrayList<>();
            for(GenericGemEffect effect : activeEffects) {
                if(effect instanceof ActivatableGemEffect && activatorType.isInstance(((ActivatableGemEffect)effect).getActivator())) {
                    effects.add((ActivatableGemEffect)effect);
                }
            }
            effectsByActivator.put(activatorType, effects);
        }
        return effects;
    }

    @Override
    public void removeEffects(List<GenericGemEffect> oldEffects) {
        for(GenericGemEffect effect : oldEffects) {
            removeSingle(effect);
        }
        effectsByActivator.clear();
    }

    @Override
    public void addEffects(List<GenericGemEffect> newEffects) {
        activeEffects.addAll(newEffects);
        effectsByActivator.clear();
    }

    @Override
    public void setSlotEffects(ISlotType slotType, List<GenericGemEffect> effects) {
        //Copied so later changes to the caller's list can't desync what gets removed when this slot is replaced
        List<GenericGemEffect> previousEffects = slotEffects.put(slotType, new ArrayList<>(effects));
        if(previousEffects != null) {
            for(GenericGemEffect effect : previousEffects) {
                removeSingle(effect);
            }
        }
        activeEffects.addAll(effects);
        effectsByActivator.clear();
    }

    /**
     * Non-instantiated effects are shared objects, so the same effect can be active multiple times from different sources
     * such as the same gem socketed in two items, only remove a single occurrence so the other sources stay active
     * Matched by identity so an effect overriding equals can't remove a different effect instance
     */
    private void removeSingle(GenericGemEffect effect) {
        for(int i = activeEffects.size() - 1; i >= 0; i--) {
            if(activeEffects.get(i) == effect) {
                activeEffects.remove(i);
                return;
            }
        }
    }
}