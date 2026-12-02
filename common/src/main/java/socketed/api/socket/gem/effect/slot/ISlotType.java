package socketed.api.socket.gem.effect.slot;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

import java.util.Set;

public interface ISlotType {
	
	/**
	 * Note: Use SocketedUtil::isStackValidForSlot if possible to allow for config override compatibility
	 * @return true if the provided ItemStack is valid for this ISlotType
	 */
	boolean isStackValid(ItemStack stack);
	
	/**
	 * @return true if the provided ISlotType is valid for this ISlotType (Equals or inherits)
	 */
	boolean isSlotValid(ISlotType type);
	
	/**
	 * @return the ItemStack(s) equipped on the provided Player for this ISlotType
	 */
	Set<ItemStack> getEquippedStacks(Player player);
	
	/**
	 * @return the tooltip key for this ISlotType
	 */
	String getTooltipKey();
	
	/**
	 * @return the tooltip component for the given ISlotType
	 */
	static Component getSlotTooltip(ISlotType slotType) {
		return Component.translatable("socketed.tooltip.slottype." + slotType.getTooltipKey());
	}
}