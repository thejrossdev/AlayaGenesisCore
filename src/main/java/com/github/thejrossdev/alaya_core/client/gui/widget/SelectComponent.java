package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.GuiTextures;
import com.github.thejrossdev.alaya_core.client.gui.input.GuiInput;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A dropdown: one visible value and a list that opens underneath it.
 *
 * <p>The closed state is a field showing the chosen caption and a chevron. Clicking it
 * opens a popup listing every option; a click on an option chooses it, and the keyboard
 * works too — {@code Up} and {@code Down} move the highlight, {@code Enter} commits it and
 * {@code Escape} closes the popup without changing anything.</p>
 *
 * <p>The popup is painted in {@link #renderOverlay}, not in the component's own slot. A
 * dropdown opened near the bottom of a stack would otherwise be clipped by its neighbours,
 * because a stack paints top to bottom. The container is expected to call the overlay pass
 * after every control and to let an open overlay take clicks first.</p>
 *
 * <p>Textures are optional and cover the field plate, the popup body and the highlight of a
 * hovered row, so a themed dropdown can replace any of them without touching the others.</p>
 *
 * @param <T> the type of the options
 *
 * @since 1.0
 */
public class SelectComponent<T> extends InteractiveComponent {
	/** Maximum number of rows the popup shows before it scrolls. */
	public static final int MAX_VISIBLE_ROWS = 6;
	/** Gap between the closed field and its popup. */
	private static final int POPUP_GAP = 2;
	/** Inner padding of the popup. */
	private static final int POPUP_PADDING = 2;
	/** Width of the chevron gutter on the right of the field. */
	private static final int CHEVRON_GUTTER = 16;
	/** Width of the scrollbar inside a scrolling popup. */
	private static final int SCROLLBAR_WIDTH = 2;

	private final List<T> options = new ArrayList<>();
	private final Function<T, Component> caption;
	private int selectedIndex = -1;
	private int highlightedIndex = -1;
	private int scrollOffset;
	private int rowHeight = 12;
	private boolean open;
	private long openedAt;
	private Component placeholder = Component.empty();
	@Nullable
	private Consumer<T> onChange;

	@Nullable
	private GuiTexture fieldTexture = GuiTextures.inputField();
	@Nullable
	private GuiTexture popupTexture = GuiTextures.popup();
	@Nullable
	private GuiTexture rowTexture = GuiTextures.optionHover();
	@Nullable
	private GuiTexture chevronTexture = GuiTextures.chevronDown();

	private int fieldColor = GuiPalette.FIELD_BG;
	private int fieldColorHover = GuiPalette.FIELD_BG_HOVER;
	private int popupColor = GuiPalette.POPUP_BG;
	private int popupBorderColor = GuiPalette.POPUP_BORDER;
	private int rowHoverColor = GuiPalette.OPTION_HOVER;
	private int rowSelectedColor = GuiPalette.OPTION_SELECTED;
	private int textColor = GuiPalette.TEXT_PRIMARY;
	private int mutedTextColor = GuiPalette.TEXT_MUTED;
	private int chevronColor = GuiPalette.TEXT_SECONDARY;
	private float radius = 5.0F;
	private final GuiAnim.AnimatedFloat reveal = new GuiAnim.AnimatedFloat(0.0F, 16.0F);

	/** Top edge the popup must not cross, pushed down by the container. */
	private int overlayTopY = Integer.MIN_VALUE;
	/** Bottom edge the popup must not cross, pushed down by the container. */
	private int overlayBottomY = Integer.MAX_VALUE;

	/**
	 * Creates an empty dropdown.
	 *
	 * @param caption turns an option into the text shown in the field and the list
	 */
	public SelectComponent(@NotNull Function<T, Component> caption) {
		this.caption = caption;
	}

	/**
	 * Replaces the options and keeps the selection when it still exists.
	 *
	 * @param values the options, in display order
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> options(@NotNull List<? extends T> values) {
		T previous = this.selectedValue();
		this.options.clear();
		this.options.addAll(values);

		if (previous != null) {
			int index = this.options.indexOf(previous);
			this.selectedIndex = index >= 0 ? index : -1;
		}

		if (this.selectedIndex >= this.options.size()) {
			this.selectedIndex = this.options.size() - 1;
		}

		this.highlightedIndex = this.selectedIndex;
		this.scrollOffset = this.clampScroll(this.scrollOffset);
		return this;
	}

	/**
	 * Selects an option without notifying the listener.
	 *
	 * @param index the option index, {@code -1} to clear the selection
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> selectedIndex(int index) {
		this.selectedIndex = index >= 0 && index < this.options.size() ? index : -1;
		this.highlightedIndex = this.selectedIndex;
		return this;
	}

	/**
	 * Returns the selected option.
	 *
	 * @return the option, or {@code null} when nothing is selected
	 */
	public @Nullable T selectedValue() {
		return this.selectedIndex >= 0 && this.selectedIndex < this.options.size()
				? this.options.get(this.selectedIndex) : null;
	}

	/**
	 * Returns the index of the selected option.
	 *
	 * @return the index, or {@code -1}
	 */
	public int selectedIndex() {
		return this.selectedIndex;
	}

	/**
	 * Sets the text drawn when nothing is selected.
	 *
	 * @param placeholder the hint, or {@code null} to clear it
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> placeholder(@Nullable Component placeholder) {
		this.placeholder = placeholder == null ? Component.empty() : placeholder;
		return this;
	}

	/**
	 * Sets the callback fired when the selection changes.
	 *
	 * @param onChange the callback, or {@code null}
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> onChange(@Nullable Consumer<T> onChange) {
		this.onChange = onChange;
		return this;
	}

	/**
	 * Sets the height of one option row in the popup.
	 *
	 * @param height row height in GUI pixels
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> rowHeight(int height) {
		this.rowHeight = Math.max(10, height);
		return this;
	}

	/**
	 * Paints the closed field from a texture.
	 *
	 * @param texture the texture, or {@code null} for a flat shape
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> fieldTexture(@Nullable GuiTexture texture) {
		this.fieldTexture = texture;
		return this;
	}

	/**
	 * Paints the popup body from a texture.
	 *
	 * @param texture the texture, or {@code null} for a flat shape
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> popupTexture(@Nullable GuiTexture texture) {
		this.popupTexture = texture;
		return this;
	}

	/**
	 * Paints the highlight of a hovered row from a texture.
	 *
	 * @param texture the texture, or {@code null} for a flat shape
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> rowTexture(@Nullable GuiTexture texture) {
		this.rowTexture = texture;
		return this;
	}

	/**
	 * Paints the chevron of the field from a texture.
	 *
	 * @param texture the texture, or {@code null} for a drawn triangle
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> chevronTexture(@Nullable GuiTexture texture) {
		this.chevronTexture = texture;
		return this;
	}

	/**
	 * Overrides the colours of the closed field.
	 *
	 * @param rest colour at rest
	 * @param hover colour while hovered
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> fieldColors(int rest, int hover) {
		this.fieldColor = rest;
		this.fieldColorHover = hover;
		return this;
	}

	/**
	 * Overrides the colours of the popup.
	 *
	 * @param fill popup fill colour
	 * @param border popup outline colour
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> popupColors(int fill, int border) {
		this.popupColor = fill;
		this.popupBorderColor = border;
		return this;
	}

	/**
	 * Overrides the row colours inside the popup.
	 *
	 * @param hover background of the row under the pointer
	 * @param selected background of the chosen row
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> rowColors(int hover, int selected) {
		this.rowHoverColor = hover;
		this.rowSelectedColor = selected;
		return this;
	}

	/**
	 * Overrides the text colours.
	 *
	 * @param text colour of a value
	 * @param muted colour of the placeholder and of unselected rows
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> textColors(int text, int muted) {
		this.textColor = text;
		this.mutedTextColor = muted;
		return this;
	}

	/**
	 * Sets the corner radius used when a plate has no texture.
	 *
	 * @param radius corner radius in GUI pixels
	 * @return this dropdown, for chaining
	 */
	public @NotNull SelectComponent<T> radius(float radius) {
		this.radius = Math.max(0.0F, radius);
		return this;
	}

	/**
	 * Returns whether the popup is open.
	 *
	 * @return {@code true} when the options are listed
	 */
	public boolean isOpen() {
		return this.open;
	}

	/**
	 * Opens the popup, highlighting the current selection.
	 */
	public void open() {
		if (this.open || this.options.isEmpty() || !this.isEnabled()) {
			return;
		}

		this.open = true;
		this.openedAt = net.minecraft.Util.getMillis();
		this.highlightedIndex = this.selectedIndex >= 0 ? this.selectedIndex : 0;
		this.scrollOffset = this.scrollTo(this.scrollOffset, this.highlightedIndex);
		this.reveal.snapTo(0.0F);
		this.reveal.setTarget(1.0F);
	}

	/**
	 * Closes the list, keeping the current selection.
	 *
	 * <p>{@inheritDoc}</p>
	 */
	@Override
	public void closeOverlay() {
		this.open = false;
		this.reveal.setTarget(0.0F);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @return {@code true} when the options are listed
	 */
	@Override
	public boolean hasOpenOverlay() {
		return this.open;
	}

	@Override
	public int preferredWidth(Font font) {
		int widest = font.width(this.placeholder);
		for (T option : this.options) {
			widest = Math.max(widest, font.width(this.caption.apply(option)));
		}
		return widest + CHEVRON_GUTTER + GuiInput.CONTENT_PADDING * 2;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return GuiInput.CONTROL_HEIGHT;
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>The open list hangs below the field, so the field alone is not the whole surface the
	 * player can click on. Treating the list as part of the control is what makes an option
	 * selectable and stops the click from reaching whatever sits underneath.</p>
	 */
	@Override
	protected boolean containsPointer(double pointX, double pointY) {
		if (this.isHovered(pointX, pointY)) {
			return true;
		}

		// An open list belongs to the field that opened it, even though it hangs below it.
		return this.open && this.isInsidePopup(pointX, pointY);
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>A click on a row chooses that option; a click on the field itself toggles the list;
	 * a click inside the open list but outside its rows is swallowed so the list does not
	 * close by accident while the player is aiming at it.</p>
	 */
	@Override
	protected boolean onClick(double pointX, double pointY, int button) {
		if (this.open) {
			int row = this.rowAtPointer(pointY);

			if (row >= 0) {
				this.commit(row);
				return true;
			}

			// A click inside the field itself toggles the list closed.
			if (this.isHovered(pointX, pointY)) {
				this.closeOverlay();
			}
			return true;
		}

		this.open();
		return true;
	}

	/**
	 * Receives the vertical range the popup must stay inside.
	 *
	 * <p>{@inheritDoc}</p>
	 */
	@Override
	public void overlayBounds(int topY, int bottomY) {
		this.overlayTopY = topY;
		this.overlayBottomY = bottomY;
	}

	/**
	 * Returns whether the list opens above the field instead of below it.
	 *
	 * <p>The list opens below the field whenever it fits between the field and the bottom edge
	 * of the surface. It opens above when it does not fit below but does fit above, which is
	 * the behaviour of every dropdown that lives near the bottom of a form. When neither side
	 * fits, the list stays below and the surface clips it, because a dropdown that opens
	 * outside its panel is worse than a clipped one.</p>
	 *
	 * @return {@code true} when the list opens above the field
	 */
	private boolean opensAbove() {
		int below = this.overlayBottomY - (this.boundsY() + GuiInput.CONTROL_HEIGHT + POPUP_GAP);
		if (below >= this.popupHeight()) {
			return false;
		}

		int above = this.boundsY() - POPUP_GAP - this.overlayTopY;
		return above >= this.popupHeight();
	}

	/**
	 * Returns the top edge of the open list.
	 *
	 * @return the top edge in GUI pixels
	 */
	private int popupTopY() {
		return this.opensAbove()
				? this.boundsY() - POPUP_GAP - this.popupHeight()
				: this.boundsY() + GuiInput.CONTROL_HEIGHT + POPUP_GAP;
	}

	/**
	 * Returns whether a point falls inside the open list.
	 *
	 * @param pointX point X
	 * @param pointY point Y
	 * @return {@code true} when the point is inside the popup
	 */
	private boolean isInsidePopup(double pointX, double pointY) {
		if (this.boundsWidth() <= 0) {
			return false;
		}

		int popupY = this.popupTopY();
		return pointX >= this.boundsX() && pointX < this.boundsX() + this.boundsWidth()
				&& pointY >= popupY && pointY < popupY + this.popupHeight();
	}

	/**
	 * Finds the option index under the pointer inside the open list.
	 *
	 * @param pointY pointer Y
	 * @return the option index, or {@code -1} outside the rows
	 */
	private int rowAtPointer(double pointY) {
		int popupY = this.popupTopY() + POPUP_PADDING;
		int row = GuiInput.rowAt(popupY, this.effectiveRowHeight(), this.visibleRows(), pointY);

		if (row < 0) {
			return -1;
		}

		int index = this.scrollOffset + row;
		return index < this.options.size() ? index : -1;
	}

	/**
	 * Returns the height the open list occupies.
	 *
	 * @return height in GUI pixels
	 */
	private int popupHeight() {
		return this.visibleRows() * this.effectiveRowHeight() + POPUP_PADDING * 2;
	}

	/**
	 * Returns how many option rows fit in the visible window.
	 *
	 * @return the row count
	 */
	private int visibleRows() {
		return Math.min(MAX_VISIBLE_ROWS, this.options.size());
	}

	/**
	 * Returns the row height actually used, which never drops below the text line height.
	 *
	 * @return height in GUI pixels
	 */
	private int effectiveRowHeight() {
		return Math.max(this.rowHeight, net.minecraft.client.Minecraft.getInstance().font.lineHeight + 2);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (!this.isEnabled()) {
			return false;
		}

		if (!this.open) {
			if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER
					|| keyCode == InputConstants.KEY_DOWN || keyCode == InputConstants.KEY_UP) {
				this.open();
				return true;
			}
			return false;
		}

		switch (keyCode) {
			case InputConstants.KEY_ESCAPE -> {
				this.closeOverlay();
				return true;
			}
			case InputConstants.KEY_UP -> {
				this.highlight(this.highlightedIndex - 1);
				return true;
			}
			case InputConstants.KEY_DOWN -> {
				this.highlight(this.highlightedIndex + 1);
				return true;
			}
			case InputConstants.KEY_PAGEUP -> {
				this.highlight(this.highlightedIndex - MAX_VISIBLE_ROWS);
				return true;
			}
			case InputConstants.KEY_PAGEDOWN -> {
				this.highlight(this.highlightedIndex + MAX_VISIBLE_ROWS);
				return true;
			}
			case InputConstants.KEY_HOME -> {
				this.highlight(0);
				return true;
			}
			case InputConstants.KEY_END -> {
				this.highlight(this.options.size() - 1);
				return true;
			}
			case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
				this.commit(this.highlightedIndex);
				return true;
			}
			default -> {
				return false;
			}
		}
	}

	@Override
	public boolean mouseScrolled(double scrollY) {
		if (!this.open || this.options.size() <= MAX_VISIBLE_ROWS) {
			return false;
		}

		int next = this.scrollOffset - (int) Math.signum(scrollY) * 2;
		this.scrollOffset = this.clampScroll(next);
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
			fill = GuiAnim.desaturate(this.fieldColor, 0.55F);
		} else if (this.open || this.isFocused()) {
			fill = GuiAnim.lerpColor(this.fieldColor, this.fieldColorHover, 1.0F);
		} else {
			fill = hovered ? this.fieldColorHover : this.fieldColor;
		}

		int border = this.isEnabled()
				? GuiInput.borderColor(this.open || this.isFocused(), hovered, false)
				: GuiPalette.FIELD_BORDER;

		GuiInput.plate(graphics, this.fieldTexture, x, y, width, GuiInput.CONTROL_HEIGHT,
				fill, border, this.radius, alpha);

		Component shown = this.selectedValue() == null ? null : this.caption.apply(this.selectedValue());
		int textY = y + (GuiInput.CONTROL_HEIGHT - font.lineHeight) / 2 + 1;
		int textWidth = Math.max(1, width - CHEVRON_GUTTER - GuiInput.CONTENT_PADDING);

		if (shown == null) {
			GuiInput.scrollingText(graphics, font, this.placeholder.getString(), x + GuiInput.CONTENT_PADDING,
					textY, textWidth, 0, this.mutedTextColor, alpha);
		} else {
			GuiInput.scrollingText(graphics, font, shown.getString(), x + GuiInput.CONTENT_PADDING,
					textY, textWidth, shown.getString().length(), this.textColor, alpha);
		}

		this.renderChevron(graphics, x + width - CHEVRON_GUTTER, y, alpha);
	}

	@Override
	public void renderOverlay(GuiGraphics graphics, Font font, float alpha) {
		if (!this.open) {
			return;
		}

		float reveal = this.reveal.update();
		if (reveal <= 0.01F) {
			return;
		}

		int width = this.boundsWidth();
		int rowHeight = this.effectiveRowHeight();
		int visibleRows = this.visibleRows();
		int popupHeight = this.popupHeight();
		int popupX = this.boundsX();
		boolean above = this.opensAbove();
		int popupY = this.popupTopY();

		// The popup grows out of its field, so a click never lands on a list that is still
		// invisible. Growing downwards anchors the top edge; growing upwards anchors the
		// bottom edge, so the list unfolds from the field in both directions.
		int growth = Math.max(1, Math.round(popupHeight * GuiAnim.easeOutCubic(reveal)));
		if (above) {
			popupY += popupHeight - growth;
		}
		float overlayAlpha = alpha * Math.min(1.0F, reveal * 1.6F);

		if (this.popupTexture != null) {
			this.popupTexture.render(graphics, popupX, popupY, width, growth,
					GuiAnim.fade(this.popupColor, overlayAlpha));
		} else {
			GuiRender.roundedFill(graphics, popupX, popupY, width, growth, this.radius,
					GuiAnim.fade(this.popupColor, overlayAlpha));
		}

		graphics.enableScissor(popupX, popupY, popupX + width, popupY + growth);

		Minecraft minecraft = Minecraft.getInstance();
		double guiScale = Math.max(1.0D, minecraft.getWindow().getGuiScale());
		double pointerX = minecraft.mouseHandler.xpos() / guiScale;
		double pointerY = minecraft.mouseHandler.ypos() / guiScale;

		int rowY = popupY + POPUP_PADDING;

		for (int visible = 0; visible < visibleRows; visible++) {
			int index = this.scrollOffset + visible;
			if (index >= this.options.size()) {
				break;
			}

			this.renderRow(graphics, font, index, popupX, rowY, width, rowHeight,
					pointerX, pointerY, overlayAlpha);
			rowY += rowHeight;
		}

		graphics.disableScissor();

		if ((this.popupBorderColor >>> 24) != 0) {
			GuiRender.roundedStroke(graphics, popupX, popupY, width, growth, this.radius, 1.0F,
					GuiAnim.fade(this.popupBorderColor, overlayAlpha));
		}

		if (this.options.size() > MAX_VISIBLE_ROWS) {
			this.renderScrollbar(graphics, popupX + width - SCROLLBAR_WIDTH - 1, popupY,
					growth, overlayAlpha);
		}
	}

	/**
	 * Paints one option row and its hover or selection background.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param index index of the option
	 * @param x left edge of the popup
	 * @param y top edge of the row
	 * @param width width of the popup
	 * @param height height of the row
	 * @param pointerX pointer X
	 * @param pointerY pointer Y
	 * @param alpha animation alpha
	 */
	private void renderRow(GuiGraphics graphics, Font font, int index, int x, int y, int width, int height,
						   double pointerX, double pointerY, float alpha) {
		boolean hovered = pointerX >= x && pointerX < x + width && pointerY >= y && pointerY < y + height;
		boolean selected = index == this.selectedIndex;
		boolean highlighted = index == this.highlightedIndex;

		int background = 0;
		if (hovered || highlighted) {
			background = this.rowHoverColor;
		} else if (selected) {
			background = this.rowSelectedColor;
		}

		if ((background >>> 24) != 0) {
			if (this.rowTexture != null) {
				this.rowTexture.render(graphics, x + 1, y, width - 2, height,
						GuiAnim.fade(background, alpha));
			} else {
				GuiRender.roundedFill(graphics, x + 1, y, width - 2, height, 2.0F,
						GuiAnim.fade(background, alpha));
			}
		}

		Component text = this.caption.apply(this.options.get(index));
		String fitted = font.plainSubstrByWidth(text.getString(), Math.max(0, width - GuiInput.CONTENT_PADDING * 2 - 2));
		int color = selected ? GuiPalette.ACCENT : this.textColor;

		GuiRender.text(graphics, font, Component.literal(fitted), x + GuiInput.CONTENT_PADDING,
				y + (height - font.lineHeight) / 2 + 1, GuiAnim.fade(color, alpha));
	}

	/**
	 * Paints the scrollbar of a long list.
	 *
	 * @param graphics the draw context
	 * @param x left edge of the bar
	 * @param y top edge of the popup
	 * @param height height of the popup
	 * @param alpha animation alpha
	 */
	private void renderScrollbar(GuiGraphics graphics, int x, int y, int height, float alpha) {
		int trackHeight = height - POPUP_PADDING * 2;
		if (trackHeight <= 0) {
			return;
		}

		graphics.fill(x, y + POPUP_PADDING, x + SCROLLBAR_WIDTH, y + POPUP_PADDING + trackHeight,
				GuiAnim.fade(GuiPalette.SCROLL_TRACK, alpha));

		float ratio = MAX_VISIBLE_ROWS / (float) this.options.size();
		int handleHeight = Math.max(8, Math.round(trackHeight * ratio));
		int maxScroll = Math.max(1, this.options.size() - MAX_VISIBLE_ROWS);
		int handleY = y + POPUP_PADDING + Math.round((trackHeight - handleHeight)
				* (this.scrollOffset / (float) maxScroll));

		graphics.fill(x, handleY, x + SCROLLBAR_WIDTH, handleY + handleHeight,
				GuiAnim.fade(GuiPalette.SCROLL_HANDLE, alpha));
	}

	/**
	 * Paints the chevron of the closed field.
	 *
	 * @param graphics the draw context
	 * @param x left edge of the chevron gutter
	 * @param y top edge of the field
	 * @param alpha animation alpha
	 */
	private void renderChevron(GuiGraphics graphics, int x, int y, float alpha) {
		int color = GuiAnim.fade(this.isEnabled() ? this.chevronColor
				: GuiAnim.desaturate(this.chevronColor, 0.7F), alpha);
		int centreX = x + CHEVRON_GUTTER / 2;
		int centreY = y + GuiInput.CONTROL_HEIGHT / 2;

		if (this.chevronTexture != null) {
			int side = GuiTextures.CHEVRON_SIZE;
			this.chevronTexture.render(graphics, centreX - side / 2, centreY - side / 2, side, side, color);
			return;
		}

		for (int row = 0; row < 3; row++) {
			int halfWidth = 3 - row;
			graphics.fill(centreX - halfWidth, centreY - 1 + row, centreX + halfWidth, centreY + row, color);
		}
	}

	/**
	 * Moves the highlight and keeps it inside the visible window.
	 *
	 * @param index the requested index
	 */
	private void highlight(int index) {
		if (this.options.isEmpty()) {
			return;
		}

		this.highlightedIndex = Mth.clamp(index, 0, this.options.size() - 1);
		this.scrollOffset = this.scrollTo(this.scrollOffset, this.highlightedIndex);
	}

	/**
	 * Chooses an option and notifies the listener.
	 *
	 * @param index the option index
	 */
	private void commit(int index) {
		if (index < 0 || index >= this.options.size()) {
			this.closeOverlay();
			return;
		}

		this.closeOverlay();

		if (index == this.selectedIndex) {
			return;
		}

		this.selectedIndex = index;
		if (this.onChange != null) {
			this.onChange.accept(this.options.get(index));
		}
	}

	/**
	 * Scrolls a window so an index becomes visible.
	 *
	 * @param current the current scroll offset
	 * @param index the index that must be visible
	 * @return the adjusted offset
	 */
	private int scrollTo(int current, int index) {
		int offset = current;

		if (index < offset) {
			offset = index;
		} else if (index >= offset + MAX_VISIBLE_ROWS) {
			offset = index - MAX_VISIBLE_ROWS + 1;
		}

		return this.clampScroll(offset);
	}

	/**
	 * Keeps a scroll offset inside the range of the list.
	 *
	 * @param offset the requested offset
	 * @return the clamped offset
	 */
	private int clampScroll(int offset) {
		int max = Math.max(0, this.options.size() - MAX_VISIBLE_ROWS);
		return Mth.clamp(offset, 0, max);
	}
}
