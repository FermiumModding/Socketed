package socketed.forge.compat;

import ichttt.mods.firstaid.api.damagesystem.AbstractDamageablePart;
import ichttt.mods.firstaid.api.damagesystem.AbstractPlayerDamageModel;
import ichttt.mods.firstaid.api.enums.EnumPlayerPart;
import ichttt.mods.firstaid.api.event.FirstAidLivingDamageEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.DamageSource;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketed.common.socket.gem.effect.activatable.activator.AttackActivator;
import socketed.common.socket.gem.effect.activatable.activator.AttackedActivator;
import socketed.api.util.SocketedUtil;

import java.util.HashSet;
import java.util.Set;

public class FirstAidCompat {
    @SubscribeEvent
    public static void onFirstAidLivingDamage(FirstAidLivingDamageEvent event) {
        AbstractPlayerDamageModel modelBefore = event.getBeforeDamage();
        AbstractPlayerDamageModel modelAfter = event.getAfterDamage();

        Set<EntityEquipmentSlot> hitParts = new HashSet<>();
        for(EnumPlayerPart part : EnumPlayerPart.values()) {
            AbstractDamageablePart partBefore = modelBefore.getFromEnum(part);
            AbstractDamageablePart partAfter = modelAfter.getFromEnum(part);
            boolean gotHit = partBefore.getAbsorption() > partAfter.getAbsorption() || partBefore.currentHealth > partAfter.currentHealth;

            if(gotHit) {
                hitParts.add(part.slot);
            }
        }

        if(event.getEntityLiving() == null) return;
        //FirstAid damage has already been applied to the model, so the amount is not modifiable
        DamageCallback callback = new DamageCallback(event.getEntityLiving(), event.getSource(), 0.0F, false, event.isCanceled());
        handleEvent(event, event.getSource(), callback, hitParts);
        if(event.isCancelable()) event.setCanceled(callback.isCancelled());
    }

    public static void handleEvent(FirstAidLivingDamageEvent event, DamageSource source, DamageCallback callback, Set<EntityEquipmentSlot> hitParts) {
        if(event.getEntityLiving() == null) return;
        if(event.getEntityLiving().world.isRemote) return;
        if(!(event.getEntityLiving() instanceof EntityPlayer)) return; //First Aid only works for players
        if(source == null) return;

        //Prioritize checking the direct attacker, prevent ranged pet attacks from triggering attacker effects such as lycanites
        boolean isMelee = SocketedUtil.isDamageSourceMelee(source);
        boolean isRanged = !isMelee && SocketedUtil.isDamageSourceRanged(source);

        EntityLivingBase target = event.getEntityLiving();
        EntityLivingBase attacker;
        if(isMelee) attacker = (EntityLivingBase)source.getImmediateSource();
        else if(isRanged) attacker = (EntityLivingBase)source.getTrueSource();
        else return;

        //Dont trigger on self damage if that manages to happen
        if(target == attacker) return;

        //AttackedActivator handling
        handleAttacked(callback, (EntityPlayer)target, attacker, hitParts);
    }

    private static void handleAttacked(DamageCallback callback, EntityPlayer player, EntityLivingBase attacker, Set<EntityEquipmentSlot> hitEquipmentSlots) {
        IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
        if(cachedEffects == null) return;

        //Handle cached effects
        cachedEffects.getEffectsForActivator(AttackedActivator.class).stream()
                .filter(effect -> hitEquipmentSlots.stream().anyMatch(slot -> effect.getSlotType().isSlotValid(SocketedSlotTypes.fromEntityEquipmentSlot(slot))))
                .forEach(effect -> {
                    AttackedActivator activator = (AttackedActivator) effect.getActivator();
                    activator.attemptAttackActivation(effect, callback, player, attacker, true, AttackActivator.EventType.DAMAGE);
                });

        //TODO: could do direct activation of active shield
    }
}
