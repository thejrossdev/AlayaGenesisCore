package com.github.thejrossdev.alaya_core.common.menu;

import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import net.minecraft.network.chat.Component;

/**
 * The tabs of the player status screen.
 *
 * <p>Ordered top-to-bottom as they are rendered by the tab buttons.
 * {@link #INVENTORY} is special: it is not backed by a container of its own,
 * it simply restores the vanilla player inventory menu.</p>
 *
 * <p>{@link #WIDGETS} is a development gallery. It holds no player data: it lists the
 * interactive controls the interface is built from so they can be exercised in the game.</p>
 *
 * @since 1.0
 */
public enum StatusTab {
	/** Vanilla player inventory screen. */
	INVENTORY,
	/** Leveling stats tab. */
	LEVELING;
	/** Gallery of the interface controls. */
//	WIDGETS;

	/**
	 * Returns the translatable display name used for the screen title and the tab tooltip.
	 *
	 * @return the display name
	 */
	public Component displayName() {
		return Component.translatable(switch (this) {
			case INVENTORY -> TranslateKeys.TABS_INVENTORY;
			case LEVELING -> TranslateKeys.TABS_LEVELING;
//			case WIDGETS -> TranslateKeys.TABS_WIDGETS;
		});
	}
}
