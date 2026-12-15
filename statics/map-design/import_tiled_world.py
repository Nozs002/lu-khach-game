"""Export world.tmj without changing its art, positions or tile flip flags."""
import json
import math
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def monster_spawn_zones(layers, size):
    zones = []
    for layer in layers:
        if layer['name'] != 'monster_spawns':
            continue

        for obj in layer.get('objects', []):
            props = {p['name']: p['value'] for p in obj.get('properties', [])}
            if props.get('enabled', True) is False:
                continue

            def coordinate(value):
                return value / size

            x, y = coordinate(obj.get('x')), coordinate(obj.get('y'))
            width = coordinate(obj.get('width'))
            height = coordinate(obj.get('height'))
            geometry = dict(type='rectangle', x=x, y=y, width=width, height=height)
            zones.append(dict(objectId=obj['id'], zoneId=props['zoneId'],
                              monsterType=props['monsterType'], maxAlive=props['maxAlive'],
                              respawnSeconds=props['respawnSeconds'], aggroRadius=props['aggroRadius'],
                              leashRadius=props['leashRadius'], geometry=geometry))
    return zones


def npc_spawns(layers, size, collision):
    npcs = []
    for layer in layers:
        if layer['name'] != 'npcs':
            continue

        for obj in layer.get('objects', []):
            props = {p['name']: p['value'] for p in obj.get('properties', [])}

            if not props.get('enabled', True):
                continue

            radius = props.get('interactionRadius')
            facing = props.get('facing', 'down')
            x, y = math.floor(obj['x'] / size), math.floor(obj['y'] / size)
            npcs.append(dict(objectId=obj['id'], npcId=props['npcId'], displayName=props['displayName'],
                             characterId=props['characterId'], interactionType=props['interactionType'],
                             dialogueId=props['dialogueId'], interactionRadius=radius, facing=facing, x=x, y=y))
    return npcs


def convert(world):

    width, height = world['width'], world['height']
    size = world['tilewidth']

    layers = world['layers']

    # xuất ma trận vật cản
    collision_layer = next(layer for layer in layers if layer['name'] == 'collision')
    collision = []
    for y in range(height):
        row = []
        for gid in collision_layer['data'][y * width:(y + 1) * width]:
            row.append(int(bool(gid)))
        collision.append(row)

    spawns = []
    for layer in layers:
        if layer['type'] != 'objectgroup':
            continue
        for obj in layer['objects']:
            if (obj.get('class') or obj.get('type')) != 'spawn':
                continue
            x, y = math.floor(obj['x'] / size), math.floor(obj['y'] / size)
            spawns.append({'x': x, 'y': y})
    return dict(width=width, height=height, tileSize=size, collision=collision, spawns=spawns,
                monsterSpawns=monster_spawn_zones(layers, size), npcs=npc_spawns(layers, size, collision))


def main():
    source = ROOT / 'source/common/maps/world.tmj'
    world = json.loads(source.read_text(encoding='utf-8'))
    runtime = convert(world)
    output = ROOT / 'source/client/public/assets/maps/tiled'
    output.mkdir(parents=True, exist_ok=True)
    tilesets = []
    for tileset in world['tilesets']:
        image = (source.parent / tileset['image']).resolve()
        shutil.copy2(image, output / image.name)
        tilesets.append({**tileset, 'image': '/assets/maps/tiled/' + image.name})

    client = {**runtime, 'tilesets': tilesets, 'layers': [layer for layer in world['layers'] if layer['type'] == 'tilelayer' and layer['name'] != 'collision']}

    for path, data in [(ROOT / 'source/client/src/data/world.generated.json', client), (ROOT / 'source/server/src/main/resources/maps/world.generated.json', runtime)]:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(data, separators=(',', ':')), encoding='utf-8')

    classes = ROOT / 'source/server/target/classes'
    if classes.is_dir():
        compiled_map = classes / 'maps/world.generated.json'
        compiled_map.parent.mkdir(parents=True, exist_ok=True)
        compiled_map.write_text(json.dumps(runtime, separators=(',', ':')), encoding='utf-8')
    print(f'Imported {runtime["width"]} x {runtime["height"]}; {len(runtime["spawns"])} spawn(s), '
          f'{len(runtime["monsterSpawns"])} monster zone(s), {len(runtime["npcs"])} NPC(s), '
          f'{sum(map(sum, runtime["collision"]))} blocked cells')


if __name__ == '__main__':
    main()
