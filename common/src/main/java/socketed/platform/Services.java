package socketed.platform;

import socketed.SocketedCommon;
import socketed.platform.services.IPlatformHelper;

import java.util.Iterator;
import java.util.ServiceLoader;

public class Services {

    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static <T> T load(Class<T> clazz) {
        Iterator<T> iterator = ServiceLoader.load(clazz, Services.class.getClassLoader()).iterator();
        if(!iterator.hasNext()) throw new NullPointerException("Failed to load service for " + clazz.getName());
        T loadedService = iterator.next();
        SocketedCommon.LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
