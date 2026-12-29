package com.github.thejrossdev.alaya_core.config.curse;

import com.google.gson.annotations.SerializedName;

/**
 * Serializable shape of the witch curse configuration.
 *
 * <p>Defaults are tuned so the feature is noticeable but not oppressive: a witch
 * that has a player as its target curses roughly once every twenty seconds on
 * average until it succeeds.</p>
 *
 * @since 1.0
 */
public class CurseConfigData {
	@SerializedName("curse")
	public Curse curse = new Curse();

	@SerializedName("witch")
	public Witch witch = new Witch();

	/**
	 * Settings of the curse itself.
	 */
	public static class Curse {
		/** Probability of a curse per check, as a fraction of one. */
		@SerializedName("chance")
		public double chance = 0.05D;

		/** How often a witch tries to curse, in ticks. */
		@SerializedName("check_interval_ticks")
		public int checkIntervalTicks = 100;

		/** Maximum distance in blocks between a witch and its target. */
		@SerializedName("max_distance")
		public double maxDistance = 16.0D;
	}

	/**
	 * Settings of the witch that may cast the curse.
	 */
	public static class Witch {
		/** Whether a witch that cursed somebody is protected from despawning. */
		@SerializedName("prevent_despawn")
		public boolean preventDespawn = true;

		/** Whether a glowing outline is applied to a witch that cursed somebody. */
		@SerializedName("show_caster_glow")
		public boolean showCasterGlow = true;
	}
}
