package socketed.common.init;

import net.minecraft.resources.ResourceLocation;
import socketed.SocketedCommon;

import java.util.function.Supplier;

public class RegistryEntry<T> implements Supplier<T> {

    private final String name;
    private final Supplier<? extends T> factory;
    private T value = null;

    public RegistryEntry(String name, Supplier<? extends T> factory) {
        this.name = name;
        this.factory = factory;
    }

    public String getName() {
        return this.name;
    }

    public ResourceLocation getId() {
        return new ResourceLocation(SocketedCommon.MODID, this.name);
    }

    /**
     * Creates the object for registration, should only be called by the loader once
     */
    public T create() {
        this.value = this.factory.get();
        return this.value;
    }

    @Override
    public T get() {
        if(this.value == null) throw new IllegalStateException("Socketed registry entry " + this.name + " accessed before registration");
        return this.value;
    }
}
