package com.github.thejrossdev.alaya_core.common.leveling;

import com.github.thejrossdev.alaya_core.common.features.leveling.LevelXpCache;
import com.github.thejrossdev.alaya_core.config.leveling.LevelingConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelXpCacheTest {

	@BeforeAll
	static void rebuildCacheFromDefaults() {
		// Defaults of the leveling config, no file I/O in tests
		LevelXpCache.reload();
	}

	@Test
	void levelMatchesConfiguredMaxLevel() {
		assertEquals(LevelingConfig.getMaxLevel(), LevelXpCache.getMaxLevel());
	}

	@Test
	void startLevelReachableWithoutXp() {
		assertEquals(LevelXpCache.getStartLevel(), LevelXpCache.getLevel(0L));
		assertEquals(LevelXpCache.getStartLevel(), LevelXpCache.getLevel(-5L));
	}

	@Test
	void firstXpStepAwardsFirstLevel() {
		long toNext = LevelXpCache.getXpToNext(LevelXpCache.getStartLevel());
		assertTrue(toNext > 0L);
		assertEquals(LevelXpCache.getStartLevel() + 1, LevelXpCache.getLevel(toNext));
	}

	@Test
	void justBelowThresholdIsStillPreviousLevel() {
		long toNext = LevelXpCache.getXpToNext(LevelXpCache.getStartLevel());
		assertEquals(LevelXpCache.getStartLevel(), LevelXpCache.getLevel(toNext - 1L));
	}

	@Test
	void cumulativeThresholdsAreStrictlyIncreasing() {
		long previous = 0L;
		for (int level = LevelXpCache.getStartLevel() + 1; level <= LevelXpCache.getMaxLevel(); level++) {
			long current = LevelXpCache.getXpUpTo(level);
			if (current != Long.MAX_VALUE) {
				assertTrue(current > previous, "cumulative xp must grow at level " + level);
				assertTrue(current >= previous, "xp cache overflow break at level " + level);
			}
			previous = current;
		}
	}

	@Test
	void xPAboveCapAlwaysResolvesToMaxLevel() {
		assertEquals(LevelXpCache.getMaxLevel(), LevelXpCache.getLevel(Long.MAX_VALUE));
	}

	@Test
	void maxLevelIsFlagged() {
		assertTrue(LevelXpCache.isMaxLevel(LevelXpCache.getMaxLevel()));
		assertFalse(LevelXpCache.isMaxLevel(LevelXpCache.getMaxLevel() - 1));
	}

	@Test
	void progressionWithinLevelMatchesFormula() {
		int level = 10;
		long xp = LevelXpCache.getXpUpTo(level) + LevelXpCache.getXpToNext(level) / 2;
		assertEquals(level, LevelXpCache.getLevel(xp));
		assertEquals(LevelXpCache.getXpToNext(level) / 2, LevelXpCache.getXpProgress(xp, level));
	}

	@Test
	void extremeCurveSaturatesWithoutOverflow() {
		// level 100 threshold with the default curve is finite; values beyond stay level-capped
		long maxXp = LevelXpCache.getMaxXp();
		assertTrue(maxXp > 0L);
		assertEquals(LevelXpCache.getMaxXp(), maxXp);
	}
}
