"""The eight lands, with matching climate, soil, lights and discovery entries."""
from dataclasses import dataclass
import json


@dataclass(frozen=True)
class Land:
    name: str
    landmark: str
    story: str
    icon: str
    temperature: float
    rain: float
    colors: str  # Sky, air haze, water haze, water, turf, leaves.
    particle: str = ''
    ground: str = ''


LANDS = (
    Land('oreo_grove', 'first_flower', 'The First Flower holds the last trace of his fire.',
         'cookie', .72, .63, '87c6ff e7ddff a2ebe4 adf1f5 76dfb4 45cfad'),
    Land('milkglass_coast', 'milkglass_crescent', 'When the world broke, a crescent of white fire struck the sea.',
         'calcite', .65, .78, '8fd7f8 fff9de 95e5ff 6ddae7 caeabc 9adac8',
         'white_ash', 'calcite smooth_quartz diorite'),
    Land('split_peaks', 'twin_spires', 'The miner emerged from the split as Oreo, clad in black stone.',
         'polished_blackstone', .54, .32, '987bb2 d5a1a2 83668f 686494 91808e 7b5563',
         'ash', 'basalt blackstone tuff'),
    Land('sugarfall', 'frozen_tear', 'A drop of the broken seal hangs frozen above the ice.',
         'blue_ice', -.42, .81, '80adfb f1faff 8ed7fc 6bace4 c7eeff a0dce2',
         'snowflake', 'snow_block packed_ice calcite'),
    Land('ember_crust', 'amber_crater', 'The crust still burns where the amber meteor fell.',
         'honeycomb_block', 1.85, 0, 'e89266 f1b06a b38061 db854b e69442 b45932',
         'crimson_spore', 'red_sandstone orange_terracotta brown_terracotta'),
    Land('mint_hollow', 'mint_arch', 'Roots grew across the fracture and locked into an arch.',
         'warped_wart_block', .67, .95, '70c8c0 bdfbe4 49d5ae 38d8bd 36cba0 20aa85',
         'warped_spore', 'moss_block moss_block prismarine'),
    Land('berry_reach', 'berry_beacon', 'Three flashes from the beacon. Oreo knew his lost brother’s signal.',
         'sweet_berries', .78, .84, 'db8edb fbc4eb d583c4 bb6fae e67fa7 c33e85',
         'cherry_leaves', 'pink_terracotta pink_terracotta clay'),
    Land('starlight_shelf', 'starlight_bridge', 'He drew the last thread from his chest. The bridge lit beneath his feet.',
         'amethyst_shard', .33, .35, '56458a 9387be 5545a7 786ecd 888ce0 936ce7',
         'end_rod', 'deepslate smooth_basalt amethyst_block')
)
LAND_TAG = '#lastact:eight_lands'


def biome_source():
    """Tile vanilla's climate space. Ignore depth to keep the lands intact below ground."""
    regions = []

    def band(i, c, e=(-2, 2), t=(-2, 2), h=(-2, 2), w=(-2, 2)):
        regions.append({'biome': 'lastact:'+LANDS[i].name, 'parameters': {
            'continentalness': c, 'erosion': e, 'temperature': t, 'humidity': h,
            'depth': [-2, 2], 'weirdness': w, 'offset': 0}})

    # The coast follows the sea floor. Inland ridgelines split into three altitudes.
    band(1, (-2, -.132))
    band(3, (.25, 2), (-2, -.256))
    band(2, (.105, .25), (-2, -.135))
    band(2, (.25, 2), (-.256, -.135))
    band(7, (.34, 2), (-.135, 2))
    # Climate in the foothills and the lowlands creates broad, walkable patches.
    for c, e in [((-.132, .105), (-2, 2)), ((.105, .34), (-.135, 2))]:
        band(3, c, e, (-2, -.1))
        band(5, c, e, (-.1, .27), (-2, .195))
        # River valleys cut through the hot crust. Give the river to the coast
        # so small craters stay visible above the water on the starter seed.
        for index, w in ((4, (-2, -.08)), (1, (-.08, .08)), (4, (.08, 2))):
            band(index, c, e, (.27, 2), (-2, -.02), w)
        band(6, c, e, (-.1, .47), (.195, 2))
        band(0, c, e, (.27, .47), (-.02, .195))
        band(0, c, e, (.47, 2), (-.02, 2))
    return {'type': 'minecraft:multi_noise', 'biomes': regions}


def biomes(data, common):
    data('tags/worldgen/biome/eight_lands', {'values': ['lastact:'+land.name for land in LANDS]})
    for land in LANDS:
        sky, fog, mist, water, grass, leaves = ['#'+v for v in land.colors.split()]
        attrs = {'minecraft:visual/sky_color': sky, 'minecraft:visual/fog_color': fog,
                 'minecraft:visual/water_fog_color': mist}
        if land.particle:
            attrs['minecraft:visual/ambient_particles'] = [
                {'particle': {'type': 'minecraft:'+land.particle},
                 'probability': .0005 if land.name == 'starlight_shelf' else .0016}]
        features = [list(step) for step in common['features']]
        if land.ground:
            # Small inclusions follow the surface, retaining patches of soil for trees and animals.
            name = land.name+'_soil'
            stones = land.ground.split()
            target = 'grass_block dirt stone gravel sand clay'
            data('worldgen/configured_feature/'+name, {'type': 'minecraft:disk', 'config': {
                'radius': {'type': 'minecraft:uniform', 'min_inclusive': 2, 'max_inclusive': 5},
                'half_height': 2,
                'state_provider': {'fallback': {'type': 'minecraft:weighted_state_provider',
                    'entries': [{'weight': n, 'data': {'Name': 'minecraft:'+stone}}
                                for stone, n in zip(stones, (9, 4, 1))]}, 'rules': []},
                'target': {'type': 'minecraft:matching_blocks',
                           'blocks': ['minecraft:'+v for v in target.split()]}}})
            data('worldgen/placed_feature/'+name, {'feature': 'lastact:'+name, 'placement': [
                {'type': 'minecraft:count', 'count': 4},
                {'type': 'minecraft:in_square'},
                {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR_WG'},
                {'type': 'minecraft:biome'}]})
            features[6].append('lastact:'+name)
        if land.name == 'berry_reach':
            features[9].extend(['minecraft:flower_cherry', 'minecraft:patch_berry_common'])
        data('worldgen/biome/'+land.name, {
            **common, 'attributes': attrs, 'features': features,
            'effects': {'water_color': water, 'grass_color': grass, 'foliage_color': leaves},
            'temperature': land.temperature, 'has_precipitation': land.rain > 0, 'downfall': land.rain})


def discoveries(data, function, arrival):
    def at(**where):
        return {'trigger': 'minecraft:location', 'conditions': {
            'player': [{'condition': 'minecraft:location_check', 'predicate': where}]}}

    def display(item, title, text, frame='task'):
        return {'icon': {'id': 'minecraft:'+item, 'count': 1}, 'title': title,
                'description': text, 'frame': frame, 'announce_to_chat': False}

    parent = 'lastact:grove/arrival'
    root = display('iron_pickaxe', 'The Last Thread',
                   'A young miner broke the seal of white fire between two layers of black stone. The world split into eight.')
    root.update(background='minecraft:gui/advancements/backgrounds/adventure', show_toast=False)
    data('advancement/grove/arrival', {'criteria': {'grove': at(biomes=LAND_TAG)}, 'display': root,
        'rewards': {'function': parent, 'recipes': ['lastact:grove_cookies']}})
    function('grove/arrival', arrival)

    all_lands = {}
    for land in LANDS:
        title = land.name.replace('_', ' ').title()
        entry = 'grove/visit/'+land.name
        all_lands[land.name] = at(biomes='lastact:'+land.name)
        data('advancement/'+entry, {'parent': parent, 'criteria': {'visit': all_lands[land.name]},
            'display': display(land.icon, title, land.story)})
        name = land.landmark.replace('_', ' ').title()
        site = {'parent': 'lastact:'+entry, 'criteria': {'site': at(structures='lastact:'+land.landmark)},
                'display': display('sea_lantern', name, 'Find the light in '+title+'.', 'goal')}
        if land.landmark == 'first_flower':
            site['rewards'] = {'function': 'lastact:grove/pulse'}
            site['display']['description'] = 'Three flashes from the flower. Oreo survived.'
            site['display']['hidden'] = True
        data('advancement/grove/find/'+land.landmark, site)

    # Scheduled functions lose the caller. Tag just this flower's inert marker
    # for the 18-tick signal, rechecking its lantern before every flash.
    function('grove/pulse', [
        'execute as @e[type=minecraft:marker,tag=lastact.flower,sort=nearest,distance=..64,limit=1] '
        'at @s if block ~ ~ ~ minecraft:sea_lantern run function lastact:grove/signal'])
    function('grove/signal', [
        'tag @s add lastact.pulsing',
        'function lastact:grove/heartbeat',
        'schedule function lastact:grove/echo 9t replace',
        'schedule function lastact:grove/final_echo 18t replace'])
    markers = '@e[type=minecraft:marker,tag=lastact.flower,tag=lastact.pulsing]'
    function('grove/echo', [
        'execute in minecraft:overworld as '+markers+' at @s if block ~ ~ ~ minecraft:sea_lantern '
        'run function lastact:grove/heartbeat'])
    function('grove/final_echo', [
        'function lastact:grove/echo',
        'execute in minecraft:overworld run tag '+markers+' remove lastact.pulsing'])
    function('grove/heartbeat', [
        'particle minecraft:flash{color:-1} ~ ~ ~ 0 0 0 0 1 force @a[distance=..68]',
        'particle minecraft:end_rod ~ ~ ~ 1.2 1.2 1.2 0.07 24 force @a[distance=..68]',
        'playsound minecraft:block.amethyst_block.chime ambient @a[distance=..68] ~ ~ ~ 2 1.3 0.6'])
    data('advancement/grove/eight_lands', {'parent': parent, 'criteria': all_lands,
        'display': display('sea_lantern', 'Eight Lands, One Heart',
                           'Oreo gave up his fire to bind the eight lands. Visit them all to carry his light.', 'challenge'),
        'rewards': {'experience': 200, 'function': 'lastact:grove/eight_lands'}})
    name = json.dumps({'text': 'Oreo’s Heart', 'color': '#81ffdc', 'italic': False}, ensure_ascii=False)
    function('grove/eight_lands', [
        'give @s minecraft:sea_lantern[minecraft:custom_name='+name+',minecraft:enchantment_glint_override=true] 1',
        'effect give @s minecraft:night_vision 120 0 true',
        'effect give @s minecraft:glowing 30 0 true',
        'particle minecraft:end_rod ~ ~1 ~ 1.2 0.8 1.2 0.05 48 normal @s',
        'playsound minecraft:block.beacon.activate player @s ~ ~ ~ 0.65 1.5'])
