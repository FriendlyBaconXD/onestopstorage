# Bacon's One-Stop Storage

A Minecraft storage mod for NeoForge that brings **digital storage networks**, **physical storage**, **auto-sorting**, and **portable storage** under one roof.

## Status

Early development. V1 is a minimal vertical slice on Minecraft 1.21.1 (NeoForge):

- [ ] Controller / Cable / Storage Unit / Terminal blocks
- [ ] Unified item index across connected storage
- [ ] Terminal UI: search, deposit, withdraw
- [ ] Persistence + GameTests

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

The Gradle project is not scaffolded yet. Once it is:

```
./gradlew runClient
```

## License

TBD.
