package com.github.thejrossdev.alaya_core.client.gui.button;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.IntSupplier;

/**
 * Tab button drawn to the right of a player status screen.
 *
 * <p>Its position is derived every frame from the owning screen's container
 * origin ({@code guiLeft}/{@code guiTop}) plus a fixed offset, so the tabs
 * follow the container when the GUI is resized or the recipe book shifts it.
 */
public class PlayerStatusTabButton extends Button {
	/** Tab width; also used to reserve room for the tab column next to the inventory. */
	public static final int WIDTH = 26;
	public static final int HEIGHT = 20;

	private final StatusTab tab;
	private final boolean selected;
	private final IntSupplier guiLeft;
	private final IntSupplier guiTop;
	private final int offsetX;
	private final int offsetY;

	public PlayerStatusTabButton(StatusTab tab, boolean selected, int offsetX, int offsetY,
			IntSupplier guiLeft, IntSupplier guiTop, OnPress onPress) {
		super(guiLeft.getAsInt() + offsetX, guiTop.getAsInt() + offsetY, WIDTH, HEIGHT,
				tab.displayName(), onPress, DEFAULT_NARRATION);
		this.tab = tab;
		this.selected = selected;
		this.guiLeft = guiLeft;
		this.guiTop = guiTop;
		this.offsetX = offsetX;
		this.offsetY = offsetY;
		setTooltip(Tooltip.create(tab.displayName()));
	}

	@Override
	public void onPress() {
		if (!selected) {
			super.onPress();
		}
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		setX(guiLeft.getAsInt() + offsetX);
		setY(guiTop.getAsInt() + offsetY);

		int x = getX();
		int y = getY();

		int background = selected
				? GuiPalette.TAB_ACTIVE_BG
				: isHoveredOrFocused() ? GuiPalette.TAB_HOVER_BG : GuiPalette.TAB_INACTIVE_BG;
		graphics.fill(x, y, x + width, y + height, background);

		int border = selected ? GuiPalette.TAB_ACTIVE_BORDER : GuiPalette.TAB_BORDER;
		graphics.fill(x, y, x + width, y + 1, border);
		graphics.fill(x, y + height - 1, x + width, y + height, border);
		graphics.fill(x, y, x + 1, y + height, border);
		graphics.fill(x + width - 1, y, x + width, y + height, border);

		ItemStack icon = iconFor(tab);
		graphics.renderItem(icon, x + (width - 16) / 2, y + (height - 16) / 2);
	}

	private static ItemStack iconFor(StatusTab tab) {
		return switch (tab) {
			case INVENTORY -> new ItemStack(Items.CHEST);
			case LEVELING -> new ItemStack(Items.EXPERIENCE_BOTTLE);
		};
	}
}
