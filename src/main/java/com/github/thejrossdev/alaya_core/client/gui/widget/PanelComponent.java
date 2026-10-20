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
 * Dark glass container: drop shadow, gradient body, outline, bevelled top edge and an
 * inner {@link StackLayout} of pieces.
 *
 * <p>This is the puzzle frame. Assemble one by handing it a stack, then draw it at any
 * origin; it reports the size it needs so a screen can centre it. Padding and corner
 * radius are adjustable, which is what lets the same frame serve a small popup and the
 * main status panel.</p>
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
public class PanelComponent {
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
	 * Returns the content stack, so callers can update values in place.
	 *
	 * @return the content stack
	 */
	public StackLayout content() {
		return this.content;
	}

	/**
	 * Width the panel needs for its content.
	 *
	 * @param font the font used for text metrics
	 * @param width the content width to assume
	 * @return total width including padding
	 */
	public int preferredWidth(Font font, int width) {
		return width + this.padding * 2;
	}

	/**
	 * Height the panel needs for its content.
	 *
	 * @param font the font used for text metrics
	 * @param contentWidth width available to the content
	 * @return total height including padding
	 */
	public int preferredHeight(Font font, int contentWidth) {
		return this.content.height(font, contentWidth) + this.padding * 2;
	}

	/**
	 * Paints the frame and its content.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param x panel left edge
	 * @param y panel top edge
	 * @param width panel width
	 * @param height panel height
	 * @param alpha animation alpha in {@code [0, 1]}
	 */
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, int height,
					   float alpha) {
		if (this.shadowLayers > 0) {
			GuiRender.shadow(graphics, x, y, width, height, this.radius, this.shadowLayers,
					this.shadowOpacity * alpha);
		}

		if (this.background != null) {
			this.background.render(graphics, x, y, width, height,
					GuiAnim.fade(GuiPalette.PANEL_TOP, alpha));
		} else {
			GuiRender.roundedGradient(graphics, x + 1, y + 1, width - 2, height - 2,
					Math.max(0.0F, this.radius - 1.0F),
					GuiAnim.fade(GuiPalette.PANEL_TOP, alpha),
					GuiAnim.fade(GuiPalette.PANEL_BOTTOM, alpha));
		}

		int outline = GuiAnim.fade(this.borderColor, alpha);
		if ((outline >>> 24) != 0) {
			GuiRender.roundedStroke(graphics, x, y, width, height, this.radius, 1.0F, outline);
		}

		GuiRender.topHighlight(graphics, x + 1, y + 1, width - 2,
				Math.max(0.0F, this.radius - 1.0F), GuiAnim.fade(GuiPalette.HIGHLIGHT, alpha));

		this.content.render(graphics, font, x + this.padding, y + this.padding,
				width - this.padding * 2, alpha);
	}

	/**
	 * Paints a recessed inner surface, used behind lists and stat blocks.
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width surface width
	 * @param height surface height
	 * @param alpha animation alpha in {@code [0, 1]}
	 */
	public static void renderSunken(GuiGraphics graphics, int x, int y, int width, int height,
									float alpha) {
		renderSunken(graphics, x, y, width, height, alpha, null);
	}

	/**
	 * Paints a recessed inner surface, optionally from a texture.
	 *
	 * <p>The texture replaces the sunken gradient, so a nine-sliced texture keeps the
	 * soft corners of the recess whatever the texture looks like.</p>
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width surface width
	 * @param height surface height
	 * @param alpha animation alpha in {@code [0, 1]}
	 * @param background texture painted as the recess, or {@code null} for the gradient
	 */
	public static void renderSunken(GuiGraphics graphics, int x, int y, int width, int height,
									float alpha, @Nullable GuiTexture background) {
		if (background == null) {
			GuiRender.roundedGradient(graphics, x, y, width, height, 7.0F,
					GuiAnim.fade(GuiPalette.PANEL_SUNKEN_TOP, alpha),
					GuiAnim.fade(GuiPalette.PANEL_SUNKEN_BOTTOM, alpha));
		} else {
			background.render(graphics, x, y, width, height,
					GuiAnim.fade(GuiPalette.PANEL_SUNKEN_TOP, alpha));
		}
	}
}
