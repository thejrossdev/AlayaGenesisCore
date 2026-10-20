package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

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
	public int preferredHeight(Font font, int width) {
		return this.height;
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		float shown = this.displayed.update();

		GuiRender.progressBar(graphics, x, y, width, this.height, shown,
				GuiAnim.fade(this.trackColor, alpha), GuiAnim.fade(this.fillColor, alpha));
	}
}
