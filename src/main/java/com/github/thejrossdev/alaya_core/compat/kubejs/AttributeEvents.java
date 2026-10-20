package com.github.thejrossdev.alaya_core.compat.kubejs;

import com.github.thejrossdev.alaya_core.Alaya_core;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Alaya_core.MODID)
public final class AttributeEvents {
	private AttributeEvents() {
	}

	@SubscribeEvent
	public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
		for (AttributeSpec spec : AttributeRegistry.itemSpecs(event.getItemStack().getItem())) {
			event.addModifier(spec.attribute(), toModifier(spec));
		}
	}

	@SubscribeEvent
	public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity living)) {
			return;
		}
		for (AttributeSpec spec : AttributeRegistry.entitySpecs(living.getType())) {
			AttributeInstance instance = living.getAttribute(spec.attribute());
			if (instance == null || instance.getModifier(spec.uuid()) != null) {
				continue;
			}
			instance.addPermanentModifier(toModifier(spec));
		}
	}

	private static AttributeModifier toModifier(AttributeSpec spec) {
		return new AttributeModifier(spec.uuid(), spec.name(), spec.amount(), spec.operation());
	}
}
