package com.github.thejrossdev.alaya_core.common.event;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.common.features.curse.WitchCurseManager;
import com.github.thejrossdev.alaya_core.common.features.curse.WitchCurseSavedData;
import com.github.thejrossdev.alaya_core.config.curse.CurseConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Witch;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

/**
 * Forge event handlers wiring the witch curse into the game.
 *
 * <p>Responsibilities are deliberately narrow: decide <em>when</em> a curse may
 * happen, keep a cursing witch from despawning, lift curses when the caster dies,
 * and make sure a curse survives the victim's death. All state changes are
 * delegated to {@link WitchCurseManager}.</p>
 *
 * @since 1.0
 */
@Mod.EventBusSubscriber(modid = Alaya_core.MODID)
public class WitchCurseEvents {
	/**
	 * Periodically lets a witch curse the player it is targeting.
	 *
	 * <p>Runs on the server only. The random roll is throttled by the configured
	 * interval, so no dice are thrown every tick. The first eligible tick is offset by
	 * the witch's entity id, which spreads the checks across ticks instead of making
	 * every witch in a crowd fire on the same one.</p>
	 *
	 * @param event the per-tick living entity event
	 */
	@SubscribeEvent
	public static void onWitchTick(@NotNull LivingEvent.LivingTickEvent event) {
		LivingEntity entity = event.getEntity();

		if (!(entity instanceof Witch witch) || witch.level().isClientSide()) {
			return;
		}

		int interval = CurseConfig.getCheckIntervalTicks();
		if ((witch.tickCount + witch.getId()) % interval != 0) {
			return;
		}

		if (!(witch.getTarget() instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()) {
			return;
		}

		double maxDistance = CurseConfig.getMaxDistance();
		if (witch.distanceToSqr(player) > maxDistance * maxDistance) {
			return;
		}

		if (WitchCurseManager.isCursed(player)) {
			return;
		}

		if (witch.getRandom().nextDouble() >= CurseConfig.getChance()) {
			return;
		}

		WitchCurseManager.applyCurse(witch, player);
	}

	/**
	 * Lifts every curse of a witch that dies.
	 *
	 * @param event the death event
	 */
	@SubscribeEvent
	public static void onWitchDeath(@NotNull LivingDeathEvent event) {
		if (!(event.getEntity() instanceof Witch witch) || witch.level().isClientSide()) {
			return;
		}
		WitchCurseManager.clearCursesOfWitch(witch);
	}

	/**
	 * Reconciles a witch's protection flag whenever it enters a level.
	 *
	 * <p>Needed because the flag lives in the entity's NBT and is written back to the
	 * region file on chunk unload. A curse lifted while the chunk was unloaded leaves a
	 * stale flag behind, so the decision must be re-derived from the saved curse data
	 * on load instead of trusting the entity alone.</p>
	 *
	 * @param event the entity join event
	 */
	@SubscribeEvent
	public static void onEntityJoinLevel(@NotNull EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Witch witch)) {
			return;
		}

		WitchCurseManager.reconcileCaster(witch);
	}

	/**
	 * Prevents a curse-casting witch from despawning.
	 *
	 * <p>The witch is still unloaded together with its chunk, which is the intended
	 * behaviour: vanilla writes the entity to the region file and restores it,
	 * curse state included, as soon as a player returns. Blocking the despawn only
	 * prevents the irreversible removal.</p>
	 *
	 * <p>This runs for every mob on every tick, so the decision is made from a flag
	 * stored in the witch's own NBT instead of a world-data lookup.</p>
	 *
	 * @param event the despawn query
	 */
	@SubscribeEvent
	public static void onAllowDespawn(@NotNull MobSpawnEvent.AllowDespawn event) {
		if (!CurseConfig.isPreventDespawn()) {
			return;
		}

		Mob mob = event.getEntity();
		if (!(mob instanceof Witch witch)) {
			return;
		}

		if (witch.getPersistentData().getBoolean(WitchCurseManager.CASTER_FLAG_KEY)) {
			event.setResult(Event.Result.DENY);
		}
	}
	/**
	 * Keeps the curse across player death.
	 *
	 * <p>Vanilla discards active effects when a player respawns, so without this the
	 * curse could be washed away by dying once.</p>
	 *
	 * <p>This must run on {@link PlayerEvent.PlayerRespawnEvent} rather than on
	 * {@link PlayerEvent.Clone}: the clone event fires inside
	 * {@code ServerPlayer#restoreFrom}, which happens before the server sends
	 * {@code ClientboundRespawnPacket}. An effect added there sends its update packet
	 * to the <em>old</em> client-side player, which is then replaced by a fresh
	 * {@code LocalPlayer} during respawn handling — so the cure would silently
	 * disappear on the client while the server still believed it was active. The
	 * respawn event fires after the respawn packet, so the effect reaches the new
	 * client-side player.</p>
	 *
	 * @param event the respawn event, fired after the respawn packet was sent
	 */
	@SubscribeEvent
	public static void onPlayerRespawn(@NotNull PlayerEvent.PlayerRespawnEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)
				|| !(player.level() instanceof ServerLevel level)) {
			return;
		}

		if (WitchCurseManager.isCursed(player)) {
			// Already carried over (dimension change or keep-everything respawn).
			return;
		}

		boolean bound = WitchCurseSavedData.get(level).isCursed(player.getUUID());

		if (!bound) {
			return;
		}

		player.addEffect(WitchCurseManager.newCurse());
	}

	/**
	 * Re-applies the curse when a cursed player joins.
	 *
	 * <p>Covers the edge case where the effect was lost, for example after a crash
	 * that saved the world data but not the player file.</p>
	 *
	 * @param event the login event
	 */
	@SubscribeEvent
	public static void onPlayerLoggedIn(@NotNull PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)
				|| !(player.level() instanceof ServerLevel level)) {
			return;
		}

		if (!WitchCurseSavedData.get(level).isCursed(player.getUUID())) {
			return;
		}

		if (WitchCurseManager.isCursed(player)) {
			return;
		}

		player.addEffect(WitchCurseManager.newCurse());
	}
}
