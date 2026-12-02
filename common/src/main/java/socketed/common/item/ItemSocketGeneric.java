package socketed.common.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import socketed.api.socket.GenericSocket;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemSocketGeneric extends Item {
	
	public ItemSocketGeneric(Properties properties) {
		super(properties);
	}
	
	@Nonnull
	public GenericSocket getNewSocket() {
		return new GenericSocket();
	}
	
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.socketed.socket.socket_generic.tooltip"));
	}
}