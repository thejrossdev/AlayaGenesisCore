package com.github.thejrossdev.alaya_core.config.curse;

import com.github.thejrossdev.alaya_core.config.JsonConfig;

/**
 * Configuration of the witch curse feature, stored as
 * {@code config/AlayaCore/curse.json}.
 *
 * <p>Follows the same JSON-backed pattern as the leveling configuration, so
 * operators can tune the curse without recompiling the mod.</p>
 *
 * @since 1.0
 */
public class CurseConfig extends JsonConfig<CurseConfigData> {
	private static final CurseConfig INSTANCE = new CurseConfig();

	private CurseConfig() {
	}

	/**
	 * Returns the shared configuration instance.
	 *
	 * @return the singleton configuration
	 */
	public static CurseConfig getInstance() {
		return INSTANCE;
	}

	@Override
	protected String getFileName() {
		return "curse.json";
	}

	@Override
	protected Class<CurseConfigData> getDataClass() {
		return CurseConfigData.class;
	}

	@Override
	protected CurseConfigData createDefaults() {
		return new CurseConfigData();
	}

	/**
	 * Returns the chance of a curse per check, clamped to a sane range.
	 *
	 * @return probability between {@code 0.0} and {@code 1.0}
	 */
	public static double getChance() {
		double chance = INSTANCE.getOrDefault().curse.chance;
		return Math.max(0.0D, Math.min(1.0D, chance));
	}

	/**
	 * Returns how often a witch attempts a curse, in ticks.
	 *
	 * @return positive interval, at least one tick
	 */
	public static int getCheckIntervalTicks() {
		return Math.max(1, INSTANCE.getOrDefault().curse.checkIntervalTicks);
	}

	/**
	 * Returns the maximum distance at which a curse may land.
	 *
	 * @return non-negative distance in blocks
	 */
	public static double getMaxDistance() {
		return Math.max(0.0D, INSTANCE.getOrDefault().curse.maxDistance);
	}

	/**
	 * Reports whether cursing witches are protected from despawning.
	 *
	 * @return {@code true} if the curse caster must persist
	 */
	public static boolean isPreventDespawn() {
		return INSTANCE.getOrDefault().witch.preventDespawn;
	}

	/**
	 * Reports whether the curse caster is outlined for the cursed player.
	 *
	 * @return {@code true} if the caster should glow
	 */
	public static boolean isShowCasterGlow() {
		return INSTANCE.getOrDefault().witch.showCasterGlow;
	}
}
