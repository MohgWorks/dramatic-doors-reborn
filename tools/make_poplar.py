"""Builds the poplar door textures (poplar is new since the original mod) from the vanilla
poplar door. Usage: python3 make_poplar.py <vanilla assets/minecraft/textures dir> <mod textures dir>"""
import sys
from PIL import Image
import numpy as np

vanilla, out = sys.argv[1], sys.argv[2]
top = np.array(Image.open(f'{vanilla}/block/poplar_door_top.png').convert('RGBA'))
bottom = np.array(Image.open(f'{vanilla}/block/poplar_door_bottom.png').convert('RGBA'))
C = np.concatenate([top, bottom])  # the vanilla door as one 16x32 picture


def rows(*idx):
    return np.stack([C[i] for i in idx])


# Tall door: keep the window and handle at the top, repeat the herringbone below it.
tall = {
    'top': C[0:16].copy(),
    'middle': rows(*range(16, 28), *range(20, 24)),
    'bottom': rows(*range(20, 24), *range(20, 32)),
}
for name, a in tall.items():
    Image.fromarray(a).save(f'{out}/block/tall_poplar_door_{name}.png')

# Short door: top frame, herringbone, bottom frame, with the handle moved down into it.
short = rows(0, 1, 22, 23, *range(20, 32))
handle_rows = range(13, 18)
for i, r in enumerate(handle_rows):
    for x in range(10, 16):
        px = C[r, x]
        if px[3] and px[:3].sum() < 200:  # the dark handle pixels
            short[5 + i, x] = px
Image.fromarray(short).save(f'{out}/block/short_poplar_door.png')

# Items: squash the doors into 16x16 icons the way the original mod's icons look.
full = np.concatenate([tall['top'], tall['middle'], tall['bottom']])
icon = np.zeros((16, 16, 4), np.uint8)
icon[:, 4:12] = np.array(Image.fromarray(full).resize((8, 16), Image.BOX))
icon[:, 4:12, 3] = np.where(full[1::3][:, 1::2, 3] > 0, 255, 0)
icon[:, 4] = full[::3, 0]  # keep the hinges crisp
icon[:, 11] = full[::3, 15]
Image.fromarray(icon).save(f'{out}/item/tall_poplar_door.png')
icon = np.zeros((16, 16, 4), np.uint8)
small = short[np.linspace(0, 15, 11).round().astype(int)][:, np.linspace(0, 15, 11).round().astype(int)]
icon[3:14, 2:13] = small
Image.fromarray(icon).save(f'{out}/item/short_poplar_door.png')
