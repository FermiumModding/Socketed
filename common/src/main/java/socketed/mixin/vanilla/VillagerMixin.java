package socketed.mixin.vanilla;

import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import socketed.common.SocketedHooks;

@Mixin(Villager.class)
public abstract class VillagerMixin {

    /**
     * Special prices are applied when a player starts trading and reset when they stop
     */
    @Inject(
            method = "updateSpecialPrices",
            at = @At("TAIL")
    )
    private void socketed_vanillaVillager_updateSpecialPrices(Player player, CallbackInfo ci) {
        SocketedHooks.onTradeOffers(player, ((Villager)(Object)this).getOffers());
    }
}