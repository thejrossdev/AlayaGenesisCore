package com.github.thejrossdev.alaya_core.client.gui.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A self-contained piece of GUI, assembled into screens like a puzzle.
 *
 * <p>A component knows its own height and how to paint itself into a rectangle it is
 * given. It does <em>not</em> know its position, its neighbours, or when it is being
 * animated: the container decides placement with {@link StackLayout} and passes the
 * current fade as {@code alpha}, so the same component can sit in any screen and any
 * order.</p>
 *
 * <p>Implementations are expected to be cheap to render (they are called every
 * frame) and to keep any animation state in final fields, so a screen can simply hold
 * its components and call them repeatedly.</p>
 *
 * @since 1.0
 */
public interface GuiComponent {
	/**
	 * Preferred width of this component, in GUI pixels.
	 *
	 * <p>Components that stretch into whatever width they are given return zero; the
	 * others report the width they need to look right. A panel uses these values to
	 * measure what it holds, so it can either fill the space it is given or shrink to
	 * its content.</p>
	 *
	 * @param font the font used for text metrics
	 * @return the width this component needs, or zero when it stretches
	 */
	int preferredWidth(Font font);

	/**
	 * Preferred height of this component, in GUI pixels.
	 *
	 * @param font the font used for text metrics
	 * @param width the width the component will be given
	 * @return the height this component needs
	 */
	int preferredHeight(Font font, int width);

	/**
	 * Paints the component.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param x left edge of the component's rectangle
	 * @param y top edge of the component's rectangle
	 * @param width width of the component's rectangle
	 * @param alpha animation alpha in {@code [0, 1]}, multiplied into every colour
	 */
	void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha);
}
