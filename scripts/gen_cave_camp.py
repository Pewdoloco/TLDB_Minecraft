"""Build the abandoned miners' camp template from vanilla blocks."""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_mountain_heart import C, DATA_VERSION, S, nbt_file


def main():
    blocks = {
        (0, 0, 0): ("spruce_log", {"axis": "y"}, {}),
        (0, 1, 0): ("spruce_log", {"axis": "y"}, {}),
        (0, 2, 0): ("dark_oak_log", {"axis": "x"}, {}),
        (1, 2, 0): ("dark_oak_log", {"axis": "x"}, {}),
        (2, 2, 0): ("dark_oak_log", {"axis": "x"}, {}),
        (2, 1, 0): ("spruce_fence", {}, {}),
        (2, 0, 0): ("spruce_fence", {}, {}),
        (0, 0, 1): ("furnace", {"facing": "east", "lit": "false"}, {}),
        (0, 0, 2): ("chest", {"facing": "east", "type": "single", "waterlogged": "false"},
                    {"id": S("minecraft:chest"), "LootTable": S("tldb:chests/cave_camp")}),
        (4, 0, 0): ("brown_bed", {"facing": "north", "part": "head", "occupied": "false"}, {}),
        (4, 0, 1): ("brown_bed", {"facing": "north", "part": "foot", "occupied": "false"}, {}),
        (4, 0, 2): ("crafting_table", {}, {}),
        (2, 0, 2): ("campfire", {"facing": "north", "lit": "false", "signal_fire": "false", "waterlogged": "false"}, {}),
        (1, 0, 1): ("rail", {"shape": "north_south", "waterlogged": "false"}, {}),
        (1, 0, 2): ("rail", {"shape": "north_south", "waterlogged": "false"}, {}),
        (1, 0, 3): ("rail", {"shape": "north_south", "waterlogged": "false"}, {}),
        (1, 0, 4): ("rail", {"shape": "north_south", "waterlogged": "false"}, {}),
        (1, 0, 5): ("rail", {"shape": "north_south", "waterlogged": "false"}, {}),
        (1, 0, 6): ("cobblestone", {}, {}),
        (1, 1, 6): ("gravel", {}, {}),
        (2, 0, 6): ("tuff", {}, {}),
        (2, 0, 5): ("cobblestone_wall", {}, {}),
        (0, 0, 6): ("cobbled_deepslate", {}, {}),
    }
    palette = []
    template_blocks = []
    for position, (name, properties, nbt) in sorted(blocks.items()):
        state = {"Name": S(f"minecraft:{name}")}
        if properties:
            state["Properties"] = C({key: S(value) for key, value in properties.items()})
        if state not in palette:
            palette.append(state)
        block = {"pos": (9, (3, position)), "state": (3, palette.index(state))}
        if nbt:
            block["nbt"] = C(nbt)
        template_blocks.append(block)
    data = {
        "DataVersion": (3, DATA_VERSION),
        "size": (9, (3, (5, 3, 7))),
        "palette": (9, (10, palette)),
        "blocks": (9, (10, template_blocks)),
        "entities": (9, (10, [])),
    }
    output = Path(__file__).resolve().parent.parent / "datapacks/tldb_core/data/tldb/structure/cave_camp.nbt"
    output.write_bytes(nbt_file(data))


if __name__ == "__main__":
    main()
