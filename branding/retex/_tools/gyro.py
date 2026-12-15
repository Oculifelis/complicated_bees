"""Wave 3: gyrofuge and mellarium multiblock parts. Same per-material reshade as the wave 2 machine faces:
gyrofuge casing on the steel ramp with stone grain, mellarium casing on the apiary wood ramp with oak grain.
Saturated unit icons and screens keep their colours."""
import pickle
from pathlib import Path
S = Path(__file__).parent
src = open(S / 'blocks.py', encoding='utf-8').read().split('\nT = {}')[0]
exec(src)
OUT = Path('../ComplicatedBees-fork/branding/retex/gyro_mell')
T = {}
names = [l.strip()[6:-4] for l in open('../_handoff/cb-og-textures.txt')
         if l.startswith('block/gyrofuge/') or l.startswith('block/mellarium/')]
for n in names:
    grey = 'STEEL'
    T[n] = (machine(n, grey), B('smooth_stone' if n.startswith('gyrofuge') else 'oak_planks'), 'CB layout, vanilla ramps + grain')
for n, (im, kin, lab) in T.items():
    p = OUT / (n + '.png'); p.parent.mkdir(parents=True, exist_ok=True); im.save(p)
    k = S / 'kin_b' / (n + '.png'); k.parent.mkdir(parents=True, exist_ok=True); kin.save(k)
labs = pickle.load(open(S / 'kinlabels_b.pkl', 'rb')); labs.update({n: lab for n, (_, _, lab) in T.items()})
pickle.dump(labs, open(S / 'kinlabels_b.pkl', 'wb'))
print(len(T), 'written')
