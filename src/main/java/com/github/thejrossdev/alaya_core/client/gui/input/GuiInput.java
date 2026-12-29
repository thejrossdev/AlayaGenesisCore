package com.github.thejrossdev.alaya_core.client.gui.input;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Shared drawing and geometry for the interactive controls.
 *
 * <p>The text field, the select and the checkbox all sit on the same recessed plate and
 * all have to answer the same questions: is the pointer inside, which colour belongs to
 * this state, and where does the caret sit. Keeping those answers in one place means a
 * fix to the pressed look or to the hit test reaches every control at once.</p>
 *
 * <p>Everything here is stateless; the controls own their own animation values.</p>
 *
 * @since 1.0
 */
public final class GuiInput {
	/** Height of a single-line control, in GUI pixels. */
	public static final int CONTROL_HEIGHT = 18;
	/** Horizontal padding between the plate edge and its content. */
	public static final int CONTENT_PADDING = 5;
	/** Blink half-period of the caret, in milliseconds. */
	public static final int CARET_BLINK_MILLIS = 500;
	/** Duration of the caret's fade in and out, in milliseconds. */
	public static final int CARET_FADE_MILLIS = 90;

	private GuiInput() {
	}

	/**
	 * Paints the recessed plate a control sits on.
	 *
	 * <p>When a texture is supplied it is tinted with the state colour, so a single
	 * greyscale asset covers rest, hover, focus and error states. Without a texture the
	 * plate is drawn as a rounded shape in the same colour, which keeps an untextured
	 * control looking like a textured one.</p>
	 *
	 * @param graphics the draw context
	 * @param texture the plate texture, or {@code null} for a flat rounded shape
	 * @param x left edge
	 * @param y top edge
	 * @param width plate width
	 * @param height plate height
	 * @param fill fill colour
	 * @param border outline colour
	 * @param radius corner radius used when there is no texture
	 * @param alpha animation alpha
	 */
	public static void plate(@NotNull GuiGraphics graphics, @Nullable GuiTexture texture,
							 int x, int y, int width, int height, int fill, int border,
							 float radius, float alpha) {
		int fadedFill = GuiAnim.fade(fill, alpha);
		int fadedBorder = GuiAnim.fade(border, alpha);

		if (texture != null) {
			texture.render(graphics, x, y, width, height, fadedFill);
		} else {
			GuiRender.roundedFill(graphics, x + 1, y + 1, width - 2, height - 2,
					Math.max(0.0F, radius - 1.0F), fadedFill);
		}

		if ((fadedBorder >>> 24) != 0) {
			GuiRender.roundedStroke(graphics, x, y, width, height, radius, 1.0F, fadedBorder);
		}
	}

	/**
	 * Picks the border colour of a control for its current state.
	 *
	 * @param focused whether the control owns the input focus
	 * @param hovered whether the pointer is over the control
	 * @param error whether the control holds an invalid value
	 * @return the border colour
	 */
	public static int borderColor(boolean focused, boolean hovered, boolean error) {
		if (error) {
			return GuiPalette.FIELD_BORDER_ERROR;
		}
		if (focused) {
			return GuiPalette.FIELD_BORDER_FOCUS;
		}
		return hovered ? GuiPalette.FIELD_BORDER_HOVER : GuiPalette.FIELD_BORDER;
	}

	/**
	 * Returns a value that pulses between {@code 0} and {@code 1} with the caret rhythm.
	 *
	 * <p>The pulse is faded rather than switched, because an instant on/off caret reads as
	 * a rendering glitch at high frame rates.</p>
	 *
	 * @param blinkSince the timestamp the current blink phase started at
	 * @return visibility in {@code [0, 1]}
	 */
	public static float caretVisibility(long blinkSince) {
		long elapsed = GuiAnim.elapsed(blinkSince);
		long phase = elapsed % (CARET_BLINK_MILLIS * 2L);

		if (phase < CARET_FADE_MILLIS) {
			return phase / (float) CARET_FADE_MILLIS;
		}
		if (phase < CARET_BLINK_MILLIS) {
			return 1.0F;
		}
		if (phase < CARET_BLINK_MILLIS + CARET_FADE_MILLIS) {
			return 1.0F - (phase - CARET_BLINK_MILLIS) / (float) CARET_FADE_MILLIS;
		}
		return 0.0F;
	}

	/**
	 * Draws one line of text clipped to a rectangle, scrolled so the caret stays visible.
	 *
	 * <p>The value is drawn at a negative offset and clipped with a scissor, so the text
	 * slides instead of being truncated: a long value stays fully editable and the caret
	 * never leaves the field.</p>
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param text the full value
	 * @param x left edge of the visible area
	 * @param y top edge of the text line
	 * @param width width of the visible area
	 * @param caret the caret index inside {@code text}
	 * @param color text colour
	 * @param alpha animation alpha
	 */
	public static void scrollingText(@NotNull GuiGraphics graphics, @NotNull Font font,
									 @NotNull String text, int x, int y, int width,
									 int caret, int color, float alpha) {
		if (width <= 0) {
			return;
		}

		int offset = scrollOffset(font, text, caret, width);

		graphics.enableScissor(x, y, x + width, y + font.lineHeight);
		GuiRender.text(graphics, font, net.minecraft.network.chat.Component.literal(text),
				x - offset, y, GuiAnim.fade(color, alpha));
		graphics.disableScissor();
	}

	/**
	 * Computes how far a value is shifted left so its caret stays inside the visible area.
	 *
	 * @param font the font to measure with
	 * @param text the full value
	 * @param caret the caret index inside {@code text}
	 * @param width width of the visible area
	 * @return offset in pixels, zero when the caret already fits
	 */
	public static int scrollOffset(@NotNull Font font, @NotNull String text, int caret, int width) {
		int caretWidth = textWidthTo(font, text, caret);
		return Math.max(0, caretWidth - Math.max(0, width));
	}

	/**
	 * Finds the character boundary nearest to a horizontal offset.
	 *
	 * <p>Used to place the caret when a field is clicked: the offset is compared against the
	 * midpoint of every character, which is what makes a click feel like it lands between
	 * letters rather than snapping to the start of a word.</p>
	 *
	 * @param font the font to measure with
	 * @param text the value
	 * @param offset horizontal offset from the start of the text, in pixels
	 * @return the caret index in {@code [0, text.length()]}
	 */
	public static int indexAt(@NotNull Font font, @NotNull String text, int offset) {
		if (offset <= 0) {
			return 0;
		}

		int previous = 0;

		for (int index = 1; index <= text.length(); index++) {
			int boundary = textWidthTo(font, text, index);

			if (offset < (previous + boundary) / 2) {
				return index - 1;
			}

			previous = boundary;
		}

		return text.length();
	}

	/**
	 * Measures the width of the text before an index.
	 *
	 * @param font the font to measure with
	 * @param text the full value
	 * @param index the caret index
	 * @return width in GUI pixels
	 */
	public static int textWidthTo(@NotNull Font font, @NotNull String text, int index) {
		return font.width(text.substring(0, Math.max(0, Math.min(index, text.length()))));
	}

	/**
	 * Reads the clipboard, returning an empty string when nothing is available.
	 *
	 * @return the clipboard contents
	 */
	public static @NotNull String clipboard() {
		String value = Minecraft.getInstance().keyboardHandler.getClipboard();
		return value == null ? "" : value;
	}

	/**
	 * Writes the clipboard, ignoring an empty selection.
	 *
	 * @param value the text to store
	 */
	public static void setClipboard(@NotNull String value) {
		Minecraft.getInstance().keyboardHandler.setClipboard(value);
	}

	/**
	 * Picks the hovered row index of a scrollable list.
	 *
	 * @param rowY top edge of the first row
	 * @param rowHeight height of one row
	 * @param count number of rows
	 * @param pointY pointer Y
	 * @return the row index, or {@code -1} when the pointer is outside the rows
	 */
	public static int rowAt(int rowY, int rowHeight, int count, double pointY) {
		if (rowHeight <= 0 || pointY < rowY) {
			return -1;
		}

		int index = (int) ((pointY - rowY) / rowHeight);
		return index >= 0 && index < count ? index : -1;
	}
}
