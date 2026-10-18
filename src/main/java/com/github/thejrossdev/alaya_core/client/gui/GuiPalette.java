package com.github.thejrossdev.alaya_core.client.gui;

/**
 * Colour constants shared by the player status screens.
 *
 * <p>All values are packed ARGB ints compatible with {@code GuiGraphics.fill}.
 */
public final class GuiPalette {
	public static final int PANEL_BG = 0xFF1B1B20;
	public static final int PANEL_BORDER = 0xFF3A3A44;

	public static final int ACCENT = 0xFFFFC24B;
	public static final int ACCENT_DARK = 0xFFC7902A;

	// Text colours are tuned for the vanilla container-grey panel (0xFFC6C6C6).
	public static final int TEXT_TITLE = 0xFF9A6A00;
	public static final int TEXT_PRIMARY = 0xFF404040;
	public static final int TEXT_SECONDARY = 0xFF5B5B5B;

	public static final int BAR_BG = 0xFF111116;
	public static final int BAR_BORDER = 0xFF3A3A44;

	public static final int SCROLL_TRACK_BG = 0xFF8B8B8B;
	public static final int SCROLL_TRACK_HIGHLIGHT = 0xFFFFFFFF;
	public static final int SCROLL_TRACK_SHADOW = 0xFF373737;

	public static final int TAB_ACTIVE_BG = 0xFF2E2E38;
	public static final int TAB_INACTIVE_BG = 0xFF1A1A1E;
	public static final int TAB_HOVER_BG = 0xFF3A3A46;
	public static final int TAB_BORDER = 0xFF3A3A44;
	public static final int TAB_ACTIVE_BORDER = 0xFFFFC24B;

	private GuiPalette() {
	}
}
