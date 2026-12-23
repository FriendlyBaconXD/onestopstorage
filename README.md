# Bacon's One-Stop Storage

A Minecraft storage mod for NeoForge that brings **digital storage networks**, **physical storage**, **auto-sorting**, and **portable storage** under one roof.

## Status

Early development. The V1 vertical slice on Minecraft 1.21.1 (NeoForge) is in place:

- [x] Controller / Cable / Storage Unit / Terminal blocks
- [x] Unified item index across connected storage
- [x] Terminal UI: search, deposit, withdraw, deposit-all
- [x] Persistence + an in-game GameTest covering indexing and transfers

## Roadmap

| Phase | Theme | Highlights |
|---|---|---|
| A (V1) | Digital backbone | Network graph, item index, terminal |
| B | Physical storage | Drawers, barrels, compact storage blocks, storage cells |
| C | Auto-sorting | Provider priorities, interface block for vanilla chests, auto-sort |
| D | Portable storage | Backpack, wireless terminal |
| E | Depth | Energy, upgrades, fluids, JEI/REI integration |

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Java 21

## Development

```sh
./gradlew runClient          # launch the game with the mod
./gradlew runGameTestServer  # headless in-game tests
./gradlew build              # compile and jar
```

### Trying it in-game

1. Open the creative inventory and find the **Bacon's One-Stop Storage** tab.
2. Place a **Storage Controller**, a **Storage Unit**, a **Terminal**, and connect them with **Storage Cables**.
3. Right-click the terminal: the grid shows everything stored on the network.
   - Left-click an entry to pull out a stack, right-click to pull out one.
   - Shift-click items in your inventory to deposit them, or use the deposit button under the grid.
   - Type in the search bar to filter.

Storage Units also accept items from hoppers and other `IItemHandler` sources.

## License

TBD.
