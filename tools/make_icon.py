"""Mod icon: MohgWorks framed badge with a tall oak door and a short oak door.
Run from the repo root: python3 tools/make_icon.py"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import px

T = 'common/src/main/resources/assets/dramaticdoors/textures/block/'
def load(name):
    return Image.open(T + name).convert('RGBA')

tall = Image.new('RGBA', (16, 48))
for i, part in enumerate(['top', 'middle', 'bottom']):
    tall.paste(load(f'tall_oak_door_{part}.png'), (0, i * 16))
tall = tall.resize((8, 24), Image.NEAREST)
short = load('short_oak_door.png').resize((8, 8), Image.NEAREST)

art = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
art.alpha_composite(tall, (0, 0))
art.alpha_composite(short, (10, 16))
art = art.crop(art.getbbox())
canvas = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); canvas.alpha_composite(art, (0, 0))

icon = px.badge(rim=(150, 98, 46), light=(214, 160, 92), shadow=(102, 64, 30))
margins = px.place_centered(icon, canvas)
print(margins)
assert margins['left'] == margins['right'] and margins['top'] == margins['bottom'] and margins['frame_symmetric']
out = sys.argv[1] if len(sys.argv) > 1 else 'docs'
os.makedirs(out, exist_ok=True)
icon.resize((512, 512), Image.NEAREST).save(f'{out}/icon-512.png')
icon.resize((256, 256), Image.NEAREST).save(f'{out}/icon-256.png')
icon.resize((128, 128), Image.NEAREST).save('common/src/main/resources/dramaticdoors.png')
