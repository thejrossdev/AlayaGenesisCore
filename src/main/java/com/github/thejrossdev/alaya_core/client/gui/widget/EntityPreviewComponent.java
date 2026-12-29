package com.github.thejrossdev.alaya_core.client.gui.widget;

import com.github.thejrossdev.alaya_core.client.gui.GuiPalette;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiAnim;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiRender;
import com.github.thejrossdev.alaya_core.client.gui.render.GuiTexture;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Any entity, rendered in a square of the interface — with its equipment.
 *
 * <p>The equipment is not drawn by this class. It comes from the layers of the
 * vanilla renderer: {@code HumanoidMobRenderer} adds the armour and held-item layers,
 * {@code HorseRenderer} adds the saddle and armour layers, and so on. Rendering through
 * the entity's own renderer is therefore the only way to get equipment for free, and
 * this class deliberately does exactly what the vanilla inventory does rather than
 * rebuilding the model by hand.</p>
 *
 * <p>Living entities go through
 * {@link InventoryScreen#renderEntityInInventoryFollowsMouse}, which saves and restores
 * the body, head and look angles around the draw, so a preview of a live mob does not
 * disturb it. Every other entity is drawn straight through
 * {@link EntityRenderDispatcher#render} with the same lighting and matrix setup the
 * vanilla inventory uses.</p>
 *
 * <p>{@link #followCursor(boolean)} mirrors the player preview: with tracking on, a
 * living entity's head and body turn towards the pointer; with tracking off, the entity
 * holds the pose set by {@link #angles(float, float)}.</p>
 *
 * @since 1.0
 */
public class EntityPreviewComponent implements GuiComponent {
	/** Default side of the square the entity is drawn in, in GUI pixels. */
	public static final int DEFAULT_SIZE = 64;
	/** Default scale handed to the renderer. */
	public static final int DEFAULT_SCALE = 30;
	/** Distance the entity centre sits above its feet, used to aim the gaze. */
	private static final int GAZE_LIFT = 36;
	/** Breathing room kept below the feet. */
	private static final int FEET_INSET = 4;
	/** Vertical gap between the entity and its caption. */
	private static final int CAPTION_GAP = 2;
	/** Brightness floor and ceiling packed into the lightmap coordinate. */
	private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;

	private final int size;
	private final int scale;
	@Nullable
	private Entity entity;
	private boolean followCursor = true;
	private float yaw = 180.0F;
	private float pitch = 1.0F;
	@Nullable
	private Component caption;
	@Nullable
	private GuiTexture background;

	/**
	 * Creates an empty preview with the default size and scale.
	 */
	public EntityPreviewComponent() {
		this(DEFAULT_SIZE, DEFAULT_SCALE);
	}

	/**
	 * Creates an empty preview of an explicit size.
	 *
	 * @param size side of the square the entity is drawn in, in GUI pixels
	 * @param scale the scale handed to the renderer
	 */
	public EntityPreviewComponent(int size, int scale) {
		this.size = Math.max(24, size);
		this.scale = Math.max(8, scale);
	}

	/**
	 * Sets the entity to draw.
	 *
	 * @param entity the entity, or {@code null} to draw nothing
	 * @return this component, for chaining
	 */
	public @NotNull EntityPreviewComponent entity(@Nullable Entity entity) {
		this.entity = entity;
		return this;
	}

	/**
	 * Turns the pointer tracking on or off.
	 *
	 * <p>Only living entities can look at the pointer; other entities always keep the
	 * pose set by {@link #angles(float, float)}.</p>
	 *
	 * @param followCursor whether a living entity should look at the pointer
	 * @return this component, for chaining
	 */
	public @NotNull EntityPreviewComponent followCursor(boolean followCursor) {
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
	public @NotNull EntityPreviewComponent angles(float yaw, float pitch) {
		this.yaw = yaw;
		this.pitch = pitch;
		return this;
	}

	/**
	 * Sets the caption drawn under the entity.
	 *
	 * @param caption the text, or {@code null} to clear it
	 * @return this component, for chaining
	 */
	public @NotNull EntityPreviewComponent caption(@Nullable Component caption) {
		this.caption = caption;
		return this;
	}

	/**
	 * Paints a texture behind the entity, framing it.
	 *
	 * @param background the frame texture, or {@code null} for none
	 * @return this component, for chaining
	 */
	public @NotNull EntityPreviewComponent background(@Nullable GuiTexture background) {
		this.background = background;
		return this;
	}

	/**
	 * Returns the entity currently drawn.
	 *
	 * @return the entity, or {@code null}
	 */
	public @Nullable Entity entity() {
		return this.entity;
	}

	/**
	 * Returns whether a living entity tracks the pointer.
	 *
	 * @return {@code true} when tracking is on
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

		if (this.entity != null) {
			int centreX = x + side / 2;
			int feetY = y + this.size - FEET_INSET;

			if (this.entity instanceof LivingEntity living) {
				this.renderLiving(graphics, living, centreX, feetY);
			} else {
				this.renderGeneric(graphics, this.entity, centreX, feetY);
			}
		}

		if (this.caption != null) {
			GuiRender.text(graphics, font, this.caption, x + (side - font.width(this.caption)) / 2,
					y + this.size + CAPTION_GAP, GuiAnim.fade(GuiPalette.TEXT_MUTED, alpha));
		}
	}

	/**
	 * Draws a living entity, whose equipment arrives through its render layers.
	 *
	 * @param graphics the draw context
	 * @param living the entity to draw
	 * @param centreX horizontal centre of the square
	 * @param feetY vertical position of the entity's feet
	 */
	private void renderLiving(GuiGraphics graphics, LivingEntity living, int centreX, int feetY) {
		if (this.followCursor) {
			Minecraft minecraft = Minecraft.getInstance();
			double guiScale = Math.max(1.0D, minecraft.getWindow().getGuiScale());
			double pointerX = minecraft.mouseHandler.xpos() / guiScale;
			double pointerY = minecraft.mouseHandler.ypos() / guiScale;

			InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, centreX, feetY, this.scale,
					(float) (centreX - pointerX), (float) (feetY - GAZE_LIFT) - (float) pointerY, living);
			return;
		}

		// The angle overload takes the body and head angles directly, so the values passed
		// through angles(yaw, pitch) are what the model actually shows.
		InventoryScreen.renderEntityInInventoryFollowsAngle(graphics, centreX, feetY, this.scale,
				PlayerPreviewComponent.toHorizontalAngle(this.yaw),
				PlayerPreviewComponent.toVerticalAngle(this.pitch), living);
	}

	/**
	 * Draws any entity through its renderer, using the vanilla inventory matrix setup.
	 *
	 * <p>This is the same sequence the vanilla inventory performs: translate to the
	 * centre, push the model back along Z, scale with a mirrored Z so the entity faces
	 * the camera, apply the rotation, then flush the accumulated geometry before the pose
	 * is popped. Skipping the flush is what makes hand-rolled entity previews vanish.</p>
	 *
	 * @param graphics the draw context
	 * @param entity the entity to draw
	 * @param centreX horizontal centre of the square
	 * @param feetY vertical position of the entity's feet
	 */
	private void renderGeneric(GuiGraphics graphics, Entity entity, int centreX, int feetY) {
		Minecraft minecraft = Minecraft.getInstance();
		EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
		PoseStack pose = graphics.pose();

		// Body yaw turns around the vertical axis; the pitch tilts. Composing them this way
		// means angles(yaw, pitch) means the same thing for a mob and for the player.
		Quaternionf orientation = new Quaternionf().rotateZ((float) Math.PI)
				.rotateY((float) Math.toRadians(this.yaw - 180.0F))
				.rotateX((float) Math.toRadians(this.pitch));

		pose.pushPose();
		pose.translate(centreX, feetY, 50.0D);
		pose.mulPoseMatrix(new Matrix4f().scaling(this.scale, this.scale, -this.scale));
		pose.mulPose(orientation);

		Lighting.setupForEntityInInventory();

		// The camera orientation is what the renderer uses to face the model at the viewer;
		// leaving it at its world value makes a non-living entity show its back. It is saved
		// and restored because the dispatcher is shared: leaving a custom orientation behind
		// would tilt every entity drawn later in the same frame, including the world itself.
		Quaternionf previousCamera = new Quaternionf(dispatcher.cameraOrientation());
		dispatcher.overrideCameraOrientation(new Quaternionf(orientation).conjugate());
		dispatcher.setRenderShadow(false);

		MultiBufferSource.BufferSource buffers = graphics.bufferSource();
		RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F,
				pose, buffers, FULL_BRIGHT));
		graphics.flush();

		dispatcher.setRenderShadow(true);
		dispatcher.overrideCameraOrientation(previousCamera);
		pose.popPose();
		Lighting.setupFor3DItems();
	}
}
