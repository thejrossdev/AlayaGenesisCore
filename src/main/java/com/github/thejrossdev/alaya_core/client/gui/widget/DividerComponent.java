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
 * One-pixel horizontal rule, optionally with a caption.
 *
 * <p>Exists as a component so a stack can be told to separate two blocks without the
 * screen knowing any coordinates. The rule can be painted from a texture instead of a
 * flat colour, which is how a divider gets a soft edge or a pattern.</p>
 *
 * @since 1.0
 */
public class DividerComponent implements GuiComponent {
	/** Default vertical space a divider occupies, including breathing room. */
	public static final int DEFAULT_HEIGHT = 7;

	private final int color;
	private final int height;
	@Nullable
	private GuiTexture texture;

	/**
	 * Creates a divider using the default structural colour.
	 */
	public DividerComponent() {
		this(GuiPalette.DIVIDER, DEFAULT_HEIGHT);
	}

	/**
	 * Creates a divider with explicit colour and height.
	 *
	 * @param color line colour
	 * @param height total height the divider occupies, including the line itself
	 */
	public DividerComponent(int color, int height) {
		this.color = color;
		this.height = Math.max(1, height);
	}

	/**
	 * Paints the rule from a texture instead of a flat colour.
	 *
	 * @param texture the texture, or {@code null} for a flat colour
	 * @return this component, for chaining
	 */
	public DividerComponent texture(@Nullable GuiTexture texture) {
		this.texture = texture;
		return this;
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
		int lineY = y + (this.height - 1) / 2;
		int color = GuiAnim.fade(this.color, alpha);

		if (this.texture == null) {
			GuiRender.divider(graphics, x, lineY, width, color);
		} else {
			this.texture.render(graphics, x, lineY, width, 1, color);
		}
	}

	/**
	 * A divider tinted for section breaks inside a panel.
	 *
	 * @return a soft divider
	 */
	public static @NotNull DividerComponent soft() {
		return new DividerComponent(GuiPalette.DIVIDER, DEFAULT_HEIGHT);
	}

	/**
	 * A divider matching the header underline.
	 *
	 * @return a strong divider
	 */
	public static @NotNull DividerComponent strong() {
		return new DividerComponent(GuiPalette.DIVIDER_STRONG, DEFAULT_HEIGHT);
	}
}
