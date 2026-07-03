# Make

Make is a small Fabric automation mod for Minecraft Java Edition 26.2.
Submerged water generators create energy, animated cables distribute it,
batteries store it, and machines and rechargeable drills consume it.

## Requirements

- Minecraft Java Edition 26.2
- Fabric Loader 0.19.3 or newer
- Fabric API 0.153.0+26.2 or newer
- [mise](https://mise.jdx.dev/) 2026.6.14 or newer for development

## Development

```sh
mise install
mise exec -- java -version
mise run build
```

Useful commands include `mise run run-client`, `mise run run-server`,
`mise run test`, `mise run client-test`, and `mise run datagen`.

The distributable mod is written to `build/libs/make-0.1.0.jar`. Install that
file alongside Fabric API in the Minecraft `mods` directory.

## Content

- Water Wheel Generator: 20–80 E/t while placed inside water
- Energy Cable: 256 E/t connected networks with a powered animation
- Battery: 100,000 E storage and powered-item charging
- Electric Furnace: faster, fuel-free vanilla smelting
- Crusher: datapack-driven processing of vanilla materials
- Powered Drill: diamond-tier 3×3 mining powered by 20,000 E
- Block Drill: powered vertical quarry with 27 slots of mined-block storage

## How to use

All Make blocks and items are grouped in the **Make** tab in the Creative Mode
inventory.

1. Place a **Water Wheel Generator directly inside water** so it becomes
   waterlogged. It produces 20 E/t plus 20 E/t for each touching water face,
   up to 80 E/t. It does not run when merely placed beside water.
2. Place an **Energy Cable** directly against the generator. Continue the cable
   to a Battery, Electric Furnace, Crusher, or Block Drill. One connected cable
   network moves up to 256 E/t. The cyan cable texture animates while energy is
   actually passing through that network.
3. Add a **Battery** to store spare power. Active machines receive only the
   energy needed for their next operation, then surplus power charges the
   Battery. The Battery discharges only when an active machine still needs
   power. Its charge is preserved when the block is broken. Open it and place a
   Powered Drill in the left slot to charge it.
4. For the **Electric Furnace**, place a smeltable item in the left slot. The
   result appears in the right slot. It uses vanilla furnace recipes without
   fuel and runs twice as fast.
5. For the **Crusher**, place a supported material in the left slot. Its output
   appears in the right slot.
6. Use the **Powered Drill** like a diamond pickaxe. It mines a 3×3 plane
   centered on the targeted block, consumes 50 E for every block successfully
   mined, and can be recharged in the Battery.
7. Place a **Block Drill** on the surface directly above the column you want to
   quarry, then connect a powered Energy Cable. It consumes 100 E per block,
   advances one block every second, leaves a visible shaft and drill head as it
   descends, and stops at bedrock. Open the surface Block Drill to collect its
   mined drops from the 27-slot storage. If storage is full, it pauses.

The Electric Furnace and Crusher accept hopper or Fabric item-pipe input from
the top and sides, and expose their output to the bottom.

### Crusher recipes

- Cobblestone → Gravel
- Gravel → Sand
- Stone → Cobblestone
- Bone → 6 Bone Meal
- Wool → 4 String
- Blaze Rod → 4 Blaze Powder
- Iron/Gold Ore → 2 matching raw materials
- Copper Ore → 4 Raw Copper

Make is licensed under the MIT License.
