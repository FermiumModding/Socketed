package socketed.common.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import socketed.common.init.ModRecipes;

import java.util.ArrayList;
import java.util.List;

public class SocketAddRecipe extends CustomRecipe {

    public SocketAddRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }
    
    @Override
    public boolean matches(CraftingContainer inv, Level level) {
        return SocketAddRecipeLogic.findInputs(getStacks(inv)) != null;
    }
    
    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess registryAccess) {
        List<ItemStack> stacks = getStacks(inv);
        int[] slots = SocketAddRecipeLogic.findInputs(stacks);
        if(slots == null) return ItemStack.EMPTY;
        return SocketAddRecipeLogic.craft(stacks.get(slots[0]), stacks.get(slots[1]));
    }
    
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }
    
    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SOCKET_ADD.get();
    }

    private static List<ItemStack> getStacks(CraftingContainer inv) {
        List<ItemStack> stacks = new ArrayList<>(inv.getContainerSize());
        for(int i = 0; i < inv.getContainerSize(); i++) {
            stacks.add(inv.getItem(i));
        }
        return stacks;
    }
}