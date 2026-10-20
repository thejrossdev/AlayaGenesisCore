package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A single tab: an icon on a small plate, with a hover tint and a growing accent bar.
 *
 * <p>The component owns the whole look of a tab and knows nothing about buttons or
 * screens, so it can be dropped into a stack, drawn by hand, or wrapped in a real
 * widget. The hover state is animated inside the component and is frame-rate
 * independent, so a caller only has to say whether the pointer is over it.</p>
 *
 * <p>The plate can be painted from a texture instead of a gradient. The texture is
 * tinted with the state colour, so hover and selection still read correctly, and a
 * nine-sliced texture keeps its corners at any size.</p>
 *
 * @since 1.0
 */
public class ButtonComponent implements GuiComponent {
	/** Default tab width in GUI pixels. */
	public static final int WIDTH = 24;
	/** Default tab height in GUI pixels. */
	public static final int HEIGHT = 22;

	private static final float CORNER_RADIUS = 5.0F;
	private static final int ICON_SIZE = 16;
	private static final float HOVER_SMOOTHING = 12.0F;
	/** Vertical room the accent bar keeps free at the top and the bottom. */
	private static final int ACCENT_BAR_INSET = 10;

	private final ItemStack icon;
	private final GuiAnim.AnimatedFloat hover = new GuiAnim.AnimatedFloat(0.0F, HOVER_SMOOTHING);
	private boolean selected;
	private int width = WIDTH;
	@Nullable
	private GuiTexture texture;

	/**
	 * Creates a tab showing an icon.
	 *
	 * @param icon the item icon drawn in the middle of the plate
	 */
	public ButtonComponent(@NotNull ItemStack icon) {
		this.icon = icon;
	}

	/**
	 * Sets the width of the plate.
	 *
	 * @param width width in GUI pixels
	 * @return this component, for chaining
	 */
	public ButtonComponent width(int width) {
		this.width = Math.max(ICON_SIZE, width);
		return this;
	}

	/**
	 * Marks the tab as the open one, or as an ordinary one.
	 *
	 * <p>A selected tab keeps the accent bar and ignores the hover tint.</p>
	 *
	 * @param selected whether this tab is the open one
	 * @return this component, for chaining
	 */
	public ButtonComponent selected(boolean selected) {
		this.selected = selected;
		return this;
	}

	/**
	 * Paints the plate from a texture instead of a gradient.
	 *
	 * @param texture the tab texture, or {@code null} for a gradient
	 * @return this component, for chaining
	 */
	public ButtonComponent texture(@Nullable GuiTexture texture) {
		this.texture = texture;
		return this;
	}

	/**
	 * Tells the component whether the pointer is over the tab.
	 *
	 * <p>The plate eases towards the hover tint on its own, so the caller can report
	 * the raw pointer state every frame.</p>
	 *
	 * @param hovered whether the pointer is over the tab
	 */
	public void setHovered(boolean hovered) {
		this.hover.setTarget(hovered && !this.selected ? 1.0F : 0.0F);
	}

	/**
	 * Returns the eased hover amount, without advancing the animation.
	 *
	 * @return amount in {@code [0, 1]}
	 */
	public float hoverAmount() {
		return this.hover.peek();
	}

	/**
	 * Returns whether this tab is the open one.
	 *
	 * @return {@code true} when the tab is selected
	 */
	public boolean isSelected() {
		return this.selected;
	}

	@Override
	public int preferredWidth(Font font) {
		return this.width;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return HEIGHT;
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		int plateWidth = Math.min(width, this.width);
		float hoverAmount = this.hover.update();

		int top;
		int bottom;
		int border;

		if (this.selected) {
			top = GuiPalette.TAB_ACTIVE_TOP;
			bottom = GuiPalette.TAB_ACTIVE_BOTTOM;
			border = GuiPalette.ACCENT;
		} else {
			top = GuiAnim.lerpColor(GuiPalette.TAB_INACTIVE_TOP, GuiPalette.TAB_HOVER, hoverAmount);
			bottom = GuiAnim.lerpColor(GuiPalette.TAB_INACTIVE_BOTTOM, GuiPalette.TAB_HOVER, hoverAmount);
			border = GuiAnim.lerpColor(GuiPalette.TAB_BORDER, GuiPalette.SLOT_BORDER_HOVER, hoverAmount);
		}

		if (this.texture == null) {
			GuiRender.roundedPanelGradient(graphics, x, y, plateWidth, HEIGHT,
					CORNER_RADIUS, GuiAnim.fade(top, alpha), GuiAnim.fade(bottom, alpha),
					GuiAnim.fade(border, alpha));
		} else {
			this.texture.render(graphics, x, y, plateWidth, HEIGHT, GuiAnim.fade(top, alpha));
		}

		// The accent bar grows out from the vertical center on hover.
		float barHeight = (HEIGHT - ACCENT_BAR_INSET) * (this.selected ? 1.0F : hoverAmount);
		if (barHeight > 0.5F) {
			int barX = x + plateWidth - 2;
			int centerY = y + HEIGHT / 2;
			int half = Math.round(barHeight / 2.0F);
			GuiRender.roundedFill(graphics, barX, centerY - half, 2, half * 2, 1.0F,
					GuiAnim.fade(GuiPalette.ACCENT, alpha));
		}

		graphics.renderItem(this.icon, x + (plateWidth - ICON_SIZE) / 2,
				y + (HEIGHT - ICON_SIZE) / 2);
	}
}
