package socketed.common.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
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
import socketed.api.socket.TieredSocket;
import socketed.common.init.ModLootFunctions;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class LootFunctionSetSockets extends LootItemConditionalFunction {

    private final List<Integer> socketTiers;

    public LootFunctionSetSockets(LootItemCondition[] conditions, List<Integer> socketTiers) {
        super(conditions);
        this.socketTiers = socketTiers;
    }

    @Override
    @Nonnull
    public ItemStack run(@Nonnull ItemStack stack, @Nonnull LootContext context) {
        if(stack.isEmpty() || stack.getMaxStackSize() > 1) return stack;
        ISocketable cap = SocketableHandler.get(stack);
        if(cap != null) {
            for(int tier : this.socketTiers) {
                cap.addSocket(new TieredSocket(tier));
            }
        }
        return stack;
    }

    @Override
    @Nonnull
    public LootItemFunctionType getType() {
        return ModLootFunctions.SET_SOCKETS.get();
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<LootFunctionSetSockets> {

        @Override
        public void serialize(@Nonnull JsonObject object, @Nonnull LootFunctionSetSockets function, @Nonnull JsonSerializationContext serializationContext) {
            super.serialize(object, function, serializationContext);
            JsonArray tiers = new JsonArray();
            for(int tier : function.socketTiers) tiers.add(tier);
            object.add("socketTiers", tiers);
        }

        @Override
        @Nonnull
        public LootFunctionSetSockets deserialize(@Nonnull JsonObject object, @Nonnull JsonDeserializationContext deserializationContext, @Nonnull LootItemCondition[] conditions) {
            List<Integer> socketTiers = new ArrayList<>();
            for(JsonElement tier : GsonHelper.getAsJsonArray(object, "socketTiers")) {
                socketTiers.add(GsonHelper.convertToInt(tier, "socket tier"));
            }
            return new LootFunctionSetSockets(conditions, socketTiers);
        }
    }
}