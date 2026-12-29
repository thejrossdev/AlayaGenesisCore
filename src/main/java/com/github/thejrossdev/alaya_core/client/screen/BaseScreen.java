package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.github.thejrossdev.alaya_core.client.gui.widget.PanelComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.jetbrains.annotations.Nullable;

/**
 * The common contract of the mod's screens.
 *
 * <p>Where a component is a piece of interface and {@code GuiComponent} is what they
 * all share, a screen is a frame with pieces inside it. This interface describes
 * that frame: the panel around the content and the animation that opens it.</p>
 *
 * <p>It is an interface on purpose. Screens come in two flavours — container screens
 * that show slots and plain windows that do not — and Java allows only one of them to
 * extend a shared base class. Sharing the behaviour through an interface keeps both
 * flavours on the same footing and lets any screen be assembled from the same
 * components as everything else.</p>
 *
 * <p>A screen provides the frame and the geometry; everything else is drawn here.
 * The frame measures what it holds, so a screen can either keep the size it was
 * given or shrink to its content.</p>
 *
 * @since 1.0
 */
public interface BaseScreen {
	/** Duration of the open animation, in milliseconds. */
	int OPEN_DURATION = 220;
	/** Width of the column that holds the player model, in GUI pixels. */
	int MODEL_COLUMN_WIDTH = 74;
	/** Gap between the player model column and the frame. */
	int MODEL_COLUMN_GAP = 6;

	/**
	 * Returns the font used to measure and draw the content.
	 *
	 * @return the screen font
	 */
	Font font();

	/**
	 * Returns the frame the screen is drawn into.
	 *
	 * @return the frame
	 */
	PanelComponent frame();

	/**
	 * Returns the width of the frame.
	 *
	 * @return frame width in GUI pixels
	 */
	int panelWidth();

	/**
	 * Returns the height of the frame.
	 *
	 * @return frame height in GUI pixels
	 */
	int panelHeight();

	/**
	 * Returns the left edge of the frame.
	 *
	 * @return frame left edge in GUI pixels
	 */
	int panelLeft();

	/**
	 * Returns the top edge of the frame.
	 *
	 * @return frame top edge in GUI pixels
	 */
	int panelTop();

	/**
	 * Returns the moment the screen was opened, used by the open animation.
	 *
	 * @return the opening timestamp in milliseconds
	 */
	long openedAt();

	/**
	 * Returns the texture painted as the panel frame, or {@code null} for the gradient.
	 *
	 * @return the frame texture, or {@code null}
	 */
	default @Nullable GuiTexture frameTexture() {
		return null;
	}

	/**
	 * Returns whether the player model is drawn next to the frame.
	 *
	 * @return {@code true} when the player model is shown
	 */
	default boolean showsPlayerModel() {
		return false;
	}

	/**
	 * Returns the width the player model column takes away from the frame.
	 *
	 * @return the model column width in GUI pixels, zero when there is no model
	 */
	default int modelColumnWidth() {
		return this.showsPlayerModel() ? MODEL_COLUMN_WIDTH : 0;
	}

	/**
	 * Returns the eased open progress, for screens that animate their own decorations.
	 *
	 * @return progress in {@code [0, 1]}
	 */
	default float openAlpha() {
		return GuiAnim.easeOutQuint(GuiAnim.progress(this.openedAt(), OPEN_DURATION));
	}

	/**
	 * Applies the open animation alpha to a colour.
	 *
	 * @param color the source colour
	 * @return the colour faded by the current open progress
	 */
	default int animated(int color) {
		return GuiAnim.fade(color, this.openAlpha());
	}

	/**
	 * Paints the frame and the player model.
	 *
	 * <p>The frame itself grows out of the centre while the screen opens; the pieces
	 * inside it fade in with it.</p>
	 *
	 * @param graphics the draw context
	 * @param mouseX current mouse X
	 * @param mouseY current mouse Y
	 */
	default void renderFrame(GuiGraphics graphics, int mouseX, int mouseY) {
		float open = this.openAlpha();
		float scale = 0.95F + 0.05F * open;
		float alpha = Math.min(1.0F, open * 1.7F);

		int left = this.panelLeft();
		int top = this.panelTop();
		int width = this.panelWidth();
		int height = this.panelHeight();

		graphics.pose().pushPose();
		graphics.pose().translate(left + width / 2.0F, top + height / 2.0F, 0.0F);
		graphics.pose().scale(scale, scale, 1.0F);
		graphics.pose().translate(-(left + width / 2.0F), -(top + height / 2.0F), 0.0F);

		this.frame().background(this.frameTexture()).render(graphics, this.font(), left, top, width, alpha);

		graphics.pose().popPose();

		this.renderPlayerModel(graphics, mouseX, mouseY);
	}

	/**
	 * Draws the player model in the column next to the frame, facing the mouse.
	 *
	 * <p>Nothing is drawn when the screen does not show the model.</p>
	 *
	 * @param graphics the draw context
	 * @param mouseX current mouse X
	 * @param mouseY current mouse Y
	 */
	default void renderPlayerModel(GuiGraphics graphics, int mouseX, int mouseY) {
		if (!this.showsPlayerModel()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}

		int modelX = this.panelLeft() - MODEL_COLUMN_GAP - MODEL_COLUMN_WIDTH / 2;
		int modelY = this.panelTop() + this.panelHeight() / 2 + 28;

		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, modelX, modelY, 28,
				(float) modelX - mouseX, (float) (modelY - 36) - mouseY, minecraft.player);
	}
}
