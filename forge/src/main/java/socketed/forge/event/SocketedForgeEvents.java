package socketed.forge.event;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.activatable.callback.DeathCallback;
import socketed.common.SocketedHooks;

public class SocketedForgeEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingAttack(LivingAttackEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntity(), event.getSource(), event.getAmount(), false, event.isCanceled());
        SocketedHooks.onLivingAttacked(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntity(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedHooks.onLivingHurt(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDamage(LivingDamageEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntity(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedHooks.onLivingDamaged(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDeath(LivingDeathEvent event) {
        DeathCallback callback = new DeathCallback(event.getEntity(), event.getSource(), event.isCanceled());
        SocketedHooks.onLivingDeath(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if(event.getEntity() instanceof Player) SocketedHooks.onPlayerTick((Player)event.getEntity());
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        SocketedHooks.onPlayerAttackEntity(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEquipmentChanged(LivingEquipmentChangeEvent event) {
        if(!(event.getEntity() instanceof Player)) return;
        SocketedHooks.onEquipmentChanged((Player)event.getEntity(), event.getSlot(), event.getFrom(), event.getTo());
    }

    @SubscribeEvent
    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        event.setDroppedExperience(SocketedHooks.onExperienceDrop(event.getAttackingPlayer(), event.getEntity(), event.getDroppedExperience()));
    }

    public static void setCanceled(Event event, boolean canceled) {
        if(event.isCancelable()) event.setCanceled(canceled);
    }
}
