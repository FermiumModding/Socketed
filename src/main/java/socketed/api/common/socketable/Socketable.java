package socketed.api.common.socketable;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import socketed.common.config.SocketedConfig;
import socketed.common.config.JsonConfig;
import socketed.api.socket.GenericSocket;
import socketed.api.socket.gem.GemCombinationInstance;
import socketed.api.socket.gem.GemCombinationType;
import socketed.api.socket.gem.GemInstance;
import socketed.api.socket.gem.GemType;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.api.util.SocketedUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Socketable implements ISocketable {
	
	/**
	 * Reference to the ItemStack these sockets belong to
	 */
	private final ItemStack itemStack;

	/**
	 * Ordered list of sockets, default size of 0
	 */
	private final List<GenericSocket> sockets = new ArrayList<>();

	/**
	 * List of GemCombinations this item has
	 */
	private final List<GemCombinationInstance> gemCombinations = new ArrayList<>();
	
	public Socketable(ItemStack itemStack) {
		this.itemStack = itemStack;
	}
	
	@Override
	public int getSocketCount() {
		return this.sockets.size();
	}
	
	@Override
	@Nonnull
	public List<GenericSocket> getSockets() {
		return Collections.unmodifiableList(this.sockets);
	}
	
	@Override
	@Nullable
	public GenericSocket getSocketAt(int socketIndex) {
		if(socketIndex < 0 || socketIndex >= this.sockets.size()) return null;
		return this.sockets.get(socketIndex);
	}
	
	@Override
	public void addSocket(GenericSocket socket) {
		if(socket != null && this.sockets.size() < SocketedConfig.maxSockets()) {
			if(SocketedConfig.enchantmentLock() && this.itemStack.isItemEnchanted()) return;
			this.sockets.add(socket);
			this.refreshCombinations();
		}
	}
	
	private void addSocketNoRefresh(GenericSocket socket) {
		if(socket != null && this.sockets.size() < SocketedConfig.maxSockets()) {
			this.sockets.add(socket);
		}
	}
	
	private void addSocketFromNBT(String socketType, NBTTagCompound tags) {
		if(socketType == null || socketType.isEmpty() || tags == null) return;
		//Enchantment Lock is not checked here, it only prevents adding new sockets, existing sockets are never removed by reading

		Function<NBTTagCompound, ? extends GenericSocket> fromNBTFunction = JsonConfig.socketNBTDeserializerMap.get(socketType);
		//If an addon that added a socket was removed, remove the socket
		if(fromNBTFunction == null) return;
		GenericSocket socket = fromNBTFunction.apply(tags);
		//Shouldn't ever be null, but sanity check
		if(socket == null) return;
		this.addSocketNoRefresh(socket);
		//Don't fresh combinations here to avoid overwriting cached values before they are fully retrieved
	}
	
	@Override
	@Nullable
	public GemInstance replaceSocketAt(GenericSocket newSocket, int socketIndex) {
		if(socketIndex < 0 || socketIndex >= getSocketCount()) return null;
		
		GemInstance gemInOldSocket = this.sockets.get(socketIndex).getGem();
		GemInstance returnGem = null;
		//Check if a gem exists in the socket being replaced
		if(gemInOldSocket != null) {
			//Check if the new socket is filled, otherwise attempt to place the gem into the new socket
			if(!newSocket.isEmpty() || !newSocket.setGem(gemInOldSocket, false)) {
				//If the new socket is filled, or the gem can't be placed into the new socket, return the gem
				returnGem = gemInOldSocket;
			}
		}
		
		//Put new socket in old socket slot, deleting the old socket
		this.sockets.set(socketIndex, newSocket);
		this.refreshCombinations();
		return returnGem;
	}
	
	@Override
	public int getGemCount() {
		int counter = 0;
		for(GenericSocket socket : this.sockets) {
			if(!socket.isEmpty()) counter++;
		}
		return counter;
	}
	
	@Override
	@Nullable
	public GemInstance getGemAt(int socketIndex) {
		if(socketIndex < 0 || socketIndex >= this.sockets.size()) return null;
		return this.sockets.get(socketIndex).getGem();
	}
	
	@Override
	@Nonnull
	public List<GemInstance> getAllGems(boolean includeDisabled) {
		List<GemInstance> gems = new ArrayList<>();
		for(GenericSocket socket : this.sockets) {
			if(socket.getGem() != null) {
				if(includeDisabled || (!socket.isDisabled() && !socket.isOverridden())) gems.add(socket.getGem());
			}
		}
		return gems;
	}
	
	@Override
	public boolean addGem(GemInstance gem) {
		if(gem == null) return false;
		if(!gem.getGemType().hasEffectsForStack(this.itemStack)) return false;
		if(!this.isUnderGemTypeCap(gem.getGemType(), -1)) return false;
		for(GenericSocket socket : this.sockets) {
			if(socket.isEmpty() && socket.setGem(gem, false)) {
				this.refreshCombinations();
				return true;
			}
		}
		return false;
	}
	
	@Override
	public boolean isUnderGemTypeCap(GemType gemType, int ignoredSocketIndex) {
		if(gemType == null) return false;
		int max = gemType.getMaxPerItem();
		if(max <= 0) return true;
		int count = 0;
		for(int i = 0; i < this.sockets.size(); i++) {
			if(i == ignoredSocketIndex) continue;
			GemInstance socketed = this.sockets.get(i).getGem();
			if(socketed != null && socketed.getGemType() != null && gemType.getName().equals(socketed.getGemType().getName())) {
				count++;
				if(count >= max) return false;
			}
		}
		return true;
	}

	@Override
	public boolean replaceGemAt(GemInstance gem, int socketIndex) {
		if(socketIndex < 0 || socketIndex >= this.sockets.size()) return false;
		if(gem == null) return false;
		if(!gem.getGemType().hasEffectsForStack(this.itemStack)) return false;
		if(!this.isUnderGemTypeCap(gem.getGemType(), socketIndex)) return false;
		if(this.sockets.get(socketIndex).setGem(gem, false)) {
			this.refreshCombinations();
			return true;
		}
		return false;
	}
	
	@Override
	public boolean removeGemAt(int socketIndex) {
		if(socketIndex < 0 || socketIndex >= this.sockets.size()) return false;
		GenericSocket socket = this.sockets.get(socketIndex);
		if(socket.isEmpty()) return true;
		if(socket.setGem(null, false)) {
			this.refreshCombinations();
			return true;
		}
		return false;
	}
	
	@Override
	@Nonnull
	public List<GemInstance> removeAllGems() {
		List<GemInstance> gems = this.getAllGems(true);
		for(GenericSocket socket : this.sockets) {
			socket.setGem(null, true);
		}
		this.refreshCombinations();
		return gems;
	}
	
	private List<GenericGemEffect> getAllEffectsRaw() {
		List<GenericGemEffect> effects = new ArrayList<>();
		for(GenericSocket socket : this.sockets) {
			effects.addAll(socket.getActiveEffects());
		}
		for(GemCombinationInstance combination : this.gemCombinations) {
			effects.addAll(combination.getGemEffects());
		}
		return effects;
	}
	
	@Override
	@Nonnull
	public List<GenericGemEffect> getAllPossibleEffects() {
		return this.getAllEffectsRaw().stream()
				   .filter(v -> v.isValidForStack(this.itemStack))
				   .collect(Collectors.toList());
	}
	
	@Override
	@Nonnull
	public List<GenericGemEffect> getAllActiveEffects(ISlotType slotType) {
		List<GenericGemEffect> effects = new ArrayList<>();
		for(GenericGemEffect effect : this.getAllEffectsRaw()) {
			if(effect.isValidForStack(this.itemStack) && SocketedUtil.doSlotsMatch(slotType, effect.getSlotType())) {
				effects.add(effect);
			}
		}
		return effects;
	}
	
	@Override
	@Nonnull
	public List<GemCombinationInstance> getGemCombinations() {
		return this.gemCombinations;
	}
	
	private void addCombinationFromNBT(NBTTagCompound nbt) {
		GemCombinationInstance gemCombination = new GemCombinationInstance(nbt);
		if(gemCombination.validate()) {
			this.gemCombinations.add(gemCombination);
		}
		//Don't fresh combinations here to avoid overwriting cached values before they are fully retrieved
	}
	
	@Override
	public void refreshCombinations() {
		this.refreshCombinationsInternal();
		this.save();
	}

	private void refreshCombinationsInternal() {
		//Gather all gem types as strings
		List<String> currentGemTypes = new ArrayList<>();
		int gemCount = 0;
		for(GenericSocket socket : this.sockets) {
			GemInstance gem = socket.getGem();
			if(gem == null || socket.isDisabled()) currentGemTypes.add("");
			else {
				currentGemTypes.add(gem.getGemType().getName());
				gemCount++;
			}
		}
		
		//Reset combinations
		List<GemCombinationInstance> gemCombinationsOld = new ArrayList<>(this.gemCombinations);
		this.gemCombinations.clear();
		for(GenericSocket socket : this.sockets) {
			socket.setOverridden(false);
			socket.setInCombination(false);
		}
		
		//Don't bother checking combinations if there are no gems to check
		if(gemCount == 0) return;
		
		List<Integer> socketsToDisable = new ArrayList<>();
		List<Integer> socketsInCombination = new ArrayList<>();
		for(GemCombinationType gemCombination : JsonConfig.getSortedGemCombinationData()) {
			//Don't bother continuing to check combinations if theres not enough gems left to make another combination
			if(gemCount <= 1) break;
			
			int matchIndex = gemCombination.matches(currentGemTypes);
			if(matchIndex != -1) {
				//Check existing combinations to retain instantiated effect values if the combination was not changed
				GemCombinationInstance instance = null;
				for(GemCombinationInstance instanceOld : gemCombinationsOld) {
					if(instanceOld.getGemCombinationType() == gemCombination) {
						instance = instanceOld;
						break;
					}
				}
				if(instance == null) instance = new GemCombinationInstance(gemCombination);
				if(!instance.validate()) continue;
				//Combinations without effects only enable effects of their gems that require a combination
				if(!instance.getGemEffects().isEmpty() && !instance.hasGemEffectsForStack(itemStack)) continue;
				this.gemCombinations.add(instance);
				
				//Remove gems that belong to a combination already and optionally disable sockets belonging to them
				if(gemCombination.getIsStrictOrder()) {
					//For strict order, match index is at the start of the list, so just remove in order
					for(int i = 0; i < gemCombination.getGemTypes().size(); i++) {
						//Wrap index, wont ever wrap anyways if wrap isnt enabled
						int socketIndex = (i + matchIndex) % currentGemTypes.size();
						socketsInCombination.add(socketIndex);
						//Disable socket if effect matches
						if(gemCombination.getReplacesEffects()) socketsToDisable.add(socketIndex);
						//Remove gem for following combination checks
						//TODO: Maybe config option to allow for overlapping combinations?
						currentGemTypes.set(socketIndex, "");
						gemCount--;
					}
				}
				else {
					//Non strict order, just remove first instance found of each matched type
					for(String gemToRemove : gemCombination.getGemTypes()) {
						int socketIndex = currentGemTypes.indexOf(gemToRemove);
						socketsInCombination.add(socketIndex);
						//Disable socket if effect matches
						if(gemCombination.getReplacesEffects()) socketsToDisable.add(socketIndex);
						//Remove gem for following combination checks
						//TODO: Maybe config option to allow for overlapping combinations?
						currentGemTypes.set(socketIndex, "");
						gemCount--;
					}
				}
			}
		}
		//Disable sockets overwritten by combinations
		for(int socketIndex : socketsToDisable) {
			GenericSocket socket = this.getSocketAt(socketIndex);
			if(socket != null) socket.setOverridden(true);
		}
		for(int socketIndex : socketsInCombination) {
			GenericSocket socket = this.getSocketAt(socketIndex);
			if(socket != null) socket.setInCombination(true);
		}
	}

	@Override
	public boolean setSocketLocked(int socketIndex, boolean locked) {
		GenericSocket socket = this.getSocketAt(socketIndex);
		if(socket == null) return false;
		socket.setLocked(locked);
		this.save();
		return true;
	}

	@Override
	public boolean setSocketDisabled(int socketIndex, boolean disabled) {
		GenericSocket socket = this.getSocketAt(socketIndex);
		if(socket == null) return false;
		socket.setDisabled(disabled);
		//Disabled sockets don't count towards combinations
		this.refreshCombinations();
		return true;
	}

	//
	// NBT
	//

	@Nonnull
	public NBTTagCompound writeToNBT() {
		NBTTagCompound nbt = new NBTTagCompound();

		//Don't store NBT to stacks that could get sockets but don't have anything yet
		if(!this.sockets.isEmpty()) {
			NBTTagList socketTagList = new NBTTagList();
			for(GenericSocket socket : this.sockets)
				socketTagList.appendTag(socket.writeToNBT());
			nbt.setTag("Sockets", socketTagList);
		}

		if(!this.gemCombinations.isEmpty()) {
			NBTTagList gemCombinationTagList = new NBTTagList();
			for(GemCombinationInstance gemCombination : this.gemCombinations)
				gemCombinationTagList.appendTag(gemCombination.writeToNBT());
			if(!gemCombinationTagList.isEmpty()) nbt.setTag("GemCombinations", gemCombinationTagList);
		}
		return nbt;
	}

	/**
	 * Reads the sockets from the given tag, saving back to the ItemStack if reading changed them
	 * such as from config changes, so that newly rolled values are kept
	 */
	void readFromNBT(NBTTagCompound tags) {
		this.sockets.clear();
		this.gemCombinations.clear();

		boolean read = false;
		if(tags.hasKey("Sockets")) {
			NBTTagList socketsNBT = tags.getTagList("Sockets", 10);
			for(int socketIndex = 0; socketIndex < socketsNBT.tagCount(); socketIndex++) {
				NBTTagCompound socketNBT = socketsNBT.getCompoundTagAt(socketIndex);
				String socketType = socketNBT.getString("SocketType");
				this.addSocketFromNBT(socketType, socketNBT);
				read = true;
			}
		}
		if(tags.hasKey("GemCombinations")) {
			NBTTagList combinationsNBT = tags.getTagList("GemCombinations", 10);
			for(int combinationIndex = 0; combinationIndex < combinationsNBT.tagCount(); combinationIndex++) {
				this.addCombinationFromNBT(combinationsNBT.getCompoundTagAt(combinationIndex));
				read = true;
			}
		}
		//Refresh combinations after reading to account for combination changes on update
		if(read) this.refreshCombinationsInternal();

		if(!this.writeToNBT().equals(tags)) this.save();
	}

	private void save() {
		NBTTagCompound nbt = this.writeToNBT();
		NBTTagCompound tag = this.itemStack.getTagCompound();
		if(nbt.isEmpty()) {
			if(tag != null && tag.hasKey(SocketableHandler.TAG_KEY)) {
				tag.removeTag(SocketableHandler.TAG_KEY);
				if(tag.isEmpty()) this.itemStack.setTagCompound(null);
			}
			SocketableHandler.setCached(this.itemStack, this, null);
		}
		else {
			if(tag == null) {
				tag = new NBTTagCompound();
				this.itemStack.setTagCompound(tag);
			}
			tag.setTag(SocketableHandler.TAG_KEY, nbt);
			SocketableHandler.setCached(this.itemStack, this, nbt);
		}
	}
}