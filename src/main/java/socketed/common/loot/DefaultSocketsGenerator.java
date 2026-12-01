package socketed.common.loot;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import socketed.api.common.capabilities.socketable.CapabilitySocketableHandler;
import socketed.api.common.capabilities.socketable.ICapabilitySocketable;
import socketed.common.config.SocketedConfig;
import socketed.common.config.SocketableConfig;
import socketed.common.config.AddSocketsConfig;
import socketed.api.socket.TieredSocket;

import java.util.Random;

public class DefaultSocketsGenerator {
    
    private static final Random RAND = new Random();

    public static void addSockets(ItemStack stack, IItemCreationContext context) {
        if(stack == null || stack.isEmpty() || stack.getMaxStackSize() > 1) return;
        ICapabilitySocketable itemSockets = stack.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(itemSockets == null) return;
        //Only add sockets to items that don't have sockets yet
        //Adding alreadyBeenChecked tag *shouldn't* be needed currently, at least not with the given contexts yet
        if(itemSockets.getSocketCount() != 0) return;

        // default behavior
        // - creation context (merchant, loot, drops) gives base chance and max sockets that can be rolled
        // - distribution between tiers is fixed in config (for example 1 5 2 1 for tiers 0-3)
        // - item type gives amount of rolls
        // - and item material enchantability gives chance for the rolls
        // - example helmet: 3 rolls, diamond: each 50% chance

        if(RAND.nextFloat() > context.getChance()) return;
        
        int rollAmount = DefaultSocketsGenerator.getRollAmount(stack);
        float rollChance = DefaultSocketsGenerator.getRollChance(stack);

        DefaultSocketsGenerator.addSocketsRandomly(stack, context.getMaxSockets(), rollAmount, rollChance);
    }

    public static void addSocketsRandomly(ItemStack stack, int maxSockets, int rollAmount, float rollChance) {
        if(stack == null || stack.isEmpty() || stack.getMaxStackSize() > 1) return;
        ICapabilitySocketable itemSockets = stack.getCapability(CapabilitySocketableHandler.CAP_SOCKETABLE, null);
        if(itemSockets == null) return;
        //Only add sockets to items that don't have sockets yet
        //Adding alreadyBeenChecked tag *shouldn't* be needed currently, at least not with the given contexts yet
        if(itemSockets.getSocketCount() != 0) return;

        for(int i = 0; i < rollAmount; i++) {
            if(itemSockets.getSocketCount() >= maxSockets) break;
            if(RAND.nextFloat() <= rollChance) {
                //TODO: allow for default loot to get non-tiered sockets?
                itemSockets.addSocket(new TieredSocket(DefaultSocketsGenerator.getRandomTierForSocket()));
            }
        }
    }

    private static int getRollAmount(ItemStack stack) {
        String socketableType = SocketableConfig.getSocketableType(stack);
        return socketableType == null ? 0 : AddSocketsConfig.getSocketRollCount(socketableType);
    }

    private static float getRollChance(ItemStack stack) {
        Item item = stack.getItem();

        //Override by item
        float chance = AddSocketsConfig.getSocketRollChance(item);
        if(chance >= 0) return chance;

        //Vanilla enchanting always uses enchantability divided by 4, so we do the same.
        //Items without a material will have tier 0 and use base chance only
        float enchantabilityTier = (float)item.getItemEnchantability(stack) / 4.0F;
        return SocketedConfig.socketRollBaseChance() + enchantabilityTier * SocketedConfig.socketRollChancePerEnchantabilityTier();
    }

    private static int getRandomTierForSocket() {
        //Weighted roll
        int totalWeights = 0;
        for(int weight : SocketedConfig.socketTierWeights()) {
            totalWeights += weight;
        }

        int randWeight = RAND.nextInt(totalWeights);
        for(int i = 0; i < SocketedConfig.socketTierWeights().length; i++) {
            randWeight -= SocketedConfig.socketTierWeights()[i];
            if(randWeight < 0) return i;
        }
        return 0;
    }

    public enum SocketedItemCreationContext implements IItemCreationContext {
        
        MERCHANT {
            @Override public float getChance() {
                return SocketedConfig.chanceOnMerchant();
            }
            @Override public int getMaxSockets() {
                return SocketedConfig.maxSocketsOnMerchant();
            }
        },
        
        LOOT {
            @Override public float getChance() {
                return SocketedConfig.chanceOnLootGen();
            }
            @Override public int getMaxSockets() {
                return SocketedConfig.maxSocketsOnLootGen();
            }
        },
        
        MOB_DROP {
            @Override public float getChance() {
                return SocketedConfig.chanceOnMobDrop();
            }
            @Override public int getMaxSockets() {
                return SocketedConfig.maxSocketsOnMobDrop();
            }
        }
    }
}