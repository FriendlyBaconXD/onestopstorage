# Inspiration notes

Design research for One-Stop Storage, gathered from the documentation of established
storage mods (NeoForge, Refined Storage, Applied Energistics 2, Storage Drawers,
Tom's Simple Storage, Sophisticated Storage).

> Inspiration only - no code or assets are copied from these projects. Some of them
> (e.g. Sophisticated Storage) are All Rights Reserved.

## Refined Storage

Source: refinedmods.com - design philosophy + Grid docs

**Philosophy we agree with**
- Simple, predictable, modular. Avoid config toggles that change fundamental behavior.
- The network is the product: many storage devices, one unified Grid interface.
- Expand through addons/upgrades instead of bloating the base mod.

**Grid interaction conventions worth copying**
- Left click on a resource = extract max stack; right click = extract half.
- Click with an item in hand = insert it (right click = insert one).
- Shift-click in player inventory = insert.
- Search supports a query language: `@mod`, `#tag`, `$tooltip`, `!` (NOT), `&&`, `||`,
  parentheses, amount comparisons (`>`, `<`).
- Sorting: name, quantity, ID, last modified. View remembered per player.
- Grid sizes: 3 / 5 / 8 / 12 rows or stretch. Pins for favorite resources.
- Redstone mode per device (ignore / high / low).

**V1 subset:** left/right-click extract, shift-click deposit, plain text search.
Later: query language, pins, sort modes, redstone mode.

## Applied Energistics 2

Source: guide.appliedenergistics.org (1.21.1)

- ME = "Matter Energy"; items are stored in storage cells, cells live in drives.
- The ME Chest gives direct access to a single cell without a network - a useful
  "works standalone" property for our Storage Unit.
- Channels limit network size until a Controller is added - a progression gate.
- Import/Export buses turn the network into logistics, not just storage.

**Takeaways**
- Terminals, drives and cells as separate concepts give good progression.
- Channels are complexity we deliberately skip in V1 (maybe a late-game tier).
- Standalone usefulness (block works before it is networked) is a good property.

## Storage Drawers

Source: GitHub wiki - Drawer Controller

- A controller exposes a whole drawer network as one big inventory.
- Insert priorities (highest first):
  1. locked drawer containing the item
  2. locked drawer with void upgrade containing the item
  3. unlocked drawer containing the item
  4. unlocked drawer with void upgrade containing the item
  5. unlocked empty drawer
- Tie-break: nearest to the controller by connection length.
- Network directory rebuilds every 5 seconds (eventual consistency).

**Takeaways**
- Our auto-sorting phase should use exactly this priority ladder.
- Eventual consistency via periodic rescan is an acceptable safety net on top of
  event-driven rebuilds.
- Distance-based tie-breaks are cheap and feel fair.

## Tom's Simple Storage

Source: github.com/tom5454/Toms-Storage

Feature list: Storage & Crafting Terminal, Inventory Connector, Open Crate,
Wireless terminal, Filtered connectors, Inventory Hopper.

**Takeaways**
- "Vanilla style storage" is a real niche - our terminal should feel native.
- Connector blocks that adapt adjacent vanilla inventories into the network are
  cheap wins (Phase C interface block).
- Crafting terminal and wireless terminal are natural later upgrades.

## Sophisticated Storage

Source: github.com/P3pp3rF1y/SophisticatedStorage - license: All Rights Reserved

- Upgrade-driven chests and backpacks; strong progression via upgrades.

**Takeaways**
- Upgrades are the right vector for Phase D/E depth (capacity, speed, range).
- Never copy code/assets from ARR projects; inspiration only.

## NeoForge 1.21.1 implementation notes

Source: docs.neoforged.net (1.21.1)

**Containers**
- Prefer `ItemStackHandler` over `Container` in our own code.
- `BaseContainerBlockEntity` is the vanilla-friendly base when a block needs a GUI.
- `WorldlyContainer` only matters for side-aware vanilla-style containers.
- Item-backed containers (future backpack): data component `minecraft:container` +
  `ItemContainerContents`; menus over them need `StackCopySlot`.

**Capabilities**
- `Capabilities.ItemHandler.BLOCK` is the item capability for blocks.
- Register providers in `RegisterCapabilitiesEvent#registerBlockEntity`.
- Query with `level.getCapability(CAP, pos, side)`.
- Use `BlockCapabilityCache` for frequently queried positions (our network scans
  providers constantly) - it supports invalidation listeners.
- Call `level.invalidateCapabilities(pos)` when a capability changes.

**Menus**
- `MenuType` takes a `MenuSupplier`, or `IMenuTypeExtension.create` for
  `IContainerFactory` when the client needs extra data (terminal position).
- Every menu needs a server constructor and a client constructor.
- `stillValid` via `ContainerLevelAccess` (client returns true).
- `SlotItemHandler` for slots backed by `IItemHandler`.
- `DataSlot` / `ContainerData` sync ints; `quickMoveStack` handles shift-click.
- Open with `ServerPlayer#openMenu(provider, bufConsumer)`.

**Networking**
- Payloads: records implementing `CustomPacketPayload` with `StreamCodec`, registered
  via `RegisterPayloadHandlersEvent` / `PayloadRegistrar`.
- `playToServer`, `playToClient`, `playBidirectional`.
- Send with `PacketDistributor.sendToServer / sendToPlayer`.
- Size limits: serverbound < 32 KiB, clientbound <= 1 MiB.
  => The terminal index sync must be chunked or diffed, never one giant payload.
