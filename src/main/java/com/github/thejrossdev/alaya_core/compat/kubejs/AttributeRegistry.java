package com.github.thejrossdev.alaya_core.compat.kubejs;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AttributeRegistry {
	private static final Map<Item, Map<UUID, AttributeSpec>> ITEM_SPECS = new ConcurrentHashMap<>();
	private static final Map<EntityType<?>, Map<UUID, AttributeSpec>> ENTITY_SPECS = new ConcurrentHashMap<>();

	private AttributeRegistry() {
	}

	public static void addItem(Item item, AttributeSpec spec) {
		ITEM_SPECS.computeIfAbsent(item, key -> new ConcurrentHashMap<>()).put(spec.uuid(), spec);
	}

	public static boolean removeItem(Item item, UUID uuid) {
		Map<UUID, AttributeSpec> specs = ITEM_SPECS.get(item);
		if (specs == null || specs.remove(uuid) == null) {
			return false;
		}
		if (specs.isEmpty()) {
			ITEM_SPECS.remove(item);
		}
		return true;
	}

	public static Collection<AttributeSpec> itemSpecs(Item item) {
		Map<UUID, AttributeSpec> specs = ITEM_SPECS.get(item);
		return specs == null ? List.of() : List.copyOf(specs.values());
	}

	public static void addEntity(EntityType<?> type, AttributeSpec spec) {
		ENTITY_SPECS.computeIfAbsent(type, key -> new ConcurrentHashMap<>()).put(spec.uuid(), spec);
	}

	public static boolean removeEntity(EntityType<?> type, UUID uuid) {
		Map<UUID, AttributeSpec> specs = ENTITY_SPECS.get(type);
		if (specs == null || specs.remove(uuid) == null) {
			return false;
		}
		if (specs.isEmpty()) {
			ENTITY_SPECS.remove(type);
		}
		return true;
	}

	public static Collection<AttributeSpec> entitySpecs(EntityType<?> type) {
		Map<UUID, AttributeSpec> specs = ENTITY_SPECS.get(type);
		return specs == null ? List.of() : List.copyOf(specs.values());
	}

	public static void clear() {
		ITEM_SPECS.clear();
		ENTITY_SPECS.clear();
	}
}
