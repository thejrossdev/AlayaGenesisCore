package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A control with its caption held to the left.
 *
 * <p>Exists so a form reads as a list of rows rather than as a column of floating boxes:
 * the caption keeps a fixed width, the control takes the rest, and every row lines up
 * without the caller repeating the arithmetic.</p>
 *
 * <p>The row forwards input to the control it wraps. That is not a convenience: the stack
 * routes events to its own children, and without this forwarding a control placed inside
 * a row would be painted but never receive a click or a keystroke.</p>
 *
 * @since 1.0
 */
public class LabeledRowComponent implements GuiComponent, InputTarget {
	/** Gap between the caption and the control. */
	private static final int LABEL_GAP = 6;
	/** Default width reserved for the caption. */
	private static final int DEFAULT_LABEL_WIDTH = 62;

	private final Component label;
	private final GuiComponent control;
	private @Nullable InteractiveComponent interactive;
	private int labelWidth = DEFAULT_LABEL_WIDTH;
	private boolean visible = true;

	/**
	 * Creates a row.
	 *
	 * @param label the caption drawn on the left
	 * @param control the control drawn on the right
	 */
	public LabeledRowComponent(@NotNull Component label, @NotNull GuiComponent control) {
		this.label = label;
		this.control = control;
		this.interactive = control instanceof InteractiveComponent candidate ? candidate : null;
	}

	/**
	 * Sets how much width the caption reserves.
	 *
	 * @param labelWidth width in GUI pixels
	 * @return this row, for chaining
	 */
	public @NotNull LabeledRowComponent labelWidth(int labelWidth) {
		this.labelWidth = Math.max(0, labelWidth);
		return this;
	}

	/**
	 * Shows or hides the row.
	 *
	 * <p>A hidden row takes no space and paints nothing, which is how a form hides an optional
	 * field without rebuilding the list it lives in. Rebuilding a layout while it is being
	 * iterated is exactly the kind of self-mutation to avoid.</p>
	 *
	 * @param visible whether the row is shown
	 * @return this row, for chaining
	 */
	public @NotNull LabeledRowComponent visible(boolean visible) {
		this.visible = visible;
		return this;
	}

	/**
	 * Returns whether the row is shown.
	 *
	 * @return {@code true} when the row is visible
	 */
	public boolean isVisible() {
		return this.visible;
	}

	/**
	 * Returns the control this row wraps, so callers can keep using it after the row is built.
	 *
	 * @return the control
	 */
	public @NotNull GuiComponent control() {
		return this.control;
	}

	/**
	 * Returns whether the wrapped control has an open overlay.
	 *
	 * @return {@code true} when a dropdown inside the row is open
	 */
		@Override
	public boolean hasOpenOverlay() {
		return this.visible && this.interactive != null && this.interactive.hasOpenOverlay();
	}

	/**
	 * Closes any overlay of the wrapped control.
	 */
		@Override
	public void closeOverlay() {
		if (this.interactive != null) {
			this.interactive.closeOverlay();
		}
	}

	/**
	 * Paints the overlay of the wrapped control.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param alpha animation alpha
	 */
		@Override
	public void renderOverlay(GuiGraphics graphics, Font font, float alpha) {
		if (this.interactive != null) {
			this.interactive.renderOverlay(graphics, font, alpha);
		}
	}

	/**
	 * Routes a click to the wrapped control.
	 *
	 * @param pointX click X
	 * @param pointY click Y
	 * @param button the mouse button
	 * @return {@code true} when the control consumed the click
	 */
		@Override
	public boolean mouseClicked(double pointX, double pointY, int button) {
		return this.visible && this.interactive != null
				&& this.interactive.mouseClicked(pointX, pointY, button);
	}

	/**
	 * Routes a key press to the wrapped control.
	 *
	 * @param keyCode the key code
	 * @param scanCode the scan code
	 * @param modifiers the modifier flags
	 * @return {@code true} when the control consumed the key
	 */
		@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return this.visible && this.interactive != null
				&& this.interactive.keyPressed(keyCode, scanCode, modifiers);
	}

	/**
	 * Routes a typed character to the wrapped control.
	 *
	 * @param character the typed character
	 * @param modifiers the modifier flags
	 * @return {@code true} when the control consumed the character
	 */
		@Override
	public boolean charTyped(char character, int modifiers) {
		return this.visible && this.interactive != null
				&& this.interactive.charTyped(character, modifiers);
	}

	/**
	 * Routes a scroll to the wrapped control.
	 *
	 * @param scrollY the scroll amount
	 * @return {@code true} when the control consumed the scroll
	 */
		@Override
	public boolean mouseScrolled(double scrollY) {
		return this.visible && this.interactive != null && this.interactive.mouseScrolled(scrollY);
	}

	@Override
	public boolean isFocused() {
		return this.visible && this.interactive != null && this.interactive.isFocused();
	}

	@Override
	public void setFocused(boolean focused) {
		if (this.interactive != null) {
			this.interactive.setFocused(focused);
		}
	}

	/**
	 * Forwards the overlay range to the wrapped control.
	 *
	 * @param topY the top edge overlays should not cross, in GUI pixels
	 * @param bottomY the bottom edge overlays should not cross, in GUI pixels
	 */
	@Override
	public void overlayBounds(int topY, int bottomY) {
		if (this.interactive != null) {
			this.interactive.overlayBounds(topY, bottomY);
		}
	}

	@Override
	public int preferredWidth(Font font) {
		if (!this.visible) {
			return 0;
		}

		return Math.max(this.labelWidth, font.width(this.label)) + LABEL_GAP
				+ this.control.preferredWidth(font);
	}

	@Override
	public int preferredHeight(Font font, int width) {
		if (!this.visible) {
			return 0;
		}

		int controlWidth = Math.max(0, width - Math.max(this.labelWidth, font.width(this.label)) - LABEL_GAP);
		return Math.max(font.lineHeight, this.control.preferredHeight(font, controlWidth));
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		if (!this.visible) {
			return;
		}

		int height = this.preferredHeight(font, width);
		int textY = y + (height - font.lineHeight) / 2 + 1;

		GuiRender.text(graphics, font, this.label, x, textY,
				GuiAnim.fade(GuiPalette.TEXT_SECONDARY, alpha));

		int labelWidth = Math.max(this.labelWidth, font.width(this.label));
		int controlX = x + labelWidth + LABEL_GAP;
		int controlWidth = Math.max(0, width - labelWidth - LABEL_GAP);
		int controlHeight = this.control.preferredHeight(font, controlWidth);
		int controlY = y + (height - controlHeight) / 2;

		this.control.render(graphics, font, controlX, controlY, controlWidth, alpha);
	}
}
