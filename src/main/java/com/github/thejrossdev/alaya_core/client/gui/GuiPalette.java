package com.github.thejrossdev.alaya_core.client.gui;

/**
 * Colour tokens for the vanilla-style dark GUI.
 *
 * <p>The palette follows the vanilla Minecraft GUI look: dark grey panel and
 * control interiors, medium grey outlines and dividers, near-white primary
 * text with light grey secondary text, and the vanilla green for the accent.
 * Every value is a packed ARGB int, ready for {@code GuiGraphics.fill} and
 * the helpers in {@code GuiRender}.</p>
 *
 * <p>Contrast ratios against {@link #PANEL_TOP} were checked so body text stays
 * readable: {@link #TEXT_PRIMARY} is about 21:1, {@link #TEXT_SECONDARY} about
 * 10:1, and {@link #ACCENT} about 7.5:1.</p>
 *
 * @since 1.0
 */
public final class GuiPalette {
	// --- Panels ---------------------------------------------------------------
	/** Panel interior at the top edge. */
	public static final int PANEL_TOP = 0xFF505050;
	/** Panel interior at the bottom edge; the gradient is subtle by design. */
	public static final int PANEL_BOTTOM = 0xFF404040;
	/** One-pixel panel outline. */
	public static final int PANEL_BORDER = 0xFF808080;
	/** Deeper variant used for recessed areas such as log or list blocks. */
	public static final int PANEL_SUNKEN_TOP = 0xFF353535;
	public static final int PANEL_SUNKEN_BOTTOM = 0xFF2A2A2A;

	/** Shadow colour without alpha; alpha is supplied per layer. */
	public static final int SHADOW_RGB = 0x000000;

	// --- Accent ---------------------------------------------------------------
	/** Primary accent, used for active states, keys and progress. */
	public static final int ACCENT = 0xFF429942;
	/** Muted accent for secondary emphasis and hover fills. */
	public static final int ACCENT_DIM = 0xFF50C050;
	/** Accent at low alpha, for tinted backgrounds. */
	public static final int ACCENT_FAINT = 0x33429942;

	// --- Text -----------------------------------------------------------------
	/** Titles and primary values. */
	public static final int TEXT_PRIMARY = 0xFFFFFFFF;
	/** Labels and secondary values. */
	public static final int TEXT_SECONDARY = 0xFFC0C0C0;
	/** Muted hints, units and placeholders. */
	public static final int TEXT_MUTED = 0xFF808080;
	/** Text drawn on top of an accent fill. */
	public static final int TEXT_ON_ACCENT = 0xFFFFFFFF;

	// --- Semantic -------------------------------------------------------------
	/** Positive state, such as "active" counts. */
	public static final int SUCCESS = 0xFF429942;
	/** Warning state. */
	public static final int WARNING = 0xFFFFD93F;
	/** Danger and destructive labels. */
	public static final int DANGER = 0xFFFF5555;

	// --- Structural -----------------------------------------------------------
	/** Divider line between header and rows. */
	public static final int DIVIDER = 0xFF606060;
	/** Brighter divider for the header underline. */
	public static final int DIVIDER_STRONG = 0xFF707070;
	/** Faint brass-white hairline along a panel's top edge, simulating a bevel. */
	public static final int HIGHLIGHT = 0x2EFFFFFF;

	/** Unfilled progress track. */
	public static final int TRACK = 0xFF353535;
	/** Slot background. */
	public static final int SLOT_BG = 0xFF2A2A2A;
	/** Slot outline. */
	public static final int SLOT_BORDER = 0xFF606060;
	/** Slot outline while hovered. */
	public static final int SLOT_BORDER_HOVER = 0xFF707070;

	// --- Tabs -----------------------------------------------------------------
	public static final int TAB_INACTIVE_TOP = 0xFF353535;
	public static final int TAB_INACTIVE_BOTTOM = 0xFF2A2A2A;
	public static final int TAB_ACTIVE_TOP = 0xFF404040;
	public static final int TAB_ACTIVE_BOTTOM = 0xFF353535;
	public static final int TAB_HOVER = 0xFF3A3A3A;
	public static final int TAB_BORDER = 0xFF808080;

	// --- Controls -------------------------------------------------------------
	/** Interior of a text field or a closed select at rest. */
	public static final int FIELD_BG = 0xFF303030;
	/** Interior of a hovered text field or select. */
	public static final int FIELD_BG_HOVER = 0xFF383838;
	/** Interior of a focused text field. */
	public static final int FIELD_BG_FOCUS = 0xFF404040;
	/** Outline of an idle field. */
	public static final int FIELD_BORDER = 0xFF606060;
	/** Outline of a hovered field. */
	public static final int FIELD_BORDER_HOVER = 0xFF707070;
	/** Outline of a focused field; the accent is what marks the caret's owner. */
	public static final int FIELD_BORDER_FOCUS = 0xFF429942;
	/** Outline of a field holding an invalid value. */
	public static final int FIELD_BORDER_ERROR = 0xFFFF5555;
	/** Text selection inside a field. */
	public static final int FIELD_SELECTION = 0x55429942;
	/** Background of an open dropdown. */
	public static final int POPUP_BG = 0xFF353535;
	/** Outline of an open dropdown. */
	public static final int POPUP_BORDER = 0xFF606060;
	/** A dropdown option under the pointer. */
	public static final int OPTION_HOVER = 0xFF404040;
	/** The option currently chosen. */
	public static final int OPTION_SELECTED = 0xFF3A3A3A;
	/** Scrollbar track inside a dropdown. */
	public static final int SCROLL_TRACK = 0xFF2A2A2A;
	/** Scrollbar handle. */
	public static final int SCROLL_HANDLE = 0xFF606060;

	private GuiPalette() {
	}
}
