# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Working rules
- Only write codes when asked with like "write ...", only change codes when asked with like "fix" or "write" or "change". Mention other issues instead of fixing them.
- Don't commit, push, or switch branches unless asked.
- Update CLAUDE.md project structure anytime when you find changes without asking. 
- Update and recap briefly on how things work in MEMORY.md in /note folder anytime when you read library codes and game source codes.
- Refer to MEMORY.md to see how things work for library codes first before reading library codes and game source codes. 
- Treat `note/MEMORY.md` as a map, not the truth: always verify against the actual source before writing or changing a mixin or anything that depends on exact vanilla behavior (injection points, call order, early returns).
- If `note/MEMORY.md` grows long, split it into topic files (e.g. `note/entity.md`, `note/worldgen.md`) and keep MEMORY.md as an index of them.

## Project
"ThingsAround", a Fabric mod. Minecraft `26.1.2` (unobfuscated, Mojang names: `Identifier`, `ResourceKey`, `ServerLevel`…), Fabric Loader `0.19.2`, Fabric API `0.149.1+26.1.2`, Java 25. Versions live in `gradle.properties`.
Mod id in `fabric.mod.json` and `ThingsAround.MOD_ID` (used for registry/saved-data identifiers) are both `thingsaround`.

`FABRIC_API_EVENT_CALLBACKS.md` is a reference list of the Fabric API callbacks available in this version. Check it before adding a mixin for something Fabric already exposes.

## Commands
- Build: `./gradlew build` (CI runs the same on JDK 25)
- Run game: `./gradlew runClient` / `./gradlew runServer` (run dir: `run/`)
- Datagen: `./gradlew runDatagen`
- No test suite exists.

## Source layout
Split source sets (`splitEnvironmentSourceSets`): `src/main` is common/server code; `src/client` is client only (client entrypoint, datagen, client mixins). Don't reference client classes from `main`.

## Architecture

### Initialization and listener auto-registration
`ThingsAround.onInitialize` calls `ModLifeCycle.initModListeners()`, which uses `ServiceLoader<ModListener>`. Any class annotated `@AutoService(ModListener.class)` that implements `ModListener` is discovered automatically. Google AutoService generates `META-INF/services` at compile time. New Fabric-callback hookups (server lifecycle, ticks) go in such a listener rather than in `onInitialize`. Older features (items, blocks, commands, components, `ModEvents`) are still initialized explicitly in `onInitialize`.

### Stages (server-scoped singletons)
`lifecycle/ModStage<T>` is the pattern for state that only exists once the server is up. `initStage(data)` fills it, and static getters call `checkState` and throw the checked `StageStateException` if it isn't ready. Callers catch it and fall back silently (`catch (StageStateException _) {}`).
- `StageServer` holds the `MinecraftServer` (set on `SERVER_STARTED` by `ModServerListener`).
- `StageBiomeEvent` holds the `ServerBiomeEventManager` and `ServerBiomeEventRule` (set by `BEServerListener` → `BiomeEventLifecycle.initOnServer`).

### Ports (decoupling from vanilla)
`port/` isolates Minecraft types from feature logic:
- `VanillaPorts.Server`/`GameClock` interfaces, implemented by `port/adapter/ServerPort`
- `ModResourceKey.Level` / `ModResourceKey.Biome`: plain `(namespace, name)` records used instead of vanilla `ResourceKey`/`Holder` inside feature code. Codecs are in `codec/ModResourceKeyCodec`.
- `port/bridge/*Related`: static helpers that query the live server via `StageServer`
- `port/biomeevent/IBiomeEventPorts.ServerBiomeEventsData`: persistence interface, implemented by `ServerBiomeEventDataAdapter`, which is a vanilla `SavedData` that uses `BiomeEventCodec`

### Biome events (main in-progress feature)
Timed, area-scoped gameplay modifiers.
- `BiomeEvent` (abstract) defines a kind of event. Each concrete event (`impl/events/biomeevent/modevents/`) is a singleton registered as a constant of the `ModBiomeEvents` enum. The enum constant name is the event's name and is used for codec, command and lookup. A concrete event registers itself on custom mod events in `init()` (called from its constructor) and checks `BiomeEventUtil.isActive(this, level, biome)` before applying its effect.
- `BiomeEventInstance` is one running occurrence: the event, a `Map<Level, Set<Biome>>` scope (an empty map or empty biome set means unrestricted), and `endTime` in game ticks.
- `ServerBiomeEventManager` starts and ends instances and stores them through the data port. `ServerBiomeEventUpdater.tickServer()` (on `END_SERVER_TICK` via `BEUpdateListener`) expires timed-out instances.
- `ServerBiomeEventRule` is the only source of which levels and biomes each event is allowed in; events don't define this themselves. `BiomeEventLifecycle.initAllowedLevelsBiomes` fills it at server start. For now it allows every level and biome for every event, as a placeholder until the real setup is written. Outside callers get only copies (`get*AllowedCopy`) or yes/no checks (`isLevelAllowed`/`isBiomeAllowed`), never the live sets.
- `start()` builds a filtered copy of the requested scope and never changes the caller's map. An empty request means unrestricted and is allowed. A non-empty request that filters down to nothing is rejected silently, so it can't turn into an unrestricted event.
- Several instances of the same event may be active at once; `isActiveBiomeEvent` returns true if any of them covers the level and biome.
- The `/BiomeEvent <action> <type> <identifier>` command is in `command/BiomeEventCommand`.

### Custom events + mixins
`event/` defines Fabric `Event`s (`EventFactory.createArrayBacked`) fired from mixins in `mixin/`, for example `CropBlockMixin` → `CropBlockEvent.MODIFY_GROWTH_SPEED` and `AbstractFurnaceBlockEntityMixin` → `AbstractFurnaceBlockEntityEvent.ON_LIT_DECREMENT`, and `LivingEntityMixin` → `LivingEntityEvent.MODIFY_DAMAGE` (in `hurtServer`, before shield/armor), and `ProjectileMixin` → `ProjectileEvent.ON_HIT` (server-only, HEAD of `Projectile.onHit`), and `BowItemMixin` → `BowItemEvent.SHOOT` / `ItemStackMixin` → `BowItemEvent.DRAW_TICK` (server-only, players drawing and firing a bow). Features subscribe to these events rather than putting logic in mixins. Mixin handler methods are prefixed `thingsaround$`. New mixins must be listed in `src/main/resources/thingsaround.mixins.json` (`defaultRequire: 1`, so a failed injection crashes).

### Duration enchantments
Temporary enchantments with an expiry are stored in the custom data component `ModComponents.ENCHANTMENTS_DURATIONS` (`ItemEnchantmentsDurations`). `DETracker` listens on `ItemStackEvent.END_INVENTORY_TICK` to count down and remove expired enchantments, restoring a queued lower level if there is one (`DurationEnchantments`). Applied via `DurationEnchantCommand`.

### Enchantment effects
Custom data-driven enchantment effect types live in `base/enchantment/effect/` and are registered in `ModEnchantmentEffects` (`ENCHANTMENT_ENTITY_EFFECT_TYPE`, `initialize()` called from `onInitialize`). `ArtemisBlessingEffect` (`thingsaround:artemis_blessing`) is the Artemis biome event's bow features as an enchantment. Used only in `projectile_spawned`: it computes bonus damage (tree count) and a configurable mob effect (`effect`, default Regeneration) from the enchantment level and stores them on the arrow (`DataAttachments.ARTEMIS_BLESSING_ARROW`, `ArrowData`). Code listeners handle the hit: `LivingEntityEvent.MODIFY_DAMAGE` adds the bonus, Fabric `AFTER_DAMAGE` applies the mob effect to non-enemy, non-player victims. Enchantment JSON: `src/main/resources/data/thingsaround/enchantment/artemis_blessing.json` (no enchantment tags yet, so not in the enchanting table or loot).
