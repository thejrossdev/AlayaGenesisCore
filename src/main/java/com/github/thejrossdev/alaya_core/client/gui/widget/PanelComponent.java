package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Container that frames a stack of components: drop shadow, body, outline, bevelled
 * top edge and the pieces inside.
 *
 * <p>This is the puzzle frame. Assemble one by handing it a stack, then draw it at any
 * origin; it reports the size it needs so a screen can centre it. Padding and corner
 * radius are adjustable, which is what lets the same frame serve a small popup and the
 * main status panel.</p>
 *
 * <p>The panel measures what it holds: the width of the widest piece and the summed
 * height of all of them. The measurement is taken when a piece is added and then
 * kept, so a screen can ask for the size of its panel every frame without paying for
 * the measurement again. With {@link #fitContent(boolean)} the panel shrinks to that
 * measurement instead of filling the width it is given.</p>
 *
 * <p>The body can be painted from a texture instead of the built-in gradient. The
 * outline is always drawn, so a textured body keeps the same silhouette as a flat
 * one.</p>
 *
 * <pre>{@code
 * PanelComponent panel = new PanelComponent(new StackLayout(6)
 *         .add(new HeaderComponent(title, icon))
 *         .add(new StatRowComponent(label, value, GuiPalette.ACCENT)))
 *         .padding(12)
 *         .radius(9.0F);
 *
 * panel.render(graphics, font, x, y, width, alpha);
 * }</pre>
 *
 * @since 1.0
 */
public class PanelComponent implements GuiComponent, InputTarget {
	/** Default inner padding in GUI pixels. */
	public static final int DEFAULT_PADDING = 12;

	private final StackLayout content;
	private int padding = DEFAULT_PADDING;
	private float radius = 9.0F;
	private int shadowLayers = 5;
	private float shadowOpacity = 0.55F;
	@Nullable
	private GuiTexture background;
	private int borderColor = GuiPalette.PANEL_BORDER;
	private boolean fitContent;
	private boolean sunken;

	@Nullable
	private Font measuredFont;
	private int measuredContentWidth = -1;
	private int measuredContentHeight = -1;

	/**
	 * Creates a panel around a content stack.
	 *
	 * @param content the pieces to lay out inside the panel
	 */
	public PanelComponent(@NotNull StackLayout content) {
		this.content = content;
	}

	/**
	 * Sets the inner padding.
	 *
	 * @param padding padding in GUI pixels
	 * @return this panel, for chaining
	 */
	public PanelComponent padding(int padding) {
		this.padding = Math.max(0, padding);
		return this;
	}

	/**
	 * Sets the corner radius.
	 *
	 * @param radius outer radius in GUI pixels
	 * @return this panel, for chaining
	 */
	public PanelComponent radius(float radius) {
		this.radius = Math.max(0.0F, radius);
		return this;
	}

	/**
	 * Configures the drop shadow.
	 *
	 * @param layers number of stacked shadow layers, zero to disable
	 * @param opacity overall shadow strength in {@code [0, 1]}
	 * @return this panel, for chaining
	 */
	public PanelComponent shadow(int layers, float opacity) {
		this.shadowLayers = Math.max(0, layers);
		this.shadowOpacity = opacity;
		return this;
	}

	/**
	 * Paints the panel body from a texture instead of the built-in gradient.
	 *
	 * <p>The texture covers the whole frame and is tinted with the panel colour, so a
	 * greyscale asset can be reused for any palette. A nine-sliced texture keeps its
	 * corners at any size. The outline is still drawn on top of it.</p>
	 *
	 * @param background the body texture, or {@code null} for the gradient
	 * @return this panel, for chaining
	 */
	public PanelComponent background(@Nullable GuiTexture background) {
		this.background = background;
		return this;
	}

	/**
	 * Sets the colour of the one-pixel outline.
	 *
	 * @param color outline colour; a fully transparent colour hides the outline
	 * @return this panel, for chaining
	 */
	public PanelComponent border(int color) {
		this.borderColor = color;
		return this;
	}

	/**
	 * Turns the recessed look on or off.
	 *
	 * <p>A sunken panel is drawn as a recess in the surface it sits on: darker, without
	 * a shadow and with a softer outline. It is the right look for the surface a list
	 * or a block of statistics sits on.</p>
	 *
	 * @param sunken whether the panel is drawn as a recess
	 * @return this panel, for chaining
	 */
	public PanelComponent sunken(boolean sunken) {
		this.sunken = sunken;
		return this;
	}

	/**
	 * Makes the panel shrink to its content instead of filling the width it is given.
	 *
	 * <p>With the flag on, the panel is as wide as the widest piece it holds and as
	 * tall as all of them together; with it off, the panel takes the width it is given
	 * and only the height follows the content.</p>
	 *
	 * @param fitContent whether the panel fits its content
	 * @return this panel, for chaining
	 */
	public PanelComponent fitContent(boolean fitContent) {
		this.fitContent = fitContent;
		return this;
	}

	/**
	 * Appends a component to the panel and measures the panel again.
	 *
	 * @param component the piece to add
	 * @return this panel, for chaining
	 */
	public PanelComponent add(@NotNull GuiComponent component) {
		this.content.add(component);
		this.measuredContentWidth = -1;
		this.measuredContentHeight = -1;
		return this;
	}

	/**
	 * Returns the content stack, so callers can update values in place.
	 *
	 * @return the content stack
	 */
	public StackLayout content() {
		return this.content;
	}

	/**
	 * Returns the measured width of the pieces inside the panel.
	 *
	 * @param font the font used for text metrics
	 * @return the width the content needs, in GUI pixels
	 */
	public int contentWidth(Font font) {
		this.measure(font);
		return this.measuredContentWidth;
	}

	/**
	 * Returns the measured height of the pieces inside the panel.
	 *
	 * @param font the font used for text metrics
	 * @return the height the content needs, in GUI pixels
	 */
	public int contentHeight(Font font) {
		this.measure(font);
		return this.measuredContentHeight;
	}

	/**
	 * Forgets the cached measurement of the content.
	 *
	 * <p>A view can add or remove pieces through {@link #content()} without going through
	 * {@link #add(GuiComponent)}, so it has to say when the size may have changed; without
	 * that the panel would keep reporting the size of its old content.</p>
	 */
	public void invalidate() {
		this.measuredContentWidth = -1;
		this.measuredContentHeight = -1;
		this.content.invalidate();
	}

	@Override
	public int preferredWidth(Font font) {
		if (!this.fitContent) {
			return 0;
		}

		return this.contentWidth(font) + this.padding * 2;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		int contentWidth = this.fitContent
				? this.contentWidth(font)
				: Math.max(0, width - this.padding * 2);

		return this.content.height(font, contentWidth) + this.padding * 2;
	}

	/**
	 * Takes the measurement of the content and stores it.
	 *
	 * @param font the font used for text metrics
	 */
	private void measure(Font font) {
		if (this.measuredFont == font && this.measuredContentWidth >= 0) {
			return;
		}

		this.measuredFont = font;
		this.measuredContentWidth = this.content.width(font);
		this.measuredContentHeight = this.content.height(font, this.measuredContentWidth);
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		int panelWidth = this.fitContent ? Math.min(width, this.preferredWidth(font)) : width;
		int height = this.preferredHeight(font, panelWidth);

		// Remembered for the overlay pass, which happens after this paint and needs to know
		// where the surface ends so a popup can be kept inside it.
		this.paintedY = y;
		this.paintedHeight = height;

		if (this.sunken) {
			if (this.background != null) {
				this.background.render(graphics, x, y, panelWidth, height,
						GuiAnim.fade(GuiPalette.PANEL_SUNKEN_TOP, alpha));
			} else {
				GuiRender.roundedPanelGradient(graphics, x, y, panelWidth, height, 7.0F,
						GuiAnim.fade(GuiPalette.PANEL_SUNKEN_TOP, alpha),
						GuiAnim.fade(GuiPalette.PANEL_SUNKEN_BOTTOM, alpha),
						GuiAnim.fade(GuiPalette.DIVIDER, alpha));
			}
		} else {
			if (this.shadowLayers > 0) {
				GuiRender.shadow(graphics, x, y, panelWidth, height, this.radius, this.shadowLayers,
						this.shadowOpacity * alpha);
			}

			if (this.background != null) {
				this.background.render(graphics, x, y, panelWidth, height,
						GuiAnim.fade(GuiPalette.PANEL_TOP, alpha));
			} else {
				GuiRender.roundedGradient(graphics, x + 1, y + 1, panelWidth - 2, height - 2,
						Math.max(0.0F, this.radius - 1.0F),
						GuiAnim.fade(GuiPalette.PANEL_TOP, alpha),
						GuiAnim.fade(GuiPalette.PANEL_BOTTOM, alpha));
			}

			int outline = GuiAnim.fade(this.borderColor, alpha);
			if ((outline >>> 24) != 0) {
				GuiRender.roundedStroke(graphics, x, y, panelWidth, height, this.radius, 1.0F,
						outline);
			}

			GuiRender.topHighlight(graphics, x + 1, y + 1, panelWidth - 2,
					Math.max(0.0F, this.radius - 1.0F), GuiAnim.fade(GuiPalette.HIGHLIGHT, alpha));
		}

		this.content.render(graphics, font, x + this.padding, y + this.padding,
				Math.max(0, panelWidth - this.padding * 2), alpha);
	}

	/**
	 * Paints the overlays of the controls inside the panel, such as an open dropdown.
	 *
	 * <p>Delegates to the content stack, which knows where each control ended up. A screen
	 * calls this after it has painted every panel, so a popup is never covered by a sibling.</p>
	 *
	 * <p>The overlay pass is also when the panel tells its controls where the surface ends.
	 * The bounds of the last paint are used, which keeps the range in sync with what the
	 * player is looking at even while the open animation of the frame is still running.</p>
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param alpha animation alpha
	 */
	@Override
	public void renderOverlay(GuiGraphics graphics, Font font, float alpha) {
		this.content.overlayBounds(this.paintedY + OVERLAY_MARGIN, this.paintedY + this.paintedHeight - OVERLAY_MARGIN);
		this.content.renderOverlays(graphics, font, alpha);
	}

	/**
	 * Vertical clearance kept between an overlay and the edge of the panel.
	 *
	 * <p>Without it a popup opening above its field would touch the outline of the panel
	 * exactly, which reads as a rendering slip rather than as a margin.</p>
	 */
	private static final int OVERLAY_MARGIN = 1;

	/** Top edge of the last paint, for overlay placement. */
	private int paintedY;
	/** Height of the last paint, for overlay placement. */
	private int paintedHeight;

	/**
	 * Routes a click to the controls inside the panel.
	 *
	 * @param pointX click X
	 * @param pointY click Y
	 * @param button the mouse button
	 * @return {@code true} when a control consumed the click
	 */
	@Override
	public boolean mouseClicked(double pointX, double pointY, int button) {
		return this.content.mouseClicked(pointX, pointY, button);
	}

	/**
	 * Routes a key press to the focused control inside the panel.
	 *
	 * @param keyCode the key code
	 * @param scanCode the scan code
	 * @param modifiers the modifier flags
	 * @return {@code true} when a control consumed the key
	 */
	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return this.content.keyPressed(keyCode, scanCode, modifiers);
	}

	/**
	 * Routes a typed character to the focused control inside the panel.
	 *
	 * @param character the typed character
	 * @param modifiers the modifier flags
	 * @return {@code true} when a control consumed the character
	 */
	@Override
	public boolean charTyped(char character, int modifiers) {
		return this.content.charTyped(character, modifiers);
	}

	/**
	 * Routes a scroll to an open overlay inside the panel.
	 *
	 * @param scrollY the scroll amount
	 * @return {@code true} when a control consumed the scroll
	 */
	@Override
	public boolean mouseScrolled(double scrollY) {
		return this.content.mouseScrolled(scrollY);
	}

	/**
	 * Returns whether any control inside the panel has an open overlay.
	 *
	 * @return {@code true} when a dropdown is open
	 */
	@Override
	public boolean hasOpenOverlay() {
		return this.content.hasOpenOverlay();
	}

	@Override
	public boolean isFocused() {
		return this.content.focusedTarget() != null;
	}

	@Override
	public void setFocused(boolean focused) {
		if (!focused) {
			InputTarget target = this.content.focusedTarget();
			if (target != null) {
				target.setFocused(false);
			}
		}
	}

	@Override
	public void closeOverlay() {
		this.content.closeOverlays();
	}
}
