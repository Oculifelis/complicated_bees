"""Complicated Bees Unofficial icon, round 4 pick A (Good, 2026-11-13): one big bee, gene-coloured pollen specks round
it, in the Complicated Trees / Genetic Industry badge. Finished at the sketch's 40 px with defect fixes only:
the bee's dark bands were lit up to a muddy tan and now stay dark brown-black.
The 2026-11-11 comb-cell icon script is kept in options/old_icon_comb_48/.

    python branding/make_icon.py   -> branding/icon_1x.png (40 px), icon_240/520/600/1200, src/main/resources/icon.png
"""
import importlib.util
import os
import sys

sys.path.insert(0, '../_toolkit/logokit')
HERE = os.path.dirname(os.path.abspath(__file__))
_spec = importlib.util.spec_from_file_location('v3', os.path.join(HERE, 'cbu_logo_v3.py'))
v3 = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(v3)
from logokit import N, bee, ramp, light_of, pick, put  # noqa: E402
from PIL import Image  # noqa: E402


def cbee(L, cx, cy, s=1.0, facing=1):
    """v3's bee, with the dark bands capped low on their ramp so they read as black stripes, not tan."""
    Y, K = ramp((252, 196, 36)), ramp((46, 30, 24))
    bee(L, cx, cy, s, facing)
    for y in range(N):
        for x in range(N):
            dx, dy = (x + 0.5 - cx) / (7.0 * s) * facing, (y + 0.5 - cy) / (5.2 * s)
            if dx * dx + dy * dy <= 1:
                band = int((dx + 1) * 3.0) % 2 == 1
                lv = 1.0 + (light_of(dx * facing, dy) + 0.2) * 3.8
                put(L, x, y, pick(K, min(lv, 2.3)) if band else pick(Y, lv))


v3.cbee = cbee

if __name__ == '__main__':
    im = v3.a_gene_bee()
    im.save(os.path.join(HERE, 'icon_1x.png'))
    for k in (6, 13, 15, 30):
        im.resize((N * k, N * k), Image.NEAREST).save(os.path.join(HERE, 'icon_%dx%d.png' % (N * k, N * k)))
    im.resize((N * 6, N * 6), Image.NEAREST).save(os.path.join(HERE, '..', 'src', 'main', 'resources', 'icon.png'))
