package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.widget.StackLayout;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a single tab of the status window shows.
 *
 * <p>A view is not a screen: it is the content of one tab. The window that hosts it
 * draws the frame, the header and the tab column, and asks the view for the pieces
 * in between. A view can therefore be reused by any window, and a window can show
 * any view without knowing what is inside it.</p>
 *
 * <p>The pieces are held in a {@link StackLayout}, so a view is written as a list of
 * components and the window measures it.</p>
 *
 * @since 1.0
 */
public interface BaseView {
	/**
	 * Returns the icon shown in the header band.
	 *
	 * @return the header icon
	 */
	ItemStack headerIcon();

	/**
	 * Returns the title shown in the header band.
	 *
	 * @return the header title
	 */
	Component headerTitle();

	/**
	 * Returns the right-aligned status in the header band.
	 *
	 * @return the header status, or {@code null}
	 */
	@Nullable
	Component headerStatus();

	/**
	 * Returns the pieces of the view.
	 *
	 * @return the content stack
	 */
	StackLayout content();

	/**
	 * Returns whether the player model is shown next to the content.
	 *
	 * @return {@code true} when the player model is shown
	 */
	default boolean showsPlayerModel() {
		return false;
	}

	/**
	 * Returns whether the window shrinks to the size of this view.
	 *
	 * <p>With the flag on, the frame is as wide and as tall as the pieces need; with
	 * it off, the frame keeps the width the window gives it.</p>
	 *
	 * @return {@code true} when the window fits the content
	 */
	default boolean fitsContent() {
		return false;
	}

	/**
	 * Rebuilds the pieces of the view from the current data.
	 *
	 * <p>Called whenever the window opens or the data changes; implementations clear
	 * their stack first.</p>
	 */
	void refresh();
}
