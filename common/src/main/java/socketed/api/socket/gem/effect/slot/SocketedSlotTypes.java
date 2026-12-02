package socketed.api.socket.gem.effect.slot;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import socketed.api.util.SocketedUtil;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public enum SocketedSlotTypes implements ISlotType {
	
	@SerializedName("ALL")
	ALL {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return true;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type != NONE;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			HashSet<ItemStack> set = new HashSet<>();
			for(ISlotType type : SocketedUtil.getAllSlotTypes()) {
				if(this != type) set.addAll(type.getEquippedStacks(player));
			}
			return set;
		}
		
		@Override
		public String getTooltipKey() {
			return "all";
		}
	},
	@SerializedName("NONE")
	NONE {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return false;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			return Collections.singleton(ItemStack.EMPTY);
		}
		
		@Override
		public String getTooltipKey() {
			return "none";
		}
	},
	
	@SerializedName("BODY")
	BODY {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stack);
			return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == HEAD || type == CHEST || type == LEGS || type == FEET || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			HashSet<ItemStack> set = new HashSet<>();
			set.addAll(HEAD.getEquippedStacks(player));
			set.addAll(CHEST.getEquippedStacks(player));
			set.addAll(LEGS.getEquippedStacks(player));
			set.addAll(FEET.getEquippedStacks(player));
			return set;
		}
		
		@Override
		public String getTooltipKey() {
			return "body";
		}
	},
	@SerializedName("HEAD")
	HEAD {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return LivingEntity.getEquipmentSlotForItem(stack) == EquipmentSlot.HEAD;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == BODY || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			return Collections.singleton(player.getItemBySlot(EquipmentSlot.HEAD));
		}
		
		@Override
		public String getTooltipKey() {
			return "head";
		}
	},
	@SerializedName("CHEST")
	CHEST {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return LivingEntity.getEquipmentSlotForItem(stack) == EquipmentSlot.CHEST;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == BODY || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			return Collections.singleton(player.getItemBySlot(EquipmentSlot.CHEST));
		}
		
		@Override
		public String getTooltipKey() {
			return "chest";
		}
	},
	@SerializedName("LEGS")
	LEGS {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return LivingEntity.getEquipmentSlotForItem(stack) == EquipmentSlot.LEGS;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == BODY || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			return Collections.singleton(player.getItemBySlot(EquipmentSlot.LEGS));
		}
		
		@Override
		public String getTooltipKey() {
			return "legs";
		}
	},
	@SerializedName("FEET")
	FEET {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return LivingEntity.getEquipmentSlotForItem(stack) == EquipmentSlot.FEET;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == BODY || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			return Collections.singleton(player.getItemBySlot(EquipmentSlot.FEET));
		}
		
		@Override
		public String getTooltipKey() {
			return "feet";
		}
	},
	
	@SerializedName("HAND")
	HAND {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stack);
			return slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == MAINHAND || type == OFFHAND || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			HashSet<ItemStack> set = new HashSet<>();
			set.addAll(MAINHAND.getEquippedStacks(player));
			set.addAll(OFFHAND.getEquippedStacks(player));
			return set;
		}
		
		@Override
		public String getTooltipKey() {
			return "hand";
		}
	},
	@SerializedName("MAINHAND")
	MAINHAND {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return LivingEntity.getEquipmentSlotForItem(stack) == EquipmentSlot.MAINHAND;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == HAND || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			return Collections.singleton(player.getItemBySlot(EquipmentSlot.MAINHAND));
		}
		
		@Override
		public String getTooltipKey() {
			return "mainhand";
		}
	},
	@SerializedName("OFFHAND")
	OFFHAND {
		
		@Override
		public boolean isStackValid(ItemStack stack) {
			return LivingEntity.getEquipmentSlotForItem(stack) == EquipmentSlot.OFFHAND;
		}
		
		@Override
		public boolean isSlotValid(ISlotType type) {
			return type == this || type == HAND || type == ALL;
		}
		
		@Override
		public Set<ItemStack> getEquippedStacks(Player player) {
			return Collections.singleton(player.getItemBySlot(EquipmentSlot.OFFHAND));
		}
		
		@Override
		public String getTooltipKey() {
			return "offhand";
		}
	};

	public static SocketedSlotTypes fromEquipmentSlot(EquipmentSlot slot) {
		switch (slot) {
			case MAINHAND: return MAINHAND;
			case OFFHAND: return OFFHAND;
			case HEAD: return HEAD;
			case CHEST: return CHEST;
			case LEGS: return LEGS;
			case FEET: return FEET;
			default: return NONE;
		}
	}
}