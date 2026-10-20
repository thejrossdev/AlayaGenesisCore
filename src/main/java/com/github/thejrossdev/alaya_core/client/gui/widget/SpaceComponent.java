package com.github.thejrossdev.alaya_core.client.gui.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Empty vertical space, for nudging the following component down.
 *
 * <p>Trivial, but it keeps layouts declarative: a stack can express a gap larger than
 * its default without the caller special-casing indices.</p>
 *
 * @since 1.0
 */
public class SpaceComponent implements GuiComponent {
	private final int height;

	/**
	 * Creates a spacer.
	 *
	 * @param height pixels of empty space
	 */
	public SpaceComponent(int height) {
		this.height = Math.max(0, height);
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
		// Deliberately empty: the component only exists to reserve height.
	}
}
