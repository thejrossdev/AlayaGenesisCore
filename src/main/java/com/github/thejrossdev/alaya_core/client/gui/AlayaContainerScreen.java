package com.github.thejrossdev.alaya_core.client.gui;

import com.github.thejrossdev.alaya_core.client.gui.button.PlayerStatusTabButton;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.github.thejrossdev.alaya_core.client.gui.widget.HeaderComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.PanelComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.ProgressRowComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.RingComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StackLayout;
import com.github.thejrossdev.alaya_core.client.gui.widget.StatRowComponent;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModPayloadHandlers;
import com.github.thejrossdev.alaya_core.network.SwitchStatusTabPacket;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Base screen for the tabbed player status UI, assembled from widget components.
 *
 * <p>The screen itself owns no drawing primitives any more: it positions a
 * {@link PanelComponent}-style surface, keeps the content stack, and runs the open
 * animation. Everything visible is a piece that can be reused in another screen.</p>
 *
 * @since 1.0
 */
public abstract class AlayaContainerScreen<C extends AbstractContainerMenu> extends AbstractContainerScreen<C> {
	/** Panel size in GUI pixels. */
	protected static final int PANEL_WIDTH = 208;
	protected static final int PANEL_HEIGHT = 152;
	protected static final float CORNER_RADIUS = 9.0F;

	/** Left column holding the player model. */
	protected static final int MODEL_COLUMN_WIDTH = 74;

	/** Right content column. */
	protected static final int CONTENT_X = MODEL_COLUMN_WIDTH + 6;
	protected static final int CONTENT_TOP = 40;
	protected static final int CONTENT_RIGHT_PADDING = 12;

	private static final int OPEN_DURATION = 220;

	private final long openedAt = Util.getMillis();

	/** Content stack for the right column; subclasses fill it. */
	protected final StackLayout content = new StackLayout(5);

	/** The frame the whole screen is drawn into. */
	private final PanelComponent frame = new PanelComponent(new StackLayout(0))
			.radius(CORNER_RADIUS)
			.shadow(5, 0.55F);

	protected AlayaContainerScreen(C container, Inventory playerInventory, Component title) {
		super(container, playerInventory, title);
		this.imageWidth = PANEL_WIDTH;
		this.imageHeight = PANEL_HEIGHT;
	}

	@Override
	protected void init() {
		super.init();
		buildContent();
		addStatusTabs();
	}

	/**
	 * Fills {@link #content} with the pieces for this tab.
	 *
	 * <p>Called from {@link #init()} and again whenever values change, so implementations
	 * must clear the stack first.</p>
	 */
	protected abstract void buildContent();

	/** Adds the tab buttons; called after {@link #leftPos}/{@link #topPos} are known. */
	protected abstract void addStatusTabs();

	/** Icon shown in the panel header. */
	protected abstract ItemStack headerIcon();

	/** Header title text, defaulting to the screen title. */
	protected Component headerTitle() {
		return getTitle();
	}

	/** Optional right-aligned header status, such as the current level. */
	protected Component headerStatus() {
		return null;
	}

	/**
	 * Texture painted as the panel frame, or {@code null} for the flat gradient.
	 *
	 * <p>Subclasses can return a nine-sliced texture here to give the frame a
	 * material instead of a flat gradient.</p>
	 *
	 * @return the frame texture, or {@code null}
	 */
	protected @Nullable GuiTexture frameTexture() {
		return null;
	}

	/**
	 * Texture painted as the recessed content surface, or {@code null} for the
	 * flat gradient.
	 *
	 * @return the content texture, or {@code null}
	 */
	protected @Nullable GuiTexture contentTexture() {
		return null;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		renderFrame(graphics, mouseX, mouseY);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	/**
	 * Paints shadow, panel body, header and the recessed content surface, scaled and
	 * faded by the open animation.
	 *
	 * @param graphics the draw context
	 * @param mouseX current mouse X
	 * @param mouseY current mouse Y
	 */
	private void renderFrame(GuiGraphics graphics, int mouseX, int mouseY) {
		float open = GuiAnim.easeOutQuint(GuiAnim.progress(this.openedAt, OPEN_DURATION));
		float scale = 0.95F + 0.05F * open;
		float alpha = Math.min(1.0F, open * 1.7F);

		graphics.pose().pushPose();
		graphics.pose().translate(leftPos + imageWidth / 2.0F, topPos + imageHeight / 2.0F, 0.0F);
		graphics.pose().scale(scale, scale, 1.0F);
		graphics.pose().translate(-(leftPos + imageWidth / 2.0F), -(topPos + imageHeight / 2.0F), 0.0F);

		this.frame.background(frameTexture())
				.render(graphics, this.font, leftPos, topPos, imageWidth, imageHeight, alpha);

		graphics.pose().popPose();

		renderHeader(graphics, alpha);
		renderContentSurface(graphics, alpha);
		renderModel(graphics, mouseX, mouseY);
		renderContent(graphics, alpha);
	}

	/**
	 * Draws the header component at the top of the panel.
	 *
	 * @param graphics the draw context
	 * @param alpha animation alpha
	 */
	private void renderHeader(GuiGraphics graphics, float alpha) {
		HeaderComponent header = new HeaderComponent(headerTitle(), headerIcon()).status(headerStatus());
		header.render(graphics, this.font, leftPos + 10, topPos + 3,
				imageWidth - 20, alpha);
	}

	/**
	 * Draws the recessed surface behind the right column.
	 *
	 * @param graphics the draw context
	 * @param alpha animation alpha
	 */
	private void renderContentSurface(GuiGraphics graphics, float alpha) {
		int x = leftPos + CONTENT_X - 5;
		int y = topPos + CONTENT_TOP - 6;
		int width = imageWidth - CONTENT_X - CONTENT_RIGHT_PADDING + 10;
		int height = imageHeight - CONTENT_TOP - 22;

		PanelComponent.renderSunken(graphics, x, y, width, height, alpha, contentTexture());
	}

	/**
	 * Draws the player model in the left column, facing the mouse.
	 *
	 * @param graphics the draw context
	 * @param mouseX current mouse X
	 * @param mouseY current mouse Y
	 */
	private void renderModel(GuiGraphics graphics, int mouseX, int mouseY) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}

		int modelX = leftPos + MODEL_COLUMN_WIDTH / 2;
		int modelY = topPos + 72;

		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, modelX, modelY, 28,
				(float) modelX - mouseX, (float) (modelY - 36) - mouseY, minecraft.player);
	}

	/**
	 * Paints the right column stack with the open animation applied.
	 *
	 * @param graphics the draw context
	 * @param alpha animation alpha
	 */
	protected void renderContent(GuiGraphics graphics, float alpha) {
		this.content.render(graphics, this.font,
				leftPos + CONTENT_X, topPos + CONTENT_TOP,
				contentWidth(), alpha);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		// The frame is painted in renderFrame; nothing vanilla remains.
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// All text is drawn by the content stack in screen coordinates.
	}

	/** Usable width of the content column. */
	protected int contentWidth() {
		return imageWidth - CONTENT_X - CONTENT_RIGHT_PADDING;
	}

	/**
	 * Creates a tab button at the standard right-hand tab column.
	 *
	 * @param tab the tab this button switches to
	 * @param selected whether this tab is the open one
	 * @param index zero-based position in the column
	 */
	protected void addTabButton(StatusTab tab, boolean selected, int index) {
		addRenderableWidget(new PlayerStatusTabButton(tab, selected, imageWidth + 2, 6 + index * 26,
				() -> leftPos, () -> topPos, button -> switchTo(tab)));
	}

	/**
	 * Switches to another tab, restoring the vanilla inventory when needed.
	 *
	 * @param tab the destination tab
	 */
	protected void switchTo(StatusTab tab) {
		if (tab == StatusTab.INVENTORY) {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.player != null) {
				minecraft.player.containerMenu = minecraft.player.inventoryMenu;
				minecraft.setScreen(new InventoryScreen(minecraft.player));
			}
		}
		ModPayloadHandlers.INSTANCE.sendToServer(new SwitchStatusTabPacket(tab));
	}

	/**
	 * Eased open progress, for screens that animate their own decorations.
	 *
	 * @return progress in {@code [0, 1]}
	 */
	protected float openAlpha() {
		return GuiAnim.easeOutQuint(GuiAnim.progress(this.openedAt, OPEN_DURATION));
	}

	/**
	 * Applies the open animation alpha to a colour.
	 *
	 * @param color the source colour
	 * @return the colour faded by the current open progress
	 */
	protected int animated(int color) {
		return GuiAnim.fade(color, openAlpha());
	}
}
