package socketed.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.activatable.callback.DeathCallback;
import socketed.api.util.SocketedUtil;
import socketed.common.attributes.AttributeHandler;
import socketed.common.socket.gem.effect.activatable.activator.AttackActivator;
import socketed.common.socket.gem.effect.activatable.activator.KillActivator;
import socketed.common.socket.gem.effect.activatable.activator.PassiveActivator;

import javax.annotation.Nullable;

public abstract class SocketedHooks {

    /**
     * Before invulnerability and armor, the amount can not be modified
     */
    public static void onLivingAttacked(DamageCallback callback) {
        AttackActivator.handleDamage(callback, AttackActivator.EventType.ATTACK);
    }

    /**
     * Before armor and potion reductions
     */
    public static void onLivingHurt(DamageCallback callback) {
        if(callback.getAmount() <= 0.0F) return;
        AttackActivator.handleDamage(callback, AttackActivator.EventType.HURT);
    }

    /**
     * After all reductions, before the damage is applied
     */
    public static void onLivingDamaged(DamageCallback callback) {
        AttackActivator.handleDamage(callback, AttackActivator.EventType.DAMAGE);
    }

    public static void onLivingDeath(DeathCallback callback) {
        KillActivator.handleDeath(callback);
    }

    public static void onPlayerTick(Player player) {
        PassiveActivator.handlePlayerTick(player);
    }

    /**
     * Before the attack is performed and the attack cooldown is reset
     */
    public static void onPlayerAttackEntity(Player player) {
        SocketedUtil.handleAttackEntity(player);
    }

    public static void onEquipmentChanged(Player player, EquipmentSlot slot, ItemStack from, ItemStack to) {
        EffectsCacheHandler.onEquipmentChanged(player, slot, from, to);
    }


    /**
     * @return the new amount of experience to drop
     */
    public static int onExperienceDrop(@Nullable Player attacker, @Nullable LivingEntity victim, int amount) {
        return AttributeHandler.modifyExperienceDrop(attacker, victim, amount);
    }

    public static void onTradeOffers(@Nullable Player player, @Nullable MerchantOffers trades) {
        AttributeHandler.modifyTradeOffers(player, trades);
    }
}
