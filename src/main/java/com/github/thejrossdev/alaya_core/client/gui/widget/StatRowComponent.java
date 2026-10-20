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
 * One label/value row, the basic building block of the panels.
 *
 * <p>Left text uses the secondary colour, the value is right-aligned and takes an
 * explicit colour so callers can mark it as an accent, a warning or plain text. The
 * label is truncated to the space the value leaves, which keeps long translations from
 * colliding with the number.</p>
 *
 * <p>The row can be laid over a texture, which is how a highlighted or hovered row
 * gets its own background.</p>
 *
 * @since 1.0
 */
public class StatRowComponent implements GuiComponent {
	private static final int MIN_GAP = 8;

	private final Component label;
	@Nullable
	private final Component value;
	private final int valueColor;
	@Nullable
	private GuiTexture background;

	/**
	 * Creates a row showing only a label.
	 *
	 * @param label the left-hand text
	 */
	public StatRowComponent(@NotNull Component label) {
		this(label, null, GuiPalette.TEXT_PRIMARY);
	}

	/**
	 * Creates a row with a right-aligned value.
	 *
	 * @param label the left-hand text
	 * @param value the right-hand text, or {@code null} for none
	 * @param valueColor colour applied to the value
	 */
	public StatRowComponent(@NotNull Component label, @Nullable Component value, int valueColor) {
		this.label = label;
		this.value = value;
		this.valueColor = valueColor;
	}

	/**
	 * Paints the row over a texture instead of leaving it on the panel background.
	 *
	 * @param background the row texture, or {@code null} for none
	 * @return this component, for chaining
	 */
	public StatRowComponent background(@Nullable GuiTexture background) {
		this.background = background;
		return this;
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
		return font.lineHeight;
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		if (this.background != null) {
			this.background.render(graphics, x, y, width, font.lineHeight,
					GuiAnim.fade(GuiPalette.PANEL_TOP, alpha));
		}

		int valueWidth = this.value == null ? 0 : font.width(this.value) + MIN_GAP;
		int labelSpace = Math.max(0, width - valueWidth);
		String fitted = font.plainSubstrByWidth(this.label.getString(), labelSpace);

		GuiRender.text(graphics, font, Component.literal(fitted), x, y,
				GuiAnim.fade(GuiPalette.TEXT_SECONDARY, alpha));

		if (this.value != null) {
			GuiRender.textRight(graphics, font, this.value, x + width, y,
					GuiAnim.fade(this.valueColor, alpha));
		}
	}
}
