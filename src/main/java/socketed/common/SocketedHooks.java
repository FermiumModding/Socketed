package socketed.common;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipeList;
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

    public static void onPlayerTick(EntityPlayer player) {
        PassiveActivator.handlePlayerTick(player);
    }

    /**
     * Before the attack is performed and the attack cooldown is reset
     */
    public static void onPlayerAttackEntity(EntityPlayer player) {
        SocketedUtil.handleAttackEntity(player);
    }

    public static void onEquipmentChanged(EntityPlayer player, EntityEquipmentSlot slot, ItemStack from, ItemStack to) {
        EffectsCacheHandler.onEquipmentChanged(player, slot, from, to);
    }

    public static void onPlayerConstructed(EntityPlayer player) {
        AttributeHandler.registerPlayerAttributes(player);
    }

    /**
     * @return the new amount of experience to drop
     */
    public static int onExperienceDrop(@Nullable EntityPlayer attacker, @Nullable EntityLivingBase victim, int amount) {
        return AttributeHandler.modifyExperienceDrop(attacker, victim, amount);
    }

    public static void onTradeOffers(@Nullable EntityPlayer player, @Nullable MerchantRecipeList trades) {
        AttributeHandler.modifyTradeOffers(player, trades);
    }
}
