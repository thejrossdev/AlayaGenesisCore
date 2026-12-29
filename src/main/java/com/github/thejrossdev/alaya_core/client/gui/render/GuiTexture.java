package com.github.thejrossdev.alaya_core.client.gui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * A rectangle of a texture that can be painted into a GUI area.
 *
 * <p>Every visual element of the interface can be drawn from a texture instead of a
 * flat colour. A texture is described by the file it lives in, the region inside that
 * file and the way that region is mapped onto the target rectangle:</p>
 *
 * <ul>
 *   <li>{@link Scale#STRETCH} squeezes the whole region into the target;</li>
 *   <li>{@link Scale#NINE_SLICE} cuts the region into nine pieces, so corners keep
 *       their shape while edges and centre stretch — the usual way to draw a frame or
 *       a button that must survive any size;</li>
 *   <li>{@link Scale#TILE} repeats the region, which is how grain and patterns are
 *       laid over a large surface without visible seams.</li>
 * </ul>
 *
 * <p>Regions are addressed in pixels of the source file, and the source file size is
 * declared explicitly, because Minecraft's own nine-slice helper assumes a 256×256
 * atlas. Doing the slicing here keeps arbitrary texture sizes working.</p>
 *
 * <p>The colour passed to {@link #render(GuiGraphics, int, int, int, int, int)} is a
 * tint: its red, green and blue channels multiply the texture, and its alpha channel
 * fades it. A white texture tinted with a palette colour therefore behaves like a
 * flat fill of that colour, while a textured one keeps its detail.</p>
 *
 * <p>Instances are immutable and safe to share between components and screens.</p>
 *
 * @since 1.0
 */
public final class GuiTexture {
	/** How a source region is mapped onto the rectangle it is painted into. */
	public enum Scale {
		/** The region is stretched to fill the whole target. */
		STRETCH,
		/** The region is cut into nine pieces; corners keep their size, the rest stretches. */
		NINE_SLICE,
		/** The region is repeated until the target is covered. */
		TILE
	}

	private final ResourceLocation texture;
	private final int sourceX;
	private final int sourceY;
	private final int sourceWidth;
	private final int sourceHeight;
	private final int textureWidth;
	private final int textureHeight;
	private final Scale scale;
	private final int slice;

	private GuiTexture(@NotNull ResourceLocation texture, int sourceX, int sourceY, int sourceWidth,
					   int sourceHeight, int textureWidth, int textureHeight, @NotNull Scale scale,
					   int slice) {
		this.texture = texture;
		this.sourceX = sourceX;
		this.sourceY = sourceY;
		this.sourceWidth = sourceWidth;
		this.sourceHeight = sourceHeight;
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
		this.scale = scale;
		this.slice = slice;
	}

	/**
	 * Creates a texture that covers a whole file and is stretched onto the target.
	 *
	 * @param texture the texture file
	 * @param textureWidth width of the file in pixels
	 * @param textureHeight height of the file in pixels
	 * @return the texture
	 */
	public static @NotNull GuiTexture stretch(@NotNull ResourceLocation texture, int textureWidth,
											  int textureHeight) {
		return stretch(texture, 0, 0, textureWidth, textureHeight, textureWidth, textureHeight);
	}

	/**
	 * Creates a texture that covers a region of a file and is stretched onto the target.
	 *
	 * @param texture the texture file
	 * @param sourceX left edge of the region, in pixels
	 * @param sourceY top edge of the region, in pixels
	 * @param sourceWidth width of the region, in pixels
	 * @param sourceHeight height of the region, in pixels
	 * @param textureWidth width of the file in pixels
	 * @param textureHeight height of the file in pixels
	 * @return the texture
	 */
	public static @NotNull GuiTexture stretch(@NotNull ResourceLocation texture, int sourceX,
											  int sourceY, int sourceWidth, int sourceHeight,
											  int textureWidth, int textureHeight) {
		return new GuiTexture(texture, sourceX, sourceY, sourceWidth, sourceHeight, textureWidth,
				textureHeight, Scale.STRETCH, 0);
	}

	/**
	 * Creates a nine-sliced texture that covers a whole file.
	 *
	 * @param texture the texture file
	 * @param slice size of the corner pieces, in pixels
	 * @param textureWidth width of the file in pixels
	 * @param textureHeight height of the file in pixels
	 * @return the texture
	 */
	public static @NotNull GuiTexture nineSlice(@NotNull ResourceLocation texture, int slice,
												int textureWidth, int textureHeight) {
		return nineSlice(texture, 0, 0, textureWidth, textureHeight, slice, textureWidth, textureHeight);
	}

	/**
	 * Creates a nine-sliced texture that covers a region of a file.
	 *
	 * @param texture the texture file
	 * @param sourceX left edge of the region, in pixels
	 * @param sourceY top edge of the region, in pixels
	 * @param sourceWidth width of the region, in pixels
	 * @param sourceHeight height of the region, in pixels
	 * @param slice size of the corner pieces, in pixels
	 * @param textureWidth width of the file in pixels
	 * @param textureHeight height of the file in pixels
	 * @return the texture
	 */
	public static @NotNull GuiTexture nineSlice(@NotNull ResourceLocation texture, int sourceX,
												int sourceY, int sourceWidth, int sourceHeight,
												int slice, int textureWidth, int textureHeight) {
		return new GuiTexture(texture, sourceX, sourceY, sourceWidth, sourceHeight, textureWidth,
				textureHeight, Scale.NINE_SLICE, Math.max(1, slice));
	}

	/**
	 * Creates a tiled texture that covers a whole file.
	 *
	 * @param texture the texture file
	 * @param textureWidth width of the file in pixels
	 * @param textureHeight height of the file in pixels
	 * @return the texture
	 */
	public static @NotNull GuiTexture tile(@NotNull ResourceLocation texture, int textureWidth,
										   int textureHeight) {
		return tile(texture, 0, 0, textureWidth, textureHeight, textureWidth, textureHeight);
	}

	/**
	 * Creates a tiled texture that covers a region of a file.
	 *
	 * @param texture the texture file
	 * @param sourceX left edge of the region, in pixels
	 * @param sourceY top edge of the region, in pixels
	 * @param sourceWidth width of the region, in pixels
	 * @param sourceHeight height of the region, in pixels
	 * @param textureWidth width of the file in pixels
	 * @param textureHeight height of the file in pixels
	 * @return the texture
	 */
	public static @NotNull GuiTexture tile(@NotNull ResourceLocation texture, int sourceX, int sourceY,
										   int sourceWidth, int sourceHeight, int textureWidth,
										   int textureHeight) {
		return new GuiTexture(texture, sourceX, sourceY, sourceWidth, sourceHeight, textureWidth,
				textureHeight, Scale.TILE, 0);
	}

	/**
	 * Returns the file this texture is read from.
	 *
	 * @return the texture file
	 */
	public @NotNull ResourceLocation texture() {
		return this.texture;
	}

	/**
	 * Returns the way the region is mapped onto the target.
	 *
	 * @return the scale mode
	 */
	public @NotNull Scale scale() {
		return this.scale;
	}

	/**
	 * Paints the texture into a rectangle, tinted with the given colour.
	 *
	 * <p>The colour is applied through the shader, so it multiplies the texture and
	 * fades it at the same time. Blending is switched on for the draw and left on
	 * afterwards, matching the state the rest of the interface renders in.</p>
	 *
	 * @param graphics the draw context
	 * @param x left edge of the target
	 * @param y top edge of the target
	 * @param width width of the target
	 * @param height height of the target
	 * @param color packed ARGB tint applied to the texture
	 */
	public void render(@NotNull GuiGraphics graphics, int x, int y, int width, int height, int color) {
		if (width <= 0 || height <= 0) {
			return;
		}

		graphics.setColor(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F,
				(color & 0xFF) / 255.0F, ((color >>> 24) & 0xFF) / 255.0F);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		switch (this.scale) {
			case STRETCH -> this.blit(graphics, x, y, width, height, this.sourceX, this.sourceY,
					this.sourceWidth, this.sourceHeight);
			case NINE_SLICE -> this.blitNineSliced(graphics, x, y, width, height);
			case TILE -> graphics.blitRepeating(this.texture, x, y, width, height, this.sourceX,
					this.sourceY, this.sourceWidth, this.sourceHeight, this.textureWidth,
					this.textureHeight);
		}

		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
	}

	/**
	 * Draws one piece of the source region into a rectangle.
	 *
	 * @param graphics the draw context
	 * @param x left edge of the target
	 * @param y top edge of the target
	 * @param width width of the target
	 * @param height height of the target
	 * @param sourceX left edge of the source region, in pixels
	 * @param sourceY top edge of the source region, in pixels
	 * @param sourceWidth width of the source region, in pixels
	 * @param sourceHeight height of the source region, in pixels
	 */
	private void blit(@NotNull GuiGraphics graphics, int x, int y, int width, int height, int sourceX,
					  int sourceY, int sourceWidth, int sourceHeight) {
		if (width <= 0 || height <= 0 || sourceWidth <= 0 || sourceHeight <= 0) {
			return;
		}

		graphics.blit(this.texture, x, y, width, height, (float) sourceX, (float) sourceY,
				sourceWidth, sourceHeight, this.textureWidth, this.textureHeight);
	}

	/**
	 * Draws the region as nine pieces: four corners keep their size, the rest stretches.
	 *
	 * @param graphics the draw context
	 * @param x left edge of the target
	 * @param y top edge of the target
	 * @param width width of the target
	 * @param height height of the target
	 */
	private void blitNineSliced(@NotNull GuiGraphics graphics, int x, int y, int width, int height) {
		int left = Math.min(this.slice, width / 2);
		int right = Math.min(this.slice, width / 2);
		int top = Math.min(this.slice, height / 2);
		int bottom = Math.min(this.slice, height / 2);

		int sourceLeft = Math.min(this.slice, this.sourceWidth / 2);
		int sourceRight = Math.min(this.slice, this.sourceWidth / 2);
		int sourceTop = Math.min(this.slice, this.sourceHeight / 2);
		int sourceBottom = Math.min(this.slice, this.sourceHeight / 2);

		this.blit(graphics, x, y, left, top, this.sourceX, this.sourceY, sourceLeft, sourceTop);
		this.blit(graphics, x + width - right, y, right, top,
				this.sourceX + this.sourceWidth - sourceRight, this.sourceY, sourceRight, sourceTop);
		this.blit(graphics, x, y + height - bottom, left, bottom,
				this.sourceX, this.sourceY + this.sourceHeight - sourceBottom, sourceLeft, sourceBottom);
		this.blit(graphics, x + width - right, y + height - bottom, right, bottom,
				this.sourceX + this.sourceWidth - sourceRight,
				this.sourceY + this.sourceHeight - sourceBottom, sourceRight, sourceBottom);

		int middleWidth = width - left - right;
		int middleHeight = height - top - bottom;
		int sourceMiddleWidth = this.sourceWidth - sourceLeft - sourceRight;
		int sourceMiddleHeight = this.sourceHeight - sourceTop - sourceBottom;

		if (middleWidth > 0) {
			this.blit(graphics, x + left, y, middleWidth, top,
					this.sourceX + sourceLeft, this.sourceY, sourceMiddleWidth, sourceTop);
			this.blit(graphics, x + left, y + height - bottom, middleWidth, bottom,
					this.sourceX + sourceLeft, this.sourceY + this.sourceHeight - sourceBottom,
					sourceMiddleWidth, sourceBottom);
		}

		if (middleHeight > 0) {
			this.blit(graphics, x, y + top, left, middleHeight,
					this.sourceX, this.sourceY + sourceTop, sourceLeft, sourceMiddleHeight);
			this.blit(graphics, x + width - right, y + top, right, middleHeight,
					this.sourceX + this.sourceWidth - sourceRight, this.sourceY + sourceTop,
					sourceRight, sourceMiddleHeight);
		}

		if (middleWidth > 0 && middleHeight > 0) {
			this.blit(graphics, x + left, y + top, middleWidth, middleHeight,
					this.sourceX + sourceLeft, this.sourceY + sourceTop, sourceMiddleWidth,
					sourceMiddleHeight);
		}
	}
}
