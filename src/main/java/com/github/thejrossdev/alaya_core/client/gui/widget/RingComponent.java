package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Circular progress indicator with a centred caption.
 *
 * <p>Used where a single value deserves prominence, such as the level progress in the
 * reference layout. The arc eases towards its target, so a value change animates.</p>
 *
 * <p>The arc itself is drawn procedurally, because its shape is a curve; a texture
 * can be laid behind the ring to frame it.</p>
 *
 * @since 1.0
 */
public class RingComponent implements GuiComponent {
	private static final float SMOOTHING = 5.0F;

	private final GuiAnim.AnimatedFloat displayed = new GuiAnim.AnimatedFloat(0.0F, SMOOTHING);
	private final float radius;
	private final float thickness;
	@Nullable
	private Component caption;
	private int trackColor = GuiPalette.TRACK;
	private int fillColor = GuiPalette.ACCENT;
	@Nullable
	private GuiTexture background;

	/**
	 * Creates a ring.
	 *
	 * @param radius outer radius in GUI pixels
	 * @param thickness ring thickness in GUI pixels
	 */
	public RingComponent(float radius, float thickness) {
		this.radius = Math.max(1.0F, radius);
		this.thickness = Math.max(1.0F, thickness);
	}

	/**
	 * Sets the caption drawn in the middle, typically a percentage.
	 *
	 * @param caption the text, or {@code null} to clear it
	 * @return this component, for chaining
	 */
	public RingComponent caption(@Nullable Component caption) {
		this.caption = caption;
		return this;
	}

	/**
	 * Overrides the track and fill colours.
	 *
	 * @param trackColor unfilled colour
	 * @param fillColor filled colour
	 * @return this component, for chaining
	 */
	public RingComponent colors(int trackColor, int fillColor) {
		this.trackColor = trackColor;
		this.fillColor = fillColor;
		return this;
	}

	/**
	 * Paints a texture behind the ring, framing it.
	 *
	 * <p>The texture covers the square the ring is drawn in, so a nine-sliced texture
	 * keeps its corners whatever the radius is.</p>
	 *
	 * @param background the background texture, or {@code null} for none
	 * @return this component, for chaining
	 */
	public RingComponent background(@Nullable GuiTexture background) {
		this.background = background;
		return this;
	}

	/**
	 * Sets the target ratio.
	 *
	 * @param progress ratio in {@code [0, 1]}
	 */
	public void setProgress(float progress) {
		this.displayed.setTarget(net.minecraft.util.Mth.clamp(progress, 0.0F, 1.0F));
	}

	@Override
	public int preferredWidth(Font font) {
		return Math.round(this.radius * 2.0F);
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return Math.round(this.radius * 2.0F);
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		int centerX = x + width / 2;
		int centerY = y + Math.round(this.radius);
		int diameter = Math.round(this.radius * 2.0F);

		if (this.background != null) {
			this.background.render(graphics, x, y, diameter, diameter,
					GuiAnim.fade(GuiPalette.PANEL_TOP, alpha));
		}

		float shown = this.displayed.update();

		GuiRender.ring(graphics, centerX, centerY, this.radius, this.thickness, shown,
				GuiAnim.fade(this.trackColor, alpha), GuiAnim.fade(this.fillColor, alpha));

		if (this.caption != null) {
			GuiRender.text(graphics, font, this.caption,
					centerX - font.width(this.caption) / 2,
					centerY - font.lineHeight / 2 + 1,
					GuiAnim.fade(GuiPalette.TEXT_PRIMARY, alpha));
		}
	}
}
