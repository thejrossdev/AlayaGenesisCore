package com.github.thejrossdev.alaya_core.compat.kubejs;

import com.github.thejrossdev.alaya_core.Alaya_core;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;


/**
 * Place in startup_scripts/...
 * For Items
 * AlayaCore.Attributes.addItem('minecraft:diamond_sword', 'minecraft:generic.attack_damage',
 * 								 'a29efda9-b51e-4fac-92a1-7eeadaf9fe26', 'addition', 'MY_ADDON', 20)
 * AlayaCore.Attributes.removeItem('minecraft:diamond_sword', 'minecraft:generic.attack_damage',
 * 									'a29efda9-b51e-4fac-92a1-7eeadaf9fe26')
 *  For entity
 * AlayaCore.Attributes.addEntity('minecraft:zombie', 'minecraft:generic.max_health',
 * 								   'a29efda9-b51e-4fac-92a1-7eeadaf9fe27', 'multiply_total', 'MY_ADDON', 0.5)
 */
public class AlayaCoreAttributes {
	private static final Logger LOGGER = LoggerFactory.getLogger(AlayaCoreAttributes.class);

	public void addItem(Object item, Object attribute, Object uuid, Object operation, String name, double amount) {
		Item resolvedItem = resolveItem(item);
		AttributeSpec spec = createSpec(attribute, uuid, name, amount, operation);
		if (resolvedItem == null || spec == null) {
			return;
		}
		AttributeRegistry.addItem(resolvedItem, spec);
	}

	public boolean removeItem(Object item, Object attribute, Object uuid) {
		Item resolvedItem = resolveItem(item);
		UUID resolvedUuid = resolveUuid(uuid);
		if (resolvedItem == null || resolvedUuid == null) {
			return false;
		}
		return AttributeRegistry.removeItem(resolvedItem, resolvedUuid);
	}

	public void addEntity(Object entity, Object attribute, Object uuid, Object operation, String name, double amount) {
		EntityType<?> resolvedType = resolveEntityType(entity);
		AttributeSpec spec = createSpec(attribute, uuid, name, amount, operation);
		if (resolvedType == null || spec == null) {
			return;
		}
		AttributeRegistry.addEntity(resolvedType, spec);
	}

	public boolean removeEntity(Object entity, Object attribute, Object uuid) {
		EntityType<?> resolvedType = resolveEntityType(entity);
		UUID resolvedUuid = resolveUuid(uuid);
		if (resolvedType == null || resolvedUuid == null) {
			return false;
		}
		return AttributeRegistry.removeEntity(resolvedType, resolvedUuid);
	}

	public void clear() {
		AttributeRegistry.clear();
	}

	private AttributeSpec createSpec(Object attribute, Object uuid, String name, double amount, Object operation) {
		Attribute resolvedAttribute = resolveAttribute(attribute);
		if (resolvedAttribute == null) {
			return null;
		}
		AttributeModifier.Operation resolvedOperation = resolveOperation(operation);
		if (resolvedOperation == null) {
			return null;
		}
		String modifierName = name == null || name.isBlank() ? Alaya_core.id("scripted").toString() : name;
		UUID resolvedUuid = resolveUuid(uuid);
		if (resolvedUuid == null) {
			ResourceLocation attributeId = ForgeRegistries.ATTRIBUTES.getKey(resolvedAttribute);
			resolvedUuid = UUID.nameUUIDFromBytes((attributeId + ":" + modifierName).getBytes(StandardCharsets.UTF_8));
		}
		return new AttributeSpec(resolvedAttribute, resolvedUuid, modifierName, amount, resolvedOperation);
	}

	private Item resolveItem(Object value) {
		if (value instanceof Item item) {
			return item;
		}
		if (value instanceof ItemStack stack) {
			return stack.getItem();
		}
		ResourceLocation id = toResourceLocation(value);
		if (id == null) {
			LOGGER.warn("AlayaCore.Attributes: invalid item '{}'", value);
			return null;
		}
		Item item = ForgeRegistries.ITEMS.getValue(id);
		if (item == null) {
			LOGGER.warn("AlayaCore.Attributes: unknown item '{}'", id);
		}
		return item;
	}

	private EntityType<?> resolveEntityType(Object value) {
		if (value instanceof EntityType<?> type) {
			return type;
		}
		ResourceLocation id = toResourceLocation(value);
		if (id == null) {
			LOGGER.warn("AlayaCore.Attributes: invalid entity type '{}'", value);
			return null;
		}
		EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
		if (type == null) {
			LOGGER.warn("AlayaCore.Attributes: unknown entity type '{}'", id);
		}
		return type;
	}

	private Attribute resolveAttribute(Object value) {
		if (value instanceof Attribute attribute) {
			return attribute;
		}
		ResourceLocation id = toResourceLocation(value);
		if (id == null) {
			LOGGER.warn("AlayaCore.Attributes: invalid attribute '{}'", value);
			return null;
		}
		Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(id);
		if (attribute == null) {
			LOGGER.warn("AlayaCore.Attributes: unknown attribute '{}'", id);
		}
		return attribute;
	}

	private AttributeModifier.Operation resolveOperation(Object value) {
		if (value instanceof AttributeModifier.Operation operation) {
			return operation;
		}
		if (value == null) {
			return AttributeModifier.Operation.ADDITION;
		}
		String key = String.valueOf(value).trim().toLowerCase(Locale.ROOT).replace(' ', '_');
		return switch (key) {
			case "addition", "add", "additive" -> AttributeModifier.Operation.ADDITION;
			case "multiply_base", "multiplybase", "base", "mult" -> AttributeModifier.Operation.MULTIPLY_BASE;
			case "multiply_total", "multiplytotal", "total" -> AttributeModifier.Operation.MULTIPLY_TOTAL;
			default -> {
				LOGGER.warn("AlayaCore.Attributes: unknown operation '{}'", value);
				yield null;
			}
		};
	}

	private UUID resolveUuid(Object value) {
		if (value instanceof UUID uuid) {
			return uuid;
		}
		if (value == null) {
			return null;
		}
		String raw = String.valueOf(value).trim();
		if (raw.isEmpty()) {
			return null;
		}
		try {
			return UUID.fromString(raw);
		} catch (IllegalArgumentException ignored) {
			return UUID.nameUUIDFromBytes(raw.getBytes(StandardCharsets.UTF_8));
		}
	}

	private ResourceLocation toResourceLocation(Object value) {
		if (value instanceof ResourceLocation location) {
			return location;
		}
		if (value == null) {
			return null;
		}
		return ResourceLocation.tryParse(String.valueOf(value));
	}
}
