package com.github.thejrossdev.alaya_core.client.screen;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.GuiTextures;
import com.github.thejrossdev.alaya_core.client.gui.input.TextBuffer;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.widget.CheckboxComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.DividerComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.EntityPreviewComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.GuiComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.InputComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.LabeledRowComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.PlayerPreviewComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.SelectComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.SpaceComponent;
import com.github.thejrossdev.alaya_core.client.gui.widget.StackLayout;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.menu.StatusTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The widget gallery: every control this mod ships, wired to live values.
 *
 * <p>It exists so the pieces can be seen and exercised in the game rather than only in a
 * screenshot. Nothing here is saved or sent anywhere; the controls report their values in
 * the summary row, which is enough to confirm that clicks, keys and textures behave.</p>
 *
 * @since 1.0
 */
public class WidgetsView implements BaseView {
	/** Side of the preview squares, in GUI pixels. */
	private static final int PREVIEW_SIZE = 58;
	/** Scale handed to the entity renderers. */
	private static final int PREVIEW_SCALE = 26;

	private final StackLayout content = new StackLayout(5);

	private final PlayerPreviewComponent playerPreview =
			new PlayerPreviewComponent(PREVIEW_SIZE, PREVIEW_SCALE);
	private final EntityPreviewComponent entityPreview =
			new EntityPreviewComponent(PREVIEW_SIZE, PREVIEW_SCALE);
	private final CheckboxComponent showPlayer =
			new CheckboxComponent(Component.translatable(TranslateKeys.WIDGETS_SHOW_PLAYER));
	private final CheckboxComponent followCursor =
			new CheckboxComponent(Component.translatable(TranslateKeys.WIDGETS_FOLLOW_CURSOR));
	private final InputComponent nameInput =
			new InputComponent(Component.translatable(TranslateKeys.WIDGETS_NAME), 16)
					.placeholder(Component.translatable(TranslateKeys.WIDGETS_NAME_HINT));
	private final InputComponent countInput =
			new InputComponent(Component.translatable(TranslateKeys.WIDGETS_COUNT), 3)
					.placeholder(Component.literal("1 - 64"))
					.accepts(TextBuffer::acceptDigits)
					.value("16");
	private final SelectComponent<String> materialSelect =
			new SelectComponent<>(Component::literal)
					.options(List.of("stone", "iron", "gold", "diamond"))
					.selectedIndex(0)
					.placeholder(Component.translatable(TranslateKeys.WIDGETS_PICK_MATERIAL));

	@Nullable
	private LabeledRowComponent playerRow;
	@Nullable
	private Runnable onLayoutChanged;

	/**
	 * Creates the gallery and fills it with the current values.
	 */
	public WidgetsView() {
		this.followCursor.checked(true);
		this.showPlayer.checked(true);

		this.followCursor.onChange(value -> {
			this.playerPreview.followCursor(value);
			this.entityPreview.followCursor(value);
		});

		// Showing or hiding the player preview only toggles a flag on its row. The pieces are
		// built once and kept: rebuilding the stack from inside a click handler would empty the
		// list the stack is iterating, which is how a working screen turns into a
		// ConcurrentModificationException.
		this.showPlayer.onChange(value -> {
			if (this.playerRow != null) {
				this.playerRow.visible(value);
			}
			if (this.onLayoutChanged != null) {
				this.onLayoutChanged.run();
			}
		});

		this.refresh();
	}

	@Override
	public ItemStack headerIcon() {
		return new ItemStack(Items.COMPARATOR);
	}

	@Override
	public Component headerTitle() {
		return Component.empty();
//		return StatusTab.WIDGETS.displayName();
	}

	@Override
	public @Nullable Component headerStatus() {
		return null;
	}

	@Override
	public StackLayout content() {
		return this.content;
	}

	@Override
	public boolean fitsContent() {
		return true;
	}

	@Override
	public void refresh() {
		this.rebuild();
	}

	/**
	 * Sets what to run when the height of the view changes.
	 *
	 * <p>Showing or hiding the player preview changes how tall the frame must be. The window
	 * cannot know that on its own, so the view reports it.</p>
	 *
	 * @param onLayoutChanged the callback, or {@code null}
	 * @return this view, for chaining
	 */
	public @NotNull WidgetsView onLayoutChanged(@Nullable Runnable onLayoutChanged) {
		this.onLayoutChanged = onLayoutChanged;
		return this;
	}

	/**
	 * Rebuilds the list of pieces from the current values.
	 */
	private void rebuild() {
		this.content.clear();

		this.entityPreview.entity(this.createPreviewMob());

		this.content.add(this.showPlayer);
		this.content.add(this.followCursor);

		this.playerRow = new LabeledRowComponent(
				Component.translatable(TranslateKeys.WIDGETS_PLAYER), this.playerPreview)
				.visible(this.showPlayer.isChecked());
		this.content.add(this.playerRow);

		this.content.add(new LabeledRowComponent(
				Component.translatable(TranslateKeys.WIDGETS_ENTITY), this.entityPreview));

		this.content.add(new SpaceComponent(1));
		this.content.add(new DividerComponent(GuiPalette.DIVIDER, DividerComponent.DEFAULT_HEIGHT)
				.texture(GuiTextures.divider()));

		this.content.add(new LabeledRowComponent(
				Component.translatable(TranslateKeys.WIDGETS_NAME), this.nameInput));
		this.content.add(new LabeledRowComponent(
				Component.translatable(TranslateKeys.WIDGETS_COUNT), this.countInput));
		this.content.add(new LabeledRowComponent(
				Component.translatable(TranslateKeys.WIDGETS_MATERIAL), this.materialSelect));

		this.content.add(new SpaceComponent(1));
		this.content.add(new LiveSummary());

		if (this.onLayoutChanged != null) {
			this.onLayoutChanged.run();
		}
	}

	/**
	 * Builds the mob shown in the entity preview, wearing a full set of equipment.
	 *
	 * <p>The equipment is the point of the preview: the render layers of the vanilla
	 * renderer draw it, so a helmet, chestplate, leggings, boots and a sword appearing here
	 * proves the equipment path works.</p>
	 *
	 * @return the preview entity, or {@code null} when there is nothing to build against
	 */
	private @Nullable LivingEntity createPreviewMob() {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.level == null) {
			return minecraft.player;
		}

		Mob mob = EntityType.ZOMBIE.create(minecraft.level);
		if (mob == null) {
			return minecraft.player;
		}

		mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
		mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
		mob.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS));
		mob.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
		mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
		mob.setNoAi(true);
		return mob;
	}

	/**
	 * A row that reads the current values every frame.
	 *
	 * <p>Reading on every frame is what keeps the summary honest: the controls report their
	 * edits through callbacks that would otherwise have to rebuild the row, which would drop
	 * the focus of the field being typed into.</p>
	 */
	private final class LiveSummary implements GuiComponent {
		@Override
		public int preferredWidth(Font font) {
			return 0;
		}

		@Override
		public int preferredHeight(Font font, int width) {
			return font.lineHeight;
		}

		@Override
		public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
			String name = WidgetsView.this.nameInput.value().isBlank()
					? "-" : WidgetsView.this.nameInput.value();
			String material = WidgetsView.this.materialSelect.selectedValue() == null
					? "-" : WidgetsView.this.materialSelect.selectedValue();
			String summary = name + " / " + WidgetsView.this.countInput.value() + " / " + material;

			// Both halves are clipped to the row, so a long name cannot push the summary past
			// the edge of the panel.
			int summaryWidth = Math.min(font.width(summary), Math.max(0, width / 2));
			String shortSummary = font.plainSubstrByWidth(summary, summaryWidth);
			String label = Component.translatable(TranslateKeys.WIDGETS_STATE).getString();
			String shortLabel = font.plainSubstrByWidth(label,
					Math.max(0, width - font.width(shortSummary) - 8));

			GuiRender.text(graphics, font, Component.literal(shortLabel), x, y,
					GuiAnim.fade(GuiPalette.TEXT_SECONDARY, alpha));
			GuiRender.textRight(graphics, font, Component.literal(shortSummary), x + width, y,
					GuiAnim.fade(GuiPalette.ACCENT, alpha));
		}
	}

	/**
	 * Returns whether the player preview is currently part of the list.
	 *
	 * @return {@code true} when the preview is shown
	 */
	public boolean showsPlayer() {
		return this.showPlayer.isChecked();
	}

	@Override
	public @NotNull String toString() {
		return "WidgetsView";
	}
}
