package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

/**
 * Dark glass container: drop shadow, gradient body, outline, bevelled top edge and an
 * inner {@link StackLayout} of pieces.
 *
 * <p>This is the puzzle frame. Assemble one by handing it a stack, then draw it at any
 * origin; it reports the size it needs so a screen can centre it. Padding and corner
 * radius are adjustable, which is what lets the same frame serve a small popup and the
 * main status panel.</p>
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

		GuiRender.roundedPanelGradient(graphics, x, y, width, height, this.radius,
				GuiAnim.fade(GuiPalette.PANEL_TOP, alpha),
				GuiAnim.fade(GuiPalette.PANEL_BOTTOM, alpha),
				GuiAnim.fade(GuiPalette.PANEL_BORDER, alpha));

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
		GuiRender.roundedPanelGradient(graphics, x, y, width, height, 7.0F,
				GuiAnim.fade(GuiPalette.PANEL_SUNKEN_TOP, alpha),
				GuiAnim.fade(GuiPalette.PANEL_SUNKEN_BOTTOM, alpha),
				GuiAnim.fade(GuiPalette.DIVIDER, alpha));
	}
}
