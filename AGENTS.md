# AGENTS.md

## Project overview

Make is a Fabric automation mod for Minecraft Java Edition 26.2. Its gameplay
loop is submerged water generation, cable distribution, energy storage, and
powered tools or machines.

- Mod ID: `make`
- Java package: `dev.kodin.make`
- Current version: `0.1.0`
- Author metadata: `Kodin`
- License: MIT
- Mappings: unobfuscated Mojang names

Do not add ores, world generation, custom fluids, item pipes, multiblocks, or
Create-style moving contraptions unless the user explicitly expands the scope.
Recipes should use vanilla materials.

## Toolchain

The project intentionally uses mise for the development JDK and task entry
points. Gradle remains responsible for Minecraft and Fabric dependencies.

- mise 2026.6.14 or newer
- Java 25.0.2
- Gradle Wrapper 9.5.1
- Fabric Loom 1.17
- Fabric Loader 0.19.3
- Fabric API 0.153.0+26.2 or newer

Use:

```sh
mise install
mise exec -- java -version
mise run build
mise run client-test
```

Other tasks are `mise run test`, `mise run run-client`,
`mise run run-server`, `mise run datagen`, and `mise run clean`.

Do not require a system-wide JDK. Do not increase the minimum Fabric API
version without a concrete API requirement and user approval.

## Source layout

- `src/main/java/dev/kodin/make`: common/server implementation
- `src/client/java/dev/kodin/make/client`: screens and client registration
- `src/main/resources/assets/make`: translations, models, block states, textures
- `src/main/resources/data/make`: recipes, advancements, and loot tables
- `src/gametest`: Fabric server and client GameTests
- `src/test`: isolated unit tests
- `scripts/TextureGenerator.java`: reproducible pixel-art texture generator

Main registration classes:

- `MakeMod`: common entrypoint
- `MakeClient`: client entrypoint
- `ModBlocks`, `ModItems`, `ModBlockEntities`, `ModMenus`, `ModRecipes`
- `ModCreativeTab`: dedicated Make creative inventory tab

Register common content only from the common entrypoint. Keep rendering and
screen-only references in the client source set so dedicated servers can load
the mod.

## Current gameplay contracts

Preserve these values unless the user requests balancing changes:

- Water Wheel Generator:
  - Must be placed directly inside water and become waterlogged.
  - Generates 20 E/t plus 20 E/t per adjacent water face, capped at 80 E/t.
  - Has a 1,000 E buffer and retains a small live reserve while outputting.
- Energy Cable:
  - Connects automatically on all six sides.
  - Each connected component has 256 E/t total throughput.
  - Stores no persistent energy.
  - Uses the powered block state and animated texture only while energy moves.
- Battery:
  - Stores 100,000 E and transfers at 256 E/t.
  - Charges compatible items at 64 E/t.
  - Preserves charge when broken.
  - Discharges only for active machine demand.
- Electric Furnace:
  - Uses vanilla smelting recipes at half the vanilla cooking time.
  - Consumes 20 E/t.
- Crusher:
  - Uses the `make:crushing` datapack recipe type.
  - Recipes define `ingredient`, `result`, `processing_time`, and
    `energy_per_tick`.
- Powered Drill:
  - Has diamond-tier mining behavior and 20,000 E capacity.
  - Mines a 3×3 plane centered on the targeted block.
  - Consumes exactly 50 E for each block successfully mined.
  - Never loses durability.
- Block Drill:
  - Mines one vertical column from the placed controller toward bedrock.
  - Consumes 100 E per block and advances every 20 powered ticks.
  - Leaves a visible shaft and moving drill head.
  - Stores drops in its 27-slot controller inventory.
  - Pauses when storage is full and stops at bedrock or an unbreakable block.

Machines accept hopper input from the top and sides and expose output at the
bottom where applicable. The Block Drill inventory is extraction-only.

## Energy architecture

`EnergyStorage` is the public API and uses `long` for capacities and amounts.
Expose implementations through:

- `BlockApiLookup<EnergyStorage, Direction>`
- `ItemApiLookup<EnergyStorage, Void>`

`EnergyNetworkManager` must:

- Process each cable component at most once per server tick.
- Support branches and cycles without duplicating energy.
- Perform simulated then committed transfers through `MakeEnergyApi.transfer`.
- Limit the whole component to 256 E/t.
- Supply active consumers only for their next operation.
- Route generator surplus into batteries.
- Let batteries cover remaining active demand only.
- Set every cable in the component powered only when a transfer occurred.

Never introduce persistent energy into cable blocks. Any routing change needs
tests for conservation, cyclic networks, priority, and idle battery behavior.

## Persistence and inventories

Use current Minecraft 26.2 `ValueInput` and `ValueOutput` APIs for block entity
state. Use `ContainerHelper.loadAllItems` and `saveAllItems` for inventories.

Drill and battery charge is stored with the registered `make:energy` data
component. When changing block drops, verify that battery energy still survives
breaking and replacement. Mark block entities changed after inventory, energy,
progress, or drill-depth mutations.

Avoid Mixins. Add one only when a verified Fabric/Minecraft 26.2 API gap makes
it necessary, and document why.

## Resources and visual assets

Minecraft 26.2 uses singular data directories such as:

- `data/make/recipe`
- `data/make/advancement`
- `data/make/loot_table`

Item definitions live in `assets/make/items`; block models live in
`assets/make/models/block`. Keep IDs, filenames, translation keys, loot tables,
recipes, creative-tab entries, and registrations synchronized.

Animated textures are vertical frame strips with an adjacent `.png.mcmeta`
file. Cable animation must reflect actual server-side transfer state.

Textures are reproducible:

```sh
javac scripts/TextureGenerator.java
java -cp scripts TextureGenerator
rm scripts/TextureGenerator.class
```

When changing the texture generator, regenerate the PNG files and include both
the generator and generated assets.

## Testing requirements

For gameplay changes, add or update a GameTest. Important existing coverage
includes:

- Waterlogged-only generation and exact output
- Powered cable state
- Battery bounds and preservation while consumers are idle
- Block Drill mining, shaft creation, and stored drops
- Powered Drill 3×3 mining and exact energy cost
- Energy bounds and simulation in unit tests

Before handing off a JAR, run:

```sh
mise run build
mise run client-test
```

`mise run build` must pass compilation, unit tests, server GameTests, and JAR
remapping. Inspect client logs for Make-specific missing models, textures,
block states, translations, or recipes. Offline authentication and local
graphics-setting warnings in the development client are not mod failures.

Optionally validate resource JSON with:

```sh
find src/main/resources -name '*.json' -print0 | xargs -0 -n1 jq -e empty
```

## Packaging and handoff

The distributable artifact is:

`build/libs/make-0.1.0.jar`

Fabric API is a required companion mod and must not be bundled into the Make
JAR. Confirm `fabric.mod.json` still targets Minecraft 26.2, Java 25, Loader
0.19.3+, and Fabric API 0.153.0+26.2+.

Do not include `build`, `run`, logs, generated worlds, IDE state, or temporary
compiled script classes in source changes. Update `README.md` whenever player
setup, recipes, controls, or machine behavior changes.
