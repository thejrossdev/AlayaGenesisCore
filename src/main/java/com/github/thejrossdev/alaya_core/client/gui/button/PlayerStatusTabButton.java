package com.github.thejrossdev.alaya_core.client.gui.button;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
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
 * <p>Position is re-derived every frame from the owning screen's container origin, so
 * the tabs follow the panel when the GUI is scaled or the recipe book shifts it. The
 * button animates on hover: the fill eases towards a hover tint and a thin accent bar
 * grows on the outer edge, both frame-rate independent.</p>
 *
 * @since 1.0
 */
public class PlayerStatusTabButton extends Button {
	/** Tab width; also used to reserve room for the tab column next to the inventory. */
	public static final int WIDTH = 24;
	public static final int HEIGHT = 22;

	private static final float CORNER_RADIUS = 5.0F;
	private static final int ICON_SIZE = 16;
	private static final float HOVER_SMOOTHING = 12.0F;

	private final StatusTab tab;
	private final boolean selected;
	private final IntSupplier guiLeft;
	private final IntSupplier guiTop;
	private final int offsetX;
	private final int offsetY;

	/** Eased hover amount in {@code [0, 1]}. */
	private final GuiAnim.AnimatedFloat hover = new GuiAnim.AnimatedFloat(0.0F, HOVER_SMOOTHING);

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

		boolean hovered = isHoveredOrFocused() && !selected;
		this.hover.setTarget(hovered ? 1.0F : 0.0F);

		float hoverAmount = this.hover.update();
		int x = getX();
		int y = getY();

		int top;
		int bottom;
		int border;

		if (selected) {
			top = GuiPalette.TAB_ACTIVE_TOP;
			bottom = GuiPalette.TAB_ACTIVE_BOTTOM;
			border = GuiPalette.ACCENT;
		} else {
			top = GuiAnim.lerpColor(GuiPalette.TAB_INACTIVE_TOP, GuiPalette.TAB_HOVER, hoverAmount);
			bottom = GuiAnim.lerpColor(GuiPalette.TAB_INACTIVE_BOTTOM, GuiPalette.TAB_HOVER, hoverAmount);
			border = GuiAnim.lerpColor(GuiPalette.TAB_BORDER, GuiPalette.SLOT_BORDER_HOVER, hoverAmount);
		}

		GuiRender.roundedPanelGradient(graphics, x, y, width, height,
				CORNER_RADIUS, top, bottom, border);

		// The accent bar grows out from the vertical centre on hover.
		float barHeight = (height - 10) * (selected ? 1.0F : hoverAmount);
		if (barHeight > 0.5F) {
			int barX = x + width - 2;
			int centerY = y + height / 2;
			int half = Math.round(barHeight / 2.0F);
			GuiRender.roundedFill(graphics, barX, centerY - half, 2, half * 2, 1.0F,
					GuiPalette.ACCENT);
		}

		ItemStack icon = iconFor(tab);
		graphics.renderItem(icon, x + (width - ICON_SIZE) / 2, y + (height - ICON_SIZE) / 2);
	}

	/**
	 * Chooses the icon representing a tab.
	 *
	 * @param tab the tab
	 * @return the icon stack
	 */
	private static ItemStack iconFor(StatusTab tab) {
		return switch (tab) {
			case INVENTORY -> new ItemStack(Items.CHEST);
			case LEVELING -> new ItemStack(Items.EXPERIENCE_BOTTLE);
		};
	}
}
