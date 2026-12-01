package socketed.forge.compat;

import bettercombat.mod.event.RLCombatModifyDamageEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import socketed.api.util.SocketedUtil;

public class RLCombatCompat {

    //record hand sensitive cooldown strength and attacking hand
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRLCombatModifyDamagePre(RLCombatModifyDamageEvent.Pre event) {
        EntityPlayer player = event.getEntityPlayer();
        if(player == null || player.world.isRemote) return;
        SocketedUtil.recordAttackStrength(player, event.getCooledStrength());
        SocketedUtil.recordAttackHand(player, event.getOffhand());
    }
}
