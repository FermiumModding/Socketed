package socketed.common.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import socketed.api.common.socketable.ISocketable;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.util.SocketedUtil;
import socketed.common.init.ModLootFunctions;

import javax.annotation.Nonnull;

public class LootFunctionAddSocketsRandomly extends LootItemConditionalFunction {

    private final int maxSockets;
    private final int rollCount;
    private final float rollChance;

    public LootFunctionAddSocketsRandomly(LootItemCondition[] conditions, int maxSockets, int rollCount, float rollChance) {
        super(conditions);
        this.maxSockets = maxSockets;
        this.rollCount = rollCount;
        this.rollChance = rollChance;
    }

    @Override
    @Nonnull
    public ItemStack run(@Nonnull ItemStack stack, @Nonnull LootContext context) {
        if(stack.isEmpty() || stack.getMaxStackSize() > 1) return stack;
        ISocketable cap = SocketableHandler.get(stack);
        if(cap != null) {
            SocketedUtil.addSocketsToStackRandomly(stack, this.maxSockets, this.rollCount, this.rollChance);
        }
        return stack;
    }

    @Override
    @Nonnull
    public LootItemFunctionType getType() {
        return ModLootFunctions.SOCKET_RANDOMLY.get();
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<LootFunctionAddSocketsRandomly> {

        @Override
        public void serialize(@Nonnull JsonObject object, @Nonnull LootFunctionAddSocketsRandomly function, @Nonnull JsonSerializationContext serializationContext) {
            super.serialize(object, function, serializationContext);
            object.addProperty("maxSockets", function.maxSockets);
            object.addProperty("rollCount", function.rollCount);
            object.addProperty("rollChance", function.rollChance);
        }

        @Override
        @Nonnull
        public LootFunctionAddSocketsRandomly deserialize(@Nonnull JsonObject object, @Nonnull JsonDeserializationContext deserializationContext, @Nonnull LootItemCondition[] conditions) {
            int maxSockets = GsonHelper.getAsInt(object, "maxSockets", 0);
            int rollCount = GsonHelper.getAsInt(object, "rollCount", 0);
            float rollChance = GsonHelper.getAsFloat(object, "rollChance", 0F);
            return new LootFunctionAddSocketsRandomly(conditions, maxSockets, rollCount, rollChance);
        }
    }
}