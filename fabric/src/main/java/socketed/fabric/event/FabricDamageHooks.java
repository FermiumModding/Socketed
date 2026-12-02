package socketed.fabric.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.activatable.callback.DeathCallback;
import socketed.common.SocketedHooks;

import javax.annotation.Nullable;

/**
 * Bridges the Fabric mixins to the common hooks, mirroring the Forge event semantics
 */
public abstract class FabricDamageHooks {

    /**
     * @return true if the attack should be cancelled
     */
    public static boolean onAttacked(LivingEntity entity, DamageSource source, float amount) {
        DamageCallback callback = new DamageCallback(entity, source, amount, false, false);
        SocketedHooks.onLivingAttacked(callback);
        return callback.isCancelled();
    }

    /**
     * Before armor and potion reductions, only fired if the entity is not invulnerable to the source
     * @return the new amount, 0 if cancelled
     */
    public static float onHurt(LivingEntity entity, DamageSource source, float amount) {
        if(entity.isInvulnerableTo(source)) return amount;
        DamageCallback callback = new DamageCallback(entity, source, amount, true, false);
        SocketedHooks.onLivingHurt(callback);
        return callback.isCancelled() ? 0.0F : callback.getAmount();
    }

    /**
     * After all reductions, before the damage is applied
     * @return the new amount, 0 if cancelled
     */
    public static float onDamaged(LivingEntity entity, DamageSource source, float amount) {
        DamageCallback callback = new DamageCallback(entity, source, amount, true, false);
        SocketedHooks.onLivingDamaged(callback);
        return callback.isCancelled() ? 0.0F : callback.getAmount();
    }

    /**
     * @return true if the death should be cancelled
     */
    public static boolean onDeath(LivingEntity entity, DamageSource source) {
        DeathCallback callback = new DeathCallback(entity, source, false);
        SocketedHooks.onLivingDeath(callback);
        return callback.isCancelled();
    }

    public static void onPlayerTick(Player player) {
        SocketedHooks.onPlayerTick(player);
    }

    public static int onExperienceDrop(@Nullable Player attacker, LivingEntity victim, int amount) {
        return SocketedHooks.onExperienceDrop(attacker, victim, amount);
    }
}