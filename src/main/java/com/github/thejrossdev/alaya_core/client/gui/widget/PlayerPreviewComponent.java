package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The player model, standing in a square of the interface.
 *
 * <p>By default the model turns to look at the pointer, exactly like the vanilla
 * inventory: the head follows the cursor horizontally and vertically, and the body
 * follows the head with a lag. {@link #followCursor(boolean)} turns that off, which is
 * what a static preview wants — the model then holds a fixed three-quarter view and
 * stops reacting to the pointer.</p>
 *
 * <p>The drawing is delegated to the vanilla inventory renderer on purpose. That code
 * path runs the layers of the vanilla {@code PlayerRenderer}, so armour, held items and
 * the elytra are drawn as well; a hand-written render loop would show the bare model and
 * silently drop the equipment.</p>
 *
 * <p>A texture can be laid behind the model as a frame, and a caption drawn under it.</p>
 *
 * @since 1.0
 */
public class PlayerPreviewComponent implements GuiComponent {
	/** Default side of the square the model is drawn in, in GUI pixels. */
	public static final int DEFAULT_SIZE = 64;
	/** Default scale handed to the model renderer. */
	public static final int DEFAULT_SCALE = 30;
	/** Breathing room kept below the feet. */
	private static final int FEET_INSET = 4;
	/** Vertical gap between the model and its caption. */
	private static final int CAPTION_GAP = 2;
	/** Distance the model centre sits above its feet, used to aim the gaze. */
	private static final int GAZE_LIFT = 36;

	/**
	 * Degrees of body rotation produced by one unit of the vertical angle.
	 *
	 * <p>Matches the ratio the vanilla inventory uses: its helper turns the body
	 * {@code 20x} the angle it is given and the head {@code 40x} the same angle.</p>
	 */
	private static final float BODY_DEGREES_PER_ANGLE = 20.0F;
	/** Body yaw that faces the viewer. */
	private static final float FACING_VIEWER_YAW = 180.0F;

	private final int size;
	private final int scale;
	private boolean followCursor = true;
	private float yaw = FACING_VIEWER_YAW;
	private float pitch = 1.0F;
	@Nullable
	private Component caption;
	@Nullable
	private GuiTexture background;

	/**
	 * Creates a preview with the default size and scale.
	 */
	public PlayerPreviewComponent() {
		this(DEFAULT_SIZE, DEFAULT_SCALE);
	}

	/**
	 * Creates a preview of an explicit size.
	 *
	 * @param size side of the square the model is drawn in, in GUI pixels
	 * @param scale the scale handed to the model renderer
	 */
	public PlayerPreviewComponent(int size, int scale) {
		this.size = Math.max(24, size);
		this.scale = Math.max(8, scale);
	}

	/**
	 * Turns the pointer tracking on or off.
	 *
	 * @param followCursor whether the model looks at the pointer
	 * @return this component, for chaining
	 */
	public @NotNull PlayerPreviewComponent followCursor(boolean followCursor) {
		this.followCursor = followCursor;
		return this;
	}

	/**
	 * Sets the pose used while pointer tracking is off.
	 *
	 * @param yaw body yaw in degrees; {@code 180} faces the viewer
	 * @param pitch head pitch in degrees, following Minecraft's convention where a
	 *              positive value tilts the head down
	 * @return this component, for chaining
	 */
	public @NotNull PlayerPreviewComponent fixedAngles(float yaw, float pitch) {
		this.yaw = yaw;
		this.pitch = pitch;
		return this;
	}

	/**
	 * Sets the caption drawn under the model.
	 *
	 * @param caption the text, or {@code null} to clear it
	 * @return this component, for chaining
	 */
	public @NotNull PlayerPreviewComponent caption(@Nullable Component caption) {
		this.caption = caption;
		return this;
	}

	/**
	 * Paints a texture behind the model, framing it.
	 *
	 * @param background the frame texture, or {@code null} for none
	 * @return this component, for chaining
	 */
	public @NotNull PlayerPreviewComponent background(@Nullable GuiTexture background) {
		this.background = background;
		return this;
	}

	/**
	 * Returns whether the model tracks the pointer.
	 *
	 * @return {@code true} when the model follows the cursor
	 */
	public boolean followsCursor() {
		return this.followCursor;
	}

	@Override
	public int preferredWidth(Font font) {
		return this.size;
	}

	@Override
	public int preferredHeight(Font font, int width) {
		return this.size + (this.caption == null ? 0 : font.lineHeight + CAPTION_GAP);
	}

	@Override
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, float alpha) {
		int side = Math.min(this.size, width);

		if (this.background != null) {
			this.background.render(graphics, x, y, side, this.size,
					GuiAnim.fade(GuiPalette.SLOT_BG, alpha));
		}

		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			int centreX = x + side / 2;
			int feetY = y + this.size - FEET_INSET;

			if (this.followCursor) {
				this.renderFollowingPointer(graphics, player, centreX, feetY);
			} else {
				// The angle-taking overload is used for the fixed pose: it sets the body and
				// head angles from the numbers given, so yaw really is the body yaw and the
				// javadoc above is true. Feeding a fake pointer offset into the mouse
				// overload instead would multiply the value through an arctangent and land
				// on a completely different angle.
				InventoryScreen.renderEntityInInventoryFollowsAngle(graphics, centreX, feetY, this.scale,
						toHorizontalAngle(this.yaw), toVerticalAngle(this.pitch), player);
			}
		}

		if (this.caption != null) {
			GuiRender.text(graphics, font, this.caption, x + (side - font.width(this.caption)) / 2,
					y + this.size + CAPTION_GAP, GuiAnim.fade(GuiPalette.TEXT_MUTED, alpha));
		}
	}

	/**
	 * Draws the model with its gaze tracking the pointer.
	 *
	 * @param graphics the draw context
	 * @param player the player to draw
	 * @param centreX horizontal centre of the square
	 * @param feetY vertical position of the model's feet
	 */
	private void renderFollowingPointer(GuiGraphics graphics, LocalPlayer player, int centreX, int feetY) {
		Minecraft minecraft = Minecraft.getInstance();
		double guiScale = Math.max(1.0D, minecraft.getWindow().getGuiScale());
		double pointerX = minecraft.mouseHandler.xpos() / guiScale;
		double pointerY = minecraft.mouseHandler.ypos() / guiScale;

		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, centreX, feetY, this.scale,
				(float) (centreX - pointerX), (float) (feetY - GAZE_LIFT) - (float) pointerY, player);
	}

	/**
	 * Converts a body yaw into the horizontal angle the vanilla renderer expects.
	 *
	 * <p>The helper adds {@code angle * 20} degrees to the body yaw and {@code angle * 40} to
	 * the head yaw, so the inverse for the body is a plain division. The result is not
	 * converted to radians: the helper treats its argument as an already-scaled number and
	 * multiplies it by degrees itself.</p>
	 *
	 * @param bodyYaw body yaw in degrees, {@code 180} facing the viewer
	 * @return the horizontal angle expected by the renderer
	 */
	static float toHorizontalAngle(float bodyYaw) {
		return (bodyYaw - FACING_VIEWER_YAW) / BODY_DEGREES_PER_ANGLE;
	}

	/**
	 * Converts a head pitch into the vertical angle the vanilla renderer expects.
	 *
	 * <p>The helper applies {@code -angle * 20} to the head pitch, so the inverse of a desired
	 * pitch is a negated division. The sign matters: in Minecraft a positive pitch looks down,
	 * so negating here is what keeps {@code angles(180, 20)} pointing below the horizon rather
	 * than above it.</p>
	 *
	 * @param headPitch head pitch in degrees, positive looking down
	 * @return the vertical angle expected by the renderer
	 */
	static float toVerticalAngle(float headPitch) {
		return -headPitch / BODY_DEGREES_PER_ANGLE;
	}
}
