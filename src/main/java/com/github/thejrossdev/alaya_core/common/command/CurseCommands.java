package com.github.thejrossdev.alaya_core.common.command;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.features.curse.WitchCurseManager;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Operator commands for the witch curse, intended for testing and for server
 * owners who need to undo a curse by hand.
 *
 * <pre>{@code
 * /alaya_core curse apply <player>
 * /alaya_core curse clear <player>
 * }</pre>
 *
 * @since 1.0
 */
@Mod.EventBusSubscriber(modid = Alaya_core.MODID)
public class CurseCommands {
	private static final String ARG_PLAYER = "player";
	private static final int REQUIRED_PERMISSION_LEVEL = 2;

	/**
	 * Registers the command tree.
	 *
	 * @param event the command registration event
	 */
	@SubscribeEvent
	public static void onRegisterCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(buildTree());
	}

	/**
	 * Builds {@code /alaya_core curse ...}.
	 *
	 * @return the command tree
	 */
	private static LiteralArgumentBuilder<CommandSourceStack> buildTree() {
		return Commands.literal(Alaya_core.MODID)
				.requires(source -> source.hasPermission(REQUIRED_PERMISSION_LEVEL))
				.then(Commands.literal("curse")
						.then(Commands.literal("apply")
								.then(Commands.argument(ARG_PLAYER, EntityArgument.player())
										.executes(context -> applyCurse(
												context.getSource(),
												EntityArgument.getPlayer(context, ARG_PLAYER)))))
						.then(Commands.literal("clear")
								.then(Commands.argument(ARG_PLAYER, EntityArgument.player())
										.executes(context -> clearCurse(
												context.getSource(),
												EntityArgument.getPlayer(context, ARG_PLAYER))))));
	}

	/**
	 * Applies the curse to one player.
	 *
	 * @param source the command source
	 * @param target the victim
	 * @return {@code 1} on success, {@code 0} if the player was already cursed
	 */
	private static int applyCurse(CommandSourceStack source, ServerPlayer target) {
		if (!WitchCurseManager.applyCurseWithoutCaster(target)) {
			source.sendSuccess(() -> Component.translatable(TranslateKeys.CURSE_ALREADY_CURSED), false);
			return 0;
		}

		source.sendSuccess(() -> Component.translatable(TranslateKeys.CURSE_COMMAND_APPLIED,
				target.getDisplayName()), true);
		return 1;
	}

	/**
	 * Removes the curse from one player.
	 *
	 * @param source the command source
	 * @param target the victim
	 * @return {@code 1} on success, {@code 0} if the player was not cursed
	 */
	private static int clearCurse(CommandSourceStack source, ServerPlayer target) {
		if (!WitchCurseManager.clearCurse(target)) {
			source.sendFailure(Component.translatable(TranslateKeys.CURSE_ALREADY_CURSED));
			return 0;
		}

		source.sendSuccess(() -> Component.translatable(TranslateKeys.CURSE_COMMAND_CLEARED,
				target.getDisplayName()), true);
		return 1;
	}
}
