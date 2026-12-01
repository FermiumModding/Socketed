package socketed.forge.platform;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import socketed.platform.services.IPlatformHelper;

import javax.annotation.Nullable;
import java.io.File;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return Loader.isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        Object deobf = Launch.blackboard.get("fml.deobfuscatedEnvironment");
        return deobf instanceof Boolean && (Boolean)deobf;
    }

    @Override
    public boolean isPhysicalClient() {
        return FMLLaunchHandler.side().isClient();
    }

    @Override
    public File getConfigDir() {
        return Loader.instance().getConfigDir();
    }

    @Nullable
    @Override
    public Item getItem(ResourceLocation id) {
        return ForgeRegistries.ITEMS.getValue(id);
    }

    @Nullable
    @Override
    public ResourceLocation getItemId(Item item) {
        return item.getRegistryName();
    }

    @Nullable
    @Override
    public IAttribute getReachAttribute() {
        return EntityPlayer.REACH_DISTANCE;
    }
}
