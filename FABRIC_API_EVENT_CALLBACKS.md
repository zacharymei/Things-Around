# Fabric API Event Callbacks

This reference covers Fabric API `0.149.1+26.1.2`, used with Minecraft
`26.1.2`.

## Commands

- `CommandRegistrationCallback.EVENT`: Registers commands on the logical
  server whenever its command dispatcher is created.
- `ClientCommandRegistrationCallback.EVENT`: Registers commands that are
  parsed and executed entirely by the client.

## Registries and Content

- `FabricPotionBrewingBuilder.BUILD`: Adds or changes potion brewing recipes
  while Fabric builds the potion-brewing registry.
- `FuelValueEvents.BUILD`: Adds or changes furnace fuel values while the fuel
  map is being built.
- `FuelValueEvents.EXCLUSIONS`: Removes selected items from the generated fuel
  map, including items inherited from fuel tags.
- `CreativeModeTabEvents.MODIFY_OUTPUT_ALL`: Modifies the displayed entries of
  every creative-mode tab.
- `CreativeModeTabEvents.modifyOutputEvent(tab)`: Modifies the entries of one
  specific creative-mode tab.
- `DefaultItemComponentEvents.MODIFY`: Changes the default data components
  assigned to registered items.
- `DynamicRegistrySetupCallback.EVENT`: Runs while dynamic registries are
  being prepared, before their contents are loaded.
- `RegistryEntryAddedCallback.event(registry)`: Runs when a new value is
  registered in the selected registry.
- `RegistryIdRemapCallback.event(registry)`: Reports raw-ID remapping in a
  synchronized registry so cached integer IDs can be updated.

## Dimensions and Game Rules

- `DimensionEvents.MODIFY_ATTRIBUTES`: Changes the attributes used when a
  server level or dimension is created.
- `GameRuleEvents.changeCallback(rule)`: Runs after the selected game rule's
  value changes on a server.

## Entity Effects

- `ServerMobEffectEvents.ALLOW_ADD`: Allows or rejects applying a status
  effect to a living entity.
- `ServerMobEffectEvents.BEFORE_ADD`: Runs immediately before an allowed
  status effect is added or updated.
- `ServerMobEffectEvents.AFTER_ADD`: Runs after a status effect has been added
  or updated.
- `ServerMobEffectEvents.ALLOW_EARLY_REMOVE`: Allows or rejects removing an
  effect before it expires naturally.
- `ServerMobEffectEvents.BEFORE_REMOVE`: Runs immediately before an allowed
  effect removal.
- `ServerMobEffectEvents.AFTER_REMOVE`: Runs after an effect has been removed.

## Entity Movement and Equipment

- `EntityElytraEvents.ALLOW`: Determines whether an entity may begin or
  continue fall-flying with its normal elytra equipment.
- `EntityElytraEvents.CUSTOM`: Supplies custom fall-flying behavior for
  entities that are not using the normal elytra rules.
- `ServerEntityLevelChangeEvents.AFTER_ENTITY_CHANGE_LEVEL`: Runs after a
  non-player entity moves between server levels.
- `ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL`: Runs after a
  server player moves between server levels.
- `ServerEntityEvents.ALLOW_LOAD`: Allows or rejects loading an entity into a
  server level.
- `ServerEntityEvents.ENTITY_LOAD`: Runs after an entity has loaded into a
  server level.
- `ServerEntityEvents.ENTITY_UNLOAD`: Runs when an entity is removed or
  unloaded from a server level.
- `ServerEntityEvents.EQUIPMENT_CHANGE`: Reports a living entity changing the
  item in an equipment slot.

## Sleeping

- `EntitySleepEvents.ALLOW_BED`: Decides whether a block can act as a bed for
  the sleeping entity.
- `EntitySleepEvents.ALLOW_SLEEPING`: Allows, rejects, or replaces the normal
  result of the entity's attempt to sleep.
- `EntitySleepEvents.ALLOW_NEARBY_MONSTERS`: Controls whether nearby hostile
  mobs prevent sleeping.
- `EntitySleepEvents.ALLOW_RESETTING_TIME`: Controls whether sleeping in the
  bed contributes to skipping the night.
- `EntitySleepEvents.ALLOW_SETTING_SPAWN`: Controls whether the bed updates a
  player's respawn position.
- `EntitySleepEvents.MODIFY_SLEEPING_DIRECTION`: Changes the direction in
  which an entity lies while sleeping.
- `EntitySleepEvents.MODIFY_WAKE_UP_POSITION`: Changes the position selected
  for an entity leaving a bed.
- `EntitySleepEvents.SET_BED_OCCUPATION_STATE`: Handles or modifies marking a
  bed block as occupied or unoccupied.
- `EntitySleepEvents.START_SLEEPING`: Runs when an entity starts sleeping.
- `EntitySleepEvents.STOP_SLEEPING`: Runs when an entity stops sleeping.

## Combat and Players

- `ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY`: Runs after one entity
  kills another entity on the server.
- `ServerLivingEntityEvents.ALLOW_DAMAGE`: Allows or rejects incoming damage
  before it is applied to a living entity.
- `ServerLivingEntityEvents.AFTER_DAMAGE`: Runs after damage processing and
  reports the amount that was actually applied.
- `ServerLivingEntityEvents.ALLOW_DEATH`: Allows or prevents a living entity's
  death after lethal damage.
- `ServerLivingEntityEvents.AFTER_DEATH`: Runs after a living entity completes
  its death handling.
- `ServerLivingEntityEvents.MOB_CONVERSION`: Runs when one mob is converted
  into another, such as a zombie villager being cured.
- `ServerPlayerEvents.JOIN`: Runs when a server player joins and is ready for
  normal play.
- `ServerPlayerEvents.LEAVE`: Runs when a server player disconnects.
- `ServerPlayerEvents.ALLOW_DEATH`: Allows or prevents a server player's
  death after lethal damage.
- `ServerPlayerEvents.COPY_FROM`: Copies custom state from the old player
  instance to its replacement during respawn.
- `ServerPlayerEvents.AFTER_RESPAWN`: Runs after the replacement player has
  respawned.

## Player Interaction

- `AttackBlockCallback.EVENT`: Intercepts a player beginning an attack against
  a block and may replace or cancel the normal result.
- `AttackEntityCallback.EVENT`: Intercepts a player attacking an entity and
  may replace or cancel the normal result.
- `ClientPreAttackCallback.EVENT`: Runs on the client before an attack input is
  processed and can cancel that input.
- `UseBlockCallback.EVENT`: Intercepts right-clicking a block and may replace
  or cancel normal block use.
- `UseEntityCallback.EVENT`: Intercepts interacting with an entity and may
  replace or cancel normal entity use.
- `UseItemCallback.EVENT`: Intercepts using the held item and may replace the
  normal interaction result and returned stack.
- `BlockEvents.USE_ITEM_ON`: Runs for item-on-block interaction, at the block
  interaction stage.
- `BlockEvents.USE_WITHOUT_ITEM`: Runs when a player interacts with a block
  without using an item on it.
- `ItemEvents.USE`: Runs when an item begins its general use action.
- `ItemEvents.USE_ON`: Runs when an item is used on a block.
- `PlayerBlockBreakEvents.BEFORE`: Runs before server-side block breaking and
  can prevent the break.
- `PlayerBlockBreakEvents.AFTER`: Runs after the server successfully breaks a
  block.
- `PlayerBlockBreakEvents.CANCELED`: Runs after a block break was denied or
  canceled.
- `ClientPlayerBlockBreakEvents.AFTER`: Runs after the client processes a
  successful local block break.
- `PlayerPickItemEvents.BLOCK`: Changes the stack selected by pick-block for a
  targeted block.
- `PlayerPickItemEvents.ENTITY`: Changes the stack selected by pick-block for
  a targeted entity.
- `ClientHotbarScrollEvents.ALLOW`: Allows or rejects changing the selected
  hotbar slot with the scroll wheel.
- `ClientHotbarScrollEvents.BEFORE`: Runs before an allowed hotbar scroll is
  applied.
- `ClientHotbarScrollEvents.AFTER`: Runs after an allowed hotbar scroll changes
  the selected slot.

## Items and Enchantments

- `ItemTooltipCallback.EVENT`: Adds, removes, or changes an item's client-side
  tooltip lines while the tooltip is being built.
- `EnchantmentEvents.ALLOW_ENCHANTING`: Determines whether a particular
  enchantment may be applied to an item stack.
- `EnchantmentEvents.MODIFY`: Modifies the enchantments generated for an
  enchanting operation.

## Client Lifecycle

- `ClientLifecycleEvents.CLIENT_STARTED`: Runs after the Minecraft client has
  finished starting.
- `ClientLifecycleEvents.CLIENT_STOPPING`: Runs while the Minecraft client is
  shutting down.
- `ClientTickEvents.START_CLIENT_TICK`: Runs at the beginning of every client
  tick, including when no level is loaded.
- `ClientTickEvents.END_CLIENT_TICK`: Runs at the end of every client tick,
  including when no level is loaded.
- `ClientTickEvents.START_LEVEL_TICK`: Runs at the beginning of a tick for the
  active client level.
- `ClientTickEvents.END_LEVEL_TICK`: Runs at the end of a tick for the active
  client level.
- `ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE`: Runs after the client replaces
  or clears its current level.
- `ClientChunkEvents.CHUNK_LOAD`: Runs after a chunk becomes available in the
  client level.
- `ClientChunkEvents.CHUNK_UNLOAD`: Runs before a chunk is removed from the
  client level.
- `ClientEntityEvents.ENTITY_LOAD`: Runs when an entity becomes available in
  the client level.
- `ClientEntityEvents.ENTITY_UNLOAD`: Runs when an entity leaves the client
  level.
- `ClientBlockEntityEvents.BLOCK_ENTITY_LOAD`: Runs after a block entity loads
  into a client level.
- `ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD`: Runs before a block entity is
  unloaded from a client level.

## Server Lifecycle

- `ServerLifecycleEvents.SERVER_STARTING`: Runs during server startup before
  levels are fully ready.
- `ServerLifecycleEvents.SERVER_STARTED`: Runs after server startup completes
  and the server can accept normal work.
- `ServerLifecycleEvents.SERVER_STOPPING`: Runs when shutdown begins while
  server resources are still available.
- `ServerLifecycleEvents.SERVER_STOPPED`: Runs after the server has completed
  shutdown.
- `ServerLifecycleEvents.BEFORE_SAVE`: Runs immediately before the server saves
  players, levels, and other persistent data.
- `ServerLifecycleEvents.AFTER_SAVE`: Runs after the server finishes a save.
- `ServerLifecycleEvents.START_DATA_PACK_RELOAD`: Runs when a server data-pack
  reload begins.
- `ServerLifecycleEvents.END_DATA_PACK_RELOAD`: Runs when a data-pack reload
  finishes and reports whether it succeeded.
- `ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS`: Runs while reloadable
  server data is synchronized to a player.
- `ServerTickEvents.START_SERVER_TICK`: Runs at the beginning of each logical
  server tick.
- `ServerTickEvents.END_SERVER_TICK`: Runs at the end of each logical server
  tick.
- `ServerTickEvents.START_LEVEL_TICK`: Runs at the beginning of each server
  level's tick.
- `ServerTickEvents.END_LEVEL_TICK`: Runs at the end of each server level's
  tick.
- `ServerLevelEvents.LOAD`: Runs after a server level is loaded and attached to
  the server.
- `ServerLevelEvents.UNLOAD`: Runs while a server level is being unloaded.
- `ServerChunkEvents.CHUNK_LOAD`: Runs after a chunk is loaded into a server
  level.
- `ServerChunkEvents.CHUNK_UNLOAD`: Runs before a chunk is unloaded from a
  server level.
- `ServerChunkEvents.CHUNK_GENERATE`: Runs after generation of a new chunk
  reaches the required completion stage.
- `ServerChunkEvents.FULL_CHUNK_STATUS_CHANGE`: Reports a chunk changing
  between full-chunk accessibility states.
- `ServerBlockEntityEvents.BLOCK_ENTITY_LOAD`: Runs after a block entity loads
  into a server level.
- `ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD`: Runs before a block entity is
  unloaded from a server level.
- `CommonLifecycleEvents.TAGS_LOADED`: Runs after registry tags are loaded or
  reloaded.

## Loot and Recipes

- `LootTableEvents.MODIFY`: Changes a loot-table builder while a data-provided
  loot table is being loaded.
- `LootTableEvents.REPLACE`: Replaces a loaded loot table with a different
  table.
- `LootTableEvents.MODIFY_DROPS`: Changes the generated item stacks after a
  loot table has been evaluated.
- `LootTableEvents.ALL_LOADED`: Runs after all loot tables have been loaded or
  reloaded.
- `ClientRecipeSynchronizedEvent.EVENT`: Runs after the client receives and
  installs the synchronized recipe collection.

## Client Messages

### Receiving

- `ClientReceiveMessageEvents.ALLOW_CHAT`: Allows or hides an incoming signed
  player-chat message.
- `ClientReceiveMessageEvents.CHAT`: Runs after an incoming player-chat
  message is accepted and displayed.
- `ClientReceiveMessageEvents.CHAT_CANCELED`: Runs when another callback hides
  an incoming player-chat message.
- `ClientReceiveMessageEvents.ALLOW_GAME`: Allows or hides an incoming game or
  system message.
- `ClientReceiveMessageEvents.MODIFY_GAME`: Changes an incoming game or system
  message before it is displayed.
- `ClientReceiveMessageEvents.GAME`: Runs after an incoming game or system
  message is displayed.
- `ClientReceiveMessageEvents.GAME_CANCELED`: Runs when another callback hides
  an incoming game or system message.

### Sending

- `ClientSendMessageEvents.ALLOW_CHAT`: Allows or prevents sending a player
  chat message.
- `ClientSendMessageEvents.MODIFY_CHAT`: Changes outgoing chat text before it
  is signed and sent.
- `ClientSendMessageEvents.CHAT`: Runs after an outgoing chat message is sent.
- `ClientSendMessageEvents.CHAT_CANCELED`: Runs when sending an outgoing chat
  message is prevented.
- `ClientSendMessageEvents.ALLOW_COMMAND`: Allows or prevents sending a command
  to the server.
- `ClientSendMessageEvents.MODIFY_COMMAND`: Changes outgoing command text
  before it is sent.
- `ClientSendMessageEvents.COMMAND`: Runs after an outgoing command is sent.
- `ClientSendMessageEvents.COMMAND_CANCELED`: Runs when sending an outgoing
  command is prevented.

## Server Messages

- `ServerMessageDecoratorEvent.EVENT`: Decorates server-side chat content
  before the message is broadcast.
- `ServerMessageEvents.ALLOW_CHAT_MESSAGE`: Allows or prevents broadcasting a
  player's signed chat message.
- `ServerMessageEvents.CHAT_MESSAGE`: Runs after a player-chat message is
  accepted for broadcasting.
- `ServerMessageEvents.ALLOW_COMMAND_MESSAGE`: Allows or prevents broadcasting
  a message produced through a command.
- `ServerMessageEvents.COMMAND_MESSAGE`: Runs after a command-generated message
  is accepted for broadcasting.
- `ServerMessageEvents.ALLOW_GAME_MESSAGE`: Allows or prevents broadcasting a
  game or system message.
- `ServerMessageEvents.GAME_MESSAGE`: Runs after a game or system message is
  accepted for broadcasting.

## Networking

### Client Configuration Connection

- `ClientConfigurationConnectionEvents.START`: Runs when the client enters the
  configuration phase of a connection.
- `ClientConfigurationConnectionEvents.INIT`: Runs when the client's
  configuration network handler is initialized.
- `ClientConfigurationConnectionEvents.READY`: Runs when the client
  configuration handler is ready to send and receive configuration packets.
- `ClientConfigurationConnectionEvents.COMPLETE`: Runs after the client
  successfully completes configuration and is moving to play.
- `ClientConfigurationConnectionEvents.DISCONNECT`: Runs when the client
  disconnects during the configuration phase.

### Server Configuration Connection

- `ServerConfigurationConnectionEvents.BEFORE_CONFIGURE`: Runs before the
  server begins configuring a newly connected client.
- `ServerConfigurationConnectionEvents.CONFIGURE`: Runs after the server's
  configuration handler is ready for registration and packet exchange.
- `ServerConfigurationConnectionEvents.DISCONNECT`: Runs when a client
  disconnects during server-side configuration.

### Client Login Connection

- `ClientLoginConnectionEvents.INIT`: Runs when the client login network
  handler is initialized.
- `ClientLoginConnectionEvents.QUERY_START`: Runs when login-query processing
  begins, allowing login networking handlers to participate.
- `ClientLoginConnectionEvents.DISCONNECT`: Runs when the client disconnects
  during login.

### Server Login Connection

- `ServerLoginConnectionEvents.INIT`: Runs when the server login network
  handler is initialized for a connection.
- `ServerLoginConnectionEvents.QUERY_START`: Runs when the server starts login
  queries and custom login networking may begin.
- `ServerLoginConnectionEvents.DISCONNECT`: Runs when a connection closes
  during server-side login.

### Client Play Connection

- `ClientPlayConnectionEvents.INIT`: Runs when the client play network handler
  is initialized.
- `ClientPlayConnectionEvents.JOIN`: Runs after the client enters the play
  phase and receives its play handler.
- `ClientPlayConnectionEvents.DISCONNECT`: Runs when the client leaves the
  active play connection.

### Server Play Connection

- `ServerPlayConnectionEvents.INIT`: Runs when the server play network handler
  is initialized for a player.
- `ServerPlayConnectionEvents.JOIN`: Runs after a player enters the server's
  play phase.
- `ServerPlayConnectionEvents.DISCONNECT`: Runs when a player leaves the
  server's play connection.

### Packet Channels

- `ServerboundConfigurationChannelEvents.REGISTER`: Reports configuration
  packet channels that the server declares the client may send.
- `ServerboundConfigurationChannelEvents.UNREGISTER`: Reports serverbound
  configuration channels being removed.
- `ServerboundPlayChannelEvents.REGISTER`: Reports play packet channels that
  the server declares the client may send.
- `ServerboundPlayChannelEvents.UNREGISTER`: Reports serverbound play channels
  being removed.
- `ClientboundConfigurationChannelEvents.REGISTER`: Reports configuration
  packet channels that the client declares the server may send.
- `ClientboundConfigurationChannelEvents.UNREGISTER`: Reports clientbound
  configuration channels being removed.
- `ClientboundPlayChannelEvents.REGISTER`: Reports play packet channels that
  the client declares the server may send.
- `ClientboundPlayChannelEvents.UNREGISTER`: Reports clientbound play channels
  being removed.

### Entity Tracking

- `EntityTrackingEvents.START_TRACKING`: Runs when the server starts sending an
  entity's updates to a player.
- `EntityTrackingEvents.STOP_TRACKING`: Runs when the server stops sending an
  entity's updates to a player.

## Particles and Rendering

- `ParticleRenderEvents.ALLOW_TERRAIN_PARTICLE_TINT`: Controls whether a
  terrain particle receives its normal block or biome color tint.
- `ClientTooltipComponentCallback.EVENT`: Converts custom tooltip data into a
  client-renderable tooltip component.
- `ExtractItemDecorationsCallback.EVENT`: Adds custom item decorations during
  render-state extraction.
- `InvalidateRenderStateCallback.EVENT`: Runs when cached client render state
  must be invalidated and rebuilt.
- `LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER`: Controls whether a
  living entity's cape feature is rendered.
- `LivingEntityRenderLayerRegistrationCallback.EVENT`: Registers additional
  render layers or features on living-entity renderers.

### Level Rendering

- `LevelRenderEvents.START_MAIN`: Runs at the start of the main rendered-level
  pass.
- `LevelRenderEvents.END_MAIN`: Runs at the end of the main rendered-level
  pass.
- `LevelRenderEvents.END_EXTRACTION`: Runs after level render-state extraction
  is complete.
- `LevelRenderEvents.COLLECT_SUBMITS`: Collects custom render submissions for
  the current level frame.
- `LevelRenderEvents.BEFORE_BLOCK_OUTLINE`: Runs before the targeted-block
  outline is extracted and can suppress the normal outline.
- `LevelRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION`: Runs after targeted-block
  outline data has been extracted.
- `LevelRenderEvents.AFTER_OPAQUE_TERRAIN`: Renders or submits content after
  opaque terrain.
- `LevelRenderEvents.BEFORE_TRANSLUCENT_TERRAIN`: Renders or submits content
  before translucent terrain.
- `LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN`: Renders or submits content
  after translucent terrain.
- `LevelRenderEvents.AFTER_SOLID_FEATURES`: Runs after solid world features are
  rendered.
- `LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES`: Runs after translucent world
  features are rendered.
- `LevelRenderEvents.BEFORE_GIZMOS`: Runs before debug gizmos and similar
  overlays are rendered.

## Screens

### Initialization and Lifecycle

- `ScreenEvents.BEFORE_INIT`: Runs before any screen is initialized, allowing
  global setup around screen creation.
- `ScreenEvents.AFTER_INIT`: Runs after any screen is initialized, commonly
  used to add or modify widgets.
- `ScreenEvents.beforeTick(screen)`: Registers a callback that runs before the
  specified screen ticks.
- `ScreenEvents.afterTick(screen)`: Registers a callback that runs after the
  specified screen ticks.
- `ScreenEvents.beforeExtract(screen)`: Runs before render state is extracted
  from the specified screen.
- `ScreenEvents.afterExtract(screen)`: Runs after render state is extracted
  from the specified screen.
- `ScreenEvents.afterBackground(screen)`: Runs after the specified screen
  extracts or renders its background.
- `ScreenEvents.remove(screen)`: Runs when the specified screen is removed or
  closed.

### Keyboard Input

- `ScreenKeyboardEvents.allowKeyPress(screen)`: Allows or rejects a key-press
  event before the specified screen handles it.
- `ScreenKeyboardEvents.beforeKeyPress(screen)`: Runs before an allowed key
  press is passed to the specified screen.
- `ScreenKeyboardEvents.afterKeyPress(screen)`: Runs after the specified screen
  handles a key press.
- `ScreenKeyboardEvents.allowKeyRelease(screen)`: Allows or rejects a
  key-release event before the specified screen handles it.
- `ScreenKeyboardEvents.beforeKeyRelease(screen)`: Runs before an allowed key
  release is passed to the specified screen.
- `ScreenKeyboardEvents.afterKeyRelease(screen)`: Runs after the specified
  screen handles a key release.

### Mouse Input

- `ScreenMouseEvents.allowMouseClick(screen)`: Allows or rejects a mouse click
  before the specified screen handles it.
- `ScreenMouseEvents.beforeMouseClick(screen)`: Runs before an allowed mouse
  click is passed to the specified screen.
- `ScreenMouseEvents.afterMouseClick(screen)`: Runs after the specified screen
  handles a mouse click.
- `ScreenMouseEvents.allowMouseRelease(screen)`: Allows or rejects a mouse
  button release before the specified screen handles it.
- `ScreenMouseEvents.beforeMouseRelease(screen)`: Runs before an allowed mouse
  release is passed to the specified screen.
- `ScreenMouseEvents.afterMouseRelease(screen)`: Runs after the specified
  screen handles a mouse release.
- `ScreenMouseEvents.allowMouseDrag(screen)`: Allows or rejects a mouse drag
  before the specified screen handles it.
- `ScreenMouseEvents.beforeMouseDrag(screen)`: Runs before an allowed mouse
  drag is passed to the specified screen.
- `ScreenMouseEvents.afterMouseDrag(screen)`: Runs after the specified screen
  handles a mouse drag.
- `ScreenMouseEvents.allowMouseScroll(screen)`: Allows or rejects mouse-wheel
  scrolling before the specified screen handles it.
- `ScreenMouseEvents.beforeMouseScroll(screen)`: Runs before an allowed scroll
  is passed to the specified screen.
- `ScreenMouseEvents.afterMouseScroll(screen)`: Runs after the specified screen
  handles a scroll.

## Permissions

- `PermissionEvents.ON_REQUEST`: Lets permission providers answer a permission
  query for a command source or other permission subject.
- `PermissionEvents.PREPARE_OFFLINE_PLAYER`: Prepares permission data before a
  permission check is performed for an offline player.

## Fluid Transfer

- `FluidStorage.GENERAL_COMBINED_PROVIDER`: Supplies fluid storage behavior for
  item stacks that do not have a more specific item provider.
- `FluidStorage.combinedItemApiProvider(item)`: Registers or accesses the
  combined fluid-storage provider for one specific item.

## RainyDayEvent

`RainyDayEvent` currently listens to:

- `AbstractFurnaceBlockEntityEvent.ON_LIT_DECREMENT`: Runs when the furnace
  mixin reaches the point where remaining burn time is decremented. The rainy
  event subtracts an additional `burnIncreaseAmount` while the furnace is
  exposed to rain.
- `CropBlockEvent.MODIFY_GROWTH_SPEED`: Passes the calculated crop growth speed
  through registered modifiers. The rainy event multiplies it by
  `growth_multiplier` while the crop is exposed to rain.

These are custom events created by this mod with Fabric's `EventFactory`; they
are not built-in Fabric API callbacks.

Fabric API does not provide direct callbacks for:

- Furnace fuel decrement
- Crop growth-speed calculation
- Rain starting or stopping
- Per-level rain ticks

Implementing those behaviors therefore requires custom mixin-backed events,
as used by `RainyDayEvent`.

The current rain checks only run on `ServerLevel`, so these gameplay changes
are server-authoritative and are not applied independently by the client.
