package com.github.thejrossdev.alaya_core.common.features.curse;

import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import com.github.thejrossdev.alaya_core.config.curse.CurseConfig;
import com.github.thejrossdev.alaya_core.init.ModMobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Single entry point for every witch-curse operation: applying, lifting,
 * querying, and answering who cursed whom.
 *
 * <p>The class is stateless; all persistence lives in {@link WitchCurseSavedData}
 * and in the vanilla mob effect itself. This separation keeps the rule "one curse
 * per player" in one place and lets commands, events and the cleansing potion
 * share exactly the same code path.</p>
 *
 * @since 1.0
 */
public final class WitchCurseManager {
	/**
	 * Key inside a witch's Forge persistent data marking it as an active curse caster.
	 * Read on the hot despawn path, so it must stay a plain boolean lookup.
	 */
	public static final String CASTER_FLAG_KEY = "alaya_core:curse_caster";

	/** Vertical offset used when spawning the curse particle burst around the victim. */
	private static final double PARTICLE_Y_OFFSET = 1.0D;

	private WitchCurseManager() {
	}

	/**
	 * Checks whether a player currently carries the curse effect.
	 *
	 * @param livingEntity the entity to inspect
	 * @return {@code true} if the curse effect is present
	 */
	public static boolean isCursed(@NotNull LivingEntity livingEntity) {
		return livingEntity.hasEffect(ModMobEffects.WITCH_CURSE.get());
	}

	/**
	 * Applies the curse to a player on behalf of a witch.
	 *
	 * <p>Nothing happens if the player already carries the effect — this is the
	 * "cannot be cursed twice while the effect is active" rule.</p>
	 *
	 * @param witch the witch performing the curse
	 * @param player the victim
	 * @return {@code true} if the curse was applied, {@code false} if the player was
	 *         already cursed or the witch is not in a server level
	 */
	public static boolean applyCurse(@NotNull Witch witch, @NotNull Player player) {
		if (!(witch.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)) {
			return false;
		}

		if (isCursed(serverPlayer)) {
			return false;
		}

		WitchCurseSavedData data = WitchCurseSavedData.get(level);
		if (data.isCursed(serverPlayer.getUUID())) {
			// Saved data and the effect disagreed; trust the effect and re-sync it.
			serverPlayer.addEffect(newCurse());
			return false;
		}

		MobEffectInstance curse = newCurse();
		if (!serverPlayer.addEffect(curse, witch)) {
			// The effect was refused (for example by another mod), so nothing is recorded.
			return false;
		}

		data.bind(serverPlayer.getUUID(), witch.getUUID());
		witch.getPersistentData().putBoolean(CASTER_FLAG_KEY, true);
		if (CurseConfig.isShowCasterGlow()) {
			witch.setGlowingTag(true);
		}
		playCurseEffects(level, serverPlayer);
		serverPlayer.sendSystemMessage(Component.translatable(TranslateKeys.CURSE_APPLIED));
		return true;
	}

	/**
	 * Applies the curse without a witch, for commands and debugging.
	 *
	 * <p>The curse is recorded in {@link WitchCurseSavedData} with no caster, so it
	 * survives death and can still be lifted by the cleansing draught, but killing a
	 * witch has no effect on it.</p>
	 *
	 * @param player the victim
	 * @return {@code true} if the curse was applied
	 */
	public static boolean applyCurseWithoutCaster(@NotNull Player player) {
		if (!(player instanceof ServerPlayer serverPlayer) || isCursed(serverPlayer)) {
			return false;
		}

		if (!serverPlayer.addEffect(newCurse())) {
			return false;
		}

		if (serverPlayer.level() instanceof ServerLevel level) {
			WitchCurseSavedData.get(level).bind(serverPlayer.getUUID(), null);
		}

		serverPlayer.sendSystemMessage(Component.translatable(TranslateKeys.CURSE_APPLIED));
		return true;
	}

	/**
	 * Lifts the curse from an entity and forgets the binding.
	 *
	 * <p>Works with a plain {@link LivingEntity} because the cleansing potion may
	 * land on any entity; only players can be registered in the saved data.</p>
	 *
	 * @param livingEntity the entity to cleanse
	 * @return {@code true} if a curse was actually removed
	 */
	public static boolean clearCurse(@NotNull LivingEntity livingEntity) {
		if (!isCursed(livingEntity)) {
			return false;
		}

		if (!livingEntity.removeEffect(ModMobEffects.WITCH_CURSE.get())) {
			// Another mod cancelled the removal, so the binding must stay intact.
			return false;
		}

		if (livingEntity instanceof ServerPlayer serverPlayer
				&& serverPlayer.level() instanceof ServerLevel level) {
			WitchCurseSavedData data = WitchCurseSavedData.get(level);
			UUID witchId = data.unbindPlayer(serverPlayer.getUUID());
			releaseCasterProtection(level, witchId);
			serverPlayer.sendSystemMessage(Component.translatable(TranslateKeys.CURSE_LIFTED_BY_POTION));
		}

		return true;
	}

	/**
	 * Lifts every curse cast by a witch, used when that witch dies.
	 *
	 * <p>Victims are looked up on the server rather than through the level, so a
	 * player who is currently in another dimension is cleansed as well. Offline
	 * victims keep their saved-data entry removed, so the curse does not come back
	 * on their next login.</p>
	 *
	 * @param witch the dead witch
	 * @return number of players that were freed
	 */
	public static int clearCursesOfWitch(@NotNull Witch witch) {
		if (!(witch.level() instanceof ServerLevel level)) {
			return 0;
		}

		WitchCurseSavedData data = WitchCurseSavedData.get(level);
		var freedPlayers = data.unbindWitch(witch.getUUID());

		ServerLevel serverLevel = level;
		for (var playerId : freedPlayers) {
			ServerPlayer online = serverLevel.getServer().getPlayerList().getPlayer(playerId);
			if (online != null) {
				online.removeEffect(ModMobEffects.WITCH_CURSE.get());
				online.sendSystemMessage(Component.translatable(TranslateKeys.CURSE_LIFTED_BY_KILL));
			}
		}
		return freedPlayers.size();
	}

	/**
	 * Releases a witch from the curse that kept it in the world.
	 *
	 * <p>Called after a curse is lifted. As soon as the witch no longer holds any
	 * curse it stops being protected from despawning, so vanilla removes it like any
	 * other witch once the player moves away. This is deliberately reversible: the
	 * protection decisions are made on every despawn query instead of being burned
	 * into the entity, because {@code Mob#setPersistenceRequired()} has no counterpart
	 * and would pin the witch forever.</p>
	 *
	 * @param level any level of the running server
	 * @param witchId the witch that may still be protected
	 */
	private static void releaseCasterProtection(@NotNull ServerLevel level, @Nullable UUID witchId) {
		if (witchId == null || WitchCurseSavedData.get(level).isCaster(witchId)) {
			return;
		}

		for (ServerLevel candidate : level.getServer().getAllLevels()) {
			if (candidate.getEntity(witchId) instanceof Witch witch) {
				reconcileCaster(witch);
				return;
			}
		}
	}

	/**
	 * Brings a witch's protection flag in line with the saved curse data.
	 *
	 * <p>Must be called whenever a witch enters a level, because the flag lives in the
	 * entity's own NBT and can therefore outlive the curse: a witch whose last curse
	 * was lifted while its chunk was unloaded keeps the old flag in the region file.
	 * Reconciling in both directions is what stops such a witch from reappearing as an
	 * unkillable squatter the next time the player walks past.</p>
	 *
	 * <p>When the flag has to be cleared, a legacy pinned witch is removed as well. An
	 * earlier build called {@code setPersistenceRequired()} while casting, and vanilla
	 * offers no way to undo that, so such a witch would otherwise stay forever.
	 * Witches that legitimately persist — raid members and name-tagged witches — are
	 * left alone.</p>
	 *
	 * @param witch the witch to reconcile
	 */
	public static void reconcileCaster(@NotNull Witch witch) {
		if (!(witch.level() instanceof ServerLevel level)) {
			return;
		}

		boolean flagged = witch.getPersistentData().getBoolean(CASTER_FLAG_KEY);
		boolean caster = WitchCurseSavedData.get(level).isCaster(witch.getUUID());

		if (caster) {
			if (!flagged) {
				witch.getPersistentData().putBoolean(CASTER_FLAG_KEY, true);
			}
			return;
		}

		if (!flagged) {
			return;
		}

		witch.getPersistentData().remove(CASTER_FLAG_KEY);
		witch.setGlowingTag(false);
		dropLegacyPinnedWitch(witch);
	}

	/**
	 * Removes a witch that an earlier build pinned irreversibly.
	 *
	 * @param witch the witch whose last curse is gone
	 */
	private static void dropLegacyPinnedWitch(@NotNull Witch witch) {
		if (!witch.isPersistenceRequired()) {
			return;
		}

		if (witch.hasActiveRaid() || witch.hasCustomName()) {
			return;
		}

		witch.discard();
	}

	/**
	 * Creates a fresh infinite curse instance.
	 *
	 * @return a new effect instance carrying the curse
	 */
	@NotNull
	public static MobEffectInstance newCurse() {
		return new MobEffectInstance(ModMobEffects.WITCH_CURSE.get(),
				MobEffectInstance.INFINITE_DURATION, 0, false, true, true);
	}

	/**
	 * Produces the visual and audible feedback of a fresh curse.
	 *
	 * @param level the server level holding the victim
	 * @param player the victim
	 */
	private static void playCurseEffects(@NotNull ServerLevel level, @NotNull ServerPlayer player) {
		level.sendParticles(ParticleTypes.WITCH,
				player.getX(), player.getY() + PARTICLE_Y_OFFSET, player.getZ(),
				40, 0.4D, 0.6D, 0.4D, 0.02D);

		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.WITCH_CELEBRATE, SoundSource.HOSTILE, 1.0F, 0.7F);
	}
}
