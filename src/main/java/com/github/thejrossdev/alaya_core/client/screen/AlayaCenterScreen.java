package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.GuiTextures;
import com.github.thejrossdev.alaya_core.client.gui.ScreenTabs;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.github.thejrossdev.alaya_core.client.gui.widget.HeaderComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.PanelComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StackLayout;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The window of the player status, opened by a tab.
 *
 * <p>The window is a plain client screen: it is not tied to a menu, so it can be
 * opened from the inventory, from the key binding or from anywhere else. What it
 * shows is a {@link BaseView} — the content of the tab that is open — and the tab
 * column on the right switches between them.</p>
 *
 * <p>The frame, the header band and the surface the content sits on are components
 * as well, so the window is only a frame around pieces and a place to put the
 * buttons.</p>
 *
 * @since 1.0
 */
public class AlayaCenterScreen extends Screen implements BaseScreen {
	/** Width of the frame when the view does not fit its content. */
	private static final int FRAME_WIDTH = 208;
	/** Inner padding of the frame, in GUI pixels. */
	private static final int FRAME_PADDING = 10;
	/** Gap between the header band and the surface, in GUI pixels. */
	private static final int CONTENT_GAP = 5;
	/** Inner padding of the surface, in GUI pixels. */
	private static final int SURFACE_PADDING = 6;

	private final StackLayout frameContent = new StackLayout(CONTENT_GAP);
	private final PanelComponent frame = new PanelComponent(this.frameContent)
			.padding(FRAME_PADDING)
			.radius(9.0F)
			.shadow(5, 0.55F)
			.background(GuiTextures.panelBody());

	private final long openedAt = Util.getMillis();

	private StatusTab tab;
	private BaseView view;

	/**
	 * Opens the status window on a tab.
	 *
	 * @param tab the tab to show
	 */
	public AlayaCenterScreen(StatusTab tab) {
		super(tab.displayName());
		this.tab = tab;
		this.view = viewFor(tab);
	}

	/**
	 * Creates the view that belongs to a tab.
	 *
	 * <p>The inventory tab has no view of its own: pressing it hands the player back
	 * to the vanilla inventory, so the window never shows one.</p>
	 *
	 * @param tab the tab
	 * @return the view of the tab
	 */
	private static BaseView viewFor(StatusTab tab) {
		return switch (tab) {
			case LEVELING -> new LevelingView();
			case INVENTORY -> new LevelingView();
		};
	}

	@Override
	protected void init() {
		super.init();
		this.rebuild();
		this.addTabButtons();
	}

	/**
	 * Rebuilds the pieces of the frame from the current view.
	 */
	private void rebuild() {
		this.view.refresh();

		HeaderComponent header = new HeaderComponent(this.view.headerTitle(), this.view.headerIcon())
				.status(this.view.headerStatus());
		PanelComponent surface = new PanelComponent(this.view.content())
				.padding(SURFACE_PADDING)
				.radius(7.0F)
				.sunken(true)
				.fitContent(true)
				.background(GuiTextures.panelSunken());

		this.frameContent.clear();
		this.frameContent.add(header);
		this.frameContent.add(surface);
		this.frame.fitContent(this.view.fitsContent());
	}

	/**
	 * Adds the tab buttons in the column next to the frame.
	 */
	private void addTabButtons() {
		int index = 0;

		for (StatusTab tab : StatusTab.values()) {
			addRenderableWidget(new ScreenTabs(tab, tab == this.tab,
					ScreenTabs.COLUMN_GAP, 6 + index * ScreenTabs.ROW_STEP,
					() -> this.panelLeft() + this.panelWidth(), this::panelTop,
					button -> this.switchTo(tab)));
			index++;
		}

	}

	/**
	 * Shows another tab in the window.
	 *
	 * @param tab the destination tab
	 */
	private void switchTo(StatusTab tab) {
		if (tab == this.tab) {
			return;
		}

		if (tab == StatusTab.INVENTORY) {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.player != null) {
				minecraft.setScreen(new InventoryScreen(minecraft.player));
			}
			return;
		}

		this.tab = tab;
		this.view = viewFor(tab);
		this.rebuildWidgets();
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
	public int panelWidth() {
		int fitted = this.frame.preferredWidth(this.font);
		return fitted > 0 ? fitted : FRAME_WIDTH;
	}

	@Override
	public int panelHeight() {
		return this.frame.preferredHeight(this.font, this.panelWidth());
	}

	@Override
	public int panelLeft() {
		return (this.width - this.panelWidth()) / 2;
	}

	@Override
	public int panelTop() {
		return (this.height - this.panelHeight()) / 2;
	}

	@Override
	public long openedAt() {
		return this.openedAt;
	}

	@Override
	public @Nullable GuiTexture frameTexture() {
		return GuiTextures.panelBody();
	}

	@Override
	public boolean showsPlayerModel() {
		return this.view.showsPlayerModel();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		renderFrame(graphics, mouseX, mouseY);
		super.render(graphics, mouseX, mouseY, partialTick);
	}
}
