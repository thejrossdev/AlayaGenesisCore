package com.github.thejrossdev.alaya_core.common.menu;

import com.github.thejrossdev.alaya_core.init.ModMenuTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Container backing the player status screens.
 *
 * <p>It exposes only the player inventory (36 slots) positioned exactly like
 * the vanilla inventory screen, so the reused {@code inventory.png} background
 * lines up. No container-specific slots exist; {@link #getTab()} identifies
 * which screen is currently open.
 */
public class StatusContainer extends AbstractContainerMenu {
	private final StatusTab tab;

	public StatusContainer(int windowId, Inventory playerInventory, StatusTab tab) {
		super(ModMenuTypes.STATUS.get(), windowId);
		this.tab = tab;
//		addPlayerInventorySlots(playerInventory);
	}

	public StatusTab getTab() {
		return tab;
	}

	private void addPlayerInventorySlots(Inventory playerInventory) {
		// Main inventory: indexes [0, 27)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
		// Hotbar: indexes [27, 36)
		for (int col = 0; col < 9; col++) {
			addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (index < 27) {
			if (!moveItemStackTo(stack, 27, 36, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!moveItemStackTo(stack, 0, 27, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}
}
