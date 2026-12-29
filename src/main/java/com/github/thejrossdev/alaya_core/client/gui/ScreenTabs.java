package com.github.thejrossdev.alaya_core.client.gui;

import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.github.thejrossdev.alaya_core.client.gui.widget.ButtonComponent;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntSupplier;

/**
 * Tab button drawn to the right of a player status screen.
 *
 * <p>Position is re-derived every frame from the owning screen's container origin, so
 * the tabs follow the panel when the GUI is scaled or the recipe book shifts it. The
 * look itself belongs to {@link ButtonComponent}; this class only turns that component
 * into something the player can click.</p>
 *
 * @since 1.0
 */
public class ScreenTabs extends Button {
	/** Horizontal gap between the edge of the panel and the tab column. */
	public static final int COLUMN_GAP = 2;
	/** Vertical distance between two tab buttons. */
	public static final int ROW_STEP = ButtonComponent.HEIGHT + 2;

	private final boolean selected;
	private final IntSupplier guiLeft;
	private final IntSupplier guiTop;
	private final int offsetX;
	private final int offsetY;
	private final ButtonComponent buttonComponent;

	/**
	 * Creates a tab button.
	 *
	 * @param tab the tab this button switches to
	 * @param selected whether this tab is the open one
	 * @param offsetX horizontal offset from the screen origin
	 * @param offsetY vertical offset from the screen origin
	 * @param guiLeft supplies the left edge of the owning screen
	 * @param guiTop supplies the top edge of the owning screen
	 * @param onPress called when the button is clicked
	 */
	public ScreenTabs(StatusTab tab, boolean selected, int offsetX, int offsetY,
					  IntSupplier guiLeft, IntSupplier guiTop, OnPress onPress) {
		super(guiLeft.getAsInt() + offsetX, guiTop.getAsInt() + offsetY, ButtonComponent.WIDTH,
				ButtonComponent.HEIGHT, tab.displayName(), onPress, DEFAULT_NARRATION);
		this.selected = selected;
		this.guiLeft = guiLeft;
		this.guiTop = guiTop;
		this.offsetX = offsetX;
		this.offsetY = offsetY;
		this.buttonComponent = new ButtonComponent(iconFor(tab)).selected(selected);
		setTooltip(Tooltip.create(tab.displayName()));
	}

	@Override
	public void onPress() {
		if (!selected) {
			super.onPress();
		}
	}

	/**
	 * Paints the tab plate from a texture instead of a gradient.
	 *
	 * @param texture the tab texture, or {@code null} for a gradient
	 * @return this button, for chaining
	 */
	public ScreenTabs background(@Nullable GuiTexture texture) {
		this.buttonComponent.texture(texture);
		return this;
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		setX(guiLeft.getAsInt() + offsetX);
		setY(guiTop.getAsInt() + offsetY);

		this.buttonComponent.setHovered(isHoveredOrFocused());
		this.buttonComponent.render(graphics, Minecraft.getInstance().font, getX(), getY(), width, 1.0F);
	}

	/**
	 * Chooses the icon representing a tab.
	 *
	 * @param tab the tab
	 * @return the icon stack
	 */
	private static ItemStack iconFor(StatusTab tab) {
		return switch (tab) {
			case INVENTORY -> new ItemStack(Items.CHEST);
			case LEVELING -> new ItemStack(Items.EXPERIENCE_BOTTLE);
//			case WIDGETS -> new ItemStack(Items.COMPARATOR);
		};
	}
}
