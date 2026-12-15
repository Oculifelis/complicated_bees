"""Complicated Bees Unofficial's CurseForge banner and icon: pixel art on a 256x80 grid with
_toolkit/logokit/bannerkit.py, the release-kit way (_toolkit/releasekit/STYLE.md).

One of the bee family's set (Apiflux, Manacomb, Career Bees, Genetic Industry, Complicated Trees): the same honey title,
ink and layout, each on its own sky. Here it is the inside of a hive at dusk: dark comb-brown at the top warming to
honeyed planks at the horizon, the icon's honeycomb faint across the sky, drifting pollen, a honey glow behind the
letters. No bees, no props, no ground. Every colour comes from the mod's own textures (honey droplet, honeyed planks,
beeswax) or the approved badge. The icon is the approved mod-list badge (src/main/resources/icon.png), whole-number
scaled. Run from the repo root:
    python branding/make_banner.py   -> branding/banner_*.png, branding/icon_504x504.png
"""
import math
import os
import sys

sys.path.insert(0, "../_toolkit/logokit")
from bannerkit import *  # noqa: E402,F403
from pixeltitle import pixel_mask, drips, cap_height  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "branding")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "complicated_bees", "textures")
LOGO = os.path.join(ROOT, "src", "main", "resources", "icon.png")
T = lambda p: os.path.join(TEX, p)
W, H = 256, 80

HONEY = palette(T("item/honey_droplet.png"), 6)          # a74a00 .. f9de72
PLANK = palette(T("block/honeyed_planks.png"), 6)        # 6b4124 .. f6c445
WAX = palette(T("item/beeswax.png"), 6)                  # b17f13 .. ffeeb2

# Comb-brown dusk (the badge's dark rim and the planks' grain), warming into honeyed planks low down.
SKY = [HEX("#170905"), HEX("#241008"), HEX("#33170b"), HEX("#47210e"), HEX("#5e2e12"), PLANK[0], HONEY[0]]
FILL = HONEY[::-1]                       # the family's honey title, lightest first
INK = HEX("#2a1406")                     # the family's ink
# The family's connected B (Manacomb): the kit's B reads as an 8 at banner size.
GLYPHS["B"] = ["####.", "#..##", "#..##", "####.", "#..##", "#..##", "####."]


def comb(cv, s=11, y0=0, y1=H, fade=0.9):
    """The badge's honeycomb across the sky: hexagon walls lift the sky one step, thinning towards the horizon."""
    pts = [(i * s + (s / 2 if j % 2 else 0), j * s * 0.866 + 3) for j in range(-1, H // 9 + 3) for i in range(-1, W // s + 2)]
    for y in range(y0, y1):
        near = [p for p in pts if abs(p[1] - y) < s * 1.2]
        for x in range(W):
            d = sorted(math.hypot(x - px, y - py) for px, py in near if abs(px - x) < s * 1.2)
            t = (y - y0) / (y1 - y0)
            if len(d) > 1 and d[1] - d[0] < 1.0 and (t < 0.42 or (t < 0.6 and (x + y) % 2 == 0)):
                cur = cv.get(x, y)
                if cur in SKY:
                    cv.put(x, y, SKY[min(len(SKY) - 1, SKY.index(cur) + 1)])


def scene():
    """Complicated over Bees in the family's pixel title (Pixelify Sans Bold, OFL, on its own pixel grid at x3) with
    honey running off the letters; Unofficial small beneath at x1."""
    cv = Canvas(W, H)
    cy = 36
    sky(cv, SKY, top=0.0, bottom=0.9, glow_at=(W // 2, cy, 120))
    comb(cv)
    stars(cv, 26, 11, (WAX[5], HONEY[5], HONEY[3]), SKY[:4], ymax=H // 2)
    motes(cv, 90, 7, (4, 2, W - 5, H - 3), (HONEY[5], HONEY[4], WAX[2]), SKY[:5])
    halo(cv, W // 2, cy, 118, SKY, strength=0.3, squash=2.6)
    shadow = SKY[0]
    m1, w1, h1 = pixel_mask("Complicated", 3)
    m2, w2, h2 = pixel_mask("Bees", 3)
    m3, w3, h3 = pixel_mask("UNOFFICIAL", 1, gap=1, space=3)
    cap = cap_height(3)
    x1, x2 = (W - w1) // 2, (W - w2) // 2
    # Honey runs off the outer letters of Complicated, beside Bees, never onto it.
    m1, _ = drips(m1, seed=2, n=3, lengths=(3, 8), spread=8, avoid=[(x2 - x1 - 6, x2 - x1 + w2 + 6)])
    y1 = (H - (cap + 6 + cap + 6 + h3)) // 2
    y2 = y1 + cap + 6                    # Bees tucks under Complicated's baseline; the p's tail is left of it
    y3 = y2 + cap + 6
    m2, _ = drips(m2, seed=3, n=1, lengths=(3, 4), spread=8)
    mask_title(cv, m1, x1, y1, FILL, INK, shadow=shadow)
    mask_title(cv, m2, x2, y2, FILL, INK, shadow=shadow)
    small = [WAX[5], HONEY[5], HONEY[4], HONEY[3]]
    mask_title(cv, m3, (W - w3) // 2, y3, small, INK, shadow=shadow, drop=(1, 1))
    return cv.im


def icon():
    """The approved mod-list badge: 240 px at x10 of its 24 px art, brought back to 24 and scaled x21."""
    big = Image.open(LOGO).convert("RGBA")
    k = big.width // 24
    small = Image.new("RGBA", (24, 24))
    for y in range(24):
        for x in range(24):
            small.putpixel((x, y), big.getpixel((x * k + k // 2, y * k + k // 2)))
    return small


if __name__ == "__main__":
    b = scene()
    ic = icon()
    save_all(b, ic, OUT)
    up(ic, 21).save(os.path.join(OUT, "icon_504x504.png"))
