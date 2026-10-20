package com.github.thejrossdev.alaya_core.common.features.curse;

import com.github.thejrossdev.alaya_core.Alaya_core;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * World-level registry of active curses, stored as one mapping
 * {@code cursed player UUID -> curse entry}.
 *
 * <p>This is the authoritative source of truth for the witch curse feature. It
 * lives in {@code level.dat} alongside vanilla saved data, so it survives server
 * restarts, player deaths and unloaded chunks. The visible {@code witch_curse} mob
 * effect is only the manifestation of an entry here; keeping the mapping separate
 * is what allows a curse to be lifted while its victim is offline.</p>
 *
 * <p>An entry may have no caster at all — that is how curses applied by command are
 * represented. Such a curse still survives death and is still lifted by the
 * cleansing draught, but killing a witch cannot end it.</p>
 *
 * <p>Only one witch may curse a given player at a time, which is why the mapping is
 * one-to-one and {@link #bind} refuses to overwrite an existing entry.</p>
 *
 * @since 1.0
 */
public class WitchCurseSavedData extends SavedData {
	private static final String DATA_NAME = Alaya_core.MODID + "_witch_curses";
	private static final String TAG_CURSES = "Curses";
	private static final String TAG_PLAYER = "Player";
	private static final String TAG_WITCH = "Witch";

	private final Map<UUID, UUID> cursedBy = new HashMap<>();
	private final Set<UUID> casterless = new HashSet<>();
	/** Reverse index, so {@link #isCaster} stays O(1) on the entity tick path. */
	private final Set<UUID> casters = new HashSet<>();

	/**
	 * Creates an empty registry, used when a world has no saved data yet.
	 */
	public WitchCurseSavedData() {
	}

	/**
	 * Reads the registry from its saved form.
	 *
	 * @param tag the compound tag previously produced by {@link #save(CompoundTag)}
	 * @return the restored registry
	 */
	public static WitchCurseSavedData load(@NotNull CompoundTag tag) {
		WitchCurseSavedData data = new WitchCurseSavedData();
		ListTag list = tag.getList(TAG_CURSES, Tag.TAG_COMPOUND);

		for (int i = 0; i < list.size(); i++) {
			CompoundTag entry = list.getCompound(i);
			if (!entry.hasUUID(TAG_PLAYER)) {
				continue;
			}

			UUID playerId = entry.getUUID(TAG_PLAYER);
			if (entry.hasUUID(TAG_WITCH)) {
				UUID witchId = entry.getUUID(TAG_WITCH);
				data.cursedBy.put(playerId, witchId);
				data.casters.add(witchId);
			} else {
				data.casterless.add(playerId);
			}
		}
		return data;
	}

	/**
	 * Returns the registry of the given server, loading or creating it on demand.
	 *
	 * @param level any level of the running server
	 * @return the shared registry instance
	 */
	public static WitchCurseSavedData get(@NotNull ServerLevel level) {
		return level.getServer().overworld().getDataStorage()
				.computeIfAbsent(WitchCurseSavedData::load, WitchCurseSavedData::new, DATA_NAME);
	}

	/**
	 * Writes the registry to its saved form.
	 *
	 * @param tag the tag to write into
	 * @return the same tag, for chaining
	 */
	@Override
	public CompoundTag save(@NotNull CompoundTag tag) {
		ListTag list = new ListTag();

		for (Map.Entry<UUID, UUID> entry : this.cursedBy.entrySet()) {
			list.add(entry(entry.getKey(), entry.getValue()));
		}

		for (UUID playerId : this.casterless) {
			list.add(entry(playerId, null));
		}

		tag.put(TAG_CURSES, list);
		return tag;
	}

	/**
	 * Builds one serialized entry.
	 *
	 * @param playerId the cursed player
	 * @param witchId the caster, or {@code null} for a command-applied curse
	 * @return the entry tag
	 */
	private static CompoundTag entry(@NotNull UUID playerId, @Nullable UUID witchId) {
		CompoundTag entry = new CompoundTag();
		entry.putUUID(TAG_PLAYER, playerId);
		if (witchId != null) {
			entry.putUUID(TAG_WITCH, witchId);
		}
		return entry;
	}

	/**
	 * Records a curse.
	 *
	 * @param playerId the cursed player
	 * @param witchId the witch responsible, or {@code null} for a curse with no caster
	 * @return {@code true} if the entry was created, {@code false} if the player was
	 *         already cursed (in which case nothing changes)
	 */
	public boolean bind(@NotNull UUID playerId, @Nullable UUID witchId) {
		if (isCursed(playerId)) {
			return false;
		}

		if (witchId == null) {
			this.casterless.add(playerId);
		} else {
			this.cursedBy.put(playerId, witchId);
			this.casters.add(witchId);
		}

		this.setDirty();
		return true;
	}

	/**
	 * Removes the curse of one player.
	 *
	 * @param playerId the player whose curse should be forgotten
	 * @return the witch that had cursed the player, or {@code null} if the player was
	 *         not cursed or the curse had no caster
	 */
	@Nullable
	public UUID unbindPlayer(@NotNull UUID playerId) {
		UUID witchId = this.cursedBy.remove(playerId);

		if (witchId != null) {
			this.casters.remove(witchId);
			if (this.cursedBy.containsValue(witchId)) {
				// The witch still holds another curse, so keep the reverse index entry.
				this.casters.add(witchId);
			}
			this.setDirty();
			return witchId;
		}

		if (this.casterless.remove(playerId)) {
			this.setDirty();
		}
		return null;
	}

	/**
	 * Removes every curse cast by one witch.
	 *
	 * @param witchId the dead witch
	 * @return identifiers of all players that were freed by this call
	 */
	public Set<UUID> unbindWitch(@NotNull UUID witchId) {
		Set<UUID> freed = new HashSet<>();

		this.cursedBy.entrySet().removeIf(entry -> {
			if (!entry.getValue().equals(witchId)) {
				return false;
			}
			freed.add(entry.getKey());
			return true;
		});

		if (!freed.isEmpty()) {
			this.casters.remove(witchId);
			this.setDirty();
		}
		return freed;
	}

	/**
	 * Looks up the witch that cursed a player.
	 *
	 * @param playerId the player to check
	 * @return the cursing witch, or {@code null} if the player is not cursed or the
	 *         curse has no caster
	 */
	@Nullable
	public UUID witchOf(@NotNull UUID playerId) {
		return this.cursedBy.get(playerId);
	}

	/**
	 * Checks whether a player is cursed.
	 *
	 * @param playerId the player to check
	 * @return {@code true} if the player has an active curse
	 */
	public boolean isCursed(@NotNull UUID playerId) {
		return this.cursedBy.containsKey(playerId) || this.casterless.contains(playerId);
	}

	/**
	 * Checks whether a witch is currently holding at least one curse.
	 *
	 * @param witchId the witch to check
	 * @return {@code true} if the witch cursed somebody
	 */
	public boolean isCaster(@NotNull UUID witchId) {
		return this.casters.contains(witchId);
	}
}
