package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.GuiTextures;
import com.github.thejrossdev.alaya_core.client.gui.input.GuiInput;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * A checkbox with a caption.
 *
 * <p>Checked and unchecked are separate looks rather than one look with a tick drawn on
 * top: each state has its own plate texture and its own pair of colours, plus an optional
 * texture and colour for the tick itself. That is what allows a themed checkbox to use an
 * ornate frame when checked and a plain one when not, which a single tinted plate cannot
 * express.</p>
 *
 * <p>Every texture is optional. When a texture is {@code null} the plate falls back to a
 * rounded shape in the same colour, so the control looks consistent whether or not the
 * caller supplies assets.</p>
 *
 * <p>Clicking the control or pressing {@code Space} while it is focused flips the value.
 * The state is exposed through {@link #isChecked()} and reported through
 * {@link #onChange(Consumer)}.</p>
 *
 * @since 1.0
 */
public class CheckboxComponent extends InteractiveComponent {
	/** Side of the box, in GUI pixels. */
	public static final int BOX_SIZE = 14;
	/** Gap between the box and its caption. */
	public static final int LABEL_GAP = 5;

	private Component label;
	private boolean checked;
	@Nullable
	private Consumer<Boolean> onChange;

	@Nullable
	private GuiTexture uncheckedTexture = GuiTextures.checkboxUnchecked();
	@Nullable
	private GuiTexture checkedTexture = GuiTextures.checkboxChecked();
	@Nullable
	private GuiTexture markTexture = GuiTextures.checkMark();
	@Nullable
	private GuiTexture hoverTexture;

	private int uncheckedColor = GuiPalette.FIELD_BG;
	private int uncheckedBorderColor = GuiPalette.FIELD_BORDER;
	private int checkedColor = GuiPalette.ACCENT;
	private int checkedBorderColor = GuiPalette.ACCENT;
	private int markColor = GuiPalette.TEXT_ON_ACCENT;
	private int labelColor = GuiPalette.TEXT_SECONDARY;
	private int hoverTint = GuiPalette.ACCENT_FAINT;
	private float radius = 3.0F;
	private final GuiAnim.AnimatedFloat flip = new GuiAnim.AnimatedFloat(0.0F, 14.0F);

	/**
	 * Creates an unchecked box without a caption.
	 */
	public CheckboxComponent() {
		this(Component.empty());
	}

	/**
	 * Creates an unchecked box with a caption.
	 *
	 * @param label the caption drawn to the right of the box
	 */
	public CheckboxComponent(@NotNull Component label) {
		this.label = label;
	}

	/**
	 * Sets the caption drawn to the right of the box.
	 *
	 * @param label the caption, {@code null} treated as empty
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent label(@Nullable Component label) {
		this.label = label == null ? Component.empty() : label;
		return this;
	}

	/**
	 * Returns whether the box is checked.
	 *
	 * @return {@code true} when checked
	 */
	public boolean isChecked() {
		return this.checked;
	}

	/**
	 * Sets the value without notifying the listener.
	 *
	 * @param checked whether the box is checked
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent checked(boolean checked) {
		this.checked = checked;
		this.flip.snapTo(checked ? 1.0F : 0.0F);
		return this;
	}

	/**
	 * Sets the callback fired when the value changes.
	 *
	 * @param onChange the callback, or {@code null}
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent onChange(@Nullable Consumer<Boolean> onChange) {
		this.onChange = onChange;
		return this;
	}

	/**
	 * Sets the plate texture drawn while unchecked.
	 *
	 * @param texture the texture, or {@code null} for a rounded shape
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent uncheckedTexture(@Nullable GuiTexture texture) {
		this.uncheckedTexture = texture;
		return this;
	}

	/**
	 * Sets the plate texture drawn while checked.
	 *
	 * @param texture the texture, or {@code null} for a rounded shape
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent checkedTexture(@Nullable GuiTexture texture) {
		this.checkedTexture = texture;
		return this;
	}

	/**
	 * Sets the texture of the tick drawn while checked.
	 *
	 * @param texture the texture, or {@code null} to draw no tick
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent markTexture(@Nullable GuiTexture texture) {
		this.markTexture = texture;
		return this;
	}

	/**
	 * Sets a texture laid over the plate while the pointer is on the box.
	 *
	 * <p>Optional: without it the hover state is expressed by tinting the plate with
	 * {@link #hoverTint(int)}.</p>
	 *
	 * @param texture the texture, or {@code null}
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent hoverTexture(@Nullable GuiTexture texture) {
		this.hoverTexture = texture;
		return this;
	}

	/**
	 * Overrides the colours of the unchecked state.
	 *
	 * @param fill plate fill colour
	 * @param border plate outline colour
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent uncheckedColors(int fill, int border) {
		this.uncheckedColor = fill;
		this.uncheckedBorderColor = border;
		return this;
	}

	/**
	 * Overrides the colours of the checked state.
	 *
	 * @param fill plate fill colour
	 * @param border plate outline colour
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent checkedColors(int fill, int border) {
		this.checkedColor = fill;
		this.checkedBorderColor = border;
		return this;
	}

	/**
	 * Overrides the colour of the tick.
	 *
	 * @param color the tick colour
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent markColor(int color) {
		this.markColor = color;
		return this;
	}

	/**
	 * Overrides the colour of the caption.
	 *
	 * @param color the caption colour
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent labelColor(int color) {
		this.labelColor = color;
		return this;
	}

	/**
	 * Sets the tint mixed over the plate while hovered.
	 *
	 * @param color the overlay colour; a fully transparent colour disables the overlay
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent hoverTint(int color) {
		this.hoverTint = color;
		return this;
	}

	/**
	 * Sets the corner radius used when a plate has no texture.
	 *
	 * @param radius corner radius in GUI pixels
	 * @return this box, for chaining
	 */
	public @NotNull CheckboxComponent radius(float radius) {
		this.radius = Math.max(0.0F, radius);
		return this;
	}

	/**
	 * Flips the value and notifies the listener.
	 */
	public void toggle() {
		this.checked = !this.checked;
		this.flip.setTarget(this.checked ? 1.0F : 0.0F);

		if (this.onChange != null) {
			this.onChange.accept(this.checked);
		}
	}

	@Override
	public int preferredWidth(Font font) {
		int labelWidth = this.label.getString().isEmpty() ? 0 : LABEL_GAP + font.width(this.label);
		return BOX_SIZE + labelWidth;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return Math.max(BOX_SIZE, font.lineHeight);
	}

	@Override
	protected boolean onClick(double pointX, double pointY, int button) {
		this.toggle();
		return true;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (!this.isEnabled()) {
			return false;
		}

		if (keyCode == InputConstants.KEY_SPACE) {
			this.toggle();
			return true;
		}

		return false;
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		int height = Math.max(BOX_SIZE, font.lineHeight);
		this.recordBounds(x, y, width, height);

		Minecraft minecraft = Minecraft.getInstance();
		double guiScale = Math.max(1.0D, minecraft.getWindow().getGuiScale());
		boolean hovered = this.isHovered(minecraft.mouseHandler.xpos() / guiScale,
				minecraft.mouseHandler.ypos() / guiScale);

		float amount = this.flip.update();
		int boxY = y + (height - BOX_SIZE) / 2;

		int fill = GuiAnim.lerpColor(this.uncheckedColor, this.checkedColor, amount);
		int border = GuiAnim.lerpColor(this.uncheckedBorderColor, this.checkedBorderColor, amount);

		if (this.isFocused() && this.isEnabled()) {
			border = GuiPalette.FIELD_BORDER_FOCUS;
		}
		if (!this.isEnabled()) {
			fill = GuiAnim.desaturate(fill, 0.7F);
			border = GuiAnim.desaturate(border, 0.7F);
		}

		// The plate is chosen by the state the box is closest to, so the crossfade between
		// the two textures happens at the midpoint instead of wearing both at once.
		GuiTexture plate = amount < 0.5F ? this.uncheckedTexture : this.checkedTexture;
		GuiInput.plate(graphics, plate, x, boxY, BOX_SIZE, BOX_SIZE, fill, border, this.radius, alpha);

		if (hovered && this.isEnabled() && (this.hoverTint >>> 24) != 0) {
			if (this.hoverTexture != null) {
				this.hoverTexture.render(graphics, x, boxY, BOX_SIZE, BOX_SIZE,
						GuiAnim.fade(this.hoverTint, alpha));
			} else {
				GuiRender.roundedFill(graphics, x + 1, boxY + 1, BOX_SIZE - 2, BOX_SIZE - 2,
						Math.max(0.0F, this.radius - 1.0F), GuiAnim.fade(this.hoverTint, alpha));
			}
		}

		if (this.markTexture != null && amount > 0.01F) {
			// The tick scales in slightly, which reads as a press rather than a jump.
			float scale = 0.7F + 0.3F * GuiAnim.easeOutBack(amount);
			int markSide = Math.round(BOX_SIZE * scale);
			int markX = x + (BOX_SIZE - markSide) / 2;
			int markY = boxY + (BOX_SIZE - markSide) / 2;

			this.markTexture.render(graphics, markX, markY, markSide, markSide,
					GuiAnim.fade(this.markColor, alpha * amount));
		}

		if (!this.label.getString().isEmpty()) {
			int labelX = x + BOX_SIZE + LABEL_GAP;
			int labelY = y + (height - font.lineHeight) / 2 + 1;
			int color = this.isEnabled() ? this.labelColor : GuiAnim.desaturate(this.labelColor, 0.7F);

			GuiRender.text(graphics, font, this.label, labelX, labelY, GuiAnim.fade(color, alpha));
		}
	}
}
