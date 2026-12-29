package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Vertical stack of {@link GuiComponent}s, laid out top to bottom like puzzle pieces.
 *
 * <p>Add components in the order they should appear; the stack measures them, spaces
 * them with a fixed gap, and paints each one at its computed offset. Each item can
 * opt into a staggered entrance so a screen made of many pieces does not pop in as a
 * single block.</p>
 *
 * <pre>{@code
 * StackLayout stack = new StackLayout(6)
 *         .add(new HeaderComponent(title, icon).status(statusText))
 *         .add(divider())
 *         .add(new StatRowComponent(levelLabel, levelValue))
 *         .add(new ProgressRowComponent(label, value, progress));
 * stack.render(graphics, font, x, y, width, alpha);
 * }</pre>
 *
 * @since 1.0
 */
public class StackLayout {
	private static final int STAGGER_MILLIS = 45;
	private static final int ENTRANCE_MILLIS = 180;
	/** Pixels a staggered item rises while fading in. */
	private static final float ENTRANCE_RISE = 6.0F;

	private final List<Entry> entries = new ArrayList<>();
	private final int gap;

	private long startedAt = Util.getMillis();
	private boolean staggered = true;

	private boolean measured = false;
	@Nullable
	private Font measuredFont;
	private int measuredWidth;
	private int measuredHeight;
	private int measuredContentWidth;

	/**
	 * Creates an empty stack.
	 *
	 * @param gap vertical space between two components, in GUI pixels
	 */
	public StackLayout(int gap) {
		this.gap = Math.max(0, gap);
	}

	/**
	 * Appends a component.
	 *
	 * @param component the component to add
	 * @return this stack, for chaining
	 */
	public StackLayout add(@NotNull GuiComponent component) {
		this.entries.add(new Entry(component, true));
		this.measured = false;
		return this;
	}

	/**
	 * Removes every component, keeping the gap setting.
	 *
	 * @return this stack, for chaining
	 */
	public StackLayout clear() {
		this.entries.clear();
		this.measured = false;
		return this;
	}

	/**
	 * Appends a component that never staggers, for example a divider.
	 *
	 * @param component the component to add
	 * @return this stack, for chaining
	 */
	public StackLayout addImmediate(@NotNull GuiComponent component) {
		this.entries.add(new Entry(component, false));
		this.measured = false;
		return this;
	}

	/**
	 * Turns the staggered entrance on or off for the whole stack.
	 *
	 * @param enabled whether components should fade in one after another
	 * @return this stack, for chaining
	 */
	public StackLayout staggered(boolean enabled) {
		this.staggered = enabled;
		return this;
	}

	/**
	 * Restarts the entrance animation from now.
	 */
	public void restart() {
		this.startedAt = Util.getMillis();
	}

	/**
	 * Measures the total height the stack needs.
	 *
	 * <p>The result is cached and only recomputed when the content changes, so a
	 * screen can ask for it every frame without paying for the measurement again.</p>
	 *
	 * @param font the font used for text metrics
	 * @param width the width available
	 * @return sum of component heights plus the gaps between them
	 */
	public int height(Font font, int width) {
		if (!this.measured || this.measuredFont != font || this.measuredWidth != width) {
			measure(font, width);
		}

		return this.measuredHeight;
	}

	/**
	 * Measures the width the widest component of the stack needs.
	 *
	 * <p>Components that stretch report zero, so the result is the width the stack
	 * needs to look right when nothing inside it is flexible.</p>
	 *
	 * @param font the font used for text metrics
	 * @return the width the content needs, in GUI pixels
	 */
	public int width(Font font) {
		if (!this.measured || this.measuredFont != font) {
			measure(font, this.measuredFont == font ? this.measuredWidth : 0);
		}

		return this.measuredContentWidth;
	}

	/**
	 * Forgets the cached measurement, so it is taken again on the next question.
	 */
	public void invalidate() {
		this.measured = false;
	}

	/**
	 * Takes the measurement of the stack and stores it.
	 *
	 * @param font the font used for text metrics
	 * @param width the width the components are given
	 */
	private void measure(Font font, int width) {
		int total = 0;
		int widest = 0;

		for (Entry entry : this.entries) {
			total += entry.component.preferredHeight(font, width);
			widest = Math.max(widest, entry.component.preferredWidth(font));
		}

		this.measuredFont = font;
		this.measuredWidth = width;
		this.measuredHeight = this.entries.isEmpty() ? 0 : total + this.gap * (this.entries.size() - 1);
		this.measuredContentWidth = widest;
		this.measured = true;
	}

	/**
	 * Paints every component at its computed offset.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param x left edge of the stack
	 * @param y top edge of the stack
	 * @param width width available to each component
	 * @param baseAlpha alpha applied to the whole stack
	 */
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float baseAlpha) {
		int cursor = y;

		for (int i = 0; i < this.entries.size(); i++) {
			Entry entry = this.entries.get(i);
			int height = entry.component.preferredHeight(font, width);

			float alpha = baseAlpha;
			float rise = 0.0F;

			if (this.staggered && entry.staggered) {
				long itemStart = this.startedAt + (long) i * STAGGER_MILLIS;
				float t = GuiAnim.easeOutCubic(GuiAnim.progress(itemStart, ENTRANCE_MILLIS));
				alpha *= t;
				rise = (1.0F - t) * ENTRANCE_RISE;
			}

			if (alpha > 0.01F) {
				entry.component.render(graphics, font, x, cursor + Math.round(rise), width, alpha);
			}
			cursor += height + this.gap;
		}
	}

	/**
	 * Paints the overlays of the controls, such as an open dropdown.
	 *
	 * <p>Called after the whole stack is drawn, so a popup opened by a control near the top
	 * covers the controls below it instead of being covered by them.</p>
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param baseAlpha alpha applied to the whole stack
	 */
	public void renderOverlays(GuiGraphics graphics, Font font, float baseAlpha) {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target && target.hasOpenOverlay()) {
				target.renderOverlay(graphics, font, baseAlpha);
			}
		}
	}

	/**
	 * Routes a click to the controls, giving an open overlay the first chance.
	 *
	 * <p>An open dropdown wins over everything else, because the player is clearly aiming at
	 * the list in front of them. A click that no control claims closes every overlay and drops
	 * the focus, which is how a dropdown is dismissed by clicking away from it.</p>
	 *
	 * <p>Every control is offered the click even after one has claimed it. That is the fix for
	 * two fields keeping their carets at once: a control only learns that the focus left it
	 * when the click it missed arrives, so stopping at the first hit would leave whichever
	 * control comes earlier in the stack holding a focus nobody took away.</p>
	 *
	 * @param pointX click X
	 * @param pointY click Y
	 * @param button the mouse button
	 * @return {@code true} when a control consumed the click
	 */
	public boolean mouseClicked(double pointX, double pointY, int button) {
		InputTarget claimedBy = null;

		// An open overlay is in front of everything, so it is offered the click first.
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target && target.hasOpenOverlay()
					&& target.mouseClicked(pointX, pointY, button)) {
				claimedBy = target;
				break;
			}
		}

		if (claimedBy == null) {
			for (Entry entry : this.entries) {
				if (entry.component instanceof InputTarget target
						&& target.mouseClicked(pointX, pointY, button)) {
					claimedBy = target;
				break;
				}
			}
		}

		if (claimedBy != null) {
			this.dismissOtherOverlays(claimedBy);

			// Every control but the one that claimed the click gives up the focus. Running the
			// whole list is what keeps the focus exclusive: a control releases the focus when
			// the click it missed reaches it, and breaking out of the loop early is exactly how
				// two inputs ended up with two carets.
			for (Entry entry : this.entries) {
				if (entry.component instanceof InputTarget target && target != claimedBy) {
					target.setFocused(false);
				}
			}

			return true;
		}

		// Nothing claimed the click, so it landed on empty space: dismiss the open menus and
		// drop the focus, matching what every desktop interface does.
		this.dismissAll();
		return false;
	}

	/**
	 * Routes a key press to the focused control.
	 *
	 * @param keyCode the key code
	 * @param scanCode the scan code
	 * @param modifiers the modifier flags
	 * @return {@code true} when a control consumed the key
	 */
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		InputTarget focused = this.focusedTarget();
		return focused != null && focused.keyPressed(keyCode, scanCode, modifiers);
	}

	/**
	 * Routes a typed character to the focused control.
	 *
	 * @param character the typed character
	 * @param modifiers the modifier flags
	 * @return {@code true} when a control consumed the character
	 */
	public boolean charTyped(char character, int modifiers) {
		InputTarget focused = this.focusedTarget();
		return focused != null && focused.charTyped(character, modifiers);
	}

	/**
	 * Routes a scroll to an open overlay.
	 *
	 * @param scrollY the scroll amount
	 * @return {@code true} when a control consumed the scroll
	 */
	public boolean mouseScrolled(double scrollY) {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target && target.hasOpenOverlay()
					&& target.mouseScrolled(scrollY)) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Returns the control holding the keyboard focus.
	 *
	 * @return the focused control, or {@code null}
	 */
	public @Nullable InputTarget focusedTarget() {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target && target.isFocused()) {
				return target;
			}
		}

		return null;
	}

	/**
	 * Returns whether any control has an open overlay.
	 *
	 * @return {@code true} when a dropdown is open
	 */
	public boolean hasOpenOverlay() {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target && target.hasOpenOverlay()) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Closes every overlay that belongs to some other control.
	 *
	 * @param owner the control that just claimed the click
	 */
	private void dismissOtherOverlays(InputTarget owner) {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target && target != owner) {
				target.closeOverlay();
			}
		}
	}

	/**
	 * Closes every overlay and drops the focus of every control.
	 */
	private void dismissAll() {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target) {
				target.closeOverlay();
				target.setFocused(false);
			}
		}
	}

	/**
	 * Closes every overlay in the stack.
	 */
	public void closeOverlays() {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target) {
				target.closeOverlay();
			}
		}
	}

	/**
	 * Forwards the vertical range overlays may occupy to every control.
	 *
	 * <p>Called by the panel that is about to render this stack, so a control learns where the
	 * surface it sits on ends before it has to place its popup.</p>
	 *
	 * @param topY the top edge overlays should not cross, in GUI pixels
	 * @param bottomY the bottom edge overlays should not cross, in GUI pixels
	 */
	public void overlayBounds(int topY, int bottomY) {
		for (Entry entry : this.entries) {
			if (entry.component instanceof InputTarget target) {
				target.overlayBounds(topY, bottomY);
			}
		}
	}

	/**
	 * One component plus its layout preferences.
	 */
	private record Entry(GuiComponent component, boolean staggered) {
	}
}
