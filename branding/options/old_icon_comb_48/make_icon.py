"""Complicated Bees Unofficial icon (direction A, picked 2026-11-11): the port's own bee sitting in one honeycomb cell.

48x48 in the logokit house style (grid raised from 40 so the 2x bee sits inside the cell like the picked sketch) (../_toolkit/logokit), the bee at a clean 2x of its 16 px item art
(bee_base + bee_outline, pixels kept). The cell: a bevelled wax rim lit from the top left, a recessed honey well a step
darker and redder than the bee so it reads, grain from the port's comb_inner texture. Output is staged in icon_new/
until the finished icon is marked Good: 48 px, then 240, 528, 576 and 1200 px (whole multiples).

    python branding/make_icon.py
"""
import math, os, sys
sys.path.insert(0, '../_toolkit/logokit')
import logokit
logokit.N = 48
from logokit import *  # noqa: F403
N = 48
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'complicated_bees', 'textures', 'item')
CX, CY, R = 24.0, 24.0, 23.4

WAX = ramp((238, 178, 60))
HONEY = ramp((196, 104, 26))


def hexdist(x, y):
    dx, dy = x - CX, y - CY
    best, nrm = 0.0, (0.0, 0.0)
    for i in range(6):
        a = math.radians(60 * i)
        nx, ny = math.cos(a), math.sin(a)
        d = (dx * nx + dy * ny) / (R * math.cos(math.radians(30)))
        if d > best:
            best, nrm = d, (nx, ny)
    return best, nrm


def grain():
    g = Image.open(os.path.join(TEX, 'comb_inner.png')).convert('L')
    vals = [v for v in g.get_flattened_data() if v > 0] if hasattr(g, 'get_flattened_data') else [v for v in g.getdata() if v > 0]
    m = sum(vals) / len(vals)
    return lambda x, y: max(-1.0, min(1.0, (g.getpixel((x % 16, y % 16)) - m) / 30.0))


def tint(im, c):
    im = im.convert('RGBA')
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * c[0] // 255, g * c[1] // 255, b * c[2] // 255, a)
    return im


def icon():
    gr = grain()
    img = backdrop(glow=(214, 140, 40), dark=(66, 38, 16), centre=(24.0, 24.0), strength=0.8)
    cell = layer()
    for y in range(N):
        for x in range(N):
            d, (nx, ny) = hexdist(x + 0.5, y + 0.5)
            if d > 1.0:
                continue
            lit = -(nx + ny) / math.sqrt(2)                # +1 on faces turned to the top-left light
            g = gr(x, y)
            if d > 0.78:                                   # wax rim, bevelled
                lv = 3.3 + lit * 1.1 + g * 0.3
                if d < 0.83:                               # inner edge of the rim catches less light
                    lv -= 0.6
                put(cell, x, y, pick(WAX, lv))
            else:                                          # honey well, recessed: shade under the top-left lip
                t = ((x - CX) + (y - CY)) / (2 * R)        # -0.5 top-left .. +0.5 bottom-right
                lv = 2.2 + t * 2.0 + g * 0.3
                if d > 0.70 and -(nx + ny) > 0:            # band just under the lit lip
                    lv -= 1.0
                put(cell, x, y, pick(HONEY, lv))
    for gx, gy in ((33, 39), (34, 38)):          # one glint on the honey, lower right
        put(cell, gx, gy, HONEY[5])
    finish(img, cell, outline=(24, 12, 8))

    bee = Image.open(os.path.join(TEX, 'bee_base.png')).convert('RGBA')
    bee.alpha_composite(tint(Image.open(os.path.join(TEX, 'bee_outline.png')), (236, 182, 40)))
    bee = bee.resize((32, 32), Image.NEAREST)
    B = layer()
    for y in range(32):
        for x in range(32):
            p = bee.getpixel((x, y))
            if p[3]:
                put(B, x + 8, y + 7, p[:3], p[3])
    finish(img, B, outline=(24, 12, 8), darken=False)
    return img


if __name__ == '__main__':
    out = os.path.join(HERE, 'icon_new')
    os.makedirs(out, exist_ok=True)
    im = icon()
    im.save(os.path.join(out, 'icon_48x48.png'))
    for s in (240, 528, 576, 1200):
        im.resize((s, s), Image.NEAREST).save(os.path.join(out, 'icon_%dx%d.png' % (s, s)))
