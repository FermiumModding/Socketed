package socketed.common.init;

import net.minecraft.item.crafting.IRecipe;
import socketed.common.config.SocketedConfig;
import socketed.common.recipe.SocketAddRecipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModRecipes {

    private static final List<RegistryEntry<? extends IRecipe>> RECIPES = new ArrayList<>();

    static {
        if(SocketedConfig.registerSocketItems()) RECIPES.add(new RegistryEntry<>("socket_add", SocketAddRecipe::new));
    }

    public static List<RegistryEntry<? extends IRecipe>> getEntries() {
        return Collections.unmodifiableList(RECIPES);
    }
}
