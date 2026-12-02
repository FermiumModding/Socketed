package socketed.api.socket.gem.effect.activatable.callback;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class DeathCallback implements IEffectCallback, ICancellableCallback, IDamageSourceCallback {

    private final LivingEntity killed;
    private final DamageSource source;
    private boolean cancelled;

    public DeathCallback(LivingEntity killed, DamageSource source, boolean cancelled) {
        this.killed = killed;
        this.source = source;
        this.cancelled = cancelled;
    }

    public LivingEntity getKilled() {
        return this.killed;
    }

    @Override
    public DamageSource getSource() {
        return this.source;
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
