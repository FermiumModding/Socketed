package socketed.common.attributes;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import javax.annotation.Nullable;

public class AttributeHandler {

    /**
     * @return the experience dropped by a killed entity after applying the attacking player's experience attribute
     */
    public static int modifyExperienceDrop(@Nullable Player player, @Nullable LivingEntity victim, int amount) {
        if(player == null) return amount;
        if(victim == null) return amount;
        if(amount <= 0) return amount;

        AttributeInstance xpAttribute = player.getAttribute(SocketedAttributes.experience());
        if(xpAttribute == null) return amount;
        xpAttribute.setBaseValue(amount);
        double value = xpAttribute.getValue();
        int experience = Mth.floor(value);
        if(player.getRandom().nextDouble() < value - experience) experience++;
        xpAttribute.setBaseValue(0);
        return Math.max(0, experience);
    }

    /**
     * Adjusts the special price of the trades based on the player's trade cost attribute
     * Special prices are reset by the merchant when trading stops, so the original trades are not permanently modified
     */
    public static void modifyTradeOffers(@Nullable Player player, @Nullable MerchantOffers trades) {
        if(player == null) return;
        if(player.level().isClientSide()) return;
        if(trades == null) return;

        AttributeInstance tradeAttribute = player.getAttribute(SocketedAttributes.tradeCost());
        if(tradeAttribute == null || tradeAttribute.getModifiers().isEmpty()) return;

        for(MerchantOffer offer : trades) {
            ItemStack cost = offer.getCostA();
            if(cost.getCount() <= 1) continue;
            tradeAttribute.setBaseValue(cost.getCount());
            int newCount = Mth.clamp((int)Math.round(tradeAttribute.getValue()), 1, cost.getMaxStackSize());
            if(newCount != cost.getCount()) offer.addToSpecialPriceDiff(newCount - cost.getCount());
        }
        tradeAttribute.setBaseValue(0);
    }
}
