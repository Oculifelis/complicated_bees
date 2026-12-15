import pickle, sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
S = Path(__file__).parent
OG = Path('../ComplicatedBees-fork/src/main/resources/assets/complicated_bees/textures/block')
NEW = Path('../ComplicatedBees-fork/branding/retex/gyro_mell')
labs = pickle.load(open(S / 'kinlabels_b.pkl', 'rb'))
names = sys.argv[2].split(',') if len(sys.argv) > 2 else list(labs)
try: F = ImageFont.truetype('arial.ttf', 13)
except OSError: F = ImageFont.load_default()
Z = 5; cell = 16 * Z; colw = 3 * cell + 3 * 16 + 40; rowh = cell + 34
cols = 2; rows = (len(names) + cols - 1) // cols
im = Image.new('RGBA', (cols * colw + 20, rows * rowh + 30), (34, 34, 38, 255)); d = ImageDraw.Draw(im)
d.text((12, 8), 'old  |  vanilla kin  |  new        (1x under each)', font=F, fill=(200, 200, 200))
for i, n in enumerate(names):
    x0 = 12 + (i % cols) * colw; y0 = 30 + (i // cols) * rowh
    d.text((x0, y0), n.split('/')[-1], font=F, fill=(255, 215, 140))
    srcs = [OG / (n.split('/', 1)[1] if False else n + '.png'), S / 'kin_b' / (n + '.png'), NEW / (n + '.png')]
    for j, p in enumerate(srcs):
        t = Image.open(p).convert('RGBA').crop((0, 0, 16, 16))
        x = x0 + j * (cell + 22); y = y0 + 16
        im.alpha_composite(t.resize((cell, cell), Image.NEAREST), (x, y))
        im.alpha_composite(t, (x + cell + 3, y + cell - 16))
im.save(sys.argv[1]); print(im.size)
