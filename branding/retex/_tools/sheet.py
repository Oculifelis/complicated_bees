import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
T=Path('../ComplicatedBees-fork/src/main/resources/assets/complicated_bees/textures')
names=[l.strip() for l in open('../_handoff/cb-og-textures.txt') if l.startswith(sys.argv[2])]
F=ImageFont.truetype('arial.ttf',12); sc=6; cols=8; cw=16*sc+30; ch=16*sc+30
im=Image.new('RGBA',(cols*cw,((len(names)+cols-1)//cols)*ch),(40,40,44,255)); d=ImageDraw.Draw(im)
for i,n in enumerate(names):
    t=Image.open(T/n).convert('RGBA'); t=t.crop((0,0,t.width,min(t.height,t.width)))
    t=t.resize((16*sc,16*sc),Image.NEAREST); x=(i%cols)*cw+15; y=(i//cols)*ch+4
    im.alpha_composite(t,(x,y)); d.text((x,y+16*sc+2),Path(n).stem[:18],font=F,fill=(220,220,220))
im.save(sys.argv[1])
