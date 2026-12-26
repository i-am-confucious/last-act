"""Build the standalone Oreo Grove data pack. No game extracts or install paths."""
from pathlib import Path
import json
import sys


def generate(root):
    def emit(path, obj):
        p = root/path
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_bytes((json.dumps(obj, separators=(',', ':'), ensure_ascii=False)+'\n').encode())

    def data(path, obj):
        emit('data/lastact/'+path+'.json', obj)

    def function(path, lines):
        p = root/('data/lastact/function/'+path+'.mcfunction')
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_bytes(('\n'.join(lines)+'\n').encode())

    def mc(names):
        return ['minecraft:'+s for s in names.split()]

    emit('pack.mcmeta', {'pack': {'description': 'Oreo Grove • Giant wafers and cookie herds',
                                  'min_format': [94, 1], 'max_format': [94, 1]}})
    grove = 'lastact:oreo_grove'
    # Keep all custom data inside the new save. Dimensions are selected only for this preset.
    def dimension(world, settings, source):
        return {'type': 'minecraft:'+world,
                'generator': {'type': 'minecraft:noise', 'settings': 'minecraft:'+settings, 'biome_source': source}}

    data('worldgen/world_preset/oreo_grove', {'dimensions': {
        'minecraft:overworld': dimension('overworld', 'overworld', {'type':'minecraft:fixed', 'biome':grove}),
        'minecraft:the_nether': dimension('the_nether', 'nether', {'type':'minecraft:multi_noise', 'preset':'minecraft:nether'}),
        'minecraft:the_end': dimension('the_end', 'end', {'type':'minecraft:the_end'})}})
    # Sparse flowering understory, with harvestable dark oak stems and hanging glow berries.
    def solid(name, **props):
        return {'type':'minecraft:simple_state_provider',
                'state':{'Name':'minecraft:'+name, **({'Properties':props} if props else {})}}

    def placement(name, count):
        data('worldgen/placed_feature/'+name, {
            'feature':'lastact:'+name, 'placement':[
                {'type':'minecraft:count','count':count},
                {'type':'minecraft:in_square'},
                {'type':'minecraft:surface_water_depth_filter','max_water_depth':0},
                {'type':'minecraft:heightmap','heightmap':'OCEAN_FLOOR'},
                {'type':'minecraft:block_predicate_filter','predicate':{
                    'type':'minecraft:matching_blocks','offset':[0,-1,0],
                    'blocks':mc('grass_block dirt rooted_dirt coarse_dirt moss_block')}},
                {'type':'minecraft:biome'}]})

    data('worldgen/configured_feature/mint_parasol', {'type':'minecraft:tree','config':{
        'trunk_placer': {'type':'minecraft:straight_trunk_placer','base_height':4,'height_rand_a':2,'height_rand_b':2},
        'trunk_provider': solid('dark_oak_log', axis='y'),
        'foliage_placer': {'type':'minecraft:blob_foliage_placer','radius':2,'offset':0,'height':2},
        'foliage_provider': solid('oak_leaves',distance='7',persistent='false',waterlogged='false'),
        'dirt_provider': solid('dirt'), 'minimum_size':{'type':'minecraft:two_layers_feature_size',
                                                       'limit':1,'lower_size':0,'upper_size':1},
        'decorators':[{'type':'minecraft:attached_to_leaves','probability':0.095,'exclusion_radius_xz':2,
                       'exclusion_radius_y':2,'block_provider':solid('cave_vines',berries='true',age='25'),
                       'required_empty_blocks':2,'directions':['down']}],
        'force_dirt':False, 'ignore_vines':True}})
    placement('mint_parasol', 2)

    # Cream-centred biscuit buds with luminous tips among the larger jigsaw plants.
    data('worldgen/configured_feature/sandwich_bud', {'type':'minecraft:block_column','config':{
        'allowed_placement':{'type':'minecraft:matching_blocks','blocks':'minecraft:air'},
        'direction':'up','prioritize_tip':False,
        'layers':[{'height':h,'provider':solid(name)} for h,name in
                  [({'type':'minecraft:uniform','min_inclusive':1,'max_inclusive':3},'stripped_warped_stem'),
                   (1,'dark_oak_wood'), (1,'pearlescent_froglight'), (1,'dark_oak_wood')]]}})
    placement('sandwich_bud', 1)

    def spawn(name, weight, lo, hi):
        return {'type':'minecraft:'+name,'weight':weight,'minCount':lo,'maxCount':hi}

    # The order of shared features must remain compatible with the vanilla feature sorter.
    data('worldgen/biome/oreo_grove', {
        'attributes': {'minecraft:visual/sky_color':'#87c6ff','minecraft:visual/water_fog_color':'#a2ebe4',
                       'minecraft:visual/fog_color':'#e7ddff'},
        'effects':{'water_color':'#adf1f5','grass_color':'#76dfb4','foliage_color':'#45cfad'},
        'has_precipitation':True,'temperature':0.72,'downfall':0.63,'creature_spawn_probability':0.37,
        'carvers':mc('cave cave_extra_underground canyon'), 'spawn_costs':{},
        'features':[[],mc('lake_lava_underground'),mc('amethyst_geode'),mc('monster_room monster_room_deep'),[],[],
                    mc('ore_dirt ore_gravel ore_granite_upper ore_granite_lower ore_diorite_upper ore_diorite_lower '
                       'ore_andesite_upper ore_andesite_lower ore_tuff ore_coal_upper ore_coal_lower ore_iron_upper '
                       'ore_iron_middle ore_iron_small ore_gold ore_gold_lower ore_redstone ore_redstone_lower '
                       'ore_diamond ore_diamond_medium ore_diamond_large ore_diamond_buried ore_lapis ore_lapis_buried '
                       'ore_copper underwater_magma disk_sand disk_clay disk_gravel'),[],mc('spring_water spring_lava'),
                    mc('glow_lichen')+['lastact:mint_parasol','lastact:sandwich_bud']+
                    mc('flower_plains patch_grass_plain brown_mushroom_normal red_mushroom_normal patch_pumpkin '
                       'patch_sugar_cane patch_firefly_bush_near_water'),mc('freeze_top_layer')],
        'spawners':{'creature':[spawn('cow',10,2,4),spawn('pig',9,2,4),spawn('chicken',9,3,5),spawn('sheep',2,2,3)],
                    'monster':[spawn('zombie',80,2,4),spawn('skeleton',60,2,3),spawn('spider',60,1,3),
                               spawn('creeper',36,1,2),spawn('enderman',10,1,2)],
                    'ambient':[spawn('bat',10,1,4)],'water_ambient':[spawn('salmon',7,3,5)],
                    'underground_water_creature':[spawn('glow_squid',8,2,4)]}})

    # The tag extension is local to this save. Vanilla food, breeding and growth still work.
    animals = [('cow','Creme Cow','jump_boost',4,'Jump Boost','slime.jump','#81ffdc'),
               ('pig','Wafer Pig','speed',1,'Speed','rabbit.jump','#8edbff'),
               ('chicken','Crumb Chicken','slow_falling',0,'Slow Falling','chicken.egg','#ffacd3')]
    first = ['give @s minecraft:cookie 24']
    for animal, name, power, amp, title, sound, color in animals:
        data(animal+'_variant/grove', {
            'asset_id':'lastact:entity/grove/'+animal,
            'spawn_conditions':[{'priority':10,'condition':{'type':'minecraft:biome','biomes':grove}}]})
        emit('data/minecraft/tags/item/'+animal+'_food.json',{'replace':False,'values':['minecraft:cookie']})
        feed = 'grove/feed_'+animal
        data('advancement/'+feed,{'criteria':{'feed':{
            'trigger':'minecraft:player_interacted_with_entity','conditions':{
                'item':{'items':'minecraft:cookie'},
                'entity':[{'condition':'minecraft:entity_properties','entity':'this','predicate':{
                    'type':'minecraft:'+animal,'location':{'biomes':grove}}}]}}},
            'rewards':{'function':'lastact:'+feed}})
        function(feed,[
            'advancement revoke @s only lastact:'+feed,
            f'effect give @s minecraft:{power} 30 {amp} false',
            f'playsound minecraft:entity.{sound} player @s ~ ~ ~ 0.7 1.35',
            'particle minecraft:happy_villager ~ ~1 ~ 0.65 0.5 0.65 0.03 14 normal @s',
            'title @s actionbar '+json.dumps({'text':name+'  •  '+title+'  30s','color':color},ensure_ascii=False)])
        # Spread the three animals across the clearing. Fall back to the spawn point on unusual terrain.
        summon='summon minecraft:'+animal+' ~ ~ ~ {variant:"lastact:grove",PersistenceRequired:1b,' \
               +'Rotation:[180f,0f],CustomName:{text:"'+name+'",color:"'+color+'"}}'
        x={'cow':2, 'pig':0, 'chicken':-2}[animal]
        function('grove/meet_'+animal,[
            f'execute positioned ~{x} ~ ~3 positioned over motion_blocking_no_leaves '
            'if block ~ ~-1 ~ minecraft:grass_block if block ~ ~ ~ minecraft:air '
            'if block ~ ~1 ~ minecraft:air run return run '+summon,
            summon])
        first.append('function lastact:grove/meet_'+animal)
    data('recipe/grove_cookies',{'type':'minecraft:crafting_shapeless','category':'misc',
        'ingredients':mc('wheat dark_oak_log'),'result':{'id':'minecraft:cookie','count':8}})
    data('advancement/grove/arrival',{'criteria':{'grove':{'trigger':'minecraft:location','conditions':{
        'player':[{'condition':'minecraft:location_check','predicate':{'biomes':grove}}]}}},
        'rewards':{'function':'lastact:grove/arrival','recipes':['lastact:grove_cookies']}})
    function('grove/arrival',first)


if __name__ == '__main__':
    generate(Path(sys.argv[1]))
