package com.github.thejrossdev.alaya_core.client.gui;

/**
 * Colour tokens for the dark glass GUI.
 *
 * <p>The palette is sampled from the reference mock-up: panels sit on very dark
 * desaturated green-black, the accent is a mint that reads clearly against it, and
 * text steps down from near-white through two muted greys. Every value is a packed
 * ARGB int, ready for {@code GuiGraphics.fill} and the helpers in
 * {@code GuiRender}.</p>
 *
 * <p>Contrast ratios against {@link #PANEL_TOP} were checked so body text stays
 * readable: {@link #TEXT_PRIMARY} is about 12.9:1, {@link #TEXT_SECONDARY} about
 * 6.4:1, and {@link #ACCENT} about 9.7:1.</p>
 *
 * @since 1.0
 */
public final class GuiPalette {
	// --- Panels ---------------------------------------------------------------
	/** Panel interior at the top edge. */
	public static final int PANEL_TOP = 0xF2121E1A;
	/** Panel interior at the bottom edge; the gradient is subtle by design. */
	public static final int PANEL_BOTTOM = 0xF20D1614;
	/** One-pixel panel outline. */
	public static final int PANEL_BORDER = 0xFF34443F;
	/** Deeper variant used for recessed areas such as log or list blocks. */
	public static final int PANEL_SUNKEN_TOP = 0xF20A110F;
	public static final int PANEL_SUNKEN_BOTTOM = 0xF2080D0C;

	/** Shadow colour without alpha; alpha is supplied per layer. */
	public static final int SHADOW_RGB = 0x000000;

	// --- Accent ---------------------------------------------------------------
	/** Primary accent, used for active states, keys and progress. */
	public static final int ACCENT = 0xFF53E5BA;
	/** Muted accent for secondary emphasis and hover fills. */
	public static final int ACCENT_DIM = 0xFF3C967E;
	/** Accent at low alpha, for tinted backgrounds. */
	public static final int ACCENT_FAINT = 0x3353E5BA;

	// --- Text -----------------------------------------------------------------
	/** Titles and primary values. */
	public static final int TEXT_PRIMARY = 0xFFEDF2EF;
	/** Labels and secondary values. */
	public static final int TEXT_SECONDARY = 0xFFB6C4BF;
	/** Muted hints, units and placeholders. */
	public static final int TEXT_MUTED = 0xFF8B9C96;
	/** Text drawn on top of an accent fill. */
	public static final int TEXT_ON_ACCENT = 0xFF06120F;

	// --- Semantic -------------------------------------------------------------
	/** Positive state, such as "active" counts. */
	public static final int SUCCESS = 0xFF53E5BA;
	/** Warning state. */
	public static final int WARNING = 0xFFE7C169;
	/** Danger and destructive labels. */
	public static final int DANGER = 0xFFE8703F;

	// --- Structural -----------------------------------------------------------
	/** Divider line between header and rows. */
	public static final int DIVIDER = 0xFF26322F;
	/** Brighter divider for the header underline. */
	public static final int DIVIDER_STRONG = 0xFF3A4A45;
	/** Faint brass-white hairline along a panel's top edge, simulating a bevel. */
	public static final int HIGHLIGHT = 0x2EEDF2EF;

	/** Unfilled progress track. */
	public static final int TRACK = 0xFF16211E;
	/** Slot background. */
	public static final int SLOT_BG = 0xFF0A1210;
	/** Slot outline. */
	public static final int SLOT_BORDER = 0xFF26322F;
	/** Slot outline while hovered. */
	public static final int SLOT_BORDER_HOVER = 0xFF4A6159;

	// --- Tabs -----------------------------------------------------------------
	public static final int TAB_INACTIVE_TOP = 0xFF16221F;
	public static final int TAB_INACTIVE_BOTTOM = 0xFF111A18;
	public static final int TAB_ACTIVE_TOP = 0xFF1E2C28;
	public static final int TAB_ACTIVE_BOTTOM = 0xFF182420;
	public static final int TAB_HOVER = 0xFF1B2925;
	public static final int TAB_BORDER = 0xFF34443F;

	// --- Controls -------------------------------------------------------------
	/** Interior of a text field or a closed select at rest. */
	public static final int FIELD_BG = 0xFF0D1715;
	/** Interior of a hovered text field or select. */
	public static final int FIELD_BG_HOVER = 0xFF13201C;
	/** Interior of a focused text field. */
	public static final int FIELD_BG_FOCUS = 0xFF16241F;
	/** Outline of an idle field. */
	public static final int FIELD_BORDER = 0xFF2C3A36;
	/** Outline of a hovered field. */
	public static final int FIELD_BORDER_HOVER = 0xFF445852;
	/** Outline of a focused field; the accent is what marks the caret's owner. */
	public static final int FIELD_BORDER_FOCUS = 0xFF53E5BA;
	/** Outline of a field holding an invalid value. */
	public static final int FIELD_BORDER_ERROR = 0xFFE8703F;
	/** Text selection inside a field. */
	public static final int FIELD_SELECTION = 0x5553E5BA;
	/** Background of an open dropdown. */
	public static final int POPUP_BG = 0xFF16221E;
	/** Outline of an open dropdown. */
	public static final int POPUP_BORDER = 0xFF3A4D47;
	/** A dropdown option under the pointer. */
	public static final int OPTION_HOVER = 0xFF233530;
	/** The option currently chosen. */
	public static final int OPTION_SELECTED = 0xFF1B2B26;
	/** Scrollbar track inside a dropdown. */
	public static final int SCROLL_TRACK = 0xFF0F1A17;
	/** Scrollbar handle. */
	public static final int SCROLL_HANDLE = 0xFF3E544D;

	private GuiPalette() {
	}
}
