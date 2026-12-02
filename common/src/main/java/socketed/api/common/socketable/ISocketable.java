package socketed.api.common.socketable;

import socketed.api.socket.GenericSocket;
import socketed.api.socket.gem.GemCombinationInstance;
import socketed.api.socket.gem.GemInstance;
import socketed.api.socket.gem.GemType;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public interface ISocketable {
    
    // -----     SOCKET SECTION     -----
    // ----------------------------------

    /**
     * @return the amount of sockets this item has
     */
    int getSocketCount();
    
    /**
     * @return the ordered list of sockets this item has, read only, change sockets through this interface so changes are saved to the ItemStack
     */
    @Nonnull
    List<GenericSocket> getSockets();
    
    /**
     * @return the GenericSocket instance at the specified socket index. null if index out of range
     */
    @Nullable
    GenericSocket getSocketAt(int socketIndex);

    /**
     * Adds a socket at the end of the list of this item's sockets
     */
    void addSocket(GenericSocket socket);

    /**
     * Replaces the socket at the specified position with the supplied socket
     * Does not change socket count, use setSocketCount for that
     * Will attempt to place the existing gem into the new socket if the new socket accepts it
     * @return the gem that was in the old socket, if the new socket is full or doesn't accept that gem
     */
    @Nullable
    GemInstance replaceSocketAt(GenericSocket socket, int socketIndex);

    /**
     * Sets whether the socket at the specified index is locked, locked sockets do not allow gems to be removed
     * @return false if there is no socket at the index
     */
    boolean setSocketLocked(int socketIndex, boolean locked);

    /**
     * Sets whether the socket at the specified index is disabled, disabled sockets have no effects
     * @return false if there is no socket at the index
     */
    boolean setSocketDisabled(int socketIndex, boolean disabled);
    
    
    // -----     GEM SECTION     -----
    // -------------------------------

    /**
     * @return the amount of socketed gems this item has
     */
    int getGemCount();

    /**
     * Returns gem in specified socket
     * @return gem in specified socket, null if socketIndex is out of range or if socket is empty
     */
    @Nullable
    GemInstance getGemAt(int socketIndex);

    /**
     * Returns a list of all gems this item has in its sockets
     * @param includeDisabled whether to also return gems in disabled sockets
     * @return List of non-null gems, can be size 0 if there are no gems
     */
    @Nonnull
    List<GemInstance> getAllGems(boolean includeDisabled);

    /**
     * Adds a gem to the first available empty socket
     * @return true if gem was added, false if no available empty socket
     */
    boolean addGem(GemInstance gem);

    /**
     * Whether the gem type's Max Per Item cap would allow another gem of that type to be socketed on this item
     * Gems of the same type in all sockets are counted, including disabled or overridden ones
     * @param gemType the gem type to check
     * @param ignoredSocketIndex socket index to exclude from the count, such as the socket being replaced, -1 to count all sockets
     * @return true if the gem type is uncapped or the cap has not been reached
     */
    boolean isUnderGemTypeCap(GemType gemType, int ignoredSocketIndex);

    /**
     * Attempts to replace the gem in the specified socket with the provided gem.
     * Will not accept null values, use removeGemAt instead for removing gems
     * Get the gem in the provided slot index first before replacement if it is needed
     * @return true if the operation was successful and the given gem was inserted
     */
    boolean replaceGemAt(GemInstance gem, int socketIndex);

    /**
     * Attempts to remove the gem in the specified socket
     * Get the gem in the provided slot index first before replacement if it is needed
     * @return true if the operation was successful and the socket is now empty, or if the socket was already empty
     */
    boolean removeGemAt(int socketIndex);

    /**
     * Removes all gems from the sockets of this item and returns a List of them
     * Warning: this will ignore locks and should be avoided if possible
     * @return List of non-null gems, can be size 0 if there are no gems
     */
    @Nonnull
    List<GemInstance> removeAllGems();


    // -----     EFFECT SECTION     -----
    // ----------------------------------

    /**
     * Gathers and returns a list of (instantiated) effects of all socketed gems
     * Will not return effects from disabled/overridden sockets
     * Will not return effects that are not valid for this ItemStacks ISlotType
     */
    @Nonnull
    List<GenericGemEffect> getAllPossibleEffects();
    
    /**
     * Gathers and returns a list of (instantiated) effects of all socketed gems
     * Will not return effects from disabled/overridden sockets
     * Will not return effects that are not valid for this ItemStacks ISlotType
     * Will not return effects that are not valid for the provided ISlotType
     * @param slotType the ISlotType representation of where this ItemStack currently is
     */
    @Nonnull
    List<GenericGemEffect> getAllActiveEffects(ISlotType slotType);
    

    // -----     GEM COMBINATION SECTION     -----
    // -------------------------------------------

    /**
     * Returns the gem combinations on this item
     */
    @Nonnull
    List<GemCombinationInstance> getGemCombinations();

    /**
     * Refreshes the gem combinations when gems are added/removed, and saves the result to the ItemStack
     */
    void refreshCombinations();
}