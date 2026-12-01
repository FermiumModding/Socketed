package socketed.platform.services;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.io.File;

/**
 * Loader specific functionality, implemented per loader and loaded through Services
 */
public interface IPlatformHelper {

    /**
     * @return the name of the current loader
     */
    String getPlatformName();

    /**
     * @return true if a mod with the given id is loaded
     */
    boolean isModLoaded(String modId);

    /**
     * @return true if running in a development environment
     */
    boolean isDevelopmentEnvironment();

    /**
     * @return true if running on the physical client, including when acting as an integrated server
     */
    boolean isPhysicalClient();

    /**
     * @return the general configuration directory
     */
    File getConfigDir();

    /**
     * @return the registered item for the given id, or null if none is registered
     */
    @Nullable
    Item getItem(ResourceLocation id);

    /**
     * @return the registry id of the given item, or null if it is not registered
     */
    @Nullable
    ResourceLocation getItemId(Item item);

    /**
     * @return the player reach distance attribute, or null if the loader does not provide one
     */
    @Nullable
    IAttribute getReachAttribute();

    void openSocketingGui(EntityPlayer player, World world, BlockPos pos);
}
