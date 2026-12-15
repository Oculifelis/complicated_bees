"""Wave 5: GUI. Machine GUIs, JEI backgrounds, patchouli pictures and the microscope art stay as they are
(plain vanilla-style panels, real screenshots or diagrams). Redrawn: advancement tile, hanging sign GUI, toast."""
import colorsys, shutil
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
S = Path(__file__).parent
OG = Path('../ComplicatedBees-fork/src/main/resources/assets/complicated_bees/textures/gui')
OUT = Path('../ComplicatedBees-fork/branding/retex/gui'); (OUT / 'advancement').mkdir(parents=True, exist_ok=True); (OUT / 'hanging_signs').mkdir(exist_ok=True)
def hx(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
def hs(c): h, s, v = colorsys.rgb_to_hsv(*[x / 255 for x in c[:3]]); return h * 360, s
HPLANK = [hx(c) for c in '5a3220 7a4424 a05825 c76b1a d78f26 eba830 f2b33f f8cf5c'.split()]
WAXY = [hx(c) for c in '5e3612 8c5414 b87818 d89a22 eab42e f4c840 f9dc6a fcec9e'.split()]
def rank(img, ramp, sel=lambda c: True):
    im = img.copy(); px = im.load(); W, H = im.size
    pts = [(x, y) for y in range(H) for x in range(W) if px[x, y][3] and sel(px[x, y])]
    ls = sorted(set(round(lum(px[p]), 1) for p in pts)); n = len(ramp)
    for p in pts:
        r = ls.index(round(lum(px[p]), 1)) / max(1, len(ls) - 1)
        px[p] = ramp[min(n - 1, int(r * n))] + (px[p][3],)
    return im
new = {}
shutil.copy('../ComplicatedBees-fork/branding/retex/blocks/honeyed_planks.png', OUT / 'advancement/background.png')
new['advancement/background'] = (Image.open(OUT / 'advancement/background.png').convert('RGBA'), 'honeyed planks (wave 2)')
hk = Image.open(S / 've/gui_hanging_signs_oak.png').convert('RGBA')
new['hanging_signs/honeyed'] = (rank(hk, HPLANK, lambda c: hs(c)[1] > .2 and 15 <= hs(c)[0] <= 65), 'vanilla oak hanging sign GUI')
tk = Image.open(S / 've/gui_sprites_toast_advancement.png').convert('RGBA')
toast = Image.open(OG / 'toasts.png').convert('RGBA'); toast.paste(Image.new('RGBA', (160, 32)), (0, 0))
toast.alpha_composite(rank(tk, WAXY[:7]), (0, 0))
new['toasts'] = (toast, 'vanilla advancement toast')
for n, (im, _) in new.items():
    if n != 'advancement/background': im.save(OUT / (n + '.png'))
# sheet
F = ImageFont.truetype('arial.ttf', 14); kins = {'advancement/background': Image.open(S / 'vb/oak_planks.png').convert('RGBA').crop((0, 0, 16, 16)),
       'hanging_signs/honeyed': hk, 'toasts': tk}
rows = []
for n, (im, lab) in new.items():
    o = Image.open(OG / (n + '.png')).convert('RGBA'); k = kins[n]
    if n == 'toasts': o = o.crop((0, 0, 160, 32)); im = im.crop((0, 0, 160, 32)); z = 2
    else: z = 8
    rows.append((n + '  <- ' + lab, [t.resize((t.width * z, t.height * z), Image.NEAREST) for t in (o, k, im)]))
W = max(sum(t.width + 16 for t in ts) for _, ts in rows) + 16; H = sum(max(t.height for t in ts) + 30 for _, ts in rows) + 30
sh = Image.new('RGBA', (W, H), (110, 130, 150, 255)); d = ImageDraw.Draw(sh); d.text((16, 6), 'old  |  vanilla kin  |  new', font=F, fill=(240, 240, 240)); y = 30
for lab, ts in rows:
    d.text((16, y), lab, font=F, fill=(255, 230, 160)); x = 16
    for t in ts: sh.alpha_composite(t, (x, y + 20)); x += t.width + 16
    y += max(t.height for t in ts) + 30
(S / 'round_5').mkdir(exist_ok=True); sh.save(S / 'round_5/gui.png'); print(sh.size)
