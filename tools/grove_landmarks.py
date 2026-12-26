"""Eight independently rotatable monuments sculpted in block space. Y=0 is the soil line."""
from math import atan2, cos, floor, hypot, pi, sin, sqrt, tau
from grove_plants import ray, COOKIE, CRUMB, FUDGE, IVORY, MINT, RIB
from grove_regions import LANDS

SEA = "sea_lantern"
MILK = "calcite"
TEAL = "oxidized_copper"
JADE = "dark_prismarine"
GREEN = "verdant_froglight"
PEARL = "pearlescent_froglight"
GOLD = "ochre_froglight"
HOT = "shroomlight"
ROCK = "smooth_basalt"
BLUE = "blue_ice"
ICE = "packed_ice"
PINK = "magenta_stained_glass"
PURPLE = "purpur_block"
GEM = "amethyst_block"
STARS = "light_blue_stained_glass"
DARK = "polished_deepslate"
LEAF = "azalea_leaves[persistent=true]"
DEPTH = 9
RADIUS = 18


def disk(r):
    for x in range(-floor(r), floor(r)+1):
        for z in range(-floor(r), floor(r)+1):
            d = hypot(x, z)
            if d <= r:
                yield x, z, d


class Sculpture:
    def __init__(self):
        self.blocks = {}
        self.heart = None

    def stroke(self, start, end, block):
        for p in ray(start, end):
            self.blocks[p] = block

    def oval(self, cx, cy, cz, rx, ry, rz, block):
        for x, z, _ in disk(max(rx, rz)):
            u = 1-(x/rx)**2-(z/rz)**2
            if u >= 0:
                h = floor(ry*sqrt(u))
                self.stroke((cx+x, cy-h, cz+z), (cx+x, cy+h, cz+z), block)

    def root(self, x, z, radius, top, block, edge):
        # Every template has a central anchor, plus deep local footings under each column.
        for dx, dz, r in disk(radius):
            lo = -DEPTH if r < radius*.6 else -5
            height = top + round((radius-r)*.53)
            self.stroke((x+dx, lo, z+dz), (x+dx, height, z+dz),
                        edge if r > radius-.84 else block)

    def arc(self, y, r, z, a, b, block):
        n = round(2*r*(b-a))
        prev = None
        for i in range(n+1):
            angle = a+(b-a)*i/n
            p = round(r*cos(angle)), y+round(r*sin(angle)), z
            if prev:
                self.stroke(prev, p, block)
            prev = p

    def fruit(self, x, y, z, n, glow):
        self.stroke((x, y, z), (x, y-n, z), "cave_vines_plant[berries=false]")
        self.blocks[x, y-n, z] = glow
        self.blocks[x, y-n-1, z] = "cave_vines[age=25,berries=true]"

    def light(self, x, y, z):
        self.heart = (x, y, z)
        self.blocks[self.heart] = SEA


def first_flower():
    s = Sculpture()
    s.root(0, 0, 5.5, 0, RIB, JADE)
    for y in range(21):
        for x, z, r in disk(2.65):
            i = round(atan2(z, x)*3/pi-y*.42) % 6
            s.blocks[x, y, z] = [IVORY, RIB, CRUMB, RIB, TEAL, JADE][i]
    for sign in (-1, 1):
        for j in range(1, 15):
            y = 3+round(j*.50+1.5*sin(j*.45))
            width = round(4.4*sin(pi*j/15))
            for z in range(-width, width+1):
                p = sign*j, y+abs(z)//2, z
                s.blocks[p] = TEAL if z == 0 else MINT if abs(z) < width else LEAF
            s.blocks[sign*j, y-1, 0] = JADE
            if j in (4, 11):
                s.fruit(sign*j, y-1, 0, 3, GREEN)
    # Eight spoon-shaped petals around a fluted dark wafer with an exposed filling.
    for j in range(8):
        a = j*pi/4
        for x, y, r in disk(14.35):
            u, v = x*cos(a)+y*sin(a), y*cos(a)-x*sin(a)
            k = ((u-9.1)/5.25)**2 + (v/3.65)**2
            if k > 1:
                continue
            z = round((u-9)**2/13)-1-(j % 2)
            col = GOLD if k > .86 else (IVORY if j%2 == 0 else "pink_terracotta")
            s.stroke((x, y+24, z-2), (x, y+24, z), col)
            if abs(v) < .55 and u < 12:
                s.blocks[x, y+24, z+1] = TEAL if j%2 else "orange_terracotta"
    for x, y, r in disk(7.6):
        rib = round(atan2(y, x)*16/pi) % 2
        for z in range(-4, 5):
            if abs(z) == 4 and r > 6.8:
                continue
            col = (FUDGE if r < 5.6 else COOKIE if rib else RIB) if abs(z) > 1 else MILK
            if abs(z) == 4 and 4.15 < r < 5.25:
                col = IVORY
            if r < 3.7 and abs(z) >= 3:
                col = CRUMB if r >= 3 else FUDGE
            s.blocks[x, 24+y, z] = col
    for side in (-1, 1):
        for j, half in enumerate([0, 1, 2, 3, 3, 2]):
            for x in range(-half, half+1):
                if (j == 4 and not x) or (j == 5 and abs(x) != 2):
                    continue
                s.blocks[x, j+21, side*5] = PEARL if abs(x) == half or j == 5 else "pink_stained_glass"
    s.light(0, 24, 5)
    return s


def milkglass_crescent():
    s = Sculpture()
    s.root(0, 0, 5.7, 2, JADE, "prismarine")
    for sign in (-1, 1):
        for i in range(14):
            y = round(1+i*.36+1.7*sin(i*.6))
            s.oval(sign*i, y, 0, 2, 1, 4, "prismarine_bricks")
            s.stroke((sign*i, y+1, -1), (sign*i, y+1, 1), IVORY)
    # Crescent cut diagonally by a second circle. The notch faces the suspended star.
    for x, y, r in disk(16.25):
        inner = hypot(x-6, y-3)
        if inner < 14.5:
            continue
        rim = min(16.25-r, inner-14.5)
        thick = min(4, 1+round(rim))
        s.stroke((x, 20+y, -thick), (x, 20+y, thick),
                 PEARL if rim < 1.25 else MILK if rim < 2 else IVORY)
        if 1.6 <= rim <= 2.6:
            for side in (-1, 1):
                s.blocks[x, 20+y, side*thick] = STARS
    for x, y, _ in disk(6):
        a, b = abs(x), abs(y)
        if (a/5)**.65+(b/6)**.65 <= 1.01:
            s.stroke((5+x, 21+y, -1), (5+x, 21+y, 1), IVORY if a+b < 2 else GOLD)
    s.light(5, 21, 2)
    return s


def twin_spires():
    s = Sculpture()
    s.root(0, 0, 6.6, 0, ROCK, COOKIE)
    for side in (-1, 1):
        s.root(side*8, 0, 6.3, 2, DARK, ROCK)
        for j in range(8):
            a = j*pi/4
            x, z = round(4*cos(a)), round(4*sin(a))
            peak = 37 if j == 0 else 13+(j*13)%17
            for y in range(peak+1):
                cx = side*(8+x+y//16-3*(j == 0))
                r = max(.8, 2.4-y/peak)
                for u, v, d in disk(r):
                    col = DARK if j%2 else COOKIE
                    if side*(cx+u) <= 4 and (u or v == 0) and y < peak-2:
                        col = HOT if (y+j)%6 < 3 else "orange_terracotta"
                    if y == peak and j == 0:
                        col = GOLD
                    s.blocks[cx+u, y, z+v] = col
        for y in range(30):
            for x, z, r in disk(4.65-y*.12):
                s.blocks[side*(8+y//17+x), y, z] = ROCK if r < 2 else DARK
    # A split geode frames a floating furnace, with molten fissures on both walls.
    for y in range(1, 16):
        s.oval(0, y, 0, 1+int(y < 4), 1, 1, HOT if y%3 else "orange_stained_glass")
    for x, y, _ in disk(6):
        r = abs(x)*1.5+abs(y)
        if r <= 6:
            depth = min(3, 1+int(6-r))
            s.stroke((x, 18+y, -depth), (x, 18+y, depth),
                     GOLD if r < 3 else HOT if r < 5 else "orange_stained_glass")
    s.light(0, 18, 4)
    return s


def frozen_tear():
    s = Sculpture()
    s.root(0, 0, 6.3, 0, ICE, BLUE)
    for sign in (-1, 1):
        s.root(sign*12, 0, 4.35, 1, ICE, MILK)
        for n in range(16):
            i = round(12*cos(n*pi/30))
            h = 17+round(16*sin(n*pi/30))
            s.oval(sign*i, h, 0, 2.65, 2.65, 2.65, ICE if n%4 else MILK)
            if n in (5, 9, 12):
                s.stroke((sign*i, h, 1), (sign*i, h-n//2, 1), BLUE)
                s.blocks[sign*i, h-n//2, 1] = PEARL
        for i in range(3):
            for h in range(18 if i == 0 else 14-i*3):
                r = 2.4-h*.045
                s.oval(sign*(12+i*2), h, 0, r, 1, r, ICE if i == 0 else BLUE)
    for y in range(8, 34):
        r = sqrt(max(0, 43-(y-14.5)**2)) if y <= 15 else max(.7, 6.5*((34-y)/19)**1.6)
        for x, z, d in disk(r):
            col = BLUE if d < r-1 else STARS
            if x <= -1 and abs(x+round(r*.61)) < 1 and z > 0 and 12 <= y <= 20:
                col = IVORY
            if y < 11 or (y == 15 and d <= 2):
                col = PEARL
            s.blocks[x, y, z] = col
    s.light(0, 14, 6)
    return s


def amber_crater():
    s = Sculpture()
    for x, z, r in disk(17.9):
        a = atan2(z, x)
        rim = 12+1.6*sin(5*a)+.8*cos(9*a)
        if r > rim+3.3:
            continue
        top = round(max(0, 5.5-1.24*abs(r-rim)) + 1.3*sin(11*a)**2)
        floor = -DEPTH if r < 3 else -min(6, round(8-(r/3)))
        col = "red_sandstone" if r > rim else ROCK
        s.stroke((x, floor, z), (x, top, z), col)
        if r < rim-3:
            col = HOT if sin(a*5+r*.2) > .67 else "orange_terracotta" if r < 8 else COOKIE
        elif r < rim+1:
            col = "brown_terracotta" if cos(a*11) > .35 else COOKIE
        s.blocks[x, top, z] = col
        if 0 < r-rim < 1 and cos(11*a) > .8:
            s.stroke((x, top, z), (x, top+round(2+2*cos(7*a)), z), ROCK)
    # The fallen ember is a tilted faceted crystal with a diagonal seam of light.
    for y in range(17):
        w = min(6, 3+y*.74, 1+(16-y)*.73)
        for x, z, r in disk(w):
            seam = abs(x+.32*y-3)
            col = GOLD if seam < 1 else HOT if seam < 2 else "honeycomb_block" if z < 0 else "orange_stained_glass"
            if r < w-1.2:
                col = HOT
            if y < 7 and x < 0 and x+y < 4:
                col = ROCK
            s.blocks[x+round((y-8)*.36), y, z] = col
    s.light(0, 8, 6)
    return s


def mint_arch():
    s = Sculpture()
    s.root(0, 0, 5, 0, JADE, "moss_block")
    for extent in (-1, 1):
        s.root(extent*10, 0, 5, 1, JADE, MINT)
    # A double-tracked gateway wrapped in curling vines with lighted seed pods.
    for x, y, r in disk(15.35):
        if r < 10.65:
            continue
        col = JADE if r < 11.8 or r > 14.4 else TEAL
        s.stroke((x, 13+y, -2), (x, 13+y, 2), col)
        if abs(r-13) < .62:
            for side in (-3, 3):
                s.blocks[x, y+13, side] = GREEN if (x+y)%6 == 0 else "prismarine_bricks"
    for i in range(96):
        a = tau*i/96
        r = 13+2.8*cos(8*a)
        x, y, z = round(r*cos(a)), 13+round(r*sin(a)), round(3.3*sin(8*a))
        s.oval(x, y, z, 1.45, 1.45, 1.45, MINT)
        if i % 12 == 0:
            s.oval(x, y+1, z, 2.2, 2.2, 3, LEAF)
            s.oval(x, y, 3, 1.25, 1.25, 1.25, GREEN)
    for x in (-8, -5, -2, 2, 5, 8):
        s.fruit(x, 25, 2, 2+abs(x%5), GREEN)
    for z in range(-2, 3):
        s.arc(17, 3, z, 0, tau, TEAL if abs(z) < 2 else IVORY)
    s.stroke((0, 18, 0), (0, 27, 0), JADE)
    s.oval(0, 17, 0, 1.45, 1.45, 1.45, GREEN)
    s.light(0, 17, 2)
    return s


def berry_beacon():
    s = Sculpture()
    s.root(0, 0, 9.6, 1, "deepslate_bricks", PURPLE)
    for y in range(35):
        radius = 5.7-y*.12
        if y > 24:
            radius = min(5.7, 1+(34-y)*.8)
        if y in (3, 10, 17, 24):
            radius += 2
        for x, z, d in disk(radius):
            rib = round(atan2(z, x)*4/pi)%2 == 0
            col = (PURPLE if rib else "magenta_terracotta") if d >= radius-1 else "cherry_planks"
            if y in (3, 10, 17, 24):
                col = COOKIE if rib else IVORY
            elif y > 24:
                col = PINK if d >= radius-1 else PEARL
            elif d >= radius-1.2 and not rib:
                col = PINK if y%7 in (0, 6) else PEARL if y%7 == 5 else "magenta_terracotta"
            s.blocks[x, y, z] = col
    for sign in (-1, 1):
        for i in range(12):
            y = 4+i
            x = sign*(3+i)
            s.oval(x, y, 0, 1.4, 1.4, 1.5, RIB)
            if i in (6, 11):
                s.oval(x, y, 0, 3.1, 2.55, 4, "cherry_leaves[persistent=true]")
                s.oval(x, y-2, 1, 2.2, 2.45, 2.2, "magenta_concrete")
                s.blocks[x, y-2, 3] = PEARL
    s.stroke((0, 32, 0), (0, 38, 0), "magenta_stained_glass")
    for y in (34, 37):
        s.blocks[0, y, 0] = PEARL
    s.light(0, 28, 6)
    return s


def starlight_bridge():
    s = Sculpture()
    s.root(0, 0, 3.5, 0, COOKIE, GEM)
    for side in (-1, 1):
        cx = side*13
        s.root(cx, 0, 5, 1, ROCK, DARK)
        for y in range(34):
            r = 3.75 if y < 24 else max(1.1, 4.5-(y-24)*.4)
            if y in (4, 5, 14, 15, 24):
                r += 1
            for x, z, d in disk(r):
                col = COOKIE if abs(x) != abs(z) else ROCK
                if y in (4, 14, 24):
                    col = GEM if x*z else PEARL
                if x == 0 and d >= r-1:
                    col = "crying_obsidian"
                s.blocks[cx+x, y, z] = col
        s.stroke((cx, 34, 0), (cx, 36, 0), PEARL)
        s.stroke((cx-1, 35, 0), (cx+1, 35, 0), PEARL)
        s.stroke((cx, 0, 5), (cx, 18, 5), "twisting_vines_plant")
        s.blocks[cx, 19, 5] = "twisting_vines[age=25]"
        s.stroke((cx, 18, 3), (cx, 18, 4), DARK)
    for x in range(-11, 12):
        y = 19+round(3.5*cos(x*pi/22))
        for z in range(-3, 4):
            s.blocks[x, y, z] = PEARL if z == 0 or abs(z) == 3 else STARS
            s.blocks[x, y-1, z] = STARS if z else GEM
        for z in (-3, 3):
            s.blocks[x, y+1, z] = "light_blue_stained_glass_pane"
            if x%4 == 0:
                s.blocks[x, y+2, z] = PEARL
    s.stroke((0, 13, 0), (0, 21, 0), STARS)
    for x, y, _ in disk(5.25):
        if abs(x)+abs(y) < 3 or not x*y:
            s.blocks[x, y+13, 0] = PEARL if not x*y else GEM
    s.light(0, 13, 1)
    return s


def landmarks():
    builders = (first_flower, milkglass_crescent, twin_spires, frozen_tear,
                amber_crater, mint_arch, berry_beacon, starlight_bridge)
    for land, build in zip(LANDS, builders, strict=True):
        s = build()
        assert build.__name__ == land.landmark
        assert s.blocks[s.heart] == SEA and list(s.blocks.values()).count(SEA) == 1
        assert (0, -1, 0) in s.blocks
        assert all(max(abs(x), abs(z)) <= RADIUS and -DEPTH <= y <= 38 for x, y, z in s.blocks)
        yield land.landmark, s
