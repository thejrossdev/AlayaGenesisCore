package com.github.thejrossdev.alaya_core.client.gui;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * The GUI textures shipped with the mod.
 *
 * <p>Every file lives under {@code assets/alaya_core/textures/gui/}. The constants
 * name the files, the factory methods turn them into ready-to-use
 * {@link GuiTexture} instances with the right size and scaling mode, so a component
 * never has to repeat the dimensions of the asset it draws.</p>
 *
 * <p>The panel textures are nine-sliced: their corners carry the rounded shape and
 * their interior the gradient, so the same file serves a small popup and the full
 * status panel.</p>
 *
 * <p>These are standalone textures rather than atlas sprites, so their locations
 * point straight at the file below {@code textures/}.</p>
 *
 * @since 1.0
 */
public final class GuiTextures {
	/** Size of the panel textures, in pixels. */
	public static final int PANEL_SIZE = 48;
	/** Size of the corner piece of the panel textures, in pixels. */
	public static final int PANEL_SLICE = 12;
	/** Size of the divider texture, in pixels. */
	public static final int DIVIDER_SIZE = 8;

	/** Body of the main panel, with rounded corners. */
	public static final ResourceLocation PANEL_BODY = Alaya_core.id("textures/gui/panel_body.png");
	/** Body of the recessed surface behind the content. */
	public static final ResourceLocation PANEL_SUNKEN = Alaya_core.id("textures/gui/panel_sunken.png");
	/** Slightly uneven hairline used for dividers. */
	public static final ResourceLocation DIVIDER = Alaya_core.id("textures/gui/divider.png");

	private GuiTextures() {
	}

	/**
	 * Returns the body of the main panel.
	 *
	 * @return the panel body texture
	 */
	public static @NotNull GuiTexture panelBody() {
		return GuiTexture.nineSlice(PANEL_BODY, PANEL_SLICE, PANEL_SIZE, PANEL_SIZE);
	}

	/**
	 * Returns the body of the recessed surface behind the content.
	 *
	 * @return the sunken panel texture
	 */
	public static @NotNull GuiTexture panelSunken() {
		return GuiTexture.nineSlice(PANEL_SUNKEN, PANEL_SLICE, PANEL_SIZE, PANEL_SIZE);
	}

	/**
	 * Returns the hairline used for dividers.
	 *
	 * @return the divider texture
	 */
	public static @NotNull GuiTexture divider() {
		return GuiTexture.stretch(DIVIDER, 0, 0, DIVIDER_SIZE, 1, DIVIDER_SIZE, 1);
	}
}
