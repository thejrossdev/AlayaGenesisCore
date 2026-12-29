package com.github.thejrossdev.alaya_core.client.gui.render;

import net.minecraft.Util;
import net.minecraft.util.Mth;

/**
 * Timing, easing and colour helpers shared by the animated GUI.
 *
 * <p>Time comes from {@link Util#getMillis()} rather than tick counters, so
 * animations stay smooth independently of the server tick rate and of the frame
 * rate. Durations are expressed in milliseconds.</p>
 *
 * @since 1.0
 */
public final class GuiAnim {
	private GuiAnim() {
	}

	/**
	 * Returns milliseconds elapsed since a start timestamp.
	 *
	 * @param startMillis the timestamp captured when the animation began
	 * @return elapsed time in milliseconds, never negative
	 */
	public static long elapsed(long startMillis) {
		return Math.max(0L, Util.getMillis() - startMillis);
	}

	/**
	 * Returns the normalised progress of a timed animation.
	 *
	 * @param startMillis the timestamp captured when the animation began
	 * @param durationMillis total duration, values below one are treated as one
	 * @return progress in {@code [0, 1]}
	 */
	public static float progress(long startMillis, int durationMillis) {
		int duration = Math.max(1, durationMillis);
		return Mth.clamp((float) elapsed(startMillis) / duration, 0.0F, 1.0F);
	}

	/**
	 * Decelerating cubic ease, the default for elements entering the screen.
	 *
	 * @param t linear progress in {@code [0, 1]}
	 * @return eased value in {@code [0, 1]}
	 */
	public static float easeOutCubic(float t) {
		float clamped = Mth.clamp(t, 0.0F, 1.0F);
		float inverse = 1.0F - clamped;
		return 1.0F - inverse * inverse * inverse;
	}

	/**
	 * Decelerating quintic ease, used where a softer settle is wanted.
	 *
	 * @param t linear progress in {@code [0, 1]}
	 * @return eased value in {@code [0, 1]}
	 */
	public static float easeOutQuint(float t) {
		float clamped = Mth.clamp(t, 0.0F, 1.0F);
		float inverse = 1.0F - clamped;
		return 1.0F - inverse * inverse * inverse * inverse * inverse;
	}

	/**
	 * Slight overshoot, used for accents that should feel springy.
	 *
	 * <p>Kept small on purpose: a container screen that bounces reads as a bug
	 * rather than as polish.</p>
	 *
	 * @param t linear progress in {@code [0, 1]}
	 * @return eased value, briefly above {@code 1}
	 */
	public static float easeOutBack(float t) {
		float clamped = Mth.clamp(t, 0.0F, 1.0F);
		float c1 = 1.20F;
		float c3 = c1 + 1.0F;
		float inverse = clamped - 1.0F;
		return 1.0F + c3 * inverse * inverse * inverse + c1 * inverse * inverse;
	}

	/**
	 * Smooth acceleration then deceleration, used for looping pulses.
	 *
	 * @param t linear progress in {@code [0, 1]}
	 * @return eased value in {@code [0, 1]}
	 */
	public static float easeInOutSine(float t) {
		float clamped = Mth.clamp(t, 0.0F, 1.0F);
		return (float) (-(Math.cos(Math.PI * clamped) - 1.0D) / 2.0D);
	}

	/**
	 * Replaces the alpha channel of a packed ARGB colour.
	 *
	 * @param color the source colour
	 * @param alpha new alpha in {@code [0, 1]}
	 * @return the colour with the requested alpha
	 */
	public static int withAlpha(int color, float alpha) {
		int a = Math.round(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F);
		return (a << 24) | (color & 0xFFFFFF);
	}

	/**
	 * Multiplies the existing alpha of a colour.
	 *
	 * @param color the source colour
	 * @param factor multiplier applied to the current alpha
	 * @return the scaled colour
	 */
	public static int fade(int color, float factor) {
		int a = Math.round(((color >>> 24) & 0xFF) * Mth.clamp(factor, 0.0F, 1.0F));
		return (a << 24) | (color & 0xFFFFFF);
	}

	/**
	 * Linearly blends two packed ARGB colours, including their alpha.
	 *
	 * @param from colour at {@code t == 0}
	 * @param to colour at {@code t == 1}
	 * @param t blend factor
	 * @return the interpolated colour
	 */
	public static int lerpColor(int from, int to, float t) {
		float clamped = Mth.clamp(t, 0.0F, 1.0F);
		int a = Mth.lerpInt(clamped, (from >>> 24) & 0xFF, (to >>> 24) & 0xFF);
		int r = Mth.lerpInt(clamped, (from >> 16) & 0xFF, (to >> 16) & 0xFF);
		int g = Mth.lerpInt(clamped, (from >> 8) & 0xFF, (to >> 8) & 0xFF);
		int b = Mth.lerpInt(clamped, from & 0xFF, to & 0xFF);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	/**
	 * Pulls a colour towards its perceived grey, keeping the original alpha.
	 *
	 * <p>Used for disabled controls. Mixing towards grey instead of simply lowering the
	 * alpha keeps the control readable while still reading as unavailable — a flat
	 * transparency drop makes text on a dark panel disappear entirely.</p>
	 *
	 * @param color the source colour
	 * @param amount how much grey to mix in, {@code 0} keeps the colour and {@code 1} is grey
	 * @return the desaturated colour
	 */
	public static int desaturate(int color, float amount) {
		float clamped = Mth.clamp(amount, 0.0F, 1.0F);
		int r = (color >> 16) & 0xFF;
		int g = (color >> 8) & 0xFF;
		int b = color & 0xFF;
		int grey = Math.round(0.299F * r + 0.587F * g + 0.114F * b);

		int mixedR = Math.round(r + (grey - r) * clamped);
		int mixedG = Math.round(g + (grey - g) * clamped);
		int mixedB = Math.round(b + (grey - b) * clamped);

		return (color & 0xFF000000) | (mixedR << 16) | (mixedG << 8) | mixedB;
	}

	/**
	 * A value that eases towards a target over real time.
	 *
	 * <p>Frame-rate independent: {@link #update()} measures the elapsed milliseconds
	 * since its previous call and moves the value with an exponential approach, so a
	 * dropped frame does not slow the animation down.</p>
	 */
	public static final class AnimatedFloat {
		private final float ratePerSecond;
		private float value;
		private float target;
		private long lastMillis = -1L;

		/**
		 * Creates an animated value.
		 *
		 * @param initial starting value
		 * @param ratePerSecond approach rate; larger values settle faster
		 */
		public AnimatedFloat(float initial, float ratePerSecond) {
			this.value = initial;
			this.target = initial;
			this.ratePerSecond = Math.max(0.001F, ratePerSecond);
		}

		/**
		 * Sets the value to jump to without animating.
		 *
		 * @param newValue the value to adopt immediately
		 */
		public void snapTo(float newValue) {
			this.value = newValue;
			this.target = newValue;
			this.lastMillis = -1L;
		}

		/**
		 * Sets the value to ease towards.
		 *
		 * @param newTarget destination value
		 */
		public void setTarget(float newTarget) {
			this.target = newTarget;
		}

		/**
		 * Advances the animation and returns the current value.
		 *
		 * @return the eased current value
		 */
		public float update() {
			long now = Util.getMillis();

			if (this.lastMillis < 0L) {
				this.lastMillis = now;
				return this.value;
			}

			float seconds = (now - this.lastMillis) / 1000.0F;
			this.lastMillis = now;

			if (seconds <= 0.0F) {
				return this.value;
			}

			// Exponential approach: closes a constant fraction of the gap per unit time.
			float factor = 1.0F - (float) Math.exp(-this.ratePerSecond * seconds);
			this.value += (this.target - this.value) * factor;

			if (Math.abs(this.target - this.value) < 0.0005F) {
				this.value = this.target;
			}
			return this.value;
		}

		/**
		 * Returns the current value without advancing time.
		 *
		 * @return the current value
		 */
		public float peek() {
			return this.value;
		}
	}
}
