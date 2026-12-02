package socketed.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import socketed.api.util.SocketedUtil;
import socketed.common.loot.DefaultSocketsGenerator;

@Mixin(targets = "net.minecraft.world.entity.npc.VillagerTrades$ItemsForEmeralds")
public abstract class VillagerTradesItemsMixin {

    @ModifyReturnValue(
            method = "getOffer",
            at = @At("RETURN")
    )
    private MerchantOffer socketed_vanillaVillagerTradesItemsForEmeralds_getOffer(MerchantOffer original) {
        if(original != null) SocketedUtil.addSocketsToStack(original.getResult(), DefaultSocketsGenerator.SocketedItemCreationContext.MERCHANT);
        return original;
    }
}