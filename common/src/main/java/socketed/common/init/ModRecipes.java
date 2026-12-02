package socketed.common.init;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import socketed.common.recipe.SocketAddRecipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModRecipes {

    private static final List<RegistryEntry<? extends RecipeSerializer<?>>> RECIPE_SERIALIZERS = new ArrayList<>();

    //Always registered so the bundled recipe json stays valid, the recipe never matches without socket items
    public static final RegistryEntry<RecipeSerializer<SocketAddRecipe>> SOCKET_ADD = new RegistryEntry<>("socket_add", () -> new SimpleCraftingRecipeSerializer<>(SocketAddRecipe::new));

    static {
        RECIPE_SERIALIZERS.add(SOCKET_ADD);
    }

    public static List<RegistryEntry<? extends RecipeSerializer<?>>> getEntries() {
        return Collections.unmodifiableList(RECIPE_SERIALIZERS);
    }
}
