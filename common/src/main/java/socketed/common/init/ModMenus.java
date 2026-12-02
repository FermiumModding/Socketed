package socketed.common.init;

import net.minecraft.world.inventory.MenuType;
import socketed.common.container.ContainerSocketing;
import socketed.platform.Services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModMenus {

    private static final List<RegistryEntry<? extends MenuType<?>>> MENUS = new ArrayList<>();

    public static final RegistryEntry<MenuType<ContainerSocketing>> SOCKETING = new RegistryEntry<>("socketing", () -> Services.PLATFORM.createMenuType(ContainerSocketing::new));

    static {
        MENUS.add(SOCKETING);
    }

    public static List<RegistryEntry<? extends MenuType<?>>> getEntries() {
        return Collections.unmodifiableList(MENUS);
    }
}