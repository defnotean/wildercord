"""Inventory finish. Apply once after the base artists have written their source frames."""
from math import cos, pi
from PIL import Image, ImageDraw
from inscription_art import mix
import armory_art
import keepsake_art
import jewelcraft_art
import fieldkit_art
import block_collection_art

INK = (16,12,28)
GOLD = (226,158,65)
IVORY = (255,249,207)
SILVER = (175,207,225)
WOOD = (135,69,46)

# Each staff head is drawn around the socket at 21,11. Its negative space
# distinguishes it even with the crystal hidden behind a cooldown overlay.
CROWNS = {
    'fire': [(15,14),(13,7),(18,10),(18,4),(22,7),(27,1),(26,7),(30,5),(28,12),(21,16)],
    'frost': [(16,15),(12,6),(19,9),(23,1),(25,7),(31,9),(23,13),(26,19)],
    'earth': [(12,9),(17,3),(26,3),(30,9),(23,18),(16,18)],
    'arcane': [(12,11),(18,6),(21,1),(24,6),(30,10),(24,14),(21,19),(18,14)],
    'storm': [(13,12),(23,1),(22,7),(30,5),(19,20),(20,13)],
    'wind': [(12,15),(14,4),(18,10),(24,2),(29,1),(24,9),(30,8),(24,14),(19,15)],
    'life': [(14,16),(12,7),(18,11),(19,5),(28,1),(26,10),(21,13),(29,13),(23,17)],
    'void': [(12,11),(15,5),(22,2),(18,8),(21,13),(27,11),(30,6),(29,14),(23,18),(17,17)],
    'time': [(12,7),(18,1),(20,9),(29,12),(23,18),(19,12)],
    'blood': [(13,13),(15,7),(26,1),(28,11),(24,16),(18,18)],
}


def crystal(pen, x, y, size, color, pulse):
    x0,y0,x1,y1 = x-size,y-size,x+size,y+size
    pen.polygon([(x0,y),(x,y0),(x1,y),(x,y1)],mix(INK,color,.45),INK)
    pen.polygon([(x0+1,y),(x,y0+1),(x1-1,y),(x,y1-1)],color)
    pen.polygon([(x,y),(x1-1,y),(x,y1-1)],mix(INK,color,.68))
    pen.line([(x0+1,y),(x,y0+1),(x+1,y0+2)],mix(color,IVORY,.8))
    pen.rectangle((x-1,y-1,x,y),mix(color,IVORY,.5+pulse*.5))


def staff(element, color, greater, pulse):
    im = Image.new('RGBA',(32,32))
    pen = ImageDraw.Draw(im)
    metal = GOLD if greater else SILVER
    shaft = mix(INK,color,.29) if greater else WOOD
    for w,fill in [(5,INK),(3,shaft),(1,mix(shaft,metal,.55))]:
        pen.line((3,28,21,10),fill,w)
    for i in (4,8,11,15):
        pen.line((i-1,30-i,i+1,32-i),metal,2)
    if greater:
        pen.line((13,12,11,19,7,21),INK,3)
        pen.line((13,12,11,19,7,21),color)
        pen.line((20,17,18,23),metal,2)
        crystal(pen,18,24,2,color,pulse)
    points = CROWNS[element]
    pen.polygon(points,mix(INK,color,.42),INK)
    for i,(x,y) in enumerate(points):
        a,b = points[i-1]
        pen.polygon([(a,b),(x,y),(20,11)],mix(INK,metal,.34 if x<a else .7))
        pen.line((a,b,x,y),INK)
        if b>y:
            pen.line((a+1,b,x+1,y+1),mix(metal,IVORY,.45))
    if element=='void':
        pen.ellipse((19,3,28,11),(0,0,0,0))
    crystal(pen,21,10,6 if greater else 4,color,pulse)
    crystal(pen,3,28,3,color,pulse)
    if greater:
        for x,y in ((12,4),(28,18)):
            pen.line((x-1,y,x+1,y),color)
            pen.line((x,y-2,x,y+2),color)
            pen.point((x,y),IVORY)
    return im


def write(g):
    base = g.ASSETS / 'textures/item'
    armory_art.write(g)
    keepsake_art.equipment(g)
    for name in ('sacred_pig_map','sacred_pig_left_nipple'):
        g.item_model(name,name)
        g.write_json(g.ASSETS / ('items/'+name+'.json'),{'model':{
            'type':'minecraft:model', 'model':'wildercord:item/'+name}})
        g.save(Image.open(g.ROOT / 'art/items' / (name+'.png')).convert('RGBA'),base/(name+'.png'))
    for path in sorted(base.rglob('*.png')):
        if path.parent.name == 'placed' or (path.parent.name == 'rune' and path.stem != 'silent'):
            continue
        with Image.open(path) as image:
            src = image.convert('RGBA')
        size = src.width
        assert size in (16,32) and src.height % size == 0, path
        count = src.height//size
        result = Image.new('RGBA',(32,32*count))
        for i in range(count):
            frame = src.crop((0,i*size,size,(i+1)*size))
            name = path.stem
            if name.endswith('_staff'):
                element = name.removeprefix('greater_').removesuffix('_staff')
                art = staff(element,g.ELEMENT_COLOR[element],name.startswith('greater_'),(1-cos(2*pi*i/count))/2)
            elif path.parent.name=='master_blade' or (path.parent==base and name in armory_art.BLADES):
                art = armory_art.blade_icon(name,crystal)
            elif name in armory_art.STAMPS:
                art = armory_art.pole_icon(name,crystal)
            elif name == 'mana_crystal':
                art = Image.new('RGBA',(32,32))
                pen = ImageDraw.Draw(art)
                phase = (1-cos(2*pi*i/count))/2
                crystal(pen,15,15,14,(121,90,245),phase)
                pen.line((6,16,15,4,21,14,15,27,6,16), (203,177,255))
                crystal(pen,15,15,7,(93,208,255),phase)
                crystal(pen,26,6,3,(203,176,255),phase)
            else:
                phase = (1-cos(2*pi*i/count))/2
                art = (keepsake_art.special(path,frame,crystal,phase)
                       or jewelcraft_art.draw(path,crystal,phase)
                       or fieldkit_art.field(path,crystal))
                if art is None:
                    raise ValueError(f"No inventory design for {path.relative_to(base)}")
            result.paste(art,(0,i*32))
        result.save(path)
    block_collection_art.write(g,crystal)
