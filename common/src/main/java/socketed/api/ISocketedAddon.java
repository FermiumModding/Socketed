package socketed.api;

/**
 * Entrypoint for Socketed addons, discovered with ServiceLoader
 * Implementations are listed in META-INF/services/socketed.api.ISocketedAddon and need a public no-arg constructor
 * All addons have registerTypes called before any registerDefaults, and both run before gem json is loaded
 */
public interface ISocketedAddon {

    String getModId();

    /**
     * Register filter, effect, activator, target, condition, slot and socket types through SocketedUtil
     */
    default void registerTypes() {}

    /**
     * Register forced socketable item types and default gem and gem combination types through SocketedUtil
     */
    default void registerDefaults() {}
}
