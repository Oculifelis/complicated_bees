"""Rough icon directions for Complicated Bees Unofficial (pick one, then it gets polished). 40x40, logokit style."""
import math, os, sys
sys.path.insert(0, '../_toolkit/logokit')
from logokit import *
from PIL import Image

OUT = os.path.dirname(os.path.abspath(__file__))
TEX = '../ComplicatedBees-fork/src/main/resources/assets/complicated_bees/textures/item/'

def tint(im, c):
    im = im.convert('RGBA'); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * c[0] // 255, g * c[1] // 255, b * c[2] // 255, a)
    return im

def port_bee(col, flip=False):
    im = Image.open(TEX + 'bee_base.png').convert('RGBA')
    ol = tint(Image.open(TEX + 'bee_outline.png'), col)
    im.alpha_composite(ol)
    return im.transpose(Image.FLIP_LEFT_RIGHT) if flip else im

def stamp(L, im, ox, oy):
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3] > 0:
                put(L, ox + x, oy + y, p[:3], p[3])

def hexagon(L, cx, cy, r, pal):
    poly = [(cx + r * math.cos(math.radians(60 * i + 30)), cy + r * math.sin(math.radians(60 * i + 30))) for i in range(6)]
    polygon(L, poly, pal, lv=3.2, grad=0.12)
    inner = [(cx + (r - 3) * math.cos(math.radians(60 * i + 30)), cy + (r - 3) * math.sin(math.radians(60 * i + 30))) for i in range(6)]
    polygon(L, inner, ramp((200, 120, 20)), lv=2.2, grad=0.1)

def a_comb_cell():
    """A: one big honeycomb cell with the port's own bee sitting on it. No square frame."""
    img = backdrop(glow=(240, 170, 40), dark=(32, 18, 10))
    L = layer(); hexagon(L, 20, 21, 16, ramp((236, 176, 50))); finish(img, L)
    B = layer(); stamp(B, port_bee((236, 182, 40)).resize((24, 24), Image.NEAREST), 8, 9); finish(img, B, darken=False)
    return img

def b_pair():
    """B: princess and drone facing each other, a spark of new genes between them (breeding)."""
    img = backdrop(glow=(250, 190, 70), dark=(30, 16, 12))
    hexgrid(img, (110, 64, 20), 4.0, 0.35)
    L = layer()
    stamp(L, port_bee((200, 60, 200), flip=False).resize((20, 20), Image.NEAREST), -1, 12)
    stamp(L, port_bee((60, 170, 230), flip=True).resize((20, 20), Image.NEAREST), 21, 12)
    finish(img, L, darken=False)
    S = layer()
    for (x, y) in ((20, 12), (19, 13), (20, 13), (21, 13), (20, 14), (18, 13), (22, 13), (20, 11), (20, 15)):
        put(S, x, y, (255, 246, 200))
    finish(img, S, shadow=False, darken=False)
    return img

def c_species_fan():
    """C: three species in a fan, colour-coded the way the game tints them (variety, 59 species)."""
    img = backdrop(glow=(230, 160, 50), dark=(28, 16, 12))
    L = layer()
    stamp(L, port_bee((70, 200, 90)).resize((18, 18), Image.NEAREST), 1, 3)
    stamp(L, port_bee((70, 140, 240)).resize((18, 18), Image.NEAREST), 21, 3)
    finish(img, L, darken=False)
    M = layer(); stamp(M, port_bee((236, 182, 40)).resize((26, 26), Image.NEAREST), 7, 13); finish(img, M, darken=False)
    return img

def d_helix():
    """D: a honey double helix (genetics) with one painted bee crossing it."""
    img = backdrop(glow=(240, 175, 50), dark=(30, 16, 12))
    L = layer()
    H1, H2 = ramp((244, 190, 50)), ramp((200, 110, 30))
    for y in range(4, 37):
        t = (y - 4) / 32 * math.pi * 2.0
        x1, x2 = 13 + 7 * math.sin(t), 13 - 7 * math.sin(t)
        if y % 3 == 0 and abs(x1 - x2) > 3:
            line(L, min(x1, x2) + 1, y, max(x1, x2) - 1, y, pick(H2, 1.5), 1.0)
        front = math.cos(t) > 0
        disc(L, x2 if front else x1, y, 0.9, pick(H2, 2.0))
        disc(L, x1 if front else x2, y, 1.1, pick(H1, 3.5 + math.cos(t)))
    finish(img, L)
    B = layer(); bee(B, 27, 23, 0.75); finish(img, B, darken=False)
    return img

if __name__ == '__main__':
    for n, fn in (('a_comb_cell', a_comb_cell), ('b_pair', b_pair), ('c_species_fan', c_species_fan), ('d_helix', d_helix)):
        save(fn(), os.path.join(OUT, n))
