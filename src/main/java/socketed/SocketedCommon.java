package socketed;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import socketed.api.ISocketedAddon;
import socketed.common.config.JsonConfig;
import socketed.common.init.SocketedBuiltinAddon;
import socketed.platform.Services;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;

public class SocketedCommon {

    public static final String MODID = "socketed";
    public static final String MODNAME = "Socketed";
    public static final String VERSION = "1.1.0";
    public static final Logger LOGGER = LogManager.getLogger(MODNAME);

    private static final List<ISocketedAddon> addons = new ArrayList<>();

    public static void preInit() {
        JsonConfig.preInit(Services.PLATFORM.getConfigDir());
    }

    public static void init() {
        loadAddons();
        for(ISocketedAddon addon : addons) {
            addon.registerTypes();
        }
        for(ISocketedAddon addon : addons) {
            addon.registerDefaults();
        }
    }

    public static void postInit() {
        JsonConfig.postInit();
    }

    private static void loadAddons() {
        addons.clear();
        addons.add(new SocketedBuiltinAddon());
        Iterator<ISocketedAddon> iterator = ServiceLoader.load(ISocketedAddon.class, SocketedCommon.class.getClassLoader()).iterator();
        while(true) {
            try {
                if(!iterator.hasNext()) break;
                ISocketedAddon addon = iterator.next();
                LOGGER.info("Loaded Socketed addon from " + addon.getModId());
                addons.add(addon);
            }
            catch(ServiceConfigurationError e) {
                LOGGER.error("Failed to load Socketed addon", e);
            }
        }
    }
}
