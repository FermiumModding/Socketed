package socketed.api.common.effectscache;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import socketed.api.common.capabilities.socketable.CapabilitySocketableHandler;
import socketed.api.common.capabilities.socketable.ICapabilitySocketable;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketed.common.socket.gem.effect.AttributeGemEffect;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public abstract class EffectsCacheHandler {

    /**
     * @return the player's cached active effects, or null on the client as effects are only cached server-side
     */
    @Nullable
    public static IEffectsCache get(EntityPlayer player) {
        if(player.world.isRemote) return null;
        return ((IEffectsCacheHolder)player).socketed$getEffectsCache();
    }

    //No need to handle player cloning (death/end portal) because the new player entity will fire equipment changes anyway
    //This handling assumes that gems cant be added or removed while wearing the item
    //This doesn't fire when swapping from one item to another of same item type in creative mode for whatever reason
    public static void onEquipmentChanged(EntityPlayer player, EntityEquipmentSlot slot, ItemStack stackOld, ItemStack stackNew) {
        if(player.world.isRemote) return;

        //Reskillable changes the value behind the "to" itemstack to empty if requirements are not met, but it shouldn't matter
        //As its unequipping the armor only on next tick, so event gets triggered twice (equip, unequip)

        //As this event is only posted related to EntityEquipmentSlot, switching based on it doesnt matter much
        //Mods that add slots will need their own equipment change handling
        ISlotType slotType = SocketedSlotTypes.fromEntityEquipmentSlot(slot);
        if(slotType == SocketedSlotTypes.NONE) return;

        //TODO: Retest and ensure attributes applied server-side-only are synced automatically to client
        IEffectsCache cachedEffects = get(player);
        if(cachedEffects == null) return;

        ICapabilitySocketable capOld = stackOld.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        ICapabilitySocketable capNew = stackNew.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);

        //This event also fires for changes such as durability loss, don't remove and reapply effects if the sockets are the same
        if(capOld != null && capNew != null && stackOld.getItem() == stackNew.getItem() &&
           CapabilitySocketableHandler.CAP_SOCKETABLE.writeNBT(capOld, null).equals(CapabilitySocketableHandler.CAP_SOCKETABLE.writeNBT(capNew, null))) return;

        //Remove all modifiers that were from removed item
        if(capOld != null) {
            for(GenericGemEffect effect : capOld.getAllActiveEffects(slotType)) {
                effect.onUnequip(player, stackOld);
            }
        }

        //Apply new modifiers from new item and cache active non-attribute effects
        List<GenericGemEffect> effectsToCache = new ArrayList<>();
        if(capNew != null) {
            List<GenericGemEffect> effectsNew = capNew.getAllActiveEffects(slotType);
            for(GenericGemEffect effect : effectsNew) {
                effect.onEquip(player, stackNew);
                if(!(effect instanceof AttributeGemEffect)) {
                    //Attribute effects are handled in onEquip, only non-attribute effects are cached in the player effects cache
                    effectsToCache.add(effect);
                }
            }
        }
        //Replaces by slot, instantiated effects like MultiEffectGemEffect wont be the same objects as those cached on equip
        cachedEffects.setSlotEffects(slotType, effectsToCache);
    }
}
