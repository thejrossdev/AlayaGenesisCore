package com.github.thejrossdev.alaya_core.client.gui.render;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Drawing primitives for the dark glass panel look.
 *
 * <p>Minecraft's {@code GuiGraphics} only fills axis-aligned integer rectangles, so
 * rounded shapes are composed row by row. Doing that naively produces staircase
 * corners: each row is either fully inside or fully outside, with nothing between.
 * Every shape here computes its exact span per row in floating point and paints the
 * partially covered pixels at both ends with proportional alpha, which reads as a
 * smooth anti-aliased edge. The GUI render type uses {@code TRANSLUCENT_TRANSPARENCY},
 * so those partial alphas genuinely blend instead of being clamped.</p>
 *
 * <p>Coordinates are absolute screen pixels unless the caller has already translated
 * the pose stack.</p>
 *
 * @since 1.0
 */
public final class GuiRender {
	/** Coverage below this is treated as empty; avoids painting invisible slivers. */
	private static final double MIN_COVERAGE = 0.02D;

	private GuiRender() {
	}

	/**
	 * Draws a filled rounded rectangle with anti-aliased corners.
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width rectangle width
	 * @param height rectangle height
	 * @param radius corner radius, clamped to half the shorter side
	 * @param color packed ARGB colour
	 */
	public static void roundedFill(GuiGraphics graphics, int x, int y, int width, int height,
								   float radius, int color) {
		roundedGradient(graphics, x, y, width, height, radius, color, color);
	}

	/**
	 * Draws a rounded rectangle with a vertical gradient and anti-aliased corners.
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width rectangle width
	 * @param height rectangle height
	 * @param radius corner radius
	 * @param topColor colour at the top edge
	 * @param bottomColor colour at the bottom edge
	 */
	public static void roundedGradient(GuiGraphics graphics, int x, int y, int width, int height,
									   float radius, int topColor, int bottomColor) {
		if (width <= 0 || height <= 0) {
			return;
		}

		float r = Math.max(0.0F, Math.min(radius, Math.min(width, height) / 2.0F));

		for (int row = 0; row < height; row++) {
			float t = height <= 1 ? 0.0F : (float) row / (height - 1);
			int color = GuiAnim.lerpColor(topColor, bottomColor, t);
			double[] span = horizontalSpan(row + 0.5D, width, height, r);

			if (span == null) {
				continue;
			}
			paintRow(graphics, x, y + row, span[0], span[1], color);
		}
	}

	/**
	 * Draws a rounded rectangle with a one-pixel outline of even thickness.
	 *
	 * <p>The outline is a true stroke: for every scanline the outer span and the inner
	 * span are computed separately and only the band between them is painted. The older
	 * approach — border colour underneath, inset fill on top — produced a doubled step
	 * at the corners, because the inset shape has its own stair pattern; a real stroke
	 * follows a single curve.</p>
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width rectangle width
	 * @param height rectangle height
	 * @param radius outer corner radius
	 * @param fillColor interior colour
	 * @param borderColor outline colour
	 */
	public static void roundedPanel(GuiGraphics graphics, int x, int y, int width, int height,
									float radius, int fillColor, int borderColor) {
		roundedFill(graphics, x + 1, y + 1, width - 2, height - 2,
				Math.max(0.0F, radius - 1.0F), fillColor);
		roundedStroke(graphics, x, y, width, height, radius, 1.0F, borderColor);
	}

	/**
	 * Draws a rounded rectangle with a vertical gradient and a one-pixel outline.
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width rectangle width
	 * @param height rectangle height
	 * @param radius outer corner radius
	 * @param topColor colour at the top edge
	 * @param bottomColor colour at the bottom edge
	 * @param borderColor outline colour
	 */
	public static void roundedPanelGradient(GuiGraphics graphics, int x, int y, int width, int height,
											float radius, int topColor, int bottomColor, int borderColor) {
		roundedGradient(graphics, x + 1, y + 1, width - 2, height - 2,
				Math.max(0.0F, radius - 1.0F), topColor, bottomColor);
		roundedStroke(graphics, x, y, width, height, radius, 1.0F, borderColor);
	}

	/**
	 * Paints only the band between the outer and inner edge of a rounded rectangle.
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width rectangle width
	 * @param height rectangle height
	 * @param radius outer corner radius
	 * @param thickness stroke thickness in pixels
	 * @param color stroke colour
	 */
	public static void roundedStroke(GuiGraphics graphics, int x, int y, int width, int height,
									 float radius, float thickness, int color) {
		if (width <= 0 || height <= 0) {
			return;
		}

		float outerRadius = Math.max(0.0F, Math.min(radius, Math.min(width, height) / 2.0F));
		float thicknessClamped = Math.max(0.5F, Math.min(thickness, Math.min(width, height) / 2.0F));
		float innerRadius = Math.max(0.0F, outerRadius - thicknessClamped);

		for (int row = 0; row < height; row++) {
			double centreY = row + 0.5D;
			double[] outerSpan = horizontalSpan(centreY, width, height, outerRadius);

			if (outerSpan == null) {
				continue;
			}

			// Inner shape is inset by the stroke thickness on all four sides.
			double[] innerSpan = horizontalSpan(centreY - thicknessClamped,
					Math.round(width - thicknessClamped * 2),
					Math.round(height - thicknessClamped * 2), innerRadius);

			if (innerSpan == null) {
				paintRow(graphics, x, y + row, outerSpan[0], outerSpan[1], color);
			} else {
				double inset = thicknessClamped;
				paintRow(graphics, x, y + row, outerSpan[0], inset + innerSpan[0], color);
				paintRow(graphics, x, y + row, inset + innerSpan[1], outerSpan[1], color);
			}
		}
	}

	/**
	 * Draws a faint hairline just inside the top edge, simulating light on a bevel.
	 *
	 * <p>This is what separates a flat dark panel from glass; it is drawn after the
	 * panel interior so it sits on top of the gradient.</p>
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width line width
	 * @param radius corner radius, used to inset the ends
	 * @param color hairline colour
	 */
	public static void topHighlight(GuiGraphics graphics, int x, int y, int width, float radius,
									int color) {
		int inset = Math.round(radius);
		if (width - inset * 2 <= 0) {
			return;
		}
		graphics.fill(x + inset, y, x + width - inset, y + 1, color);
	}

	/**
	 * Draws a soft drop shadow beneath a panel.
	 *
	 * @param graphics the draw context
	 * @param x panel left edge
	 * @param y panel top edge
	 * @param width panel width
	 * @param height panel height
	 * @param radius panel corner radius
	 * @param layers number of stacked layers
	 * @param opacity overall shadow strength in {@code [0, 1]}
	 */
	public static void shadow(GuiGraphics graphics, int x, int y, int width, int height,
							  float radius, int layers, float opacity) {
		int base = Math.round(Mth.clamp(opacity, 0.0F, 1.0F) * 255.0F);

		for (int i = layers; i >= 1; i--) {
			int alpha = Math.max(3, base / (i + 1));
			int color = (alpha << 24) | (GuiPalette.SHADOW_RGB & 0xFFFFFF);
			roundedFill(graphics, x - i, y - i + 2, width + i * 2, height + i * 2,
					radius + i, color);
		}
	}

	/**
	 * Draws a one-pixel separator line.
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y vertical position
	 * @param width line width
	 * @param color line colour
	 */
	public static void divider(GuiGraphics graphics, int x, int y, int width, int color) {
		graphics.fill(x, y, x + width, y + 1, color);
	}

	/**
	 * Draws a horizontal progress bar with rounded ends.
	 *
	 * @param graphics the draw context
	 * @param x left edge
	 * @param y top edge
	 * @param width bar width
	 * @param height bar height
	 * @param progress fill ratio, clamped to {@code [0, 1]}
	 * @param trackColor unfilled colour
	 * @param fillColor filled colour
	 */
	public static void progressBar(GuiGraphics graphics, int x, int y, int width, int height,
								   float progress, int trackColor, int fillColor) {
		if (width <= 0 || height <= 0) {
			return;
		}

		float radius = height / 2.0F;
		roundedFill(graphics, x, y, width, height, radius, trackColor);

		float clamped = Mth.clamp(progress, 0.0F, 1.0F);
		float filled = width * clamped;

		if (filled <= 0.0F) {
			return;
		}

		int fillWidth = Math.max(1, Math.round(filled));
		roundedFill(graphics, x, y, fillWidth, height, Math.min(radius, fillWidth / 2.0F), fillColor);
	}

	/**
	 * Draws a progress ring.
	 *
	 * <p>The track is an anti-aliased annulus built from per-scanline spans. The
	 * filled arc is stamped along the ring centreline with overlapping blocks whose
	 * radius matches the ring half-thickness, so the arc meets the track exactly and
	 * its ends look rounded.</p>
	 *
	 * @param graphics the draw context
	 * @param centerX ring centre X
	 * @param centerY ring centre Y
	 * @param radius outer radius
	 * @param thickness ring thickness in pixels
	 * @param progress fill ratio, clamped to {@code [0, 1]}
	 * @param trackColor unfilled colour
	 * @param fillColor filled colour
	 */
	public static void ring(GuiGraphics graphics, int centerX, int centerY, float radius,
							float thickness, float progress, int trackColor, int fillColor) {
		if (radius <= 0.0F || thickness <= 0.0F) {
			return;
		}

		float outer = radius;
		float inner = Math.max(0.0F, radius - thickness);
		float midRadius = (outer + inner) / 2.0F;
		float halfThickness = Math.max(0.5F, (outer - inner) / 2.0F);

		for (int dy = -Math.round(outer) - 1; dy <= Math.round(outer) + 1; dy++) {
			double centreY = dy + 0.5D;
			double[] outerSpan = circleSpan(centreY, outer);

			if (outerSpan == null) {
				continue;
			}

			double[] innerSpan = circleSpan(centreY, inner);
			int rowY = centerY + dy;

			if (innerSpan == null) {
				paintRow(graphics, centerX, rowY, outerSpan[0], outerSpan[1], trackColor);
			} else {
				// Left and right bands of the annulus, as two spans around the centre.
				paintRow(graphics, centerX, rowY, outerSpan[0], innerSpan[0], trackColor);
				paintRow(graphics, centerX, rowY, innerSpan[1], outerSpan[1], trackColor);
			}
		}

		float clamped = Mth.clamp(progress, 0.0F, 1.0F);
		if (clamped <= 0.0F) {
			return;
		}

		double arcLength = 2.0D * Math.PI * clamped;
		int steps = Math.max(32, (int) Math.ceil(arcLength * midRadius));
		double start = -Math.PI / 2.0D;
		int block = Math.max(1, Math.round(halfThickness));

		for (int i = 0; i <= steps; i++) {
			double angle = start + arcLength * i / steps;
			int px = centerX + (int) Math.round(Math.cos(angle) * midRadius);
			int py = centerY + (int) Math.round(Math.sin(angle) * midRadius);
			graphics.fill(px - block, py - block, px + block + 1, py + block + 1, fillColor);
		}
	}

	/**
	 * Draws text with a drop shadow.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param text the text to draw
	 * @param x left edge
	 * @param y baseline top edge
	 * @param color packed ARGB colour
	 */
	public static void text(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
		graphics.drawString(font, text, x, y, color, true);
	}

	/**
	 * Draws text right-aligned to a given edge.
	 *
	 * @param graphics the draw context
	 * @param font the font to measure and draw with
	 * @param text the text to draw
	 * @param rightX the right edge the text ends at
	 * @param y baseline top edge
	 * @param color packed ARGB colour
	 */
	public static void textRight(GuiGraphics graphics, Font font, Component text, int rightX, int y,
								 int color) {
		graphics.drawString(font, text, rightX - font.width(text), y, color, true);
	}

	/**
	 * Paints one scanline of a rounded shape.
	 *
	 * @param graphics the draw context
	 * @param originX shape left edge
	 * @param rowY absolute row to paint
	 * @param from fractional left boundary, relative to {@code originX}
	 * @param to fractional right boundary, relative to {@code originX}
	 * @param color fill colour
	 */
	private static void paintRow(GuiGraphics graphics, int originX, int rowY,
								 double from, double to, int color) {
		double left = originX + from;
		double right = originX + to;

		if (right <= left) {
			return;
		}

		int solidStart = (int) Math.ceil(left);
		int solidEnd = (int) Math.floor(right);
		float baseAlpha = ((color >>> 24) & 0xFF) / 255.0F;

		if (solidStart < solidEnd) {
			graphics.fill(solidStart, rowY, solidEnd, rowY + 1, color);
		}

		// The pixel just before the shape gets alpha equal to how much it is covered.
		double leadingCoverage = solidStart - left;
		if (leadingCoverage > MIN_COVERAGE) {
			int px = solidStart - 1;
			graphics.fill(px, rowY, px + 1, rowY + 1,
					GuiAnim.withAlpha(color, (float) Math.min(1.0D, leadingCoverage) * baseAlpha));
		}

		double trailingCoverage = right - solidEnd;
		if (trailingCoverage > MIN_COVERAGE) {
			graphics.fill(solidEnd, rowY, solidEnd + 1, rowY + 1,
					GuiAnim.withAlpha(color, (float) Math.min(1.0D, trailingCoverage) * baseAlpha));
		}
	}

	/**
	 * Computes the horizontal span of a rounded rectangle at one scanline.
	 *
	 * @param centreY vertical position measured from the shape's top edge
	 * @param width shape width
	 * @param height shape height
	 * @param radius corner radius
	 * @return {@code {left, right}} relative to the shape's left edge, or {@code null}
	 *         when the row lies outside the shape
	 */
	private static double[] horizontalSpan(double centreY, int width, int height, float radius) {
		if (centreY < 0.0D || centreY > height) {
			return null;
		}

		if (radius <= 0.0F) {
			return new double[]{0.0D, width};
		}

		double fromTop = radius - centreY;
		double fromBottom = centreY - (height - radius);
		double overshoot = Math.max(Math.max(fromTop, fromBottom), 0.0D);

		if (overshoot <= 0.0D) {
			return new double[]{0.0D, width};
		}

		if (overshoot > radius) {
			return null;
		}

		double inset = radius - Math.sqrt(Math.max(0.0D, (double) radius * radius - overshoot * overshoot));
		return new double[]{inset, width - inset};
	}

	/**
	 * Computes the horizontal span of a circle at one scanline.
	 *
	 * @param centreY vertical offset from the circle centre
	 * @param radius circle radius
	 * @return {@code {left, right}} relative to the centre, or {@code null} outside
	 */
	private static double[] circleSpan(double centreY, float radius) {
		if (Math.abs(centreY) > radius) {
			return null;
		}

		double half = Math.sqrt(Math.max(0.0D, (double) radius * radius - centreY * centreY));
		return new double[]{-half, half};
	}
}
