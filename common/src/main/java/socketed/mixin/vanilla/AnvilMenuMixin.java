package socketed.mixin.vanilla;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import socketed.api.common.socketable.ISocketable;
import socketed.api.common.socketable.SocketableHandler;
import socketed.common.config.SocketedConfig;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {

    @Shadow @Final private DataSlot cost;

    public AnvilMenuMixin(MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId, playerInventory, access);
    }

    @Inject(
            method = "createResult",
            at = @At("RETURN")
    )
    private void socketed_vanillaAnvilMenu_createResult(CallbackInfo ci) {
        if(!SocketedConfig.enchantmentLock()) return;
        ItemStack output = this.resultSlots.getItem(0);
        if(output.isEmpty() || !output.isEnchanted()) return;

        ISocketable cap = SocketableHandler.get(output);
        if(cap == null || cap.getSocketCount() <= 0) return;

        ItemStack input = this.inputSlots.getItem(0);
        if(EnchantmentHelper.getEnchantments(output).equals(EnchantmentHelper.getEnchantments(input))) return;

        this.resultSlots.setItem(0, ItemStack.EMPTY);
        this.cost.set(0);
    }
}