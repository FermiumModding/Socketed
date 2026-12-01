package socketed.common.init;

import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistry;
import socketed.SocketedCommon;
import socketed.common.config.SocketedConfig;
import socketed.common.recipe.SocketAddRecipe;

public class ModRecipes {
    public static void registerRecipes(IForgeRegistry<IRecipe> registry) {
        if(SocketedConfig.registerSocketItems()) registry.register(new SocketAddRecipe().setRegistryName(new ResourceLocation(SocketedCommon.MODID, "socket_add")));
    }
}