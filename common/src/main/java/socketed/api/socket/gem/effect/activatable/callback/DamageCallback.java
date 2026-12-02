package socketed.api.socket.gem.effect.activatable.callback;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class DamageCallback implements IEffectCallback, ICancellableCallback, IDamageSourceCallback {

    private final LivingEntity target;
    private final DamageSource source;
    private final boolean amountModifiable;
    private float amount;
    private boolean cancelled;

    /**
     * @param amountModifiable false if changing the amount would have no effect for this event, such as before invulnerability checks
     */
    public DamageCallback(LivingEntity target, DamageSource source, float amount, boolean amountModifiable, boolean cancelled) {
        this.target = target;
        this.source = source;
        this.amount = amount;
        this.amountModifiable = amountModifiable;
        this.cancelled = cancelled;
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    @Override
    public DamageSource getSource() {
        return this.source;
    }

    public float getAmount() {
        return this.amount;
    }

    public boolean isAmountModifiable() {
        return this.amountModifiable;
    }

    /**
     * Does nothing if the amount is not modifiable
     */
    public void setAmount(float amount) {
        if(this.amountModifiable) this.amount = amount;
    }

    @Override
    public void setCancelled(boolean val) {
        this.cancelled = val;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
}
