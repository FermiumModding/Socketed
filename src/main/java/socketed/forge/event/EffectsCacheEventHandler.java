package socketed.forge.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import socketed.SocketedCommon;
import socketed.api.common.effectscache.EffectsCacheHandler;

@Mod.EventBusSubscriber(modid = SocketedCommon.MODID)
public class EffectsCacheEventHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEquipmentChanged(LivingEquipmentChangeEvent event) {
        if(!(event.getEntityLiving() instanceof EntityPlayer)) return;
        EffectsCacheHandler.onEquipmentChanged((EntityPlayer)event.getEntityLiving(), event.getSlot(), event.getFrom(), event.getTo());
    }
}
