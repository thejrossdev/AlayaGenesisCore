package com.github.thejrossdev.alaya_core.common.command;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.common.event.LevelingEvents;
import com.github.thejrossdev.alaya_core.common.features.leveling.LevelXpCache;
import com.github.thejrossdev.alaya_core.init.ModCapabilities;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Player-facing leveling commands:
 * {@code /level info} — current level and XP progress;
 * {@code /level set <n>} — set own level (creative players or operators only).
 */
@Mod.EventBusSubscriber(modid = Alaya_core.MODID)
public class LevelCommands {

	@SubscribeEvent
	public static void onRegisterCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(levelCommand());
	}

	private static LiteralArgumentBuilder<CommandSourceStack> levelCommand() {
		return Commands.literal("level")
				.then(Commands.literal("info").executes(context -> showInfo(context.getSource())))
				.then(Commands.literal("set")
						.then(Commands.argument("level", IntegerArgumentType.integer(1))
								.executes(context -> setLevel(context.getSource(),
										IntegerArgumentType.getInteger(context, "level")))));
	}

	private static int showInfo(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			source.sendFailure(Component.translatable(TranslateKeys.COMMAND_PLAYER_ONLY));
			return 0;
		}

		return player.getCapability(ModCapabilities.PLAYER_LEVEL).map(cap -> {
			int level = cap.getLevel();
			player.sendSystemMessage(Component.translatable(TranslateKeys.LEVELING_INFO_LEVEL, level));

			if (cap.isMaxLevel()) {
				player.sendSystemMessage(Component.translatable(TranslateKeys.JADE_LEVEL_MAX));
			} else {
				player.sendSystemMessage(Component.translatable(
						TranslateKeys.LEVELING_INFO_XP,
						LevelXpCache.getXpProgress(cap.getXp(), level),
						LevelXpCache.getXpToNext(level)));
			}
			return 1;
		}).orElse(0);
	}

	private static int setLevel(CommandSourceStack source, int requestedLevel) {
		ServerPlayer player;
		try {
			player = source.getPlayerOrException();
		} catch (CommandSyntaxException e) {
			source.sendFailure(Component.translatable(TranslateKeys.COMMAND_PLAYER_ONLY));
			return 0;
		}

		if (!canModify(player)) {
			source.sendFailure(Component.translatable(TranslateKeys.COMMAND_NO_PERM));
			return 0;
		}

		int level = Math.min(Math.max(requestedLevel, LevelXpCache.getStartLevel()), LevelXpCache.getMaxLevel());

		return player.getCapability(ModCapabilities.PLAYER_LEVEL).map(cap -> {
			cap.setXp(LevelXpCache.getXpUpTo(level));
			LevelingEvents.syncLevel(player, cap);
			player.sendSystemMessage(Component.translatable(TranslateKeys.LEVELING_SET_LEVEL, level));
			return 1;
		}).orElse(0);
	}

	/** Creative players and operators (permission level >= 2) may modify their own level. */
	private static boolean canModify(ServerPlayer player) {
		return player.isCreative() || player.hasPermissions(2);
	}
}
