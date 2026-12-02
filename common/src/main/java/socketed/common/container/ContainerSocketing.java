package socketed.common.container;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import socketed.api.util.SocketedUtil;
import socketed.common.config.SocketedConfig;
import socketed.common.init.ModBlocks;
import socketed.common.init.ModMenus;
import socketed.mixin.vanilla.SlotAccessor;

import javax.annotation.Nonnull;
import java.util.List;

public class ContainerSocketing extends AbstractContainerMenu {

    private static final int HIDDEN_POS = -10000;

    private final Container socketingInventory;
    private final ContainerLevelAccess access;

    public ContainerSocketing(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public ContainerSocketing(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModMenus.SOCKETING.get(), containerId);
        this.access = access;
        this.socketingInventory = new SimpleContainer(1 + SocketedConfig.maxSockets()) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        };

        //Socket slot
        this.addSlot(new SlotSocketable(this.socketingInventory, 0, SocketingLogic.CENTER_X, SocketingLogic.CENTER_Y));

        //Gem slots
        for(int i = 0; i < SocketedConfig.maxSockets(); i++) {
            this.addSlot(new SlotGem(this.socketingInventory, 1 + i, HIDDEN_POS, HIDDEN_POS));
        }

        //Player inventory slots
        for(int k = 0; k < 3; ++k) {
            for(int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + k * 9 + 9, 8 + j * 18, 140 + k * 18));
            }
        }
        //Player hotbar slots
        for(int k = 0; k < 9; ++k) {
            this.addSlot(new Slot(playerInventory, k, 8 + k * 18, 198));
        }
    }

    @Override
    public boolean stillValid(@Nonnull Player player) {
        return stillValid(this.access, player, ModBlocks.SOCKETING_BENCH.get());
    }

    @Override
    public void removed(@Nonnull Player player) {
        super.removed(player);
        if(player.level().isClientSide()) return;
        //We don't give gems back, as they are stored in the socketed item
        ItemStack socketable = this.socketingInventory.removeItemNoUpdate(0);
        if(socketable.isEmpty()) return;
        if(!player.isAlive() || player instanceof ServerPlayer && ((ServerPlayer)player).hasDisconnected()) {
            player.drop(socketable, false);
        }
        else {
            player.getInventory().placeItemBackInInventory(socketable);
        }
    }

    private final int indexPlayerSlotsStart = 1 + SocketedConfig.maxSockets();
    private final int indexPlayerSlotsEnd = 1 + SocketedConfig.maxSockets() + 36;
    
    /**
     * Player shift clicks (quick move) on a slot fromIndex. this function tries to move the stack in that slot to the correct container slot or back
     * @return the itemstack that is left over after this move (will be done multiple times to potentially move to multiple slots)
     */
    @Override
    @Nonnull
    public ItemStack quickMoveStack(@Nonnull Player player, int fromIndex) {
        ItemStack stackFromCopy = ItemStack.EMPTY;
        Slot slotFrom = this.slots.get(fromIndex);

        if(slotFrom.hasItem()) {
            ItemStack stackFrom = slotFrom.getItem();
            stackFromCopy = stackFrom.copy();

            if(fromIndex == 0) {
                //Take from socketable item slot, merge into player inventory if possible
                if(!this.moveItemStackTo(stackFrom, indexPlayerSlotsStart, indexPlayerSlotsEnd, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if(isGemSlot(fromIndex)) {
                //Take from gem socket slots, merge into player inventory if possible
                if(!this.moveItemStackTo(stackFrom, indexPlayerSlotsStart, indexPlayerSlotsEnd, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if(SocketedUtil.stackIsGem(stackFrom)) {
                //Take gem from player inventory, merge into a socket
                if(!this.moveItemStackTo(stackFrom, 1, indexPlayerSlotsStart, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else {
                //Take socketable item from player inventory, put into socketable item slot
                if(this.slots.get(0).hasItem() || !this.slots.get(0).mayPlace(stackFrom)) {
                    return ItemStack.EMPTY;
                }
                this.slots.get(0).setByPlayer(stackFrom.split(1));
            }

            if(stackFrom.isEmpty()) slotFrom.setByPlayer(ItemStack.EMPTY);
            else slotFrom.setChanged();

            if(stackFrom.getCount() == stackFromCopy.getCount()) return ItemStack.EMPTY;

            slotFrom.onTake(player, stackFrom);
        }
        return stackFromCopy;
    }

    @Override
    public void clicked(int slotId, int button, @Nonnull ClickType clickType, @Nonnull Player player) {
        if(isGemSlot(slotId) && !this.slots.get(slotId).getItem().isEmpty()) {
            if(!SocketedConfig.gemsAreRemovable()) {
                return;
            }
            else if(SocketedConfig.destroyGemsOnRemoval() && clickType != ClickType.CLONE) {
                if(this.slots.get(slotId).mayPickup(player)) this.slots.get(slotId).set(ItemStack.EMPTY);
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public boolean canTakeItemForPickAll(@Nonnull ItemStack stack, @Nonnull Slot slot) {
        return !(slot instanceof SlotGem) && super.canTakeItemForPickAll(stack, slot);
    }

    private static boolean isGemSlot(int slotId) {
        return slotId > 0 && slotId <= SocketedConfig.maxSockets();
    }

    private static void moveSlot(Slot slot, int x, int y) {
        ((SlotAccessor)slot).socketed$setX(x);
        ((SlotAccessor)slot).socketed$setY(y);
    }

    public class SlotSocketable extends Slot {
        
        public SlotSocketable(Container inventory, int index, int xPosition, int yPosition) {
            super(inventory, index, xPosition, yPosition);
        }
        
        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return SocketingLogic.isSocketable(stack);
        }
        
        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            if(this.hasItem()) {
                //New content is item with sockets
                List<ItemStack> gemStacks = SocketingLogic.getGemStacks(this.getItem());
                int socketCount = Math.min(gemStacks.size(), SocketedConfig.maxSockets());

                //Gem slots
                for(int socketIndex = 0; socketIndex < socketCount; socketIndex++) {
                    int[] position = SocketingLogic.getSocketSlotPosition(socketIndex, socketCount);
                    moveSlot(slots.get(socketIndex + 1), position[0], position[1]);
                }
                //Remove all the other sockets if we swapped from one item to another
                for(int socketIndex = socketCount; socketIndex < SocketedConfig.maxSockets(); socketIndex++) {
                    this.container.setItem(socketIndex + 1, ItemStack.EMPTY);
                    moveSlot(slots.get(socketIndex + 1), HIDDEN_POS, HIDDEN_POS);
                }

                for(int i = 0; i < socketCount; i++) {
                    this.container.setItem(i + 1, gemStacks.get(i));
                }
            }
            else {
                //New stack is empty, remove socket slots
                for(int socketIndex = 0; socketIndex < SocketedConfig.maxSockets(); socketIndex++) {
                    this.container.setItem(socketIndex + 1, ItemStack.EMPTY);
                    moveSlot(slots.get(socketIndex + 1), HIDDEN_POS, HIDDEN_POS);
                }
            }
            this.container.setChanged();
        }
    }

    public static class SlotGem extends Slot {
        
        public SlotGem(Container inventory, int index, int xPosition, int yPosition) {
            super(inventory, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return SocketingLogic.canInsertGem(this.container.getItem(0), this.getContainerSlot() - 1, stack);
        }
        
        @Override
        public boolean mayPickup(@Nonnull Player player) {
            return SocketingLogic.canRemoveGem(this.container.getItem(0), this.getContainerSlot() - 1);
        }
        
        @Override
        public boolean isActive() {
            return this.x != HIDDEN_POS;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            SocketingLogic.applyGemSlot(this.container.getItem(0), this.getContainerSlot() - 1, this.getItem());
            this.container.setChanged();
        }
    }
}