"""Wave 2: CB blocks and machines. Plain blocks are gradient-mapped from vanilla kin; machine faces keep their
CB layout, reshaded per material by nearest luminance onto vanilla-style ramps, with vanilla grain in flat areas."""
import colorsys, pickle
from collections import Counter
from pathlib import Path
from PIL import Image

S = Path(__file__).parent
VB = S / 'vb'
OG = Path('../ComplicatedBees-fork/src/main/resources/assets/complicated_bees/textures/block')
OUT = Path('../ComplicatedBees-fork/branding/retex/blocks'); OUT.mkdir(parents=True, exist_ok=True)


def B(n): return Image.open(VB / (n + '.png')).convert('RGBA').crop((0, 0, 16, 16))
def O(n): return Image.open(OG / (n + '.png')).convert('RGBA')
def hx(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
def hsv(c): h, s, v = colorsys.rgb_to_hsv(*[x / 255 for x in c[:3]]); return h * 360, s, v


R = dict(
    APWOOD='3e2a1c 5a4026 6f552f 8a6938 a1834c b8945f c8a76e dcc08a',
    HPLANK='5a3220 7a4424 a05825 c76b1a d78f26 eba830 f2b33f f8cf5c',
    WAXY='5e3612 8c5414 b87818 d89a22 eab42e f4c840 f9dc6a fcec9e',
    STEEL='1e1e28 2e303c 464a58 626674 80848e 9ea2aa bcbfc4 d6d8da ebecec',
    WHITE='4a4c58 7a7e88 a4a8b0 c2c5c8 d6d8d8 e4e5e3 f0f0ec fafaf6',
    STONE='262630 3a3a44 52525a 6a6a70 828286 9a9a9c b4b4b2',
    COPPER='3a1c1c 5e2a22 8a3e2c b05638 cc6e48 e08c62 eeac82',
    GREY='202020 3a3a3a 545454 6e6e6e 888888 a2a2a2 bcbcbc d6d6d6 f0f0f0',
)
R = {k: [hx(c) for c in v.split()] for k, v in R.items()}
# doubled ramps for machine faces: grain of one fine step is about half a vanilla ramp step
FR = {k: [c for a, b in zip(v, v[1:]) for c in (a, tuple((x + y) // 2 for x, y in zip(a, b)))] + [v[-1]] for k, v in R.items()}


def rank_remap(img, ramp, sel=None):
    ramp = R[ramp] if isinstance(ramp, str) else ramp
    im = img.copy(); px = im.load()
    pts = [(x, y) for y in range(16) for x in range(16) if px[x, y][3] and (sel is None or sel(px[x, y]))]
    ls = sorted(set(round(lum(px[p]), 1) for p in pts)); n = len(ramp)
    for p in pts:
        r = ls.index(round(lum(px[p]), 1)) / max(1, len(ls) - 1)
        px[p] = ramp[min(n - 1, int(r * n))] + (px[p][3],)
    return im


def near(ramp, l):
    return min(range(len(ramp)), key=lambda i: abs(lum(ramp[i]) - l))


_kc = {}
def KIN(n):
    if n not in _kc:
        im = B(n); _kc[n] = (im.load(), sorted(lum(im.getpixel((a, b))) for a in range(16) for b in range(16)))
    return _kc[n]


def material(c, grey_ramp):
    h, s, v = hsv(c)
    if s < .14: return grey_ramp, {'STEEL': 'stone', 'STONE': 'stone', 'WHITE': 'calcite'}[grey_ramp]
    if s > .72 and not (34 <= h <= 62): return None, None
    if 34 <= h <= 62 and s > .5 and v > .7: return 'WAXY', 'sandstone_top'
    if h < 22 or h > 340:
        if s > .25 and v > .35: return 'COPPER', 'cut_copper'
    if 18 <= h <= 48 and .2 <= s <= .7: return 'APWOOD', 'oak_planks'
    return None, None


def machine(name, grey='STEEL', keep_dark_screen=True):
    o = O(name); op = o.load(); im = o.copy(); px = im.load()
    groups = {}
    for y in range(16):
        for x in range(16):
            if op[x, y][3]:
                m = material(op[x, y], grey)[0]
                if m: groups.setdefault(m, set()).add(round(lum(op[x, y])))
    idx = {}
    for m, ls in groups.items():
        r = FR[m]; prev = None; prevl = None
        for l in sorted(ls):
            i = near(r, l)
            if prev is not None and i <= prev and l - prevl > 6: i = min(len(r) - 1, prev + 1)
            idx[(m, l)] = i; prev, prevl = i, l
    flat = lambda x, y: sum(0 <= x + dx < 16 and 0 <= y + dy < 16 and abs(lum(op[x + dx, y + dy]) - lum(op[x, y])) < 9 and op[x + dx, y + dy][3]
                            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))) >= 3
    for y in range(16):
        for x in range(16):
            c = op[x, y]
            if not c[3]: continue
            ramp, kin = material(c, grey)
            if ramp is None: continue
            r = FR[ramp]; i = idx[(ramp, round(lum(c)))]
            if flat(x, y):
                k, kl = KIN(kin)
                import bisect; kv = lum(k[x, y]); q = (bisect.bisect_left(kl, kv) + bisect.bisect_right(kl, kv)) / 2 / 256
                i += -1 if q < .2 else 1 if q > .82 else 0
            px[x, y] = r[max(0, min(len(r) - 1, i))] + (255,)
    return im


T = {}
# plain blocks from vanilla kin
for f, k in (('top', 'beehive_end'), ('bottom', 'beehive_end'), ('side', 'beehive_side')):
    T['apiary_' + f] = (rank_remap(B(k), 'APWOOD'), B(k), k)
oldnest = {f: sorted(lum(c) for c in O('bee_nest_' + f).getdata() if c[3]) for f in ('top', 'side', 'bottom')}
for f in ('top', 'side', 'bottom'):
    lo, hi = oldnest[f][0], oldnest[f][-1]
    g = [r for r in R['GREY'] if lo - 12 <= lum(r) <= hi + 12] or R['GREY']
    T['bee_nest_' + f] = (rank_remap(B('bee_nest_' + f), g), B('bee_nest_' + f), 'bee_nest_' + f + ' (grey, tinted)')
T['honeyed_planks'] = (rank_remap(B('oak_planks'), 'HPLANK'), B('oak_planks'), 'oak_planks')
hinge = lambda c: hsv(c)[1] > .15
T['honeyed_door_top'] = (rank_remap(B('oak_door_top'), 'HPLANK', hinge), B('oak_door_top'), 'oak_door_top')
T['honeyed_door_bottom'] = (rank_remap(B('oak_door_bottom'), 'HPLANK', hinge), B('oak_door_bottom'), 'oak_door_bottom')
T['honeyed_trapdoor'] = (rank_remap(B('oak_trapdoor'), 'HPLANK', hinge), B('oak_trapdoor'), 'oak_trapdoor')
T['smooth_wax'] = (rank_remap(B('sandstone_top'), [R['WAXY'][i] for i in (4, 5, 5, 5, 5, 6)]), B('sandstone_top'), 'sandstone_top')
T['smooth_wax_slab_side'] = (rank_remap(B('smooth_stone_slab_side'), R['WAXY'][1:7]), B('smooth_stone_slab_side'), 'smooth_stone_slab_side')
T['wax_bricks'] = (rank_remap(B('stone_bricks'), R['WAXY'][1:7]), B('stone_bricks'), 'stone_bricks')
T['wax_block'] = (rank_remap(B('yellow_concrete_powder'), [R['WAXY'][i] for i in (3, 4, 4, 5, 5, 5, 6)]), B('yellow_concrete_powder'), 'yellow_concrete_powder')
# chiseled wax: new smooth wax with the old bee emblem pressed in
cw = T['smooth_wax'][0].copy(); cp = cw.load(); oc = O('chiseled_wax'); ocp = oc.load()
mode = Counter(ocp[x, y] for x in range(16) for y in range(16)).most_common(1)[0][0]
for y in range(16):
    for x in range(16):
        if ocp[x, y] != mode:
            d = lum(ocp[x, y]) - lum(mode)
            cp[x, y] = R['WAXY'][3 if d < 0 else 6] + (255,)
            if d < 0 and y > 0 and ocp[x, y - 1] == mode: cp[x, y] = R['WAXY'][2] + (255,)
T['chiseled_wax'] = (cw, B('chiseled_sandstone'), 'smooth wax + old emblem')

# machine faces
fam = {'apid_library': 'STEEL', 'autolyzer': 'WHITE', 'bee_sorter': 'STEEL', 'centrifuge': 'STEEL',
       'generator': 'STONE', 'honey_generator': 'STONE', 'microscope': 'WHITE'}
names = [l.strip()[6:-4] for l in open('../_handoff/cb-og-textures.txt') if l.startswith('block/')]
for n in names:
    if n in T or 'gyrofuge' in n or 'mellarium' in n: continue
    f = next(k for k in sorted(fam, key=len, reverse=True) if n.startswith(k))
    T[n] = (machine(n, fam[f]), B('smooth_stone' if fam[f] != 'WHITE' else 'quartz_block_side'), 'CB layout, vanilla ramps + grain')

for n, (im, kin, lab) in T.items(): im.save(OUT / (n + '.png'))
(S / 'kin_b').mkdir(exist_ok=True)
for n, (_, kin, _) in T.items(): kin.save(S / 'kin_b' / (n + '.png'))
pickle.dump({n: lab for n, (_, _, lab) in T.items()}, open(S / 'kinlabels_b.pkl', 'wb'))
print(len(T), 'written')
