package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.button.PlayerStatusTabButton;
import com.github.thejrossdev.alaya_core.client.gui.widget.PanelComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StackLayout;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModPayloadHandlers;
import com.github.thejrossdev.alaya_core.network.SwitchStatusTabPacket;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Base screen for the tabbed player status UI, assembled from widget components.
 *
 * <p>The screen itself owns no drawing primitives any more: it positions a
 * {@link PanelComponent}-style surface, keeps the content stack, and runs the open
 * animation. Everything visible is a piece that can be reused in another screen.</p>
 *
 * <p>The frame, the header, the recessed surface and the content are drawn by
 * {@link AlayaScreen}, which every screen of the mod shares; this class adds what is
 * specific to a container screen: the menu, the tab buttons and the packets that
 * switch between the tabs.</p>
 *
 * @since 1.0
 */
public abstract class AlayaContainerScreen<C extends AbstractContainerMenu> extends AbstractContainerScreen<C>
		implements AlayaScreen {
	/** Panel size in GUI pixels. */
	protected static final int PANEL_WIDTH = 208;
	protected static final int PANEL_HEIGHT = 152;
	protected static final float CORNER_RADIUS = 9.0F;

	/** Content stack; subclasses fill it. */
	protected final StackLayout contentStack = new StackLayout(5);

	/** The frame the whole screen is drawn into. */
	private final PanelComponent frame = new PanelComponent(new StackLayout(0))
			.radius(CORNER_RADIUS)
			.shadow(5, 0.55F);

	private final long openedAt = Util.getMillis();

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
	 * Fills {@link #contentStack} with the pieces for this tab.
	 *
	 * <p>Called from {@link #init()} and again whenever values change, so implementations
	 * must clear the stack first.</p>
	 */
	protected abstract void buildContent();

	/** Adds the tab buttons; called after {@link #leftPos}/{@link #topPos} are known. */
	protected abstract void addStatusTabs();

	/**
	 * Icon shown in the panel header.
	 *
	 * @return the header icon
	 */
	@Override
	public abstract ItemStack headerIcon();

	/**
	 * Header title text, defaulting to the screen title.
	 *
	 * @return the header title
	 */
	@Override
	public Component headerTitle() {
		return getTitle();
	}

	@Override
	public Font font() {
		return this.font;
	}

	@Override
	public PanelComponent frame() {
		return this.frame;
	}

	@Override
	public StackLayout contentStack() {
		return this.contentStack;
	}

	@Override
	public int panelWidth() {
		return this.imageWidth;
	}

	@Override
	public int panelHeight() {
		return this.imageHeight;
	}

	@Override
	public int panelLeft() {
		return this.leftPos;
	}

	@Override
	public int panelTop() {
		return this.topPos;
	}

	@Override
	public long openedAt() {
		return this.openedAt;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		renderFrame(graphics, mouseX, mouseY);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		// The frame is painted in renderFrame; nothing vanilla remains.
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// All text is drawn by the content stack in screen coordinates.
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
}
