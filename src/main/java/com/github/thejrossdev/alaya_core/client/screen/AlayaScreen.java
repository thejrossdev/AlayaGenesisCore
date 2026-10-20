package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.github.thejrossdev.alaya_core.client.gui.widget.HeaderComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.PanelComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StackLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The common contract of the mod's screens.
 *
 * <p>Where a component is a piece of interface and {@link GuiComponent} is what they
 * all share, a screen is a frame with a stack of pieces inside it. This interface
 * describes that frame: the panel around the content, the header band, the recessed
 * surface the content sits on and the animation that opens the whole thing.</p>
 *
 * <p>It is an interface on purpose. Screens come in two flavours — container screens
 * that show slots and plain ones that do not — and Java allows only one of them to
 * extend a shared base class. Sharing the behaviour through an interface keeps both
 * flavours on the same footing and lets any screen be assembled from the same
 * components as everything else.</p>
 *
 * <p>A screen provides the pieces and the geometry; everything else — the frame, the
 * header, the surface, the content and the optional player model — is drawn here.
 * The layout follows the panel: the content column keeps a fixed margin from the
 * panel edge, and a screen that shows the player model gives part of that width away
 * to the model column.</p>
 *
 * @since 1.0
 */
public interface AlayaScreen {
	/** Margin between the panel edge and the content column, in GUI pixels. */
	int CONTENT_MARGIN = 10;
	/** Vertical position of the content column, below the header band. */
	int CONTENT_TOP = 40;
	/** Space kept free between the content column and the bottom of the panel. */
	int CONTENT_BOTTOM_MARGIN = 22;
	/** Extra space around the recessed surface that holds the content. */
	int SURFACE_PADDING = 5;
	/** Width of the column that holds the player model, in GUI pixels. */
	int MODEL_COLUMN_WIDTH = 74;
	/** Gap between the player model column and the content column. */
	int MODEL_COLUMN_GAP = 6;
	/** Duration of the open animation, in milliseconds. */
	int OPEN_DURATION = 220;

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
	 * Returns the stack the content is assembled in.
	 *
	 * @return the content stack
	 */
	StackLayout contentStack();

	/**
	 * Returns the width of the panel.
	 *
	 * @return panel width in GUI pixels
	 */
	int panelWidth();

	/**
	 * Returns the height of the panel.
	 *
	 * @return panel height in GUI pixels
	 */
	int panelHeight();

	/**
	 * Returns the left edge of the panel.
	 *
	 * @return panel left edge in GUI pixels
	 */
	int panelLeft();

	/**
	 * Returns the top edge of the panel.
	 *
	 * @return panel top edge in GUI pixels
	 */
	int panelTop();

	/**
	 * Returns the moment the screen was opened, used by the open animation.
	 *
	 * @return the opening timestamp in milliseconds
	 */
	long openedAt();

	/**
	 * Returns the icon shown in the header band.
	 *
	 * @return the header icon
	 */
	ItemStack headerIcon();

	/**
	 * Returns the header title, or {@code null} for a screen without a header.
	 *
	 * @return the header title, or {@code null}
	 */
	default @Nullable Component headerTitle() {
		return null;
	}

	/**
	 * Returns the right-aligned header status, such as the current level.
	 *
	 * @return the header status, or {@code null}
	 */
	default @Nullable Component headerStatus() {
		return null;
	}

	/**
	 * Returns the texture painted as the panel frame, or {@code null} for the gradient.
	 *
	 * @return the frame texture, or {@code null}
	 */
	default @Nullable GuiTexture frameTexture() {
		return null;
	}

	/**
	 * Returns the texture painted as the recessed surface, or {@code null} for the
	 * gradient.
	 *
	 * @return the surface texture, or {@code null}
	 */
	default @Nullable GuiTexture contentTexture() {
		return null;
	}

	/**
	 * Returns whether the player model is drawn in the left column.
	 *
	 * <p>Screens that do not show the model give the whole width to the content
	 * column, so the offsets follow the model automatically.</p>
	 *
	 * @return {@code true} when the player model is shown
	 */
	default boolean showsPlayerModel() {
		return false;
	}

	/**
	 * Returns the width the player model column takes away from the content.
	 *
	 * @return the model column width in GUI pixels, zero when there is no model
	 */
	default int modelColumnWidth() {
		return this.showsPlayerModel() ? MODEL_COLUMN_WIDTH + MODEL_COLUMN_GAP : 0;
	}

	/**
	 * Returns the left edge of the content column.
	 *
	 * @return content left edge in GUI pixels
	 */
	default int contentX() {
		return this.panelLeft() + CONTENT_MARGIN + this.modelColumnWidth();
	}

	/**
	 * Returns the width of the content column.
	 *
	 * @return content width in GUI pixels
	 */
	default int contentWidth() {
		return this.panelWidth() - CONTENT_MARGIN * 2 - this.modelColumnWidth();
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
	 * Paints the frame, the header, the recessed surface and the content.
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

		this.frame().background(this.frameTexture())
				.render(graphics, this.font(), left, top, width, height, alpha);

		graphics.pose().popPose();

		this.renderHeader(graphics, alpha);
		this.renderContentSurface(graphics, alpha);
		this.renderPlayerModel(graphics, mouseX, mouseY);
		this.renderContent(graphics, alpha);
	}

	/**
	 * Draws the header band at the top of the panel.
	 *
	 * @param graphics the draw context
	 * @param alpha animation alpha
	 */
	default void renderHeader(GuiGraphics graphics, float alpha) {
		Component title = this.headerTitle();

		if (title == null) {
			return;
		}

		HeaderComponent header = new HeaderComponent(title, this.headerIcon())
				.status(this.headerStatus());
		header.render(graphics, this.font(), this.panelLeft() + CONTENT_MARGIN,
				this.panelTop() + 3, this.panelWidth() - CONTENT_MARGIN * 2, alpha);
	}

	/**
	 * Draws the recessed surface behind the content column.
	 *
	 * @param graphics the draw context
	 * @param alpha animation alpha
	 */
	default void renderContentSurface(GuiGraphics graphics, float alpha) {
		PanelComponent.renderSunken(graphics, this.contentX() - SURFACE_PADDING,
				this.panelTop() + CONTENT_TOP - 6,
				this.contentWidth() + SURFACE_PADDING * 2,
				this.panelHeight() - CONTENT_TOP - CONTENT_BOTTOM_MARGIN,
				alpha, this.contentTexture());
	}

	/**
	 * Draws the player model in the left column, facing the mouse.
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

		int modelX = this.panelLeft() + CONTENT_MARGIN + MODEL_COLUMN_WIDTH / 2;
		int modelY = this.panelTop() + 72;

		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, modelX, modelY, 28,
				(float) modelX - mouseX, (float) (modelY - 36) - mouseY, minecraft.player);
	}

	/**
	 * Paints the content column.
	 *
	 * @param graphics the draw context
	 * @param alpha animation alpha
	 */
	default void renderContent(GuiGraphics graphics, float alpha) {
		this.contentStack().render(graphics, this.font(), this.contentX(),
				this.panelTop() + CONTENT_TOP, this.contentWidth(), alpha);
	}
}
