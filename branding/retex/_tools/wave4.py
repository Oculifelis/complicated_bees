"""Wave 4: honeyed signs and the apiarist suit. Signs are vanilla oak signs on the honeyed plank ramp.
The suit keeps its CB layout (hat brim, veil) on a cream cloth ramp, with grain from vanilla leather at the same UV."""
import bisect, colorsys, shutil
from pathlib import Path
from PIL import Image
S = Path(__file__).parent
OG = Path('../ComplicatedBees-fork/src/main/resources/assets/complicated_bees/textures')
OUT = Path('../ComplicatedBees-fork/branding/retex/armor_signs')
def hx(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
def sat(c): return colorsys.rgb_to_hsv(*[x / 255 for x in c[:3]])[1]
HPLANK = [hx(c) for c in '5a3220 7a4424 a05825 c76b1a d78f26 eba830 f2b33f f8cf5c'.split()]
POST = [hx(c) for c in '2a160c 3a2012 4c2c18 5e3a1e 704826'.split()]
CREAM = [hx(c) for c in '5e5440 7a6e52 978a68 b2a67e c6bb92 d6cca4 e4dbb6 efe8c8 f8f4e0'.split()]
VEIL = [hx(c) for c in '16161e 1e1e28 2a2c36 3a3c48 4a4c58'.split()]

def rank(img, ramp, sel):
    im = img.copy(); px = im.load(); W, H = im.size
    pts = [(x, y) for y in range(H) for x in range(W) if px[x, y][3] and sel(x, y, px[x, y])]
    ls = sorted(set(round(lum(px[p]), 1) for p in pts)); n = len(ramp)
    for p in pts:
        r = ls.index(round(lum(px[p]), 1)) / max(1, len(ls) - 1)
        px[p] = ramp[min(n - 1, int(r * n))] + (px[p][3],)
    return im

def V(n): return Image.open(S / 've' / n).convert('RGBA')
def O(n): return Image.open(OG / n).convert('RGBA')
OUT.mkdir(parents=True, exist_ok=True); (OUT / 'hanging').mkdir(exist_ok=True)
T = {}
oak = V('entity_signs_oak.png')
s = rank(oak, HPLANK, lambda x, y, c: y < 16)
s = rank(s, POST, lambda x, y, c: y >= 16)
T['signs/honeyed'] = (s, oak)
hoak = V('entity_signs_hanging_oak.png')
T['signs/hanging/honeyed'] = (rank(hoak, HPLANK, lambda x, y, c: sat(c) > .2 and 15 <= colorsys.rgb_to_hsv(*[v / 255 for v in c[:3]])[0] * 360 <= 65), hoak)

def suit(name, kinname):
    o = O(name); op = o.load(); im = o.copy(); px = im.load(); W, H = o.size
    k = V(kinname); kp = k.load()
    kl = sorted(lum(kp[x, y]) for y in range(H) for x in range(W) if kp[x, y][3])
    near = lambda r, l: min(range(len(r)), key=lambda i: abs(lum(r[i]) - l))
    for y in range(H):
        for x in range(W):
            c = op[x, y]
            if not c[3]: continue
            r = VEIL if lum(c) < 90 else CREAM
            i = near(r, lum(c) - (0 if r is VEIL else 6))
            if kp[x, y][3] and kl:
                kv = lum(kp[x, y]); q = (bisect.bisect_left(kl, kv) + bisect.bisect_right(kl, kv)) / 2 / len(kl)
                i += -1 if q < .2 else 1 if q > .82 else 0
            px[x, y] = r[max(0, min(len(r) - 1, i))] + (c[3],)
    return im, k

T['armor/apiarist_layer_1'] = suit('models/armor/apiarist_layer_1.png', 'models_armor_leather_layer_1.png')
T['armor/apiarist_layer_2'] = suit('models/armor/apiarist_layer_2.png', 'models_armor_leather_layer_2.png')
for n, (im, _) in T.items():
    p = OUT / (n + '.png'); p.parent.mkdir(parents=True, exist_ok=True); im.save(p)
(OUT / 'equipment').mkdir(exist_ok=True)
shutil.copy(OUT / 'armor/apiarist_layer_1.png', OUT / 'equipment/humanoid_apiarist.png')
shutil.copy(OUT / 'armor/apiarist_layer_2.png', OUT / 'equipment/humanoid_leggings_apiarist.png')

# comparison sheet: old | kin | new at 5x
from PIL import ImageDraw, ImageFont
olds = {'signs/honeyed': 'entity/signs/honeyed.png', 'signs/hanging/honeyed': 'entity/signs/hanging/honeyed.png',
        'armor/apiarist_layer_1': 'models/armor/apiarist_layer_1.png', 'armor/apiarist_layer_2': 'models/armor/apiarist_layer_2.png'}
Z = 4; F = ImageFont.truetype('arial.ttf', 14)
for grp, keys in (('signs', ['signs/honeyed', 'signs/hanging/honeyed']), ('suit', ['armor/apiarist_layer_1', 'armor/apiarist_layer_2'])):
    sh = Image.new('RGBA', (3 * (64 * Z + 16) + 16, len(keys) * (32 * Z + 30) + 30), (110, 130, 150, 255)); d = ImageDraw.Draw(sh)
    d.text((16, 6), 'old  |  vanilla kin  |  new', font=F, fill=(200, 200, 200))
    for i, n in enumerate(keys):
        y = 30 + i * (32 * Z + 30); d.text((16, y), n, font=F, fill=(255, 220, 150))
        for j, t in enumerate((O(olds[n]), T[n][1], T[n][0])):
            sh.alpha_composite(t.resize((64 * Z, 32 * Z), Image.NEAREST), (16 + j * (64 * Z + 16), y + 20))
    (S / 'round_4').mkdir(exist_ok=True); sh.save(S / 'round_4' / (grp + '.png'))
print('ok', len(T))
