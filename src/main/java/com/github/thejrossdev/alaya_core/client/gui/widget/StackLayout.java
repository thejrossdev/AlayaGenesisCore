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
	 * One component plus its layout preferences.
	 */
	private record Entry(GuiComponent component, boolean staggered) {
	}
}
