package socketed.api.socket.gem.effect.activatable.callback;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class DeathCallback implements IEffectCallback, ICancellableCallback, IDamageSourceCallback {

    private final EntityLivingBase killed;
    private final DamageSource source;
    private boolean cancelled;

    public DeathCallback(EntityLivingBase killed, DamageSource source, boolean cancelled) {
        this.killed = killed;
        this.source = source;
        this.cancelled = cancelled;
    }

    public EntityLivingBase getKilled() {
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
