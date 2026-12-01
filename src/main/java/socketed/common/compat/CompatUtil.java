package socketed.common.compat;

import socketed.platform.Services;

public class CompatUtil {
    public static final LoadedContainer firstaid = new LoadedContainer("firstaid");
    public static final LoadedContainer rlcombat = new LoadedContainer("bettercombatmod");

    public static class LoadedContainer {
        private final String key;
        private Boolean isLoaded = null;

        private LoadedContainer(String key) {
            this.key = key;
        }

        public boolean isLoaded() {
            if (this.isLoaded == null) isLoaded = Services.PLATFORM.isModLoaded(key);
            return isLoaded;
        }
    }
}
