package com.github.thejrossdev.alaya_core.client.gui.input;

import net.minecraft.SharedConstants;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/**
 * The value and caret of a single-line text field.
 *
 * <p>The buffer is a value object: every edit returns a new instance instead of
 * mutating the current one. That keeps the widget free of half-applied states and makes
 * an edit easy to undo — the caller only has to remember the previous buffer.</p>
 *
 * <p>The caret is an index into the string in the range {@code [0, length]}. A selection
 * is stored as an anchor plus the caret, so a selection dragged backwards is a normal
 * state rather than a special case. Text is filtered as it is inserted, which is what
 * keeps a numeric field numeric.</p>
 *
 * @since 1.0
 */
public final class TextBuffer {
	/** The empty buffer. */
	public static final TextBuffer EMPTY = new TextBuffer("", 0, 0, Integer.MAX_VALUE, TextBuffer::acceptAll);

	private final String text;
	private final int caret;
	private final int anchor;
	private final int maxLength;
	private final CharFilter filter;

	private TextBuffer(@NotNull String text, int caret, int anchor, int maxLength,
					   @NotNull CharFilter filter) {
		this.text = text;
		this.maxLength = Math.max(0, maxLength);
		this.filter = filter;
		this.caret = Mth.clamp(caret, 0, this.text.length());
		this.anchor = Mth.clamp(anchor, 0, this.text.length());
	}

	/**
	 * Creates a buffer holding a value, with the caret at the end.
	 *
	 * @param text the initial value; an empty string creates an empty buffer
	 * @param maxLength maximum number of characters
	 * @return the buffer
	 */
	public static @NotNull TextBuffer of(@NotNull String text, int maxLength) {
		return of(text, maxLength, TextBuffer::acceptAll);
	}

	/**
	 * Creates a buffer holding a value, with the caret at the end and a character filter.
	 *
	 * @param text the initial value; an empty string creates an empty buffer
	 * @param maxLength maximum number of characters
	 * @param filter which characters may be inserted
	 * @return the buffer
	 */
	public static @NotNull TextBuffer of(@NotNull String text, int maxLength, @NotNull CharFilter filter) {
		String value = filter.apply(text, Integer.MAX_VALUE);
		int length = Math.min(value.length(), Math.max(0, maxLength));
		return new TextBuffer(value.substring(0, length), length, length, maxLength, filter);
	}

	/**
	 * Returns the current value.
	 *
	 * @return the text
	 */
	public @NotNull String text() {
		return this.text;
	}

	/**
	 * Returns the caret position.
	 *
	 * @return index in {@code [0, length]}
	 */
	public int caret() {
		return this.caret;
	}

	/**
	 * Returns the fixed end of the selection.
	 *
	 * @return index in {@code [0, length]}
	 */
	public int anchor() {
		return this.anchor;
	}

	/**
	 * Returns the lower bound of the selection.
	 *
	 * @return index of the first selected character
	 */
	public int selectionStart() {
		return Math.min(this.caret, this.anchor);
	}

	/**
	 * Returns the upper bound of the selection.
	 *
	 * @return index just past the last selected character
	 */
	public int selectionEnd() {
		return Math.max(this.caret, this.anchor);
	}

	/**
	 * Returns whether anything is selected.
	 *
	 * @return {@code true} when the two ends of the selection differ
	 */
	public boolean hasSelection() {
		return this.caret != this.anchor;
	}

	/**
	 * Returns the currently selected substring.
	 *
	 * @return the selected text, empty when there is no selection
	 */
	public @NotNull String selectedText() {
		return this.text.substring(this.selectionStart(), this.selectionEnd());
	}

	/**
	 * Returns whether the value is empty.
	 *
	 * @return {@code true} when nothing has been typed
	 */
	public boolean isEmpty() {
		return this.text.isEmpty();
	}

	/**
	 * Moves the caret, optionally extending the selection.
	 *
	 * @param newCaret destination index, clamped to the value
	 * @param selecting whether the anchor stays put
	 * @return the updated buffer
	 */
	public @NotNull TextBuffer caretTo(int newCaret, boolean selecting) {
		int target = Mth.clamp(newCaret, 0, this.text.length());
		return new TextBuffer(this.text, target, selecting ? this.anchor : target, this.maxLength, this.filter);
	}

	/**
	 * Selects the whole value.
	 *
	 * @return the updated buffer
	 */
	public @NotNull TextBuffer selectAll() {
		return new TextBuffer(this.text, this.text.length(), 0, this.maxLength, this.filter);
	}

	/**
	 * Inserts typed text at the caret, replacing the selection.
	 *
	 * @param inserted the characters to add
	 * @return the updated buffer
	 */
	public @NotNull TextBuffer insert(@NotNull String inserted) {
		String accepted = this.filter.apply(inserted, this.maxLength - (this.text.length() - this.selectedText().length()));
		if (accepted.isEmpty()) {
			return this;
		}

		int start = this.selectionStart();
		int end = this.selectionEnd();
		String result = this.text.substring(0, start) + accepted + this.text.substring(end);
		int caretAfter = start + accepted.length();

		if (result.length() > this.maxLength) {
			result = result.substring(0, this.maxLength);
			caretAfter = Math.min(caretAfter, this.maxLength);
		}

		return new TextBuffer(result, caretAfter, caretAfter, this.maxLength, this.filter);
	}

	/**
	 * Removes the selection, or the character before the caret when nothing is selected.
	 *
	 * @return the updated buffer
	 */
	public @NotNull TextBuffer backspace() {
		if (this.hasSelection()) {
			return this.deleteSelection();
		}

		if (this.caret <= 0) {
			return this;
		}

		String result = this.text.substring(0, this.caret - 1) + this.text.substring(this.caret);
		return new TextBuffer(result, this.caret - 1, this.caret - 1, this.maxLength, this.filter);
	}

	/**
	 * Removes the selection, or the character after the caret when nothing is selected.
	 *
	 * @return the updated buffer
	 */
	public @NotNull TextBuffer delete() {
		if (this.hasSelection()) {
			return this.deleteSelection();
		}

		if (this.caret >= this.text.length()) {
			return this;
		}

		String result = this.text.substring(0, this.caret) + this.text.substring(this.caret + 1);
		return new TextBuffer(result, this.caret, this.caret, this.maxLength, this.filter);
	}

	/**
	 * Removes the selected range and puts the caret where it began.
	 *
	 * @return the updated buffer
	 */
	public @NotNull TextBuffer deleteSelection() {
		int start = this.selectionStart();
		int end = this.selectionEnd();

		if (start == end) {
			return this;
		}

		return new TextBuffer(this.text.substring(0, start) + this.text.substring(end),
				start, start, this.maxLength, this.filter);
	}

	/**
	 * Replaces the whole value, putting the caret at the end.
	 *
	 * @param newText the new value
	 * @return the updated buffer
	 */
	public @NotNull TextBuffer withText(@NotNull String newText) {
		return of(newText, this.maxLength, this.filter);
	}

	/**
	 * Whether a character may be typed into a field.
	 */
	@FunctionalInterface
	public interface CharFilter {
		/**
		 * Tells whether one character is acceptable.
		 *
		 * @param character the character being typed
		 * @return {@code true} when the field accepts it
		 */
		boolean accepts(char character);

		/**
		 * Keeps only the acceptable characters of a string.
		 *
		 * @param input the candidate text
		 * @param limit maximum number of characters to keep
		 * @return the filtered text
		 */
		default @NotNull String apply(@NotNull String input, int limit) {
			int cap = Math.max(0, limit);
			StringBuilder builder = new StringBuilder(Math.min(input.length(), cap));

			for (int i = 0; i < input.length() && builder.length() < cap; i++) {
				char character = input.charAt(i);
				if (this.accepts(character)) {
					builder.append(character);
				}
			}

			return builder.toString();
		}
	}

	/**
	 * A filter that keeps everything Minecraft's chat may contain.
	 *
	 * @param character the character being typed
	 * @return {@code true} for printable, allowed characters
	 */
	public static boolean acceptAll(char character) {
		return SharedConstants.isAllowedChatCharacter(character);
	}

	/**
	 * A filter accepting digits only.
	 *
	 * @param character the character being typed
	 * @return {@code true} for {@code 0} to {@code 9}
	 */
	public static boolean acceptDigits(char character) {
		return character >= '0' && character <= '9';
	}

	/**
	 * A filter accepting an optional leading minus followed by digits.
	 *
	 * <p>Validated per character, so it cannot see the whole value; the field itself is
	 * still the place to reject a lone {@code -} when the value is read.</p>
	 *
	 * @param character the character being typed
	 * @return {@code true} for digits and the minus sign
	 */
	public static boolean acceptSignedDigits(char character) {
		return (character >= '0' && character <= '9') || character == '-';
	}
}
