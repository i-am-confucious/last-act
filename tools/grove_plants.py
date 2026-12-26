"""Generate the 1.21.11 cookie grove structures. Usage: python tools/grove_plants.py PACK_ROOT"""
import gzip
import json
from math import atan2, cos, hypot, pi, sin
from pathlib import Path
from struct import pack
import sys

sys.dont_write_bytecode = True
from grove_regions import LANDS


DEPTH = 6
RADIUS = 7
ROOT = "lastact:grove_root"
CANOPY = "lastact:cookie_canopy"
FLAVORS = {
    "vanilla": ("smooth_quartz", "calcite", "ochre_froglight"),
    "mint": ("oxidized_copper", "prismarine_bricks", "verdant_froglight"),
    "berry": ("pink_terracotta", "cherry_planks", "pearlescent_froglight"),
    "honey": ("orange_terracotta", "honeycomb_block", "shroomlight"),
}
FUDGE = "black_terracotta"
COOKIE = "polished_blackstone"
CRUMB = "brown_terracotta"
RIB = "dark_oak_wood"
IVORY = "smooth_quartz"
MINT = "warped_wart_block"
GLOW = "verdant_froglight"


def text(s):
    raw = s.encode("utf-8")
    return pack(">H", len(raw)) + raw


def tag(value):
    return {int: 3, float: 6, str: 8, list: 9, dict: 10}[type(value)]


def nbt(value):
    """Only the NBT payload types used by the templates. Empty lists store compounds."""
    if isinstance(value, dict):
        return b"".join(bytes([tag(v)]) + text(k) + nbt(v) for k, v in value.items()) + b"\0"
    if isinstance(value, list):
        kind = tag(value[0]) if value else 10
        return pack(">Bi", kind, len(value)) + b"".join(nbt(v) for v in value)
    if isinstance(value, float):
        return pack(">d", value)
    return text(value) if isinstance(value, str) else pack(">i", value)


def state(spec):
    block, _, props = spec.partition("[")
    result = {"Name": "minecraft:" + block}
    if props:
        result["Properties"] = dict(part.split("=") for part in props.rstrip("]").split(","))
    return result


def template(plant, radius=RADIUS, depth=DEPTH, marker=None):
    blocks = dict(plant.blocks)
    # A named underground root keeps the trunk exactly on the heightmap sample under all four rotations.
    pos = (0, -1, 0)
    trunk = blocks[pos]
    blocks[pos] = "jigsaw[orientation=down_north]"
    palette = sorted(set(blocks.values()))
    lookup = {spec: i for i, spec in enumerate(palette)}
    records = []
    for (x, y, z), material in sorted(blocks.items(), key=lambda entry: entry[0][1]):
        assert max(abs(x), abs(z)) <= radius and -depth <= y < 48-depth, (x, y, z)
        row = {"state": lookup[material], "pos": [x+radius, y+depth, z+radius]}
        if (x, y, z) == pos:
            row["nbt"] = {"id": "minecraft:jigsaw", "name": ROOT, "target": "minecraft:empty",
                          "pool": "minecraft:empty", "final_state": "minecraft:" + trunk,
                          "joint": "rollable", "selection_priority": 0, "placement_priority": 0}
        records.append(row)
    d = 2*radius + 1
    height = max(y for x, y, z in blocks) + depth + 1
    entities = []
    if marker is not None:
        x, y, z = marker
        p = [x+radius, y+depth, z+radius]
        entities.append({"blockPos": p, "pos": [a+.5 for a in p],
                         "nbt": {"id": "minecraft:marker", "Tags": ["lastact.flower"]}})
    root = {"DataVersion": 4671, "size": [d, height, d],
            "palette": [state(s) for s in palette], "blocks": records, "entities": entities}
    return gzip.compress(b"\x0a\0\0" + nbt(root), compresslevel=9, mtime=0)


def ray(a, b):
    """Face-connected line, including both endpoints."""
    delta = [b[i]-a[i] for i in range(3)]
    steps = sorted(((j+.5)/abs(d), i) for i, d in enumerate(delta) for j in range(abs(d)))
    p = list(a)
    yield a
    for _, i in steps:
        p[i] += 1 if delta[i] > 0 else -1
        yield tuple(p)


class Plant:
    def __init__(self, flavor, stem_height, lean=0):
        self.blocks = {}
        self.flavor = flavor
        self.fill, self.syrup, self.glow = FLAVORS[flavor]
        self.height = stem_height
        self.lean = lean
        self.stalk()

    def line(self, a, b, material):
        for p in ray(a, b):
            self.blocks[p] = material

    def center(self, y):
        progress = min(1, max(0, y/self.height))
        return round(self.lean * sin(2*pi*progress)), round(self.lean * sin(pi*progress))

    def stalk(self):
        # Sparse sunken roots, not an air-filled box. Never level or clear the surrounding terrain.
        for i in range(6):
            angle = i*pi/3
            x, z = round(4.6*cos(angle)), round(4.6*sin(angle))
            self.line((0, 3, 0), (x, -1, z), RIB)
            self.line((x, -1, z), (x, -4, z), RIB)
            self.line((0, 1, 0), (x, -2, z), CRUMB)
            self.line((0, -3, 0), (x, -3, z), RIB)
        for y in range(-DEPTH, self.height+1):
            cx, cz = self.center(y)
            r = 1.5 if 2 < y < self.height-4 else 2.15
            if y < -3:
                r = 1.1
            for x in range(-2, 3):
                for z in range(-2, 3):
                    if hypot(x, z) > r:
                        continue
                    twist = (round(atan2(z, x)*4/pi)-y//2) % 8
                    wood = RIB if twist < 3 else "stripped_dark_oak_wood" if twist < 6 else CRUMB
                    if y > 0 and twist == 7:
                        wood = "stripped_pale_oak_wood"
                    self.blocks[cx+x, y, cz+z] = wood

    def leaf(self, y, dx, dz, length=5):
        """A curled, keeled mint leaf with a luminous dew fruit held below it."""
        cx, cz = self.center(y)
        for j in range(1, length+1):
            u, v = cx+j*dx, cz+j*dz
            h = y+round(1.35*sin(j*pi/length))+j//length
            if j == length:
                h += 1
            width = min(2, j-1, length-j)
            for w in range(-width, width+1):
                x, z = u+dz*w, v-dx*w
                self.blocks[x, h, z] = "oxidized_copper" if w == 0 else MINT
                if w == 0:
                    self.blocks[x, h-1, z] = "dark_prismarine"
                elif abs(w) == 2:
                    self.blocks[x, h+1, z] = "azalea_leaves[persistent=true]"
            if j == length-1:
                self.blocks[u, h-2, v] = self.glow
                self.blocks[u, h-3, v] = "cave_vines[age=25,berries=true]"

    def wafer(self, center, radius, flavor=None, upright=False, slope=0, sideways=False):
        """A pair of fluted chocolate wafers with inset filling and two stamped faces."""
        fill, syrup, glow = FLAVORS[flavor or self.flavor]
        large = radius >= 5
        thick = 3 if large else 1

        def put(u, v, d, material):
            x, y, z = center
            d += round(u*slope)
            if upright:
                self.blocks[x+(d if sideways else u), y+v, z+(u if sideways else d)] = material
            else:
                self.blocks[x+u, y+d, z+v] = material
        for u in range(-radius, radius+1):
            for v in range(-radius, radius+1):
                r = hypot(u, v)
                if r > radius+.25:
                    continue
                rib = round(atan2(v, u)*16/pi) % 2 == 0
                rim = radius-r
                for d in range(-thick, thick+1):
                    side = abs(d)
                    if side == 0 or (large and side == 1):
                        if rim < .30:
                            continue
                        material = IVORY if d >= 0 else "calcite"
                        if d == 0 and large and fill != IVORY:
                            material = syrup if rib else fill
                    elif side == thick:
                        if large and rim < .30:
                            continue
                        material = FUDGE if rim > 1.6 else COOKIE if rib else RIB
                    else:
                        material = FUDGE if not rib else COOKIE
                    put(u, v, d, material)
                # The raised ring reads as an O even at low render distance.
                if large:
                    seal = None
                    if 2.35 <= r <= 3.65:
                        seal = glow if u*v == 0 else IVORY
                    elif 3.7 <= r <= 4.75 and min(abs(u), abs(v)) <= 1:
                        seal = CRUMB if u*v == 0 else RIB
                    elif 3.9 <= r <= 5.1 and abs(abs(u)-abs(v)) <= 1:
                        seal = syrup if rib else CRUMB
                    elif .7 <= rim <= 1.6 and rib:
                        seal = RIB
                    if seal:
                        for sign in (-1, 1):
                            put(u, v, sign*(thick+1), seal)
                elif 1.0 <= r <= 1.45:
                    for sign in (-1, 1):
                        put(u, v, sign*2, glow if u*v == 0 else CRUMB)

    def sprout(self, x, y, z, radius, flavor):
        start = max(1, y-5)
        cx, cz = self.center(start)
        self.line((cx, start, cz), (x, y-3, z), RIB)
        self.line((x, y-3, z), (x, y, z), "stripped_pale_oak_wood")
        self.wafer((x, y, z), radius, flavor)

    def fringe(self, y, radius):
        for n in range(8):
            a = (n+.5)*pi/4
            x, z = round(radius*cos(a)), round(radius*sin(a))
            top = min((h for i, h, k in self.blocks if (i, k)==(x, z) and h >= y-7), default=None)
            if top is None:
                continue
            length = 0
            while length < 2+n*3 % 5 and top-length > 1 and (x, top-length-1, z) not in self.blocks:
                length += 1
            for j in range(1, length+1):
                self.blocks[x, top-j, z] = "cave_vines[age=25,berries=true]" if j == length else (
                    "cave_vines_plant[berries=true]" if j % 3 == 0 else "cave_vines_plant[berries=false]")

    def climb(self, x, z, top):
        # Continuous access from a buttress, through the cap, to its upper surface.
        self.line((0, -1, 0), (x, -1, z), RIB)
        self.line((x, -4, z), (x, -1, z), RIB)
        for y in range(top):
            self.blocks[x, y, z] = "twisting_vines_plant"
        self.blocks[x, top, z] = "twisting_vines[age=25]"


def mushroom(flavor, height, lean, tilt=0, twin=False):
    p = Plant(flavor, height, lean)
    p.leaf(3, 0, 1)
    p.leaf(height-9, -1, 0, 5)
    p.leaf(height-7, 0, -1, 5)
    if twin:
        p.wafer((0, 10, 0), 5, "mint")
        p.fringe(10, 4)
    else:
        p.sprout(-4, 7, -2, 3, "honey")
        p.sprout(2, 5, -4, 2, "berry")
    p.wafer((0, height, 0), 7, slope=tilt)
    p.fringe(height, 6)
    p.climb(4, 0, height+5+round(4*tilt))
    return p


def bloom(flavor, height, lean):
    p = Plant(flavor, height-6, lean)
    p.leaf(3, -1, 0)
    p.leaf(4, 1, 0)
    p.leaf(height-10, 0, 1)
    p.leaf(height-10, 0, -1)
    for sign in (-1, 1):
        y = height-11+(1 if sign > 0 else -1)
        p.line((0, 2, 0), (4*sign, y-1, -3), RIB)
        p.wafer((4*sign, y, -3), 3, "mint" if sign > 0 else "honey", upright=True)
    p.wafer((0, height, 0), 7, upright=True)
    p.climb(0, -3, height+8)
    return p


def plants():
    yield "milk_cap", 5, mushroom("vanilla", 15, 1)
    yield "mint_tilt", 4, mushroom("mint", 18, -1, .30)
    yield "berry_cap", 3, mushroom("berry", 13, 0, -.24)
    yield "double_decker", 2, mushroom("vanilla", 23, 1, twin=True)
    yield "sun_cookie", 3, bloom("honey", 20, 1)
    yield "mint_bloom", 2, bloom("mint", 17, -1)


def wild_caps():
    """Lower regional cousins leave long sight lines to the monuments."""
    # stem, foliage, filling, luminous dots, plant height and tilt
    palette = [
        ("stripped_pale_oak_wood", "prismarine", "calcite", "pearlescent_froglight", 18, .2),
        ("basalt", "polished_blackstone", "orange_terracotta", "shroomlight", 11, -.4),
        ("packed_ice", "blue_ice", "snow_block", "pearlescent_froglight", 14, .2),
        ("brown_terracotta", "red_sandstone", "honeycomb_block", "ochre_froglight", 9, -.25),
        ("warped_stem", MINT, "oxidized_copper", "verdant_froglight", 14, -.2),
        ("cherry_wood", "cherry_leaves[persistent=true]", "pink_terracotta", "pearlescent_froglight", 12, .25),
        ("polished_deepslate", "amethyst_block", "purpur_block", "pearlescent_froglight", 15, 0)
    ]
    for land, (stem, leaves, fill, glow, h, tilt) in zip(LANDS[1:], palette, strict=True):
        p = Plant("vanilla", h, 1)
        p.leaf(3, 1, 0, 5)
        p.leaf(h-5, -1, 0, 4)
        p.wafer((0, h, 0), 5, slope=tilt)
        p.fringe(h, 4)
        p.climb(4, 0, h+5+round(4*tilt))
        for pos, block in p.blocks.items():
            x, y, z = pos
            if y <= 0:
                continue
            if block in (RIB, "stripped_dark_oak_wood", CRUMB) and y <= h-4:
                p.blocks[pos] = stem
            elif block in (MINT, "azalea_leaves[persistent=true]", "oxidized_copper"):
                p.blocks[pos] = leaves
            elif block == "ochre_froglight":
                p.blocks[pos] = glow
            elif block == IVORY and abs(y-h-round(x*tilt)) == 0:
                p.blocks[pos] = fill
        yield land.name+"_cap", land.name, p


def generate(root):
    import grove_landmarks as monuments
    data = Path(root)/"data"/"lastact"

    def registry(kind, name, value):
        dest = data/"worldgen"/kind/(name+".json")
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_text(json.dumps(value, indent=2)+"\n", encoding="utf-8", newline="\n")

    def element(path, payload, weight=1):
        dest = data/"structure"/(path+".nbt")
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_bytes(payload)
        return {"weight": weight, "element": {
            "element_type": "minecraft:single_pool_element", "location": "lastact:"+path,
            "projection": "rigid", "processors": {"processors": []}}}

    def structure(name, biome, pool, depth=DEPTH):
        # Rotation pivots around the buried jigsaw. Sample the ocean floor so a
        # crescent remains grounded if its biome falls across a stretch of open sea.
        registry("template_pool", name, {"fallback": "minecraft:empty", "elements": pool})
        registry("structure", name, {
            "type": "minecraft:jigsaw", "biomes": "lastact:"+biome,
            "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "none",
            "start_pool": "lastact:"+name, "start_jigsaw_name": ROOT, "size": 1,
            "start_height": {"absolute": 1-depth}, "project_start_to_heightmap": "OCEAN_FLOOR_WG",
            "max_distance_from_center": 48, "use_expansion_hack": False
        })

    def spread(name, structures, spacing, separation, salt, buffer=False):
        placement = {"type": "minecraft:random_spread", "spacing": spacing,
                     "separation": separation, "salt": salt}
        if buffer:
            placement["exclusion_zone"] = {"other_set": "lastact:grove_landmarks", "chunk_count": 1}
        registry("structure_set", name, {
            "structures": [{"structure": "lastact:"+v, "weight": 1} for v in structures],
            "placement": placement})

    for land, (name, s) in zip(LANDS, monuments.landmarks(), strict=True):
        marker = s.heart if name == "first_flower" else None
        raw = template(s, monuments.RADIUS, monuments.DEPTH, marker)
        structure(name, land.name, [element("landmarks/"+name, raw)], monuments.DEPTH)
    spread("grove_landmarks", [land.landmark for land in LANDS], 12, 4, 6021346)

    pool = [element("grove/"+name, template(plant), weight) for name, weight, plant in plants()]
    structure("cookie_canopy", "oreo_grove", pool)
    spread("cookie_canopy", ["cookie_canopy"], 2, 0, 94315327, True)
    caps = []
    for name, biome, plant in wild_caps():
        structure(name, biome, [element("caps/"+name, template(plant))])
        caps.append(name)
    spread("wild_caps", caps, 3, 1, 57200912, True)


if __name__ == "__main__":
    generate(sys.argv[1])
