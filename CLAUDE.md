# CLAUDE.md

> Project Knowledge Base for Minecraft Forge Mod Development  
> Minecraft: **1.20.1**  
> Forge: **47.4.20**  
> Java: **17**

---

# Project Overview

This repository contains a Minecraft Forge 1.20.1 mod.

The goal is to maintain:

- predictable architecture;
- reproducible implementations;
- minimal technical debt;
- strict separation of responsibilities;
- compatibility with Forge 47.x;
- high AI-agent efficiency.

This file contains only **always-true project rules**.

Task-specific instructions must be placed into:

- `/docs/`
- `/.agents/skills/`
- task folders
- ADR documents

Do not bloat this file.

---

# Core Rules

## 1. Gather Context First (Mandatory)

Before implementing anything:

1. Read related classes.
2. Search for existing patterns.
3. Check registration systems.
4. Check event handlers.
5. Check config integration.
6. Check data generation setup.
7. Verify Minecraft 1.20.1 Forge APIs.

Never introduce a new pattern if an existing one already exists.

---

## 2. Understand Before Coding

Do not immediately write code.

Always determine:

- feature purpose;
- affected systems;
- registration requirements;
- networking requirements;
- client/server boundaries;
- save/load implications;
- compatibility implications.

If requirements are unclear:

STOP and ask questions.

---

## 3. Respect Minecraft Sides

Never mix client and server logic.

Client-only code belongs to:

```text
client/
```

Examples:

- screens
- renderers
- particles
- HUD overlays
- client events

Server/game logic must never depend on client classes.

---

## 4. Do Not Guess Forge APIs

If unsure:

- inspect existing code;
- inspect mappings;
- inspect Forge documentation;
- inspect vanilla implementations.

Never invent:

- events;
- methods;
- registry names;
- capabilities;
- packet APIs.

---

# Architecture

## Package Structure

```text
com.github.thejrossdev.aas_core

├── client
│   ├── gui
│   ├── renderer
│   ├── particle
│   └── event
│
├── common
│   ├── block
│   ├── item
│   ├── entity
│   ├── menu
│   ├── recipe
│   ├── capability
│   ├── attachment
│   └── event
│
├── network
│
├── registry
│
├── config
│
├── datagen
│
├── integration
│
└── util
```

---

## Registry Ownership

All registrations must go through dedicated registry classes.

Examples:

```text
ModBlocks
ModItems
ModEntities
ModMenus
ModRecipes
ModSounds
ModParticles
```

Never register content directly inside random classes.

---

## Content Ownership

### Block

Owns:

- properties
- behavior
- shape
- interaction

Does NOT own:

- item registration
- recipes
- loot tables

---

### Item

Owns:

- player interaction
- tooltips
- item-specific behavior

Does NOT own:

- GUI logic
- networking
- world generation

---

### Entity

Owns:

- AI
- movement
- entity-specific state

Does NOT own:

- rendering

---

### Block Entity

Owns:

- persistent block state
- inventory
- machine logic

Does NOT own:

- rendering

---

# Coding Standards

## General

Follow:

- SOLID
- DRY
- KISS

Prefer readability over cleverness.

---

## Naming

### Classes

```java
MagicWandItem
CrystalGeneratorBlock
EnergyStorageCapability
```

---

### Interfaces

```java
IEnergyContainer
IMagicUser
```

---

### Constants

```java
MAX_ENERGY
DEFAULT_RANGE
TICK_INTERVAL
```

---

### Registry Names

Use lowercase snake_case.

Example:

```text
magic_wand
crystal_generator
mana_orb
```

---

# Forge Conventions

## Deferred Registers

Always use DeferredRegister.

Never use direct registration.

---

## Events

Use:

```java
@SubscribeEvent
```

or dedicated event bus registration.

Do not place unrelated event handlers in the same class.

---

## Configs

Config classes belong in:

```text
config/
```

Supported types:

- COMMON
- CLIENT
- SERVER

Never hardcode values that belong in configs.

---

# Networking

## Packet Rules

All packets must be:

- small;
- deterministic;
- validated.

Never trust client data.

Always validate:

- entity existence;
- positions;
- permissions;
- inventory state.

---

## Ownership

Networking code belongs only in:

```text
network/
```

Examples:

```text
ModMessages
SyncEnergyPacket
OpenScreenPacket
```

---

# Data Generation

Use datagen whenever possible.

Generate:

- blockstates
- item models
- loot tables
- tags
- recipes
- language entries

Avoid manual JSON creation if datagen exists.

---

# Resources

## Assets

```text
assets/modid/
```

Structure:

```text
blockstates/
models/
textures/
lang/
sounds/
particles/
```

---

## Data

```text
data/modid/
```

Structure:

```text
recipes/
loot_tables/
tags/
advancements/
worldgen/
```

---

# Capabilities & Attachments

For Forge 1.20.1:

Prefer official Forge capability patterns.

Requirements:

- lazy initialization;
- serialization support;
- invalidation handling;
- side-safe access.

Never duplicate state already stored elsewhere.

---

# GUI Rules

Screens belong in:

```text
client/gui
```

Menus belong in:

```text
common/menu
```

Never place gameplay logic inside Screens.

Screens only display and send actions.

Server performs validation.

---

# World Generation

World generation must be isolated.

Folders:

```text
worldgen/
```

Examples:

```text
configured_feature
placed_feature
biome_modifier
```

Never mix world generation logic with gameplay systems.

---

# Logging

Use mod logger.

Allowed:

```java
LOGGER.info(...)
LOGGER.warn(...)
LOGGER.error(...)
```

Avoid:

- spam logging
- per-tick logging
- debug noise in production

---

# Testing Checklist

Before marking a task complete:

- Project compiles
- No mapping errors
- No registry errors
- No client crashes
- No dedicated server crashes
- No missing assets
- No missing lang keys
- No broken recipes
- No networking errors
- No log spam

---

# Definition of Done

A task is complete only if:

1. Code compiles.
2. Client launches.
3. Dedicated server launches.
4. Registrations succeed.
5. Feature works.
6. Assets exist.
7. Datagen passes.
8. No obvious regressions.
9. Code follows project architecture.
10. Changes are minimal and focused.

---

# Agent Workflow

For every task:

1. Understand requirements.
2. Gather context.
3. Identify affected systems.
4. Reuse existing patterns.
5. Implement minimal solution.
6. Verify client/server separation.
7. Run validation checklist.
8. Summarize changes.

---

# Anti-Patterns

Never:

- duplicate existing systems;
- create god classes;
- bypass registries;
- hardcode registry names repeatedly;
- mix rendering and logic;
- trust client packets;
- invent Forge APIs;
- perform unrelated refactors;
- change architecture without explicit request.

---

# Documentation Sources

When Forge behavior is unclear, prefer:

1. Existing project code.
2. Vanilla Minecraft implementation.
3. Forge documentation.
4. Forge source code.
5. Official Mojang mappings.

Never rely on assumptions.

---

# AI Agent Success Criteria

The agent is successful when it:

- changes as little code as possible;
- follows existing architecture;
- preserves compatibility;
- avoids hallucinated APIs;
- minimizes context usage;
- produces maintainable Forge 1.20.1 code.
