package com.github.thejrossdev.alaya_core.init;

import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** Client key bindings owned by the mod. */
public final class ModKeyBindings {
	public static final KeyMapping OPEN_STATUS = new KeyMapping(
			TranslateKeys.KEY_OPEN_STATUS,
			KeyConflictContext.IN_GAME,
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_L,
			TranslateKeys.KEY_CATEGORY);

	private ModKeyBindings() {
	}
}
