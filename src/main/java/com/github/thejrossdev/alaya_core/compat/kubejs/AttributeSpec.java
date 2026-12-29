package com.github.thejrossdev.alaya_core.compat.kubejs;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.UUID;

public record AttributeSpec(Attribute attribute, UUID uuid, String name, double amount, AttributeModifier.Operation operation) {
}
