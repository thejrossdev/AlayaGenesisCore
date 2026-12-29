package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A labelled progress row: text above, {@link ProgressBarComponent} below.
 *
 * <p>Composed rather than inherited — the bar is a real component, so the same row
 * can be used with a different bar style by passing one in, and the bare bar can be
 * used on its own elsewhere.</p>
 *
 * @since 1.0
 */
public class ProgressRowComponent implements GuiComponent {
	/** Gap between the text line and the bar. */
	private static final int TEXT_BAR_GAP = 4;
	private static final int MIN_GAP = 8;

	private final Component label;
	@Nullable
	private final Component value;
	private final ProgressBarComponent bar;

	/**
	 * Creates a row with an accent value and a default bar.
	 *
	 * @param label text above the bar
	 * @param value right-aligned text above the bar, or {@code null}
	 * @param progress initial ratio in {@code [0, 1]}
	 */
	public ProgressRowComponent(@NotNull Component label, @Nullable Component value, float progress) {
		this(label, value, new ProgressBarComponent(), progress);
	}

	/**
	 * Creates a row with an explicit bar component.
	 *
	 * @param label text above the bar
	 * @param value right-aligned text above the bar, or {@code null}
	 * @param bar the bar to place underneath
	 * @param progress initial ratio in {@code [0, 1]}
	 */
	public ProgressRowComponent(@NotNull Component label, @Nullable Component value,
								@NotNull ProgressBarComponent bar, float progress) {
		this.label = label;
		this.value = value;
		this.bar = bar;
		this.bar.setProgress(progress);
	}

	/**
	 * Updates the target ratio.
	 *
	 * @param progress ratio in {@code [0, 1]}
	 */
	public void setProgress(float progress) {
		this.bar.setProgress(progress);
	}

	@Override
	public int preferredWidth(Font font) {
		int width = font.width(this.label);

		if (this.value != null) {
			width += font.width(this.value) + MIN_GAP;
		}

		return width;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return font.lineHeight + TEXT_BAR_GAP + this.bar.preferredHeight(font, width);
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		int valueWidth = this.value == null ? 0 : font.width(this.value) + MIN_GAP;
		int labelSpace = Math.max(0, width - valueWidth);
		String fitted = font.plainSubstrByWidth(this.label.getString(), labelSpace);

		GuiRender.text(graphics, font, Component.literal(fitted), x, y,
				GuiAnim.fade(GuiPalette.TEXT_SECONDARY, alpha));

		if (this.value != null) {
			GuiRender.textRight(graphics, font, this.value, x + width, y,
					GuiAnim.fade(GuiPalette.ACCENT, alpha));
		}

		int barY = y + font.lineHeight + TEXT_BAR_GAP;
		this.bar.render(graphics, font, x, barY, width, alpha);
	}
}
