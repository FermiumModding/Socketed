package socketed.common.socket.gem.effect.activatable.activator;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.DeathCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class KillActivator extends GenericActivator {

	public static final String TYPE_NAME = "Kill";

	public KillActivator(@Nullable GenericCondition condition) {
		super(condition);
	}

	/**
	 * Called on entity death when the player is the true source of the killing damage (melee or ranged)
	 * If the callback is cancelled, cancels the death and sets the killed entity's health to a minimum of 1.0
	 * @param effect the effect parent of this activator
	 * @param callback the death callback, allows conditions such as Damage Source and effects to cancel the death
	 * @param player the player that is the source of the effect
	 * @param killed the entity that was killed
	 */
	protected void attemptKillActivation(ActivatableGemEffect effect, DeathCallback callback, Player player, LivingEntity killed) {
		if(this.testCondition(callback, player, killed)) {
			effect.affectTargets(callback, player, killed);
		}
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.activator.kill");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Handling for KillActivators, called when an entity dies, should not be called if another mod already prevented the death
	 */
	public static void handleDeath(DeathCallback callback) {
		LivingEntity killed = callback.getKilled();
		if(killed == null || killed.level().isClientSide()) return;
		if(callback.getSource() == null) return;
		if(!(callback.getSource().getEntity() instanceof Player)) return;
		Player player = (Player)callback.getSource().getEntity();
		if(player == killed) return;

		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;

		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(KillActivator.class)) {
			((KillActivator)effect.getActivator()).attemptKillActivation(effect, callback, player, killed);

			if(callback.isCancelled()) {
				if(killed.getHealth() <= 0.0F) killed.setHealth(1.0F);
				return;
			}
		}
	}
}