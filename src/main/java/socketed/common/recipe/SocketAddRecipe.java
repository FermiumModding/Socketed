package socketed.common.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.List;

public class SocketAddRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    
    @Override
    public boolean matches(InventoryCrafting inv, World worldIn) {
        return SocketAddRecipeLogic.findInputs(getStacks(inv)) != null;
    }
    
    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        List<ItemStack> stacks = getStacks(inv);
        int[] slots = SocketAddRecipeLogic.findInputs(stacks);
        if(slots == null) return ItemStack.EMPTY;
        return SocketAddRecipeLogic.craft(stacks.get(slots[0]), stacks.get(slots[1]));
    }
    
    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 2;
    }
    
    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }
    
    @Override
    public boolean isDynamic() {
        return true;
    }

    private static List<ItemStack> getStacks(InventoryCrafting inv) {
        List<ItemStack> stacks = new ArrayList<>(inv.getSizeInventory());
        for(int i = 0; i < inv.getSizeInventory(); i++) {
            stacks.add(inv.getStackInSlot(i));
        }
        return stacks;
    }
}