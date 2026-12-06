"""
Generates the Free Will tree house: src/main/resources/data/fuelingmordrom/structure/freewillhouse.nbt

A big birch tree with a spiral staircase around the trunk, a wraparound platform, a cabin the
trunk grows through, a hidden attic, a leafy canopy, and 17 chests. The Java side
(StructureSpawner) puts the Free Will in ONE random chest and fills the rest with decoys.

Run:  python tools/build_freewill_house.py            (writes the .nbt)
      python tools/build_freewill_house.py --preview  (also prints each layer as ASCII)

Layout (template coordinates, center column = (10, 10)):
  y=0        ground patch (replaces the surface layer; the Java side fills dirt below it)
  y=0..9     spiral birch stairs hugging the 3x3 trunk
  y=8        support beams; y=1..8 four stilt posts at the platform corners
  y=9        round platform (radius 7.5) with fence railing at y=10
  y=10..13   cabin (x/z 6..14), door on the west side, trunk through the middle
  y=14       ceiling; ladder + trapdoor at (12, y, 10) lead into the attic
  y=14..17   hip roof of birch stairs
  y=17..25   canopy, trunk to y=22, a chest hidden on top of the trunk
"""
import gzip
import io
import random
import struct
import sys
from pathlib import Path

DATA_VERSION = 4671  # Minecraft 1.21.11
W, H, D = 21, 26, 21
C = 10
OUT = Path(__file__).resolve().parent.parent / "src/main/resources/data/fuelingmordrom/structure/freewillhouse.nbt"

rng = random.Random(1717)  # fixed seed: the same house every build
blocks = {}  # (x, y, z) -> (name, props)


def put(x, y, z, name, **props):
    if 0 <= x < W and 0 <= y < H and 0 <= z < D:
        blocks[(x, y, z)] = ("minecraft:" + name, {k: str(v).lower() for k, v in props.items()})


def get(x, y, z):
    return blocks.get((x, y, z), ("minecraft:air", {}))[0]


def is_air(x, y, z):
    return get(x, y, z) == "minecraft:air"


def d2(x, z):
    return (x - C) ** 2 + (z - C) ** 2


def facing_towards(x, z, tx=C, tz=C):
    dx, dz = tx - x, tz - z
    if abs(dx) >= abs(dz):
        return "east" if dx > 0 else "west"
    return "south" if dz > 0 else "north"


TRUNK = {(x, z) for x in range(9, 12) for z in range(9, 12)}

# Spiral path: the 16 cells of the 5x5 ring hugging the trunk, walked clockwise (seen from above).
RING = ([(x, 12) for x in range(8, 13)] + [(12, z) for z in range(11, 7, -1)]
        + [(x, 8) for x in range(11, 7, -1)] + [(8, z) for z in range(9, 12)])
STAIR_STEPS = 10  # step i sits at y = i; step 9 is part of the platform floor
STAIR_CELLS = {RING[i]: i for i in range(STAIR_STEPS)}
STAIR_HOLES = {RING[i] for i in (6, 7, 8)}  # no floor above these steps (head room)


def dir_between(a, b):
    dx, dz = b[0] - a[0], b[1] - a[1]
    return {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}[(dx, dz)]


# ---------------------------------------------------------------- clearing
# Air everywhere above ground inside the footprint, so terrain bumps, grass and the
# branches of nearby trees don't poke through the house.
for y in range(1, H):
    for x in range(W):
        for z in range(D):
            if d2(x, z) <= 10.5 ** 2:
                put(x, y, z, "air")

# ---------------------------------------------------------------- ground (y = 0)
GROUND_RADIUS = 8.5  # keep in sync with StructureSpawner.GROUND_RADIUS
for x in range(W):
    for z in range(D):
        r2 = d2(x, z)
        if r2 > GROUND_RADIUS ** 2:
            continue
        if r2 <= 3.5 ** 2:
            put(x, 0, z, rng.choice(["coarse_dirt", "rooted_dirt", "moss_block", "coarse_dirt"]))
        else:
            roll = rng.random()
            put(x, 0, z, "grass_block" if roll < 0.7 else "moss_block" if roll < 0.85 else "coarse_dirt")

# ---------------------------------------------------------------- trunk + roots + branches
for (x, z) in TRUNK:
    for y in range(0, 23):
        put(x, y, z, "birch_wood", axis="y")

for sx, sz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
    axis = "x" if sx else "z"
    for i, dist in enumerate(range(3, 8)):
        x, z = C + sx * dist, C + sz * dist
        put(x, 0, z, "stripped_birch_log" if dist == 7 else "birch_log", axis=axis)
        if dist == 3:
            put(x, 1, z, "birch_log", axis=axis)  # the root arches out from under the stairs
for sx, sz in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
    for dist in (3, 4):
        put(C + sx * dist, 0, C + sz * dist, "birch_wood", axis="y")

for sx, sz in ((1, 0), (-1, 0), (0, 1), (0, -1)):  # branches into the canopy
    axis = "x" if sx else "z"
    for dist in range(2, 6):
        put(C + sx * dist, 19 + (dist >= 4), C + sz * dist, "birch_log", axis=axis)

# ---------------------------------------------------------------- spiral stairs
for (x, z), i in STAIR_CELLS.items():
    nxt = RING[(i + 1) % len(RING)]
    put(x, i, z, "birch_stairs", facing=dir_between((x, z), nxt), half="bottom")

# ---------------------------------------------------------------- stilts + beams (under the platform)
for sx, sz in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
    for y in range(1, 9):
        put(C + sx * 5, y, C + sz * 5, "stripped_birch_log", axis="y")
for sx, sz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
    axis = "x" if sx else "z"
    for dist in range(3, 8):
        put(C + sx * dist, 8, C + sz * dist, "stripped_birch_log", axis=axis)
for sx, sz in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
    for dist in range(3, 6):
        put(C + sx * dist, 8, C + sz * dist, "stripped_birch_wood", axis="y")
put(C, 7, C + 7, "lantern", hanging=True)
put(C, 7, C - 7, "lantern", hanging=True)
put(C + 7, 7, C, "lantern", hanging=True)

# ---------------------------------------------------------------- platform (y = 9) + railing
PLATFORM_R2 = 7.5 ** 2
RIM_R2 = 6.5 ** 2
for x in range(W):
    for z in range(D):
        r2 = d2(x, z)
        if r2 > PLATFORM_R2 or (x, z) in TRUNK or (x, z) in STAIR_HOLES:
            continue
        if (x, z) == RING[9]:
            continue  # the last stair step is part of the floor
        put(x, 9, z, "stripped_birch_wood" if r2 > RIM_R2 else "birch_planks", axis="y")
        if r2 > RIM_R2:
            put(x, 10, z, "birch_fence")
for (x, z) in ((C - 7, C), (C + 7, C), (C, C - 7), (C, C + 7)):
    if get(x, 10, z) == "minecraft:birch_fence":
        put(x, 11, z, "lantern", hanging=False)

# ---------------------------------------------------------------- cabin (y = 10..13)
X0, X1, Z0, Z1 = 6, 14, 6, 14
for y in range(10, 14):
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            edge_x, edge_z = x in (X0, X1), z in (Z0, Z1)
            if edge_x and edge_z:
                put(x, y, z, "stripped_birch_log", axis="y")
            elif edge_x or edge_z:
                along = z if edge_x else x
                window = y in (11, 12) and along in (8, 9, 11, 12)
                put(x, y, z, "glass_pane" if window else "birch_planks")
# door, west wall, opening onto the balcony
put(X0, 10, C, "birch_door", facing="east", half="lower", hinge="left", open=False)
put(X0, 11, C, "birch_door", facing="east", half="upper", hinge="left", open=False)
# ceiling
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        if (x, z) not in TRUNK:
            put(x, 14, z, "birch_planks")
# ladder on the trunk + trapdoor into the attic
for y in range(10, 14):
    put(12, y, 10, "ladder", facing="east")
put(12, 14, 10, "birch_trapdoor", facing="east", half="top", open=False)

# furniture
put(7, 10, 8, "crafting_table")
put(13, 10, 9, "bookshelf")
put(13, 11, 9, "bookshelf")
put(13, 11, 13, "potted_allium")
put(10, 13, 7, "lantern", hanging=True)
put(10, 13, 13, "lantern", hanging=True)
for (x, z) in ((7, 9), (7, 11), (8, 13), (9, 13), (10, 13), (11, 13)):
    put(x, 10, z, rng.choice(["white_carpet", "lime_carpet"]))

# balcony bench
put(9, 10, 16, "birch_stairs", facing="north")
put(11, 10, 16, "birch_stairs", facing="north")
put(10, 10, 16, "potted_oxeye_daisy")

# ---------------------------------------------------------------- hip roof (y = 14..17)
for level, L in enumerate(range(5, 9)):
    y = 14 + level
    lo, hi = L, W - 1 - L
    for x in range(lo, hi + 1):
        for z in range(lo, hi + 1):
            if x not in (lo, hi) and z not in (lo, hi):
                continue
            if (x, z) in TRUNK:
                continue
            if z == lo:
                f = "south"
            elif z == hi:
                f = "north"
            elif x == lo:
                f = "east"
            else:
                f = "west"
            put(x, y, z, "birch_stairs", facing=f, half="bottom")
put(8, 15, 8, "lantern", hanging=False)  # attic

# ---------------------------------------------------------------- canopy
for x in range(W):
    for y in range(15, H):
        for z in range(D):
            dist2 = (x - C) ** 2 + ((y - 19) * 1.3) ** 2 + (z - C) ** 2
            if dist2 > 6.3 ** 2 or not is_air(x, y, z):
                continue
            if y <= 17 and d2(x, z) <= 6.5 ** 2:
                continue  # don't bury the roof
            if dist2 > 5.2 ** 2 and rng.random() < 0.45:
                continue  # ragged edge
            put(x, y, z, "birch_leaves", persistent=True, distance=1, waterlogged=False)

# ---------------------------------------------------------------- chests (one will hold the Free Will)
CHESTS = [
    # cabin
    (7, 10, 7), (13, 10, 7), (7, 10, 13), (7, 11, 13), (13, 10, 13), (13, 10, 11),
    # attic (through the trapdoor)
    (8, 15, 10),
    # balcony
    (5, 10, 13), (15, 10, 7), (10, 10, 4), (16, 10, 10),
    # on a ledge against the trunk
    (8, 3, 10),
    # ground, between the roots (one is buried flush with the ground)
    (15, 1, 12), (6, 1, 14), (5, 1, 8), (14, 0, 6),
    # top of the trunk, hidden in the leaves
    (10, 23, 10),
]
TRAPPED = {(13, 10, 7), (16, 10, 10), (6, 1, 14)}
put(8, 2, 10, "stripped_birch_log", axis="x")  # the ledge
put(10, 24, 10, "air")  # room to open the canopy chest
for (x, y, z) in CHESTS:
    put(x, y, z, "trapped_chest" if (x, y, z) in TRAPPED else "chest",
        facing=facing_towards(x, z), type="single", waterlogged=False)

# ---------------------------------------------------------------- ground clutter
FLOWERS = ["allium", "azure_bluet", "oxeye_daisy", "cornflower", "lily_of_the_valley", "short_grass", "short_grass", "fern"]
for x in range(W):
    for z in range(D):
        if d2(x, z) > 8.0 ** 2 or d2(x, z) < 4.5 ** 2:
            continue
        if get(x, 0, z) not in ("minecraft:grass_block", "minecraft:moss_block") or not is_air(x, 1, z):
            continue
        roll = rng.random()
        if roll < 0.18:
            put(x, 1, z, rng.choice(FLOWERS))
        elif roll < 0.26:
            put(x, 1, z, "moss_carpet")

# ---------------------------------------------------------------- NBT writer
TAG_END, TAG_INT, TAG_STRING, TAG_LIST, TAG_COMPOUND = 0, 3, 8, 9, 10


def w_str(buf, s):
    b = s.encode("utf-8")
    buf.write(struct.pack(">H", len(b)))
    buf.write(b)


def w_payload(buf, tag, value):
    if tag == TAG_INT:
        buf.write(struct.pack(">i", value))
    elif tag == TAG_STRING:
        w_str(buf, value)
    elif tag == TAG_LIST:
        elem_tag, items = value
        buf.write(struct.pack(">bi", elem_tag if items else TAG_END, len(items)))
        for item in items:
            w_payload(buf, elem_tag, item)
    elif tag == TAG_COMPOUND:
        for name, (t, v) in value.items():
            buf.write(struct.pack(">b", t))
            w_str(buf, name)
            w_payload(buf, t, v)
        buf.write(struct.pack(">b", TAG_END))


def compound(**kv):
    return kv


palette, palette_index, block_list = [], {}, []
for (x, y, z), (name, props) in sorted(blocks.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
    key = (name, tuple(sorted(props.items())))
    if key not in palette_index:
        palette_index[key] = len(palette)
        entry = {"Name": (TAG_STRING, name)}
        if props:
            entry["Properties"] = (TAG_COMPOUND, {k: (TAG_STRING, v) for k, v in sorted(props.items())})
        palette.append(entry)
    block_list.append({
        "pos": (TAG_LIST, (TAG_INT, [x, y, z])),
        "state": (TAG_INT, palette_index[key]),
    })

root = {
    "DataVersion": (TAG_INT, DATA_VERSION),
    "size": (TAG_LIST, (TAG_INT, [W, H, D])),
    "palette": (TAG_LIST, (TAG_COMPOUND, palette)),
    "blocks": (TAG_LIST, (TAG_COMPOUND, block_list)),
    "entities": (TAG_LIST, (TAG_COMPOUND, [])),
}
buf = io.BytesIO()
buf.write(struct.pack(">b", TAG_COMPOUND))
w_str(buf, "")
w_payload(buf, TAG_COMPOUND, root)
OUT.write_bytes(gzip.compress(buf.getvalue()))

solid = sum(1 for n, _ in blocks.values() if n != "minecraft:air")
print(f"Wrote {OUT.name}: {W}x{H}x{D}, {solid} blocks, {len(palette)} palette entries, {len(CHESTS)} chests")

if "--preview" in sys.argv:
    SYMBOLS = {"birch_wood": "#", "birch_log": "=", "stripped_birch_log": "|", "stripped_birch_wood": "o",
               "birch_planks": ".", "birch_stairs": "^", "birch_fence": "+", "glass_pane": "w", "chest": "C",
               "trapped_chest": "T", "birch_leaves": "%", "lantern": "*", "ladder": "H", "birch_door": "D",
               "birch_trapdoor": "_", "air": " "}
    for y in range(H):
        print(f"--- y={y}")
        for z in range(D):
            row = ""
            for x in range(W):
                n = get(x, y, z).removeprefix("minecraft:")
                row += SYMBOLS.get(n, "," if n else " ")
            print(row)
