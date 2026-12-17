# Mindustry T1-T5 Zenith Hauler Schematics (Detachable T3 -> T4)

Two modular Mindustry **Schemacode** (`*.msch.sc`) definitions and their standalone **mlog** CPU scripts (`*.mlog`), designed for remote deployment using `@zenith` haulers (`80`-item capacity) without hardwiring direct item belts back to the Core, while allowing **T3 -> T4** separation via a **3x3 Payload Conveyor**.

## Repository Layout (6 Files)
- `schematics/module_a_t1_t3.msch.sc` — T1 -> T2 -> T3 chain with a `3x3` Payload Conveyor output, `@vault` buffer, `@cryofluid-mixer`, unfiltered `@unloader` blocks, and embedded `@zenith` core-hauling logic.
- `schematics/module_b_t4_t5.msch.sc` — `3x3` Payload Conveyor input into T4 Exponential Reconstructor (`7x7`) -> T5 Tetrative Reconstructor (`9x9`), `@vault` buffer, `3x` `@cryofluid-mixer` blocks, unfiltered `@unloader` blocks, and embedded high-water `@zenith` hauling logic.
- `logic/module_a_zenith.mlog` — Standalone CPU script for Module A (`link 0` = `@vault`, `link 1` = `@message`). Targets: `320` Titanium/Silicon/Graphite, `240` Metaglass/Lead/Copper.
- `logic/module_b_zenith.mlog` — Standalone CPU script for Module B (`link 0` = `@vault`, `link 1` = `@message`). Targets: `640` Titanium/Silicon, `480` Plastanium, `400` Surge Alloy, `320` Phase Fabric.
- `scripts/compile_schematics.sh` — Linux Bash helper script to check/compile Schemacode files and copy `.msch` outputs into Mindustry's schematic directory when present.
- `README.md` — This documentation file.

## Design Notes
1. **Why split between T3 and T4?**
   - T2 units fit on `3x3` Payload Conveyors, and T3 (`3x3` unit hitbox) is the largest unit a standard `3x3` Payload Conveyor carries.
   - T4 and T5 units (especially Air and Naval) require direct reconstructor handoff (`T4 -> T5`), while the `T3 -> T4` boundary can cross shallow water or shoreline gaps via `3x3` Payload Conveyors.
2. **Shared Titanium & Cryofluid:**
   - Both reconstructors and Cryofluid Mixers consume Titanium. Routing `@zenith` drops into a central `@vault` per module and feeding machines via unfiltered `@unloader` blocks prevents a single consumer from starving the rest.
   - Each `@logic-processor` derives a unique unit flag from `@thisx` and `@thisy` so multiple processors do not steal one another's `@zenith`.

## Compiling & Importing into Mindustry
1. Run `./scripts/compile_schematics.sh` on Linux to validate files and check for a local Mindcode CLI or Mindustry schematic folder (`~/.local/share/Mindustry/schematics` or Flatpak `~/.var/app/com.anuke.Mindustry/data/Mindustry/schematics`).
2. If you do not have a local Mindcode CLI installed, open the [Mindcode Schematics Builder](https://mindcode.herokuapp.com/schematics), paste `module_a_t1_t3.msch.sc` (and `module_b_t4_t5.msch.sc`), build it, and copy the resulting schematic string (`bXNjaAB...`).
3. You can also import `logic/module_a_zenith.mlog` and `logic/module_b_zenith.mlog` directly into any placed `@logic-processor` via **Edit -> Import from clipboard**.
4. In Mindustry, open **Schematics -> Import schematic -> Import from clipboard**, place **Module A** and **Module B**, connect Module A's `3x3` Payload Conveyor output into Module B's `3x3` Payload Conveyor input, and verify processor links (`0` = `@vault`, `1` = `@message`).

## References
- [Mindcode Repository & Schematics Builder](https://github.com/cardillan/mindcode)
- [Mindcode Schemacode Documentation](https://github.com/cardillan/mindcode/blob/main/doc/syntax/SCHEMACODE.markdown)
- [Mindustry Unofficial Wiki — Payload Conveyor](https://mindustry-unofficial.fandom.com/wiki/Payload_Conveyor)
