package socketed.forge.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.village.MerchantTradeOffersEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import socketed.SocketedCommon;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.activatable.callback.DeathCallback;
import socketed.common.SocketedHooks;

@Mod.EventBusSubscriber(modid = SocketedCommon.MODID)
public class SocketedForgeEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingAttack(LivingAttackEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntityLiving(), event.getSource(), event.getAmount(), false, event.isCanceled());
        SocketedHooks.onLivingAttacked(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntityLiving(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedHooks.onLivingHurt(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDamage(LivingDamageEvent event) {
        DamageCallback callback = new DamageCallback(event.getEntityLiving(), event.getSource(), event.getAmount(), true, event.isCanceled());
        SocketedHooks.onLivingDamaged(callback);
        event.setAmount(callback.getAmount());
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDeath(LivingDeathEvent event) {
        DeathCallback callback = new DeathCallback(event.getEntityLiving(), event.getSource(), event.isCanceled());
        SocketedHooks.onLivingDeath(callback);
        setCanceled(event, callback.isCancelled());
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if(event.getEntityLiving() instanceof EntityPlayer) SocketedHooks.onPlayerTick((EntityPlayer)event.getEntityLiving());
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        SocketedHooks.onPlayerAttackEntity(event.getEntityPlayer());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEquipmentChanged(LivingEquipmentChangeEvent event) {
        if(!(event.getEntityLiving() instanceof EntityPlayer)) return;
        SocketedHooks.onEquipmentChanged((EntityPlayer)event.getEntityLiving(), event.getSlot(), event.getFrom(), event.getTo());
    }

    @SubscribeEvent
    public static void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if(event.getEntity() instanceof EntityPlayer) SocketedHooks.onPlayerConstructed((EntityPlayer)event.getEntity());
    }

    @SubscribeEvent
    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        event.setDroppedExperience(SocketedHooks.onExperienceDrop(event.getAttackingPlayer(), event.getEntityLiving(), event.getDroppedExperience()));
    }

    @SubscribeEvent
    public static void onTradeOffers(MerchantTradeOffersEvent event) {
        SocketedHooks.onTradeOffers(event.getPlayer(), event.getList());
    }

    public static void setCanceled(Event event, boolean canceled) {
        if(event.isCancelable()) event.setCanceled(canceled);
    }
}
