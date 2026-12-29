package com.github.thejrossdev.alaya_core.client.gui.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

/**
 * A {@link GuiComponent} that can also take input.
 *
 * <p>Layout and painting already live in {@code GuiComponent}; what a control adds is
 * state — focus, hover, an open popup — and a way to receive the pointer and the
 * keyboard. The contract is deliberately small: a control records the rectangle it was
 * last painted into, which is how a click can be mapped back to it without any screen
 * knowing coordinates, and it exposes three methods a container forwards events to.</p>
 *
 * <p>Bounds are recorded during {@link #render} on purpose. The stack decides where a
 * component goes, so the component cannot know its position before it is drawn; reading
 * the rectangle back from the last frame is both simpler and always consistent with what
 * the player actually sees, including a screen that animates its layout.</p>
 *
 * <p>Controls also get an overlay pass. A dropdown opens below its closed field, which
 * means it must be painted after every sibling rather than in its own slot; the container
 * calls {@link #renderOverlay} once the whole stack is drawn, and gives open overlays
 * priority when routing clicks.</p>
 *
 * @since 1.0
 */
public abstract class InteractiveComponent implements GuiComponent, InputTarget {
	private int boundsX;
	private int boundsY;
	private int boundsWidth;
	private int boundsHeight;
	private boolean focused;
	private boolean enabled = true;

	/**
	 * Returns whether the control is enabled.
	 *
	 * @return {@code true} when the control reacts to input
	 */
	public boolean isEnabled() {
		return this.enabled;
	}

	/**
	 * Enables or disables the control.
	 *
	 * <p>A disabled control is painted desaturated and ignores input, including focus.</p>
	 *
	 * @param enabled whether the control reacts to input
	 * @return this control, for chaining
	 */
	public @NotNull InteractiveComponent enabled(boolean enabled) {
		this.enabled = enabled;
		if (!enabled) {
			this.focused = false;
		}
		return this;
	}

	/**
	 * Returns whether the control owns the keyboard focus.
	 *
	 * @return {@code true} when focused
	 */
		@Override
	public boolean isFocused() {
		return this.focused;
	}

	/**
	 * Gives or takes the keyboard focus.
	 *
	 * @param focused whether the control should own the focus
	 */
		@Override
	public void setFocused(boolean focused) {
		this.focused = focused && this.enabled;
	}

	/**
	 * Returns whether the control has an open overlay, such as a dropdown.
	 *
	 * <p>An open overlay takes clicks before any control underneath it, and is drawn
	 * after every control.</p>
	 *
	 * @return {@code true} when an overlay is open
	 */
		@Override
	public boolean hasOpenOverlay() {
		return false;
	}

	/**
	 * Closes any open overlay.
	 */
		@Override
	public void closeOverlay() {
	}

	/**
	 * Returns the left edge recorded by the last paint.
	 *
	 * @return left edge in GUI pixels
	 */
	protected final int boundsX() {
		return this.boundsX;
	}

	/**
	 * Returns the top edge recorded by the last paint.
	 *
	 * @return top edge in GUI pixels
	 */
	protected final int boundsY() {
		return this.boundsY;
	}

	/**
	 * Returns the width recorded by the last paint.
	 *
	 * @return width in GUI pixels
	 */
	protected final int boundsWidth() {
		return this.boundsWidth;
	}

	/**
	 * Returns the height recorded by the last paint.
	 *
	 * @return height in GUI pixels
	 */
	protected final int boundsHeight() {
		return this.boundsHeight;
	}

	/**
	 * Returns whether a point lies inside the rectangle of the control.
	 *
	 * @param pointX point X
	 * @param pointY point Y
	 * @return {@code true} when the point is inside
	 */
	public boolean isHovered(double pointX, double pointY) {
		return pointX >= this.boundsX && pointX < this.boundsX + this.boundsWidth
				&& pointY >= this.boundsY && pointY < this.boundsY + this.boundsHeight;
	}

	/**
	 * Handles a click, taking focus when the click lands on the control.
	 *
	 * <p>A click outside drops the focus and closes any overlay the control owns, which is
	 * what makes clicking away from an open dropdown dismiss it.</p>
	 *
	 * @param pointX click X
	 * @param pointY click Y
	 * @param button the mouse button
	 * @return {@code true} when the click was consumed
	 */
	public final boolean mouseClicked(double pointX, double pointY, int button) {
		if (!this.enabled) {
			return false;
		}

		if (!this.containsPointer(pointX, pointY)) {
			this.closeOverlay();
			this.setFocused(false);
			return false;
		}

		this.setFocused(true);
		return this.onClick(pointX, pointY, button);
	}

	/**
	 * Tells whether a point belongs to this control, including any open overlay.
	 *
	 * <p>The default is the rectangle recorded by the last paint. A control whose overlay
	 * extends past that rectangle — a dropdown, for instance — overrides this so a click on
	 * its list is attributed to the control that owns the list and not to whatever happens
	 * to be underneath.</p>
	 *
	 * @param pointX point X
	 * @param pointY point Y
	 * @return {@code true} when the point belongs to the control
	 */
	protected boolean containsPointer(double pointX, double pointY) {
		return this.isHovered(pointX, pointY);
	}

	/**
	 * Handles a click that landed on the control.
	 *
	 * @param pointX click X
	 * @param pointY click Y
	 * @param button the mouse button
	 * @return {@code true} when the click was consumed
	 */
	protected boolean onClick(double pointX, double pointY, int button) {
		return true;
	}

	/**
	 * Handles a key press while the control is focused.
	 *
	 * @param keyCode the key code
	 * @param scanCode the scan code
	 * @param modifiers the modifier flags
	 * @return {@code true} when the key was consumed
	 */
		@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	/**
	 * Handles a typed character while the control is focused.
	 *
	 * @param character the typed character
	 * @param modifiers the modifier flags
	 * @return {@code true} when the character was consumed
	 */
		@Override
	public boolean charTyped(char character, int modifiers) {
		return false;
	}

	/**
	 * Handles a scroll while the pointer is over an open overlay.
	 *
	 * @param scrollY the scroll amount
	 * @return {@code true} when the scroll was consumed
	 */
		@Override
	public boolean mouseScrolled(double scrollY) {
		return false;
	}

	/**
	 * Paints anything that must sit above the other controls.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param alpha animation alpha
	 */
		@Override
	public void renderOverlay(GuiGraphics graphics, Font font, float alpha) {
	}

	/**
	 * Records the rectangle of the current paint and clears the focus of a disabled
	 * control.
	 *
	 * @param x left edge
	 * @param y top edge
	 * @param width width
	 * @param height height
	 */
	protected final void recordBounds(int x, int y, int width, int height) {
		this.boundsX = x;
		this.boundsY = y;
		this.boundsWidth = width;
		this.boundsHeight = height;

		if (!this.enabled) {
			this.focused = false;
		}
	}
}
