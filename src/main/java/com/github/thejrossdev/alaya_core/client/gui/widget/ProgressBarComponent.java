package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Standalone progress bar that animates towards its value.
 *
 * <p>The bar keeps its own eased value, so changing {@link #setProgress(float)} makes
 * the fill glide instead of jumping — useful both for a level-up and for a bar that is
 * fed by a live value each frame. The animation is frame-rate independent.</p>
 *
 * <p>Use it directly for a bare bar, or wrap it in {@link ProgressRowComponent} when a
 * label and a percentage are wanted above it.</p>
 *
 * <p>Track and fill can be painted from textures instead of flat colours. A textured
 * fill replaces the rounded end caps, so a texture that should keep them has to carry
 * its own shape in its alpha channel.</p>
 *
 * @since 1.0
 */
public class ProgressBarComponent implements GuiComponent {
	/** Default bar height in GUI pixels. */
	public static final int DEFAULT_HEIGHT = 6;

	private static final float SMOOTHING = 6.0F;

	private final GuiAnim.AnimatedFloat displayed = new GuiAnim.AnimatedFloat(0.0F, SMOOTHING);
	private final int height;
	private int trackColor = GuiPalette.TRACK;
	private int fillColor = GuiPalette.ACCENT;
	@Nullable
	private GuiTexture trackTexture;
	@Nullable
	private GuiTexture fillTexture;

	/**
	 * Creates a bar with the default height.
	 */
	public ProgressBarComponent() {
		this(DEFAULT_HEIGHT);
	}

	/**
	 * Creates a bar with an explicit height.
	 *
	 * @param height bar height in GUI pixels
	 */
	public ProgressBarComponent(int height) {
		this.height = Math.max(2, height);
	}

	/**
	 * Overrides the track and fill colours.
	 *
	 * @param trackColor unfilled colour
	 * @param fillColor filled colour
	 * @return this component, for chaining
	 */
	public ProgressBarComponent colors(int trackColor, int fillColor) {
		this.trackColor = trackColor;
		this.fillColor = fillColor;
		return this;
	}

	/**
	 * Paints the empty part of the bar from a texture instead of a flat colour.
	 *
	 * @param trackTexture the track texture, or {@code null} for a flat colour
	 * @return this component, for chaining
	 */
	public ProgressBarComponent trackTexture(@Nullable GuiTexture trackTexture) {
		this.trackTexture = trackTexture;
		return this;
	}

	/**
	 * Paints the filled part of the bar from a texture instead of a flat colour.
	 *
	 * <p>The texture covers the filled area, so it must carry the rounded end caps in
	 * its alpha channel to keep the shape of the bar.</p>
	 *
	 * @param fillTexture the fill texture, or {@code null} for a flat colour
	 * @return this component, for chaining
	 */
	public ProgressBarComponent fillTexture(@Nullable GuiTexture fillTexture) {
		this.fillTexture = fillTexture;
		return this;
	}

	/**
	 * Sets the target fill ratio.
	 *
	 * @param progress ratio in {@code [0, 1]}
	 */
	public void setProgress(float progress) {
		this.displayed.setTarget(Mth.clamp(progress, 0.0F, 1.0F));
	}

	/**
	 * Returns the currently displayed ratio, without advancing the animation.
	 *
	 * @return ratio in {@code [0, 1]}
	 */
	public float currentProgress() {
		return this.displayed.peek();
	}

	@Override
	public int preferredWidth(Font font) {
		return 0;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return this.height;
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		float shown = this.displayed.update();

		int track = GuiAnim.fade(this.trackColor, alpha);
		int fill = GuiAnim.fade(this.fillColor, alpha);

		if (this.trackTexture == null && this.fillTexture == null) {
			GuiRender.progressBar(graphics, x, y, width, this.height, shown, track, fill);
			return;
		}

		if (this.trackTexture == null) {
			GuiRender.roundedFill(graphics, x, y, width, this.height, this.height / 2.0F, track);
		} else {
			this.trackTexture.render(graphics, x, y, width, this.height, track);
		}

		int fillWidth = Math.round(width * Mth.clamp(shown, 0.0F, 1.0F));

		if (fillWidth <= 0) {
			return;
		}

		if (this.fillTexture == null) {
			GuiRender.roundedFill(graphics, x, y, fillWidth, this.height,
					Math.min(this.height / 2.0F, fillWidth / 2.0F), fill);
		} else {
			this.fillTexture.render(graphics, x, y, fillWidth, this.height, fill);
		}
	}
}
