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

	public static final int TEXT_TITLE = 0xFFFFC24B;
	public static final int TEXT_PRIMARY = 0xFFF2F2F2;
	public static final int TEXT_SECONDARY = 0xFF9FA0A8;

	public static final int BAR_BG = 0xFF111116;
	public static final int BAR_BORDER = 0xFF3A3A44;

	public static final int TAB_ACTIVE_BG = 0xFF2E2E38;
	public static final int TAB_INACTIVE_BG = 0xFF1A1A1E;
	public static final int TAB_HOVER_BG = 0xFF3A3A46;
	public static final int TAB_BORDER = 0xFF3A3A44;
	public static final int TAB_ACTIVE_BORDER = 0xFFFFC24B;

	private GuiPalette() {
	}
}
