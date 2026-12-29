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
	/** Size of the field textures, in pixels. */
	public static final int FIELD_SIZE = 32;
	/** Size of the corner piece of the field textures, in pixels. */
	public static final int FIELD_SLICE = 8;
	/** Size of the checkbox plate textures, in pixels. */
	public static final int CHECKBOX_SIZE = 20;
	/** Size of the check mark texture, in pixels. */
	public static final int CHECK_SIZE = 20;
	/** Size of the chevron texture, in pixels. */
	public static final int CHEVRON_SIZE = 11;

	/** Body of the main panel, with rounded corners. */
	public static final ResourceLocation PANEL_BODY = Alaya_core.id("textures/gui/panel_body.png");
	/** Body of the recessed surface behind the content. */
	public static final ResourceLocation PANEL_SUNKEN = Alaya_core.id("textures/gui/panel_sunken.png");
	/** Slightly uneven hairline used for dividers. */
	public static final ResourceLocation DIVIDER = Alaya_core.id("textures/gui/divider.png");
	/** Recessed field behind a text input or a closed select. */
	public static final ResourceLocation INPUT_FIELD = Alaya_core.id("textures/gui/input_field.png");
	/** Elevated surface of an open dropdown. */
	public static final ResourceLocation POPUP = Alaya_core.id("textures/gui/popup.png");
	/** Fill of a hovered option inside a dropdown. */
	public static final ResourceLocation OPTION_HOVER = Alaya_core.id("textures/gui/option_hover.png");
	/** Checkbox plate while unchecked. */
	public static final ResourceLocation CHECKBOX_UNCHECKED = Alaya_core.id("textures/gui/checkbox_unchecked.png");
	/** Checkbox plate while checked. */
	public static final ResourceLocation CHECKBOX_CHECKED = Alaya_core.id("textures/gui/checkbox_checked.png");
	/** The tick drawn on a checked checkbox. */
	public static final ResourceLocation CHECK_MARK = Alaya_core.id("textures/gui/check_mark.png");
	/** Small downward arrow used by select fields. */
	public static final ResourceLocation CHEVRON_DOWN = Alaya_core.id("textures/gui/chevron_down.png");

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

	/**
	 * Returns the recessed field used behind a text input or a closed select.
	 *
	 * @return the field texture
	 */
	public static @NotNull GuiTexture inputField() {
		return GuiTexture.nineSlice(INPUT_FIELD, FIELD_SLICE, FIELD_SIZE, FIELD_SIZE);
	}

	/**
	 * Returns the elevated surface of an open dropdown.
	 *
	 * @return the popup texture
	 */
	public static @NotNull GuiTexture popup() {
		return GuiTexture.nineSlice(POPUP, FIELD_SLICE, FIELD_SIZE, FIELD_SIZE);
	}

	/**
	 * Returns the fill of a hovered option inside a dropdown.
	 *
	 * @return the option highlight texture
	 */
	public static @NotNull GuiTexture optionHover() {
		return GuiTexture.nineSlice(OPTION_HOVER, 3, 16, 16);
	}

	/**
	 * Returns the checkbox plate of an unchecked box.
	 *
	 * @return the unchecked plate texture
	 */
	public static @NotNull GuiTexture checkboxUnchecked() {
		return GuiTexture.stretch(CHECKBOX_UNCHECKED, CHECKBOX_SIZE, CHECKBOX_SIZE);
	}

	/**
	 * Returns the checkbox plate of a checked box.
	 *
	 * @return the checked plate texture
	 */
	public static @NotNull GuiTexture checkboxChecked() {
		return GuiTexture.stretch(CHECKBOX_CHECKED, CHECKBOX_SIZE, CHECKBOX_SIZE);
	}

	/**
	 * Returns the tick drawn on a checked checkbox.
	 *
	 * @return the check mark texture
	 */
	public static @NotNull GuiTexture checkMark() {
		return GuiTexture.stretch(CHECK_MARK, CHECK_SIZE, CHECK_SIZE);
	}

	/**
	 * Returns the downward arrow shown on a select field.
	 *
	 * @return the chevron texture
	 */
	public static @NotNull GuiTexture chevronDown() {
		return GuiTexture.stretch(CHEVRON_DOWN, CHEVRON_SIZE, CHEVRON_SIZE);
	}
}
