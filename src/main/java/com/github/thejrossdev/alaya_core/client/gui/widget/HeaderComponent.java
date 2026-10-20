package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.GuiTextures;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Header piece: icon, bold title, optional right-aligned status and an underline.
 *
 * <p>Drop-in replacement for the header band that used to live inside the screen base
 * class, now independent of any screen so it can head a panel, a popup or a tooltip
 * body. The band behind the title can be painted from a texture instead of a flat
 * colour.</p>
 *
 * @since 1.0
 */
public class HeaderComponent implements GuiComponent {
	/** Height of the header band, excluding the underline. */
	public static final int HEIGHT = 26;

	private static final int ICON_SIZE = 16;
	private static final int ICON_GAP = 6;

	private final Component title;
	private final ItemStack icon;
	private final DividerComponent rule = new DividerComponent(GuiPalette.DIVIDER_STRONG, 1)
			.texture(GuiTextures.divider());
	@Nullable
	private Component status;
	private boolean underline = true;
	@Nullable
	private GuiTexture background;

	/**
	 * Creates a header.
	 *
	 * @param title the bold title text
	 * @param icon the item icon shown on the left
	 */
	public HeaderComponent(@NotNull Component title, @NotNull ItemStack icon) {
		this.title = title;
		this.icon = icon;
	}

	/**
	 * Sets the right-aligned status text, such as an active count.
	 *
	 * @param status the text, or {@code null} to clear it
	 * @return this component, for chaining
	 */
	public HeaderComponent status(@Nullable Component status) {
		this.status = status;
		return this;
	}

	/**
	 * Turns the underline below the header on or off.
	 *
	 * @param underline whether to draw the divider
	 * @return this component, for chaining
	 */
	public HeaderComponent underline(boolean underline) {
		this.underline = underline;
		return this;
	}

	/**
	 * Paints the band behind the title from a texture instead of a flat colour.
	 *
	 * @param background the band texture, or {@code null} for none
	 * @return this component, for chaining
	 */
	public HeaderComponent background(@Nullable GuiTexture background) {
		this.background = background;
		return this;
	}

	@Override
	public int preferredWidth(Font font) {
		int width = ICON_SIZE + ICON_GAP + font.width(this.title);

		if (this.status != null) {
			width += font.width(this.status) + 16;
		}

		return width;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return HEIGHT;
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		if (this.background != null) {
			this.background.render(graphics, x, y, width, HEIGHT,
					GuiAnim.fade(GuiPalette.PANEL_TOP, alpha));
		}

		int iconY = y + (HEIGHT - ICON_SIZE) / 2;
		graphics.renderItem(this.icon, x, iconY);

		int textX = x + ICON_SIZE + ICON_GAP;
		int textY = y + (HEIGHT - font.lineHeight) / 2 + 1;

		GuiRender.text(graphics, font, this.title.copy().withStyle(style -> style.withBold(true)),
				textX, textY, GuiAnim.fade(GuiPalette.TEXT_PRIMARY, alpha));

		if (this.status != null) {
			GuiRender.textRight(graphics, font, this.status, x + width, textY,
					GuiAnim.fade(GuiPalette.ACCENT, alpha));
		}

		if (this.underline) {
			this.rule.render(graphics, font, x, y + HEIGHT, width, alpha);
		}
	}
}
