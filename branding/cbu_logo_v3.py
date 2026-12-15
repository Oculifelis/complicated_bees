"""Complicated Bees Unofficial logo, round 3 directions: same family look as Complicated Trees (40x40 badge, dark
dithered sky, coloured outline, gene-coloured dots) and Genetic Industry (helix with gene rungs).

    python branding/cbu_logo_v3.py     # writes branding/icon_v3/<option>_40.png and _520.png
"""
import importlib.util
import math
import os
import sys

sys.path.insert(0, '../_toolkit/logokit')
from logokit import *  # noqa: E402,F403

_spec = importlib.util.spec_from_file_location('ct', '../ComplicatedTrees/branding/complicated_trees_logo.py')
ct = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(ct)

GENES = [(240, 90, 80), (250, 200, 60), (120, 170, 255), (240, 120, 220)]
HONEY = ['#1c1208', '#261a0a', '#32230d', '#3f2d10']


def honey_badge():
    from bannerkit import Canvas, sky, HEX
    cv = Canvas(N, N)
    sky(cv, [HEX(c) for c in HONEY], 0.8, 0.0)
    return cv.im


def frame(img):
    ct.badge_frame(img)
    for y in range(N):
        for x in range(N):
            if x in (0, N - 1) or y in (0, N - 1):
                img.putpixel((x, y), (22, 14, 6, 255))
    from bannerkit import round_corners
    round_corners(img, 5)
    return img


def cbee(L, cx, cy, s=1.0, facing=1):
    """logokit's bee with richer honey yellow, near-black bands and three stripes."""
    Y, K = ramp((252, 196, 36)), ramp((46, 30, 24))
    bee(L, cx, cy, s, facing)
    for y in range(N):
        for x in range(N):
            dx, dy = (x + 0.5 - cx) / (7.0 * s) * facing, (y + 0.5 - cy) / (5.2 * s)
            if dx * dx + dy * dy <= 1:
                band = int((dx + 1) * 3.0) % 2 == 1
                lv = 1.0 + (light_of(dx * facing, dy) + 0.2) * 3.8
                put(L, x, y, pick(K if band else Y, lv))


def gene_dot(L, x, y, c):
    put(L, x, y, c)
    put(L, x + 1, y, mix(c, (255, 255, 255), 0.4))


def helix(L, x0, y0, y1, amp, strands, k=0.5, w=1):
    """Vertical double helix from y0 to y1 round x0; strands = two palettes; gene-coloured rungs every 3 rows."""
    for y in range(y0, y1):
        for i, pal in enumerate(strands):
            a = y * k + i * math.pi
            x = x0 + amp * math.sin(a)
            front = math.cos(a) > 0
            for dx in range(-w, w + 1):
                put(L, round(x + dx), y, pick(pal, (3.4 if front else 1.6) - abs(dx) * 0.9))
        if y % 3 == 0:
            a = y * k
            xa, xb = x0 + amp * math.sin(a), x0 + amp * math.sin(a + math.pi)
            if abs(xa - xb) > 3:
                lo, hi = sorted((round(xa), round(xb)))
                g = (y // 3) % 4
                for x in range(lo + w + 1, hi - w):
                    if get(L, x, y)[3] == 0:
                        put(L, x, y, GENES[g] if x < (lo + hi) / 2 else GENES[(g + 2) % 4])


def finish_badge(img, L):
    finish(img, L, outline_alpha=0.0)
    img = ct.jappa(img, L)
    return frame(img)


def a_gene_bee():
    """A: one big bee, the Trees layout: subject centred, gene-coloured pollen specks round it."""
    img, L = honey_badge(), layer()
    cbee(L, 18.5, 22, s=1.45)
    for x, y, c in ((7, 31, GENES[0]), (30, 33, GENES[2]), (8, 12, GENES[3]), (31, 9, GENES[1])):
        gene_dot(L, x, y, c)
    return finish_badge(img, L)


def b_helix_bee():
    """B: the Genetic Industry helix in honey colours, a small bee flying past it."""
    img, L = honey_badge(), layer()
    helix(L, 12, 4, 37, 5.0, (ramp((236, 182, 40)), ramp((150, 96, 40))), k=0.42)
    cbee(L, 27, 21, s=0.9, facing=-1)
    return finish_badge(img, L)


def c_flower_bee():
    """C: the Trees trunk idea: a flower whose stem is a twisted helix, a bee coming in to it."""
    img, L = honey_badge(), layer()
    STEM = ramp((80, 150, 60))
    for y in range(17, 37):
        for i in (0, 1):
            a = y * 0.6 + i * math.pi
            put(L, round(13 + 1.8 * math.sin(a)), y, pick(STEM, 3.2 if math.cos(a) > 0 else 1.7))
        if y % 3 == 0:
            put(L, 13, y, GENES[(y // 3) % 4])
    for k in range(6):
        a = k * math.pi / 3 + 0.3
        sphere(L, 13 + 4.2 * math.cos(a), 12 + 4.2 * math.sin(a), 2.8, ramp(GENES[(k + 3) % 4] if k % 2 else (236, 236, 240)))
    sphere(L, 13, 12, 2.6, ramp((250, 190, 40)))
    cbee(L, 27, 22, s=1.0, facing=-1)
    return finish_badge(img, L)


OPTIONS = {'a_gene_bee': a_gene_bee, 'b_helix_bee': b_helix_bee, 'c_flower_bee': c_flower_bee}

if __name__ == '__main__':
    out = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'icon_v3')
    os.makedirs(out, exist_ok=True)
    for name, fn in OPTIONS.items():
        save(fn(), os.path.join(out, name))
