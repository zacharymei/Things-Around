# How vanilla / library code works (MC 26.1.2, Mojang names)

A map, not the truth: verify against source before writing mixins.
Sources jar: `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-common-52430b475d/26.1.2/minecraft-common-52430b475d-26.1.2-sources.jar`

## Damage pipeline (`LivingEntity`)
- Single entry for all damage (melee, ranged, environmental): `LivingEntity.hurtServer(ServerLevel, DamageSource, float)`.
- Order in `hurtServer`: invulnerable / dead / fire+FireResistance early returns → clamp <0 → `getUseItem()` → `applyItemBlocking` (shield) → freeze x5 → helmet x0.75 → invulnerableTime (lastHurt diff) → `actuallyHurt` → knockback (uses `source.getSourcePosition()`) → death/totem.
- `actuallyHurt`: armor (`getDamageAfterArmorAbsorb`) → enchant/resistance (`getDamageAfterMagicAbsorb`) → absorption → setHealth.
- `Player.hurtServer` overrides: invulnerable/abilities checks, difficulty scaling, then `super.hurtServer`. `Player.actuallyHurt` overrides WITHOUT calling super.
- All vanilla `hurtServer` overrides call super.
- Fabric: only `ServerLivingEntityEvents.ALLOW_DAMAGE` (cancel) / `AFTER_DAMAGE` (react); no modify. `AttackEntityCallback` = player melee attack only.
  - Signatures (fabric-entity-events-v1 5.0.2): `boolean allowDamage(LivingEntity, DamageSource, float amount)`, `void afterDamage(LivingEntity, DamageSource, float baseDamageTaken, float damageTaken, boolean blocked)`. No level param.
- Getting the level from an entity: `Entity.level()` returns `Level`; `ServerPlayer.level()` is overridden to return `ServerLevel`. Use `entity.level() instanceof ServerLevel sl`.
- `Level` implements `AutoCloseable` (`close()` closes the chunk source; `ServerLevel.close()` also closes the entity manager). The server closes levels on shutdown. Never use try-with-resources on a level; IntelliJ's "AutoCloseable used without try-with-resources" warning on `level()` is a false positive.
- Mod hook: `LivingEntityMixin` → `LivingEntityEvent.MODIFY_DAMAGE` (before shield/armor).

## DamageSource
- `getDirectEntity()` = what physically hit (arrow, fireball, TNT, melee attacker). `getEntity()` = responsible (shooter, igniter). One-entity constructor sets both equal.
- `isDirect()` = `causingEntity == directEntity` (also true when both null, e.g. fall).
- `getSourcePosition()` = explicit Vec3 if set (explosions), else direct entity position; `sourcePositionRaw()` = explicit only.
- `getWeaponItem()` reads from direct entity.
- Melee vs ranged: no separate path. Distinguish with `DamageTypeTags.IS_PROJECTILE`, `isDirect()`, `getDirectEntity() instanceof Projectile`, or `DamageTypes` keys.
- Server never receives a melee impact point (attack packet only has entity id).

## Projectiles
- Spawn: `Projectile.spawnProjectile(...)` → shoot fn → `addFreshEntity` → `applyOnProjectileSpawned` (only on real firing, not chunk reload). Bow/crossbow via `ProjectileWeaponItem`, mobs/dispensers/tridents via `spawnProjectile*` helpers.
- Bow/crossbow firing (server only): `BowItem.releaseUsing` (players only) / `CrossbowItem.performShooting` → `ProjectileWeaponItem.shoot(ServerLevel, shooter, hand, weapon, projectiles, power, ...)` → per arrow `spawnProjectile(createProjectile(level, shooter, weapon, projectileStack, isCrit), ...)`. `CrossbowItem.createProjectile` overrides: fireworks don't call super, arrows do. Crossbow arrows are created when fired, not when loaded.
- Item use tick: `LivingEntity.updatingUsingItem` → `updateUsingItem` → `ItemStack.onUseTick(level, entity, ticksRemaining)` (both sides, ticksRemaining read before decrement; first tick == useDuration) → `Item.onUseTick`. `BowItem` doesn't override `onUseTick`; use duration 72000.
  - Bow charge: `releaseUsing` timeHeld = useDuration - remaining (= ticks of onUseTick so far), `BowItem.getPowerForTime(t)` caps at 1 (20 ticks), no shot below 0.1; `shoot` gets power = charge * 3. `LivingEntity.releaseUsingItem` → `useItem.releaseUsing` then `stopUsingItem`, so `getUseItem()` is still the bow while shooting.
  - Skeletons use the bow as a use item (so they hit onUseTick) but fire via `performRangedAttack`, not `BowItem.shootProjectile`.
- `Projectile.spawnProjectile(proj, level, stack, shootFn)`: shootFn → `addFreshEntity` → `applyOnProjectileSpawned`.
- Mod hooks: `BowItemMixin` → `BowItemEvent.SHOOT` (TAIL of `BowItem.shootProjectile`), `ItemStackMixin` → `BowItemEvent.DRAW_TICK` (HEAD of `ItemStack.onUseTick`). Both server-only, players only.
- `AbstractArrow.baseDamage` (default 2.0, `setBaseDamage`/`getBaseDamage`) is saved to NBT as `"damage"`. Firing weapon is saved as `"weapon"` (`getWeaponItem()`).
- `AbstractArrow(type, LivingEntity owner, ...)` spawns at `(owner.x, owner.eyeY - 0.1, owner.z)`. Launch position is NOT stored.
- Hit dispatch: each projectile tick (`AbstractArrow`, `ThrowableProjectile`, `AbstractHurtingProjectile`, `FireworkRocketEntity`, `FishingHook`, `LlamaSpit`, `ShulkerBullet`) calls `hitTargetOrDeflectSelf(HitResult)` when type != MISS → deflection check (returns early if deflected) → `onHit(HitResult)` → `onHitEntity` / `onHitBlock`.
- All vanilla `onHit` overrides call `super.onHit` first.
- `EntityHitResult.getLocation()` = impact point on hitbox (or entity position if built with 1-arg ctor). Piercing arrows call `hitTargetOrDeflectSelf` per entity.
- Arrow classes: `Arrow`, `SpectralArrow`, `ThrownTrident` all extend `AbstractArrow` (package `projectile.arrow`). Damage types: `DamageTypes.ARROW` (Arrow, SpectralArrow) vs `DamageTypes.TRIDENT` (ThrownTrident overrides onHitEntity).
- Ownerless arrow/trident (dispenser): source is `arrow(this, this)`, so `getEntity()` is the arrow itself, not null.
- `AbstractArrow.onHitEntity` builds `damageSources().arrow(arrow, owner)` and calls `entity.hurtOrSimulate(source, damage)`; location is not passed to damage.
  - Damage = ceil(speed * baseDamage), after `EnchantmentHelper.modifyDamage` (Power etc.), + random crit bonus. Pierce bookkeeping and fire before hurt.
  - `hurtOrSimulate` → `hurtServer` on server, `hurtClient` (returns false) on client. Projectile tick + onHit run on both sides.
  - If hurt returns true: arrow count, knockback, post-attack enchant effects, sound, discard (unless piercing). If false (cancelled, invulnerable, i-frames): arrow is deflected REVERSE (bounces back).
- Fabric `ALLOW_DAMAGE` fires inside `LivingEntity.hurtServer` at INVOKE `isSleeping()` (after invulnerable/dead/fire checks), before our `MODIFY_DAMAGE` (at `getUseItem()`). `AFTER_DAMAGE` fires at TAIL (skipped if dead).
- Mod hook: `ProjectileMixin` → `ProjectileEvent.ON_HIT` (server-only, HEAD of `Projectile.onHit`).

## Biomes
- `LevelReader.getBiome(BlockPos)` → `BiomeManager.getBiome(pos)` (seed-fuzzed blend of 4x4x4 cells, matches F3).
- `LevelReader.getNoiseBiome(quart...)`: chunk at BIOMES status if loaded (no force-load), else `getUncachedNoiseBiome` from generator.
- `BiomeManager.getNoiseBiomeAtPosition(BlockPos | x,y,z)`: unblended cell lookup.
- Vec3 → BlockPos: `BlockPos.containing(Position)` (Vec3 implements Position) or `BlockPos.containing(x,y,z)`; entities: `blockPosition()`.

## Mob effects
- `LivingEntity.addEffect(MobEffectInstance)` / `addEffect(instance, @Nullable Entity source)`: returns false if `canBeAffected` rejects (e.g. undead + poison/regen, IMMUNE_TO_INFESTED/OOZING tags). Existing effect of same type is merged via `MobEffectInstance.update` (stronger amplifier / longer duration wins), not replaced.
- `forceAddEffect(instance, source)`: overwrites the existing instance (still checks `canBeAffected`).
- `hasEffect(Holder<MobEffect>)`, `getEffect(...)`, `removeEffect(...)`.
- `new MobEffectInstance(Holder<MobEffect> effect, int durationTicks, int amplifier[, boolean ambient, boolean visible[, boolean showIcon]])`. Amplifier 0 = level I. Effects: `MobEffects.SLOWNESS`, `GLOWING`, `POISON`, ... (`Holder<MobEffect>`).
- Call on the server; effects sync to clients automatically.

## Mob classification (hostile / friendly)
- `net.minecraft.world.entity.monster.Enemy`: marker interface for hostiles. Implemented by `Monster` (zombies, skeletons, creepers, endermen, piglins...) and directly by `Slime`, `Ghast`, `Phantom`, `Shulker`, `Hoglin`, `EnderDragon`.
- `NeutralMob` (`net.minecraft.world.entity`): angerable mobs: `Wolf`, `Bee`, `IronGolem`, `PolarBear`, `EnderMan`, `ZombifiedPiglin` (last two are also `Enemy`).
- `MobCategory` (`entity.getType().getCategory()`): MONSTER (isFriendly=false), CREATURE, AMBIENT, AXOLOTLS, UNDERGROUND_WATER_CREATURE, WATER_CREATURE, WATER_AMBIENT, MISC (all isFriendly=true). Category is a spawning bucket, not behavior: Hoglin=MONSTER; Villager/IronGolem/SnowGolem/Player=MISC; WanderingTrader/Wolf/Allay=CREATURE.

## Leaves / trees / heightmaps
- `LeavesBlock` states: `DISTANCE` (1..7, `DECAY_DISTANCE`=7) and `PERSISTENT`. Natural (worldgen/sapling-grown) leaves have `PERSISTENT=false`; player-placed (`getStateForPlacement`) sets `PERSISTENT=true`. Logs have no "natural" flag.
- Distance source: `getOptionalDistanceAt` returns 0 for blocks in `BlockTags.PREVENTS_NEARBY_LEAF_DECAY` (logs), else the neighbour's DISTANCE. So DISTANCE=1 leaves touch a log face-adjacently. Decays when DISTANCE==7 && !PERSISTENT.
- Tags: `LOGS`, `OVERWORLD_NATURAL_LOGS`, per-wood `*_LOGS`, `CRIMSON_STEMS`/`WARPED_STEMS`, `WART_BLOCKS`, `LEAVES`, `SAPLINGS`, `DIRT`, `SUBSTRATE_OVERWORLD`.
- `Heightmap.Types`: CLIENT-usage (sent to client, `sendToClient()`): `WORLD_SURFACE`, `MOTION_BLOCKING`, `MOTION_BLOCKING_NO_LEAVES`. `MOTION_BLOCKING_NO_LEAVES` skips `LeavesBlock`, so a column where it is lower than `MOTION_BLOCKING` has a canopy.
- `Display` entities have `setGlowColorOverride(int)` (NBT `glow_color_override`, -1 = team/default).
- Vanilla tag contents: `DIRT` = dirt, coarse_dirt, rooted_dirt. `SUBSTRATE_OVERWORLD` = #dirt, #mud (mud, muddy_mangrove_roots), #moss_blocks (moss, pale_moss), #grass_blocks (grass, podzol, mycelium). `SUPPORTS_VEGETATION` = #substrate_overworld + farmland. `LOGS` = #logs_that_burn (all wood types incl. stripped/wood) + crimson/warped stems. `MANGROVE_ROOTS` (plain) is in no soil tag.
- `ChunkAccess.getHeight(type, x, z)` returns the Y of the top matching block (firstAvailable - 1).
- `ServerChunkCache.getChunkNow(cx, cz)`: @Nullable, FULL chunks only, never loads; returns null off the server thread. Use it to read blocks without triggering chunk loads.
- `BlockStateBase.blocksMotion()` is @Deprecated (still what heightmaps use).
- Fast block search: `chunk.getSection(chunk.getSectionIndexFromSectionY(sy))` → `LevelChunkSection.hasOnlyAir()` and `maybeHas(Predicate<BlockState>)` (palette check: Single/Linear/HashMap palettes test their entries, `GlobalPalette` always returns true). Then `section.getBlockState(lx, ly, lz)` with 0..15 local coords. `level.getMinSectionY()/getMaxSectionY()`, `SectionPos.blockToSectionCoord` / `sectionToBlockCoord`.

## Enchantment effects (data-driven)
- Custom entity effect: implement `EnchantmentEntityEffect` (`apply(ServerLevel, int enchLevel, EnchantedItemInUse item, Entity entity, Vec3 pos)` + `MapCodec codec()`), register the codec in `BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE`. Value effects (`EnchantmentValueEffect.process(level, random, value)`) get no entity/context, only the number.
- Components (`EnchantmentEffectComponents`) and what `entity` is in `apply`:
  - `PROJECTILE_SPAWNED`: the projectile. `item.owner()` = `projectile.getOwner()` if LivingEntity, slot null. Fired from `EnchantmentHelper.onProjectileSpawned` (real firing only; multishot = once per arrow).
  - `POST_ATTACK` (`TargetedConditionalEffect`, `enchanted`/`affected` = attacker/victim/damaged_entity): runs only after hurt succeeded. Arrows/tridents pass their saved weapon copy (`getWeaponItem()`, enchantments as at firing time). Most other callers (`doPostAttackEffects`: mob melee, `AbstractWindCharge`, fireballs, `LlamaSpit`, `ShulkerBullet`, `EvokerFangs`...) use the ATTACKER's mainhand item, so e.g. a wind charge thrown from the offhand runs the mainhand bow's post_attack. Damage source is not passed to `apply`; only JSON `requirements` (ENCHANTED_DAMAGE context: `damage_source_properties` with `tags` / `direct_entity` / `source_entity` / `is_direct`) can see it.
  - Tags: `#minecraft:is_projectile` (damage type) = arrow, trident, mob_projectile, fireball, unattributed_fireball, wither_skull, thrown, wind_charge. `#minecraft:arrows` (entity type) = arrow, spectral_arrow.
  - `DAMAGE` (value): arrows call `EnchantmentHelper.modifyDamage` on the arrow's base damage BEFORE the `speed *` multiplier, so an `add` is scaled by speed.
- `LevelBasedValue`: `constant(f)`, `perLevel(base, perLevelAboveFirst)`, `CODEC`; `.calculate(level)`.
- Vanilla guards `post_attack` in JSON, e.g. `fire_aspect` requires `damage_source_properties { is_direct: true }`. Enchantment JSON format: see `data/minecraft/enchantment/flame.json` in the merged jar (`anvil_cost`, `description`, `effects`, `min_cost`/`max_cost` `{base, per_level_above_first}`, `max_level`, `slots`, `supported_items`, `weight`). Mod jars load `data/` like a built-in datapack. Enchanting table / loot / trades come from enchantment tags (`in_enchanting_table` ⊇ `non_treasure`, `on_random_loot`, `tradeable`, `treasure`...).
- Entity type tag check in 26.1: `entity.is(EntityTypeTags.X)` on `Entity` (no `EntityType.is(TagKey)`).
