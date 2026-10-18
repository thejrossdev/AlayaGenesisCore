package com.github.thejrossdev.alaya_core.client.gui;

import com.github.thejrossdev.alaya_core.client.gui.button.PlayerStatusTabButton;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import com.github.thejrossdev.alaya_core.init.ModPayloadHandlers;
import com.github.thejrossdev.alaya_core.network.SwitchStatusTabPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Base screen for the tabbed player status UI, following the TerraFirmaCraft
 * {@code TFCContainerScreen} layout: the vanilla inventory texture is reused as
 * the background and the upper region is covered by a dark info panel.
 */
public abstract class AlayaContainerScreen<C extends AbstractContainerMenu> extends AbstractContainerScreen<C> {
	protected static final int PANEL_HEIGHT = 166;
	protected static final int TEXT_X = 88;
	protected static final int BAR_Y = 40;
	protected static final int BAR_WIDTH = 76;
	protected static final int BAR_HEIGHT = 6;

	private static final ResourceLocation VANILLA_INVENTORY =
			ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");
	/** Border thickness of the vanilla container texture (black outline + bevel). */
	private static final int PANEL_BORDER_WIDTH = 3;
	/** A plain background texel inside {@link #VANILLA_INVENTORY} (0xFFC6C6C6). */
	private static final int PANEL_TEXEL_U = 4;
	private static final int PANEL_TEXEL_V = 4;

	protected AlayaContainerScreen(C container, Inventory playerInventory, Component title) {
		super(container, playerInventory, title);
	}

	@Override
	protected void init() {
		super.init();
		addStatusTabs();
	}

	/** Adds the tab buttons; called after {@link #leftPos}/{@link #topPos} are known. */
	protected abstract void addStatusTabs();

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(VANILLA_INVENTORY, leftPos, topPos, 0, 0, imageWidth, imageHeight);
		drawInfoPanel(graphics);
		renderInfoContent(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// The vanilla title label is replaced by the tab content.
		renderInfoText(graphics);
	}

	/** Graphics such as the player model or progress bars, in absolute screen coordinates. */
	protected abstract void renderInfoContent(GuiGraphics graphics, int mouseX, int mouseY);

	/** Text in coordinates relative to the panel's top-left corner. */
	protected abstract void renderInfoText(GuiGraphics graphics);

	protected void drawInfoPanel(GuiGraphics graphics) {
		// Fill the panel interior with the vanilla container grey sampled from the
		// inventory texture itself, so the info area keeps Minecraft's native look
		// while the beveled border from the full texture blit stays visible.
		int border = PANEL_BORDER_WIDTH;
		graphics.blit(VANILLA_INVENTORY,
				leftPos + border, topPos + border,
				imageWidth - border * 2, PANEL_HEIGHT - border * 2,
				PANEL_TEXEL_U, PANEL_TEXEL_V, 1, 1, 256, 256);
	}

	protected void drawPlayerModel(GuiGraphics graphics, int mouseX, int mouseY) {
		if (minecraft != null && minecraft.player != null) {
			InventoryScreen.renderEntityInInventoryFollowsMouse(
					graphics,
					leftPos + 44, topPos + 76, 30,
					(float) (leftPos + 44) - mouseX,
					(float) (topPos + 76 - 40) - mouseY,
					minecraft.player);
		}
	}

	/** Draws text wrapped to the content column, keeping it inside the panel bounds. */
	protected void drawWrappedText(GuiGraphics graphics, Component text, int x, int y, int maxWidth, int color) {
		for (FormattedCharSequence line : font.split(text, maxWidth)) {
			graphics.drawString(font, line, x, y, color, false);
			y += font.lineHeight;
		}
	}

	/** Draws text centered across the panel width, wrapping if needed. */
	protected void drawCenteredText(GuiGraphics graphics, Component text, int y, int color) {
		for (FormattedCharSequence line : font.split(text, imageWidth - 16)) {
			graphics.drawString(font, line, (imageWidth - font.width(line)) / 2, y, color, false);
			y += font.lineHeight;
		}
	}

	/** Usable width of the right-hand content column. */
	protected int contentWidth() {
		return imageWidth - TEXT_X - 6;
	}

	protected void drawProgressBar(GuiGraphics graphics, int x, int y, int width, int height, float progress) {
		graphics.fill(x, y, x + width, y + height, GuiPalette.BAR_BG);
		int filled = Math.round(width * Mth.clamp(progress, 0.0F, 1.0F));
		if (filled > 0) {
			graphics.fill(x, y, x + filled, y + height, GuiPalette.ACCENT);
		}
		graphics.fill(x, y, x + width, y + 1, GuiPalette.BAR_BORDER);
		graphics.fill(x, y + height - 1, x + width, y + height, GuiPalette.BAR_BORDER);
		graphics.fill(x, y, x + 1, y + height, GuiPalette.BAR_BORDER);
		graphics.fill(x + width - 1, y, x + width, y + height, GuiPalette.BAR_BORDER);
	}

	/** Creates a tab button at the standard right-hand tab column. */
	protected void addTabButton(StatusTab tab, boolean selected, int index) {
		addRenderableWidget(new PlayerStatusTabButton(tab, selected, imageWidth, 4 + index * 22,
				() -> leftPos, () -> topPos, button -> switchTo(tab)));
	}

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
