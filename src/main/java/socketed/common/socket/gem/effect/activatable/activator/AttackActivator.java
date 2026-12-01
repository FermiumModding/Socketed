package socketed.common.socket.gem.effect.activatable.activator;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.common.socketable.ISocketable;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.util.SocketedUtil;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;

import javax.annotation.Nullable;

public abstract class AttackActivator extends GenericActivator {
	
	public enum EventType {
		ATTACK,
		HURT,
		DAMAGE
	}

	@SerializedName("Directly Activated")
	protected Boolean directlyActivated;
	@SerializedName("Event Type")
	protected EventType eventType;

	public AttackActivator(@Nullable GenericCondition condition, boolean directlyActivated, EventType eventType) {
		super(condition);
		this.directlyActivated = directlyActivated;
		this.eventType = eventType;
	}

	public EventType getEventType() {
		return this.eventType;
	}

	/**
	 * DirectlyActivated: Optional, default false
	 * Event Type: Optional, default HURT
	 */
	@Override
	public boolean validate() {
		if(this.directlyActivated == null) this.directlyActivated = false;
		if(this.eventType == null) this.eventType = EventType.HURT;

		return super.validate();
	}
	
	/**
	 * Called when an entity is attacked, hurt or damaged
	 * Target and attacker can not be the same entity
	 * If the callback is cancelled, cancels the attack/hurt/damage
	 * @param effect the effect parent of this activator
	 * @param callback the callback to allow for the effect to cancel or modify the damage and conditions to check the DamageSource
	 * @param player the player that is the source of the effect
	 * @param other the other entity involved in the attack event, can be attacker (Attacked) or target (Attacking)
	 * @param directlyActivated if the source of the effect is the attacker's weapon rather than the player's effect cache
	 */
	public void attemptAttackActivation(ActivatableGemEffect effect, IEffectCallback callback, EntityPlayer player, EntityLivingBase other, boolean directlyActivated, EventType type) {
		//Check if direct activation is required
		if(directlyActivated != this.directlyActivated) return;
		//Check if it's in the correct event
		if(type != this.eventType) return;
		if(this.testCondition(callback, player, other)) {
			effect.affectTargets(callback, player, other);
		}
	}

	/**
	 * Handling for AttackActivators, called when an entity is attacked, hurt or damaged
	 * Hurt with no damage should not be passed
	 */
	public static void handleDamage(DamageCallback callback, EventType type) {
		EntityLivingBase target = callback.getTarget();
		DamageSource source = callback.getSource();
		if(target == null) return;
		if(target.world.isRemote) return;
		if(source == null) return;

		//Prioritize checking the direct attacker, prevent ranged pet attacks from triggering attacker effects such as lycanites
		boolean isMelee = SocketedUtil.isDamageSourceMelee(source);
		boolean isRanged = !isMelee && SocketedUtil.isDamageSourceRanged(source);

		EntityLivingBase attacker;
		if(isMelee) attacker = (EntityLivingBase)source.getImmediateSource();
		else if(isRanged) attacker = (EntityLivingBase)source.getTrueSource();
		else return;
		
		//Dont trigger on self damage if that manages to happen
		if(target == attacker) return;

		//AttackedActivator handling
		if(target instanceof EntityPlayer) {
			handleAttacked(callback, (EntityPlayer)target, attacker, type);
		}
		
		//Return before offensive effects if defensive effects cancelled attack
		if(callback.isCancelled()) {
			return;
		}
		
		//AttackingActivator handling
		if(attacker instanceof EntityPlayer && !ActivatableGemEffect.isPerformingEffects((EntityPlayer)attacker)) {
			handleAttacking(callback, (EntityPlayer)attacker, target, type);
		}
	}
	
	private static void handleAttacked(DamageCallback callback, EntityPlayer player, EntityLivingBase attacker, EventType type) {
		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;
		
		//Handle cached effects
		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(AttackedActivator.class)) {
			AttackedActivator activator = (AttackedActivator) effect.getActivator();
			activator.attemptAttackActivation(effect, callback, player, attacker, false, type);
		}

		//TODO: FirstAid directlyActivated compat
		//TODO: could do direct activation of active shield
	}
	
	private static void handleAttacking(DamageCallback callback, EntityPlayer player, EntityLivingBase target, EventType type) {
		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;
		
		//Handle cached effects
		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(AttackingActivator.class)) {
			AttackingActivator activator = (AttackingActivator) effect.getActivator();
			activator.attemptAttackActivation(effect, callback, player, target, false, type);
		}
		
		//Handle direct activation effects
		//RLCombat swaps offhand into mainhand before posting LivingAttack for offhand attacks
		ItemStack weaponStack = player.getHeldItemMainhand();
		if(weaponStack.isEmpty()) return;
		
		ISocketable sockets = SocketableHandler.get(weaponStack);
		if(sockets == null) return;
		
		ISlotType attackingHand = SocketedUtil.isOffhandAttack(player) ? SocketedSlotTypes.OFFHAND : SocketedSlotTypes.MAINHAND;
		for(GenericGemEffect effect : sockets.getAllActiveEffects(attackingHand)) {
			if(effect instanceof ActivatableGemEffect && ((ActivatableGemEffect)effect).getActivator() instanceof AttackingActivator) {
				AttackingActivator activator = (AttackingActivator)((ActivatableGemEffect)effect).getActivator();
				activator.attemptAttackActivation((ActivatableGemEffect)effect, callback, player, target, true, type);
			}
		}
	}
}
