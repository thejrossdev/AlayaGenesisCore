package com.github.thejrossdev.alaya_core.client.gui.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Something inside a layout that can receive input.
 *
 * <p>The stack routes pointer and keyboard events through this interface instead of
 * testing for one concrete class, which is what lets a control be wrapped in a row, a
 * group or any other container and still work. Without it, only a control added directly
 * to the stack would ever see a click, and every wrapper would have to grow its own copy
 * of the routing.</p>
 *
 * <p>Implementations forward to whichever control they own, so a wrapper stays a thin
 * shell over the actual widget.</p>
 *
 * @since 1.0
 */
public interface InputTarget {
	/**
	 * Returns whether this target has an open overlay, such as a dropdown list.
	 *
	 * @return {@code true} when an overlay is open
	 */
	default boolean hasOpenOverlay() {
		return false;
	}

	/**
	 * Closes any open overlay.
	 */
	default void closeOverlay() {
	}

	/**
	 * Returns whether this target currently owns the keyboard focus.
	 *
	 * @return {@code true} when focused
	 */
	default boolean isFocused() {
		return false;
	}

	/**
	 * Takes or releases the keyboard focus.
	 *
	 * @param focused whether this target should own the focus
	 */
	default void setFocused(boolean focused) {
	}

	/**
	 * Paints anything that must appear above the rest of the interface.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param alpha animation alpha
	 */
	default void renderOverlay(GuiGraphics graphics, Font font, float alpha) {
	}

	/**
	 * Handles a pointer click.
	 *
	 * @param pointX click X
	 * @param pointY click Y
	 * @param button the mouse button
	 * @return {@code true} when the click was consumed
	 */
	default boolean mouseClicked(double pointX, double pointY, int button) {
		return false;
	}

	/**
	 * Handles a key press.
	 *
	 * @param keyCode the key code
	 * @param scanCode the scan code
	 * @param modifiers the modifier flags
	 * @return {@code true} when the key was consumed
	 */
	default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	/**
	 * Handles a typed character.
	 *
	 * @param character the typed character
	 * @param modifiers the modifier flags
	 * @return {@code true} when the character was consumed
	 */
	default boolean charTyped(char character, int modifiers) {
		return false;
	}

	/**
	 * Handles a scroll.
	 *
	 * @param scrollY the scroll amount
	 * @return {@code true} when the scroll was consumed
	 */
	default boolean mouseScrolled(double scrollY) {
		return false;
	}

	/**
	 * Tells this target the vertical range its overlay may occupy.
	 *
	 * <p>The container a control lives in knows where the surface ends and the control does
	 * not, which is why the range is pushed down to the control instead of pulled. A dropdown
	 * uses it to decide whether its list fits below the field or has to open above it, so the
	 * list never reaches past the panel the field sits on.</p>
	 *
	 * @param topY the top edge overlays should not cross, in GUI pixels
	 * @param bottomY the bottom edge overlays should not cross, in GUI pixels
	 */
	default void overlayBounds(int topY, int bottomY) {
	}
}
