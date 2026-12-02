package socketed.mixin.vanilla;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import socketed.api.util.SocketedUtil;
import socketed.common.loot.DefaultSocketsGenerator;

import java.util.function.Consumer;

@Mixin(LootItem.class)
public abstract class LootItemMixin {

    /**
     * Wraps the output consumer so sockets are attempted after the entry's loot functions are applied
     */
    @ModifyVariable(
            method = "createItemStack",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Consumer<ItemStack> socketed_vanillaLootItem_createItemStack(Consumer<ItemStack> consumer, Consumer<ItemStack> original, LootContext context) {
        //Block drops are not considered loot
        if(context.hasParam(LootContextParams.BLOCK_STATE)) return consumer;
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        boolean mobDrop = entity instanceof LivingEntity && context.hasParam(LootContextParams.DAMAGE_SOURCE);
        return stack -> {
            //Mob specific loot generation, otherwise general loot generation such as chests
            SocketedUtil.addSocketsToStack(stack, mobDrop ? DefaultSocketsGenerator.SocketedItemCreationContext.MOB_DROP : DefaultSocketsGenerator.SocketedItemCreationContext.LOOT);
            consumer.accept(stack);
        };
    }
}