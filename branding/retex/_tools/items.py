import colorsys, random, sys
from pathlib import Path
from PIL import Image

S = Path(__file__).parent
VI, VB = S / 'vi', S / 'vb'
OG = Path('../ComplicatedBees-fork/src/main/resources/assets/complicated_bees/textures/item')
OUT = Path('../ComplicatedBees-fork/branding/retex/items'); OUT.mkdir(parents=True, exist_ok=True)


def I(n): return Image.open(VI / (n + '.png')).convert('RGBA').crop((0, 0, 16, 16))
def B(n): return Image.open(VB / (n + '.png')).convert('RGBA').crop((0, 0, 16, 16))
def O(n): return Image.open(OG / (n + '.png')).convert('RGBA')
def hx(h): h = h.lstrip('#'); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
def hsv(c): h, s, v = colorsys.rgb_to_hsv(*[x / 255 for x in c[:3]]); return h * 360, s, v


# shadow -> light, hue-shifted (cool/purple shadows, warm lights)
R = dict(
    HONEY='3d1a1c 6b2f1e a5521f d4812a eeac3c fbd25e fff0a0',
    HWOOD='3b1f1a 5e3424 8a4e24 b06a20 d38c24 eaab33 f6c94f',
    WAX='45302a 7a5838 b08a4e d8b56c eed79a fbefc6',
    CREAM='3f3a4c 6e6878 a39c9c cfc6b4 ebe3cc fbf7ea',
    SILK='3a4256 6c7a90 a9b6c4 d8e0e6 f4f7f6',
    GOLD='4a1f1a 8a3f14 c87618 eeb02a fde06a fff8c4',
    STEEL='2a2a36 46485a 6c7080 9a9eaa c6c9cf e8eaec',
    OAK='3a2416 5c3d22 7e5a32 a07c46 b8955a cdb07a',
    DARK='1c1218 2e1e1e 432c22 5a3c2a 6e4c32',
    GREEN='14301e 1f5a2a 3a8f2c 6fc23a b2ec5c e8ffa0',
    AMBER='2e1414 552414 873c16 b25f1e d08a34',
    TEAL='0e2430 15434e 1f6e72 36a39a 6fd3bf b8f5e0',
    ROSE='3a1f34 6e3450 a8576a d88a8c f4c2b4',
    PURPUR='2a1636 4e2a5e 7a4a8a a474b0 c89ccc',
    ENDS='4a4630 8c8656 c4c088 e6e2b0 f8f6d8',
    RED='2a0e18 541626 8a2230 bc3a34 e0643c',
    CRIMSON='2a1218 4a1c22 6e2a26 90402e',
    ORANGE='5a1e10 a3420e e0761a ffb040',
    BONE='4a4438 8a826c c8bf9e ece5c8',
    WITHER='17171c 26272e 3a3c44 52555c 6c6f74',
    BLUE='101a40 1a3070 2a52a8 4a84d0 86bce8',
    PALEWAX='5a4630 9c8058 cdb486 eadbb0 f8f0d6',
    SOFTHONEY='6a3a14 a8641c d8962c f0c050 fde08a',
    DTEAL='0a1418 10242a 173538 1f4a4a',
)
R = {k: [hx(c) for c in v.split()] for k, v in R.items()}


def remap(img, ramp, sel=None, lo=0, hi=None):
    """Gradient-map selected pixels by luminance rank onto ramp[lo:hi]."""
    ramp = (R[ramp] if isinstance(ramp, str) else ramp)[lo:hi]
    im = img.copy(); px = im.load()
    pts = [(x, y) for y in range(im.height) for x in range(im.width)
           if px[x, y][3] > 0 and (sel is None or sel(px[x, y]))]
    if not pts: return im
    ls = sorted(set(round(lum(px[p]), 1) for p in pts)); n = len(ramp)
    for p in pts:
        r = ls.index(round(lum(px[p]), 1)) / max(1, len(ls) - 1)
        px[p] = ramp[min(n - 1, int(r * n))] + (px[p][3],)
    return im


def opaque(px, x, y): return 0 <= x < 16 and 0 <= y < 16 and px[x, y][3] > 0


def outline2(im, ramp):
    """Jappa two-tone: darkest edge pixels facing transparency up/left go one step lighter."""
    ramp = R[ramp] if isinstance(ramp, str) else ramp
    px = im.load(); d0 = ramp[0]
    for y in range(16):
        for x in range(16):
            if px[x, y][3] and px[x, y][:3] == d0 and (not opaque(px, x, y - 1) or not opaque(px, x - 1, y)) \
                    and opaque(px, x + 1, y) and opaque(px, x, y + 1):
                px[x, y] = ramp[1] + (255,)
    return im


def overlay(base, top):
    b = base.copy(); b.alpha_composite(top); return b


grey = lambda c: hsv(c)[1] < .15
notgrey = lambda c: not grey(c)

T = {}   # name -> (image, kin image, kin label)

# ---------------- frames: vanilla item_frame, border ramp + block-kin inner panel
IF = I('item_frame'); IFP = IF.load()
WOOD = {(0xe7, 0xd4, 0x9b), (0xd5, 0xc1, 0x84), (0xb4, 0xa0, 0x62), (0x93, 0x7d, 0x42),
        (0x9d, 0x8a, 0x51), (0x77, 0x64, 0x32), (0xca, 0xb5, 0x77)}
border = lambda c: c[:3] in WOOD
inner = [(x, y) for y in range(16) for x in range(16) if IFP[x, y][3] and not border(IFP[x, y])]


def frame(bramp, fill, sel_over=None, over=None, thick=False, recess=True):
    im = remap(IF, bramp, border)
    px = im.load(); fp = fill.load()
    for (x, y) in inner: px[x, y] = fp[x, y][:3] + (255,)
    if over is not None:
        op = over.load()
        for (x, y) in inner:
            if op[x, y][3] > 128: px[x, y] = op[x, y][:3] + (255,)
    rb = R[bramp] if isinstance(bramp, str) else bramp
    ins = set(inner)
    if thick:
        for (x, y) in list(inner):
            if any((x + dx, y + dy) not in ins and opaque(px, x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                px[x, y] = rb[2] + (255,)
        ins = {p for p in inner if px[p][:3] != rb[2]}
    if recess:
        for (x, y) in ins:
            c = px[x, y]
            if (x, y - 1) not in ins or (x - 1, y) not in ins:      # shadow under top/left lip
                px[x, y] = tuple(int(v * .68) for v in c[:3]) + (255,)
            elif (x, y + 1) not in ins or (x + 1, y) not in ins:    # light on bottom/right inner edge
                px[x, y] = tuple(min(255, int(v * 1.14 + 8)) for v in c[:3]) + (255,)
    return im


hc = B('honeycomb_block')


def comb(ramp):
    r = R[ramp]; im = Image.new('RGBA', (16, 16)); px = im.load()
    for y in range(16):
        for x in range(16):
            row = y // 3; xx = (x + 2 * (row % 2)) % 4
            if y % 3 == 2 or xx == 3: c = r[1]
            elif y % 3 == 0 and xx == 0: c = r[4]
            elif y % 3 == 0: c = r[3]
            else: c = r[2] if xx == 0 else r[3]
            px[x, y] = c + (255,)
    return im

T['frame'] = (frame('OAK', comb('PALEWAX')), IF, 'item_frame + honeycomb')
T['honeyed_frame'] = (frame('HWOOD', hc), IF, 'item_frame + honeycomb_block')
T['waxed_frame'] = (frame('WAX', comb('HONEY')), IF, 'item_frame (wax) + honeycomb')
T['thick_frame'] = (frame('DARK', comb('PALEWAX'), thick=True), IF, 'item_frame (dark oak)')
T['cold_frame'] = (frame('OAK', B('packed_ice')), IF, 'item_frame + packed_ice')
T['wet_frame'] = (frame('OAK', remap(B('water_still'), 'BLUE', lo=1)), IF, 'item_frame + water')
T['dry_frame'] = (frame('OAK', B('sand')), IF, 'item_frame + sand')
T['hot_frame'] = (frame('DARK', B('magma')), IF, 'item_frame + magma')
T['deadly_frame'] = (frame('WITHER', B('soul_sand')), IF, 'item_frame + soul_sand')
T['restrictive_frame'] = (frame('OAK', remap(B('soul_sand'), 'WITHER', lo=0, hi=3), over=B('iron_bars')), IF, 'item_frame + iron_bars')
T['soothing_frame'] = (frame('OAK', remap(B('honey_block_top'), 'SOFTHONEY', lo=1)), IF, 'item_frame + honey_block')
T['twisting_frame'] = (frame('DARK', remap(B('warped_planks'), 'DTEAL'), over=B('twisting_vines_plant')), IF, 'item_frame + twisting_vines')

# ---------------- upgrades: netherite smithing template, plate + arrow mapped apart
TP = I('netherite_upgrade_smithing_template')
arrow = lambda c: 150 < hsv(c)[0] < 220 and hsv(c)[1] > .3
plate = lambda c: not arrow(c)


def upgrade(pr, ar):
    im = remap(remap(TP, pr, plate, hi=-1 if pr in ('GOLD', 'SILK', 'ENDS', 'PALEWAX') else None), ar, arrow, lo=1)
    return outline2(im, pr)


for n, pr, ar in (('basic', 'OAK', 'GREEN'), ('endenic', 'ENDS', 'PURPUR'), ('honeyed', 'HWOOD', 'RED'),
                  ('royal', 'GOLD', 'RED'), ('silky', 'SILK', 'TEAL'), ('twisted', 'CRIMSON', 'ORANGE'),
                  ('waxed', 'PALEWAX', 'HONEY'), ('withered', 'WITHER', 'BONE')):
    T[n + '_upgrade'] = (upgrade(pr, ar), TP, 'netherite smithing template')


# ---------------- food and drops
def glaze(im, seed, rows=2, drips=3):
    random.seed(seed); px = im.load(); hon = R['HONEY']
    cols = [x for x in range(16) if any(px[x, y][3] for y in range(16))]
    for x in cols:
        ys = [y for y in range(16) if px[x, y][3]]
        top = ys[0]
        for k in range(1, rows + 1):
            y = top + k
            if y in ys and opaque(px, x, y + 1): px[x, y] = (hon[6] if k == 1 else hon[4]) + (255,)
    for x in random.sample(cols[2:-2], min(drips, max(0, len(cols) - 4))):
        ys = [y for y in range(16) if px[x, y][3]]; y = ys[0] + rows + 1
        if opaque(px, x, y + 1): px[x, y] = R['HONEY'][3] + (255,)
    return im


T['honey_bread'] = (glaze(I('bread'), 1), I('bread'), 'bread')
T['honey_porkchop'] = (glaze(I('cooked_porkchop'), 2, rows=1), I('cooked_porkchop'), 'cooked_porkchop')
soup = lambda c: hsv(c)[1] > .35 and (hsv(c)[0] < 20 or hsv(c)[0] > 300)
amb = remap(I('beetroot_soup'), 'GOLD', soup, lo=2)
T['ambrosia'] = (amb, I('beetroot_soup'), 'beetroot_soup')
T['ambrosia_alt'] = (outline2(remap(I('heart_of_the_sea'), 'GOLD'), 'GOLD'), I('heart_of_the_sea'), 'heart_of_the_sea')
T['royal_jelly'] = (outline2(remap(I('magma_cream'), [hx(c) for c in '5a3a20 9a7040 d8b468 f2e09c fff6d0'.split()]), [hx(c) for c in '5a3a20 9a7040'.split()]), I('magma_cream'), 'magma_cream')
T['honey_droplet'] = (remap(I('ghast_tear'), 'HONEY', lo=1), I('ghast_tear'), 'ghast_tear')
T['exp_drop'] = (remap(I('ghast_tear'), 'GREEN', lo=1), I('ghast_tear'), 'ghast_tear')
T['propolis'] = (outline2(remap(I('slime_ball'), 'AMBER'), 'AMBER'), I('slime_ball'), 'slime_ball')
T['beeswax'] = (outline2(remap(I('clay_ball'), 'WAX', lo=1), R['WAX'][1:]), I('clay_ball'), 'clay_ball')
T['pollen'] = (remap(I('glowstone_dust'), 'HONEY', lo=2), I('glowstone_dust'), 'glowstone_dust')

# ---------------- materials
T['pearl_shard'] = (remap(I('echo_shard'), 'TEAL'), I('echo_shard'), 'echo_shard')
T['silk_wisp'] = (remap(I('string'), 'SILK', lo=1), I('string'), 'string')
pap = remap(I('paper'), 'CREAM', lo=1); pp = pap.load()
for y in range(16):
    for x in range(16):
        if pp[x, y][3] and pp[x, y][:3] not in (R['CREAM'][0], R['CREAM'][1]) and (x % 3 == 0 or y % 3 == 0):
            pp[x, y] = R['CREAM'][2] + (255,)
T['woven_mesh'] = (pap, I('paper'), 'paper')
T['honeyed_stick'] = (remap(I('stick'), 'HWOOD', lo=1), I('stick'), 'stick')
ws = remap(I('stick'), 'OAK'); wp = ws.load()
for y in range(16):
    for x in range(16):
        if wp[x, y][3] and (x + y) % 3 == 0 and opaque(wp, x + 1, y) and opaque(wp, x - 1, y):
            wp[x, y] = R['PALEWAX'][3] + (255,)
T['waxed_stick'] = (ws, I('stick'), 'stick')

# ---------------- signs, door
chain = lambda c: grey(c)
T['honeyed_sign'] = (remap(I('oak_sign'), 'HWOOD'), I('oak_sign'), 'oak_sign')
T['honeyed_hanging_sign'] = (remap(I('oak_hanging_sign'), 'HWOOD', notgrey), I('oak_hanging_sign'), 'oak_hanging_sign')
T['honeyed_door'] = (remap(I('oak_door'), 'HWOOD', notgrey), I('oak_door'), 'oak_door')

# ---------------- armour icons
for p in ('helmet', 'chestplate', 'leggings', 'boots'):
    k = overlay(I('leather_' + p), I('leather_' + p + '_overlay')); im = outline2(remap(k, 'CREAM'), 'CREAM')
    if p == 'helmet':   # mesh veil on the lower half
        px = im.load()
        ys = [y for y in range(16) if any(px[x, y][3] for x in range(16))]
        for y in range(ys[0] + (len(ys) // 2), ys[-1]):
            for x in range(16):
                if px[x, y][3] and px[x, y][:3] != R['CREAM'][0] and (x + y) % 2 == 0:
                    px[x, y] = R['STEEL'][2] + (255,)
    T['apiarist_' + p] = (im, k, 'leather_' + p)

# ---------------- panels, guide
T['gyrofuge_panel'] = (outline2(remap(I('iron_ingot'), 'STEEL'), 'STEEL'), I('iron_ingot'), 'iron_ingot')
T['mellarium_panel'] = (outline2(remap(I('iron_ingot'), 'WAX'), 'WAX'), I('iron_ingot'), 'iron_ingot')
bk = I('book'); cover = lambda c: hsv(c)[1] > .25
T['patchouli/apiarist_guide'] = (remap(bk, 'HWOOD', cover), bk, 'book')

# ---------------- devices: keep CB silhouette, reshade with vanilla-style ramps
def reshade(n, groups):
    im = O(n)
    for sel, ramp, lo in groups: im = remap(im, ramp, sel, lo=lo)
    return im


T['analyzer'] = (reshade('analyzer', [(grey, R['STEEL'][:5], 0)]), I('iron_ingot'), 'iron ramp')
T['meter'] = (reshade('meter', [(grey, 'STEEL', 0)]), I('compass_00'), 'iron ramp')
brown = lambda c: hsv(c)[0] < 50 and hsv(c)[1] > .3 and hsv(c)[2] < .6
T['scoop'] = (reshade('scoop', [(brown, 'OAK', 0), (lambda c: not brown(c), R['SILK'][:4], 1)]), I('stick'), 'stick + string')
T['bee_staff'] = (outline2(reshade('bee_staff', [(None, 'HWOOD', 0)]), 'HWOOD'), I('stick'), 'stick ramp')


def crown(n, ramp, gem=None):
    im = O(n); px = im.load(); r = R[ramp]
    pts = [(x, y) for y in range(16) for x in range(16) if px[x, y][3]]
    y0 = min(y for _, y in pts); y1 = max(y for _, y in pts)
    for (x, y) in pts:
        t = (y - y0) / max(1, y1 - y0)
        c = r[4] if t < .3 else r[3] if t < .7 else r[2]
        if x == min(xx for xx, yy in pts if yy == y): c = r[min(len(r) - 1, r.index(c) + 1)]
        px[x, y] = c + (255,)
    if gem:
        mid = [(x, y) for (x, y) in pts if y == y0 + 1]
        if mid: px[mid[len(mid) // 2]] = hx(gem) + (255,)
    return im


T['princess_crown'] = (crown('princess_crown', 'SILK', 'd84a6a'), O('princess_crown'), 'original (overlay)')
T['queen_crown'] = (crown('queen_crown', 'GOLD', 'c8202a'), O('queen_crown'), 'original (overlay)')
fo = O('flower_overlay'); fp = fo.load()
for y in range(16):
    for x in range(16):
        c = fp[x, y]
        if not c[3]: continue
        if c[:3] == (0, 0, 0): fp[x, y] = hx('2a1a20') + (255,)
        elif grey(c): fp[x, y] = (R['SILK'][3] if lum(c) > 200 else R['SILK'][1]) + (255,)
        else: fp[x, y] = (R['HONEY'][5] if lum(c) > 140 else R['HONEY'][4]) + (255,)
T['flower_overlay'] = (fo, O('flower_overlay'), 'original (overlay)')

for n, (im, kin, lab) in T.items():
    p = OUT / (n + '.png'); p.parent.mkdir(parents=True, exist_ok=True); im.save(p)
print(len(T), 'written')

import pickle
pickle.dump({n: lab for n, (_, _, lab) in T.items()}, open(S / 'kinlabels.pkl', 'wb'))
for n, (_, kin, _) in T.items():
    kp = S / 'kin_out' / (n.replace('/', '_') + '.png'); kp.parent.mkdir(exist_ok=True); kin.save(kp)
