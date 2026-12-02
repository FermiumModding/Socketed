package socketed.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import socketed.api.util.SocketedUtil;
import socketed.common.loot.DefaultSocketsGenerator;
import socketed.common.loot.IItemCreationContext;

import java.util.function.Consumer;

@Mixin(LootTable.class)
public abstract class LootTableMixin {

    @Unique
    private static final ThreadLocal<Boolean> socketed$generating = ThreadLocal.withInitial(() -> false);

    /**
     * Wraps the output so sockets are attempted after entry, pool and table functions have all been applied
     * Nested table references call this again, only the outermost call adds sockets so items aren't rolled twice
     */
    @WrapMethod(method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V")
    private void socketed_vanillaLootTable_getRandomItemsRaw(LootContext context, Consumer<ItemStack> output, Operation<Void> original) {
        //Block drops are not considered loot
        if(socketed$generating.get() || context.hasParam(LootContextParams.BLOCK_STATE)) {
            original.call(context, output);
            return;
        }
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        boolean mobDrop = entity instanceof LivingEntity && context.hasParam(LootContextParams.DAMAGE_SOURCE);
        //Mob specific loot generation, otherwise general loot generation such as chests
        IItemCreationContext creationContext = mobDrop ? DefaultSocketsGenerator.SocketedItemCreationContext.MOB_DROP : DefaultSocketsGenerator.SocketedItemCreationContext.LOOT;

        socketed$generating.set(true);
        try {
            original.call(context, (Consumer<ItemStack>)stack -> {
                SocketedUtil.addSocketsToStack(stack, creationContext);
                output.accept(stack);
            });
        }
        finally {
            socketed$generating.set(false);
        }
    }
}
