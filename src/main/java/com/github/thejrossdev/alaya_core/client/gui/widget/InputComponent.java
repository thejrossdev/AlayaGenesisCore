package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.GuiTextures;
import com.github.thejrossdev.alaya_core.client.gui.input.GuiInput;
import com.github.thejrossdev.alaya_core.client.gui.input.TextBuffer;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Single-line text field.
 *
 * <p>The value lives in a {@link TextBuffer}, so the caret, the selection and the
 * character filter always move together and no half-applied edit can be observed.
 * Editing keys, Shift-selection and the clipboard shortcuts work while the field holds
 * the focus; {@code Enter} reports the value through {@link #onSubmit(Consumer)}.</p>
 *
 * <p>The plate and its outline can both come from textures, tinted per state — rest,
 * hover, focus and error. That is what lets the field match a themed interface while the
 * built-in palette stays the default.</p>
 *
 * <pre>{@code
 * InputComponent field = new InputComponent(Component.literal("Level"), 3)
 *         .placeholder(Component.literal("1 - 100"))
 *         .accepts(TextBuffer::acceptDigits)
 *         .onSubmit(this::applyLevel);
 * }</pre>
 *
 * @since 1.0
 */
public class InputComponent extends InteractiveComponent {
	/** Distance from the plate edge to the text. */
	private static final int TEXT_INSET = 6;
	/** Caret width in GUI pixels. */
	private static final int CARET_WIDTH = 1;
	/** Gap kept between the caret and the right edge of the field. */
	private static final int CARET_MARGIN = 2;
	/** Default maximum number of characters. */
	private static final int DEFAULT_MAX_LENGTH = 64;

	private final Component label;
	private final int maxLength;
	private TextBuffer buffer;
	private TextBuffer.CharFilter charFilter = TextBuffer::acceptAll;
	private Component placeholder = Component.empty();
	private boolean error;
	@Nullable
	private Consumer<String> onChanged;
	@Nullable
	private Consumer<String> onSubmit;
	@Nullable
	private GuiTexture plateTexture = GuiTextures.inputField();
	@Nullable
	private GuiTexture borderTexture;
	private int plateColor = GuiPalette.FIELD_BG;
	private int plateColorHover = GuiPalette.FIELD_BG_HOVER;
	private int plateColorFocused = GuiPalette.FIELD_BG_FOCUS;
	private int textColor = GuiPalette.TEXT_PRIMARY;
	private int placeholderColor = GuiPalette.TEXT_MUTED;
	private float radius = 5.0F;
	private long blinkSince = Util.getMillis();

	/**
	 * Creates an empty field with the default character limit.
	 *
	 * @param label the accessible name used for narration
	 */
	public InputComponent(@NotNull Component label) {
		this(label, DEFAULT_MAX_LENGTH);
	}

	/**
	 * Creates an empty field.
	 *
	 * @param label the accessible name used for narration
	 * @param maxLength maximum number of characters
	 */
	public InputComponent(@NotNull Component label, int maxLength) {
		this.label = label;
		this.maxLength = Math.max(1, maxLength);
		this.buffer = TextBuffer.of("", this.maxLength);
	}

	/**
	 * Returns the accessible name of the field.
	 *
	 * @return the label
	 */
	public @NotNull Component label() {
		return this.label;
	}

	/**
	 * Sets the hint drawn while the field is empty and unfocused.
	 *
	 * @param placeholder the hint, or {@code null} to clear it
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent placeholder(@Nullable Component placeholder) {
		this.placeholder = placeholder == null ? Component.empty() : placeholder;
		return this;
	}

	/**
	 * Restricts which characters may be typed and sets the current value accordingly.
	 *
	 * @param filter the character filter
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent accepts(@NotNull TextBuffer.CharFilter filter) {
		this.charFilter = filter;
		this.buffer = TextBuffer.of(this.buffer.text(), this.maxLength, filter);
		return this;
	}

	/**
	 * Sets the value, moving the caret to the end.
	 *
	 * @param value the new value
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent value(@NotNull String value) {
		TextBuffer next = TextBuffer.of(value, this.maxLength, this.charFilter);
		if (!next.text().equals(this.buffer.text())) {
			this.buffer = next;
			this.notifyChanged();
		}
		return this;
	}

	/**
	 * Returns the current value.
	 *
	 * @return the text
	 */
	public @NotNull String value() {
		return this.buffer.text();
	}

	/**
	 * Returns the current value parsed as an integer.
	 *
	 * @param fallback the value returned when the text is not a number
	 * @return the parsed value, or {@code fallback}
	 */
	public int intValue(int fallback) {
		try {
			return Integer.parseInt(this.buffer.text().trim());
		} catch (NumberFormatException exception) {
			return fallback;
		}
	}

	/**
	 * Marks the field as holding an invalid value.
	 *
	 * @param error whether the value is invalid
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent error(boolean error) {
		this.error = error;
		return this;
	}

	/**
	 * Returns whether the field is marked as invalid.
	 *
	 * @return {@code true} when the value is invalid
	 */
	public boolean hasError() {
		return this.error;
	}

	/**
	 * Sets the callback fired on every edit.
	 *
	 * @param onChanged the callback, or {@code null}
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent onChanged(@Nullable Consumer<String> onChanged) {
		this.onChanged = onChanged;
		return this;
	}

	/**
	 * Sets the callback fired when the value is confirmed with {@code Enter}.
	 *
	 * @param onSubmit the callback, or {@code null}
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent onSubmit(@Nullable Consumer<String> onSubmit) {
		this.onSubmit = onSubmit;
		return this;
	}

	/**
	 * Paints the plate from a texture instead of a flat shape.
	 *
	 * @param texture the plate texture, or {@code null} for a flat shape
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent texture(@Nullable GuiTexture texture) {
		this.plateTexture = texture;
		return this;
	}

	/**
	 * Paints the outline from a separate texture.
	 *
	 * <p>Useful when the frame is an ornamental asset that must keep its shape while the
	 * interior still changes colour with the state.</p>
	 *
	 * @param texture the outline texture, or {@code null} to draw the outline procedurally
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent borderTexture(@Nullable GuiTexture texture) {
		this.borderTexture = texture;
		return this;
	}

	/**
	 * Overrides the plate colours per state.
	 *
	 * @param rest colour at rest
	 * @param hover colour while hovered
	 * @param focused colour while focused
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent colors(int rest, int hover, int focused) {
		this.plateColor = rest;
		this.plateColorHover = hover;
		this.plateColorFocused = focused;
		return this;
	}

	/**
	 * Overrides the text colours.
	 *
	 * @param text colour of the value
	 * @param placeholder colour of the hint
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent textColors(int text, int placeholder) {
		this.textColor = text;
		this.placeholderColor = placeholder;
		return this;
	}

	/**
	 * Sets the corner radius used when the plate has no texture.
	 *
	 * @param radius corner radius in GUI pixels
	 * @return this field, for chaining
	 */
	public @NotNull InputComponent radius(float radius) {
		this.radius = Math.max(0.0F, radius);
		return this;
	}

	@Override
	public int preferredWidth(Font font) {
		return 0;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return GuiInput.CONTROL_HEIGHT;
	}

	@Override
	protected boolean onClick(double pointX, double pointY, int button) {
		this.blinkSince = Util.getMillis();

		Font font = Minecraft.getInstance().font;
		int local = (int) Math.round(pointX) - (this.boundsX() + TEXT_INSET);
		int textWidth = Math.max(0, this.boundsWidth() - TEXT_INSET * 2 - CARET_MARGIN);
		int offset = GuiInput.scrollOffset(font, this.buffer.text(), this.buffer.caret(), textWidth);
		int target = GuiInput.indexAt(font, this.buffer.text(), local + offset);

		this.buffer = this.buffer.caretTo(target, Screen.hasShiftDown());
		return true;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (!this.isEnabled()) {
			return false;
		}

		boolean selecting = Screen.hasShiftDown();
		boolean control = Screen.hasControlDown();
		boolean edited = false;

		switch (keyCode) {
			case InputConstants.KEY_BACKSPACE -> {
				this.buffer = this.buffer.backspace();
				edited = true;
			}
			case InputConstants.KEY_DELETE -> {
				this.buffer = this.buffer.delete();
				edited = true;
			}
			case InputConstants.KEY_LEFT -> this.buffer = this.buffer.caretTo(this.buffer.caret() - 1, selecting);
			case InputConstants.KEY_RIGHT -> this.buffer = this.buffer.caretTo(this.buffer.caret() + 1, selecting);
			case InputConstants.KEY_HOME -> this.buffer = this.buffer.caretTo(0, selecting);
			case InputConstants.KEY_END -> this.buffer = this.buffer.caretTo(this.buffer.text().length(), selecting);
			case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
				this.blinkSince = Util.getMillis();
				if (this.onSubmit != null) {
					this.onSubmit.accept(this.buffer.text());
				}
				return true;
			}
			case InputConstants.KEY_A -> {
				if (control) {
					this.buffer = this.buffer.selectAll();
				}
			}
			case InputConstants.KEY_C -> {
				if (control && this.buffer.hasSelection()) {
					GuiInput.setClipboard(this.buffer.selectedText());
				}
			}
			case InputConstants.KEY_X -> {
				if (control && this.buffer.hasSelection()) {
					GuiInput.setClipboard(this.buffer.selectedText());
					this.buffer = this.buffer.deleteSelection();
					edited = true;
				}
			}
			case InputConstants.KEY_V -> {
				if (control) {
					this.buffer = this.buffer.insert(GuiInput.clipboard());
					edited = true;
				}
			}
			default -> {
				return false;
			}
		}

		this.blinkSince = Util.getMillis();

		if (edited) {
			this.notifyChanged();
		}
		return true;
	}

	@Override
	public boolean charTyped(char character, int modifiers) {
		if (!this.isEnabled() || !this.charFilter.accepts(character)) {
			return false;
		}

		TextBuffer next = this.buffer.insert(String.valueOf(character));
		this.blinkSince = Util.getMillis();

		if (next != this.buffer) {
			this.buffer = next;
			this.notifyChanged();
		}
		return true;
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		this.recordBounds(x, y, width, GuiInput.CONTROL_HEIGHT);

		Minecraft minecraft = Minecraft.getInstance();
		double guiScale = Math.max(1.0D, minecraft.getWindow().getGuiScale());
		boolean hovered = this.isHovered(minecraft.mouseHandler.xpos() / guiScale,
				minecraft.mouseHandler.ypos() / guiScale);

		int fill;
		if (!this.isEnabled()) {
			fill = GuiAnim.desaturate(this.plateColor, 0.55F);
		} else if (this.isFocused()) {
			fill = this.plateColorFocused;
		} else {
			fill = hovered ? this.plateColorHover : this.plateColor;
		}

		int border = this.isEnabled()
				? GuiInput.borderColor(this.isFocused(), hovered, this.error)
				: GuiPalette.FIELD_BORDER;

		GuiInput.plate(graphics, this.plateTexture, x, y, width, GuiInput.CONTROL_HEIGHT,
				fill, border, this.radius, alpha);

		if (this.borderTexture != null) {
			this.borderTexture.render(graphics, x, y, width, GuiInput.CONTROL_HEIGHT,
					GuiAnim.fade(border, alpha));
		}

		int textY = y + (GuiInput.CONTROL_HEIGHT - font.lineHeight) / 2 + 1;
		int origin = x + TEXT_INSET;
		int textWidth = Math.max(1, width - TEXT_INSET * 2 - CARET_MARGIN);

		if (this.buffer.isEmpty()) {
			GuiInput.scrollingText(graphics, font, this.placeholder.getString(), origin, textY,
					textWidth, 0, this.placeholderColor, alpha);
		} else {
			this.renderSelection(graphics, font, origin, textY, textWidth, alpha);
			GuiInput.scrollingText(graphics, font, this.buffer.text(), origin, textY, textWidth,
					this.buffer.caret(), this.textColor, alpha);
		}

		if (this.isFocused()) {
			this.renderCaret(graphics, font, origin, textY, textWidth, alpha);
		}
	}

	/**
	 * Paints the selection behind the value.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure with
	 * @param origin left edge of the text area
	 * @param textY top edge of the text line
	 * @param textWidth width of the text area
	 * @param alpha animation alpha
	 */
	private void renderSelection(GuiGraphics graphics, Font font, int origin, int textY, int textWidth,
								 float alpha) {
		if (!this.buffer.hasSelection()) {
			return;
		}

		int offset = GuiInput.scrollOffset(font, this.buffer.text(), this.buffer.caret(), textWidth);
		int from = GuiInput.textWidthTo(font, this.buffer.text(), this.buffer.selectionStart()) - offset;
		int to = GuiInput.textWidthTo(font, this.buffer.text(), this.buffer.selectionEnd()) - offset;

		int left = origin + Math.max(0, Math.min(from, textWidth));
		int right = origin + Math.max(0, Math.min(to, textWidth));

		if (right > left) {
			graphics.fill(left, textY - 1, right, textY + font.lineHeight - 1,
					GuiAnim.fade(GuiPalette.FIELD_SELECTION, alpha));
		}
	}

	/**
	 * Paints the blinking caret.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure with
	 * @param origin left edge of the text area
	 * @param textY top edge of the text line
	 * @param textWidth width of the text area
	 * @param alpha animation alpha
	 */
	private void renderCaret(GuiGraphics graphics, Font font, int origin, int textY, int textWidth, float alpha) {
		float visibility = GuiInput.caretVisibility(this.blinkSince);
		if (visibility <= 0.01F) {
			return;
		}

		int offset = GuiInput.scrollOffset(font, this.buffer.text(), this.buffer.caret(), textWidth);
		int caretX = origin + Math.max(0, Math.min(
				GuiInput.textWidthTo(font, this.buffer.text(), this.buffer.caret()) - offset, textWidth));

		GuiRender.roundedFill(graphics, caretX, textY - 1, CARET_WIDTH, font.lineHeight,
				0.5F, GuiAnim.fade(GuiPalette.ACCENT, alpha * visibility));
	}

	/**
	 * Notifies the listener after an edit.
	 */
	private void notifyChanged() {
		if (this.onChanged != null) {
			this.onChanged.accept(this.buffer.text());
		}
	}
}
