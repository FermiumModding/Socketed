package socketed.common.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import socketed.api.socket.GenericSocket;
import socketed.api.socket.TieredSocket;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemSocketTier extends ItemSocketGeneric {
	
	protected final int tier;
	
	public ItemSocketTier(Properties properties, int tier) {
		super(properties);
		this.tier = tier;
	}
	
	@Override
	@Nonnull
	public GenericSocket getNewSocket() {
		return new TieredSocket(this.tier);
	}
	
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.socketed.socket.socket_tier_" + this.tier + ".tooltip"));
	}
}