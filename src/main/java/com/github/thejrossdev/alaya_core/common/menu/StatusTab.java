package com.github.thejrossdev.alaya_core.common.menu;

import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import net.minecraft.network.chat.Component;

/**
 * The tabs of the player status screen.
 *
 * <p>Ordered top-to-bottom as they are rendered by the tab buttons.
 * {@link #INVENTORY} is special: it is not backed by a container of its own,
 * it simply restores the vanilla player inventory menu.
 */
public enum StatusTab {
	/** Vanilla player inventory screen. */
	INVENTORY,
	/** Leveling stats tab. */
	LEVELING,
	/** Apothic Attributes tab (placeholder shell for now). */
	ATTRIBUTES;

	/** Translatable display name used for the screen title and the tab tooltip. */
	public Component displayName() {
		return Component.translatable(switch (this) {
			case INVENTORY -> TranslateKeys.TABS_INVENTORY;
			case LEVELING -> TranslateKeys.TABS_LEVELING;
			case ATTRIBUTES -> TranslateKeys.TABS_ATTRIBUTES;
		});
	}
}
