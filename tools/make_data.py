"""Writes every blockstate, model, item definition, loot table, recipe, recipe advancement,
tag and English name for Dramatic Doors Reborn. Run from the repo root: python3 tools/make_data.py"""
import json
import os

NS = 'dramaticdoors'
RES = 'common/src/main/resources'
WOODS = ['oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry', 'pale_oak', 'poplar',
         'bamboo', 'crimson', 'warped']
COPPER = ['copper', 'exposed_copper', 'weathered_copper', 'oxidized_copper']
METALS = ['iron'] + COPPER + ['waxed_' + c for c in COPPER]
ALL = WOODS + METALS
HERE = os.path.dirname(os.path.abspath(__file__))


def write(path, data):
    full = os.path.join(RES, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, 'w') as f:
        json.dump(data, f, indent=2)
        f.write('\n')


def tex(t):
    """Waxed copper looks the same as unwaxed copper."""
    return t[len('waxed_'):] if t.startswith('waxed_') else t


def title(t):
    return ' '.join(w.capitalize() for w in t.split('_'))


tall_template = open(os.path.join(HERE, 'tall_blockstate_template.json')).read()
short_template = open(os.path.join(HERE, 'short_blockstate_template.json')).read()
lang = {'itemGroup.dramaticdoors': 'Dramatic Doors'}

for t in ALL:
    tall, short = f'tall_{t}_door', f'short_{t}_door'
    tt = tex(t)

    # Blockstates (same layout as the original mod).
    write(f'assets/{NS}/blockstates/{tall}.json', json.loads(tall_template.replace('tall_oak_door', tall)))
    write(f'assets/{NS}/blockstates/{short}.json', json.loads(short_template.replace('short_oak_door', short)))

    # Block models. Bottom and top thirds reuse the vanilla door models.
    textures = {'bottom': f'{NS}:block/tall_{tt}_door_bottom', 'middle': f'{NS}:block/tall_{tt}_door_middle',
                'top': f'{NS}:block/tall_{tt}_door_top'}
    for part, parent in [('bottom', 'minecraft:block/door_bottom'), ('middle', f'{NS}:block/door_middle'),
                         ('top', 'minecraft:block/door_top')]:
        for side in ['left', 'right']:
            for suffix in ['', '_open']:
                write(f'assets/{NS}/models/block/{tall}_{part}_{side}{suffix}.json',
                      {'parent': f'{parent}_{side}{suffix}', 'textures': textures})
    for side in ['left', 'right']:
        for suffix in ['', '_open']:
            write(f'assets/{NS}/models/block/{short}_{side}{suffix}.json',
                  {'parent': f'{NS}:block/door_short_{side}{suffix}', 'textures': {'texture': f'{NS}:block/short_{tt}_door'}})

    # Items.
    for name, icon in [(tall, f'tall_{tt}_door'), (short, f'short_{tt}_door')]:
        write(f'assets/{NS}/models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/{icon}'}})
        write(f'assets/{NS}/items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:item/{name}'}})

    # Loot: a tall door drops from its bottom third only.
    def loot(name, state):
        entry = {'type': 'minecraft:item', 'name': f'{NS}:{name}'}
        if state:
            entry['condition'] = {'type': 'minecraft:match_block', 'blocks': f'{NS}:{name}', 'state': state}
        return {'type': 'minecraft:block', 'pools': [{'condition': {'type': 'minecraft:survives_explosion'},
                'entries': [entry], 'rolls': 1}], 'random_sequence': f'{NS}:blocks/{name}'}
    write(f'data/{NS}/loot_table/blocks/{tall}.json', loot(tall, {'third': 'lower'}))
    write(f'data/{NS}/loot_table/blocks/{short}.json', loot(short, None))

    # Recipes: three doors stacked make two tall doors; the stonecutter cuts one door into two short ones.
    door = f'minecraft:{t}_door'
    group = 'tall_wooden_door' if t in WOODS else f'tall_{t}_door'
    recipes = {
        tall: {'type': 'minecraft:crafting_shaped', 'category': 'redstone', 'group': group,
               'key': {'#': door}, 'pattern': ['#', '#', '#'], 'result': {'count': 2, 'id': f'{NS}:{tall}'}},
        short: {'type': 'minecraft:stonecutting', 'ingredient': door, 'result': {'count': 2, 'id': f'{NS}:{short}'}},
    }
    if t.startswith('waxed_'):
        for kind in ['tall', 'short']:
            recipes[f'{kind}_{t}_door_from_honeycomb'] = {
                'type': 'minecraft:crafting_shapeless', 'category': 'redstone', 'group': f'{kind}_{t}_door',
                'ingredients': [f'{NS}:{kind}_{tt}_door', 'minecraft:honeycomb'], 'result': {'id': f'{NS}:{kind}_{t}_door'}}
    for rid, recipe in recipes.items():
        write(f'data/{NS}/recipe/{rid}.json', recipe)
        trigger_item = 'minecraft:honeycomb' if rid.endswith('honeycomb') else door
        write(f'data/{NS}/advancement/recipes/redstone/{rid}.json', {
            'parent': 'minecraft:recipes/root',
            'criteria': {
                'has_door': {'conditions': {'items': [{'items': trigger_item}]}, 'trigger': 'minecraft:inventory_changed'},
                'has_the_recipe': {'conditions': {'recipes': f'{NS}:{rid}'}, 'trigger': 'minecraft:recipe_unlocked'}},
            'requirements': [['has_the_recipe', 'has_door']],
            'rewards': {'recipes': [f'{NS}:{rid}']}})

    lang[f'block.{NS}.{tall}'] = f'Tall {title(t)} Door'
    lang[f'block.{NS}.{short}'] = f'Short {title(t)} Door'


def ids(types, kinds=('tall', 'short')):
    return [f'{NS}:{k}_{t}_door' for k in kinds for t in types]


tag = lambda values: {'replace': False, 'values': values}
wooden = ids(WOODS)
copper = ids(COPPER + ['waxed_' + c for c in COPPER])
for kind in ['block', 'item']:
    write(f'data/minecraft/tags/{kind}/wooden_doors.json', tag(wooden))
    write(f'data/minecraft/tags/{kind}/doors.json', tag(wooden + copper + ids(['iron'])))
    write(f'data/{NS}/tags/{kind}/tall_doors.json', tag(ids(ALL, ('tall',))))
    write(f'data/{NS}/tags/{kind}/short_doors.json', tag(ids(ALL, ('short',))))
write('data/minecraft/tags/block/mob_interactable_doors.json', tag(copper))
write('data/minecraft/tags/block/mineable/pickaxe.json', tag(copper + ids(['iron'])))
write('data/minecraft/tags/item/non_flammable_wood.json', tag(ids(['crimson', 'warped'])))

write(f'assets/{NS}/lang/en_us.json', lang)
print(f'{len(ALL)} door types, {len(lang) - 1} blocks')

# Russian and Chinese names carried over from the original mod (poplar is English only for now).
for code in ['ru_ru', 'zh_cn']:
    with open(os.path.join(HERE, 'lang', f'{code}.json'), encoding='utf-8') as f:
        names = json.load(f)
    full = os.path.join(RES, f'assets/{NS}/lang/{code}.json')
    with open(full, 'w', encoding='utf-8') as f:
        json.dump(names, f, ensure_ascii=False, indent=2)
        f.write('\n')
