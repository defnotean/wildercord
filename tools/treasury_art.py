"""Native item pixels. Only the timed strip lengths come from the gameplay artists."""
from math import cos, pi
from PIL import Image
import armory_art
import blade_school
import block_collection_art
import egg_art
import folio_art
import keepsake_art
import lapidary_art
import plate_armor
import provision_art
import reagent_art
import staff_art
import supplies_art

RELICS = set(armory_art.SPECIAL) | {
    'mana_crystal','giant_heart','wisp_lantern','keepers_hourglass','cinder_heart',
}


def icon(name, phase):
    if name.endswith('_dumpling'):
        import pleated
        return pleated.BUNS[name][1]()
    if name.startswith('street_meal_'):
        import school_meals
        return school_meals.COOKS[name][1]()
    if name in ('sun_carp','river_carp'):
        import flying_carp
        return flying_carp.sun() if name == 'sun_carp' else flying_carp.river()
    if name == 'pocket_monsoon':
        import rain_art
        return rain_art.monsoon()
    if name == 'feast_lantern':
        import feast_art
        return feast_art.lantern()
    if name in ('deepwater_conch','skywake_conch'):
        import sounding_art
        return sounding_art.deep() if name == 'deepwater_conch' else sounding_art.sky()
    if name == 'rusks_bell':
        import rusks_bell
        return rusks_bell.draw()
    if name == 'courier_satchel' or name.startswith('recovered/'):
        import recovered_art
        return recovered_art.draw('satchel' if name == 'courier_satchel' else name.split('/')[1])
    if name.endswith('_staff'):
        return staff_art.draw(name,phase)
    if name.startswith('master_blade/') or name in RELICS:
        return blade_school.draw(name,phase)
    if name in lapidary_art.NAMES:
        return lapidary_art.draw(name,phase)
    if name.endswith('_spawn_egg'):
        return egg_art.shell(name.removesuffix('_spawn_egg'))
    for module in (plate_armor,provision_art,reagent_art,supplies_art):
        if name in module.NAMES:
            return module.draw(name)
    if name in folio_art.NAMES or name.startswith(('breathing_manual/','manual_page/','technique_scroll/')):
        return folio_art.draw(name,phase)
    raise ValueError(f"No inventory design for {name}")


def strip(name, count):
    result = Image.new('RGBA',(32,32*count))
    for i in range(count):
        art = icon(name,(1-cos(2*pi*i/count))/2)
        assert art.size == (32,32) and art.getbbox(), name
        result.paste(art,(0,i*32))
    return result


def write(g):
    base = g.ASSETS / 'textures/item'
    armory_art.write(g)
    keepsake_art.equipment(g)
    for name in ('sacred_pig_map','sacred_pig_left_nipple'):
        g.item_model(name,name)
        g.write_json(g.ASSETS / ('items/'+name+'.json'),{'model':{
            'type':'minecraft:model', 'model':'wildercord:item/'+name}})
        g.save(icon(name,0),base/(name+'.png'))
    for path in sorted(base.rglob('*.png')):
        if path.parent.name == 'placed' or (path.parent.name == 'rune' and path.stem != 'silent'):
            continue
        with Image.open(path) as image:
            width,height = image.size
        assert width in (16,32) and height % width == 0, path
        name = path.relative_to(base).with_suffix('').as_posix()
        strip(name,height//width).save(path)
    block_collection_art.write(g)
