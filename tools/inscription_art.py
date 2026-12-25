"""Shared stroke drawings for cast seals and faceted rune jewellery."""
from math import cos, pi
from pathlib import Path
import rune_glyphs
from PIL import Image, ImageDraw, ImageFilter, ImageChops

TABLE = Path(__file__).resolve().parents[1] / 'src/main/resources/wildercord-strokes.txt'


def drawings():
    result = {}
    for line in TABLE.read_text().splitlines():
        if line.startswith('#') or not line.strip() or len(line.split()) == 1:
            continue
        name, code = line.split()
        assert name not in result and code[0] in "RDSFWTBCPO", line
        strokes = []
        for path in code[1:].split('.'):
            assert len(path) >= 4 and len(path) % 2 == 0 and set(path) <= set('012345678'), line
            strokes.append([(int(x), int(y)) for x, y in zip(path[::2], path[1::2])])
        result[name] = strokes
    return result


def stroke_mask(paths, scale, origin, width, size):
    mask = Image.new('L', (size, size))
    pen = ImageDraw.Draw(mask)
    for path in paths:
        points = [(round(origin + x*scale), round(origin + y*scale)) for x, y in path]
        pen.line(points, fill=255, width=width, joint='curve')
        if width > 1:
            for x, y in points:
                pen.rectangle((x, y, x+1, y+1), fill=255)
    return mask


def marks_for(paths, fused):
    parts = [paths[:1], paths[1:]] if fused else [paths]
    masks = [stroke_mask(part, 1.625, 1, 1, 16) for part in parts]
    if fused:
        masks[0] = ImageChops.subtract(masks[0], masks[1])
    return [{(x, y) for y in range(16) for x in range(16) if mask.getpixel((x, y))} for mask in masks]


def mix(a, b, f):
    return tuple(round(i+(j-i)*f) for i, j in zip(a,b))


# Each ramp has its own hue shift between the table, bevel and light return.
# The last two colors are the cast of the lettering and its incandescent core.
GLASS = {
    'fire':     '430115 760413 b60615 ef180e ff7642 ffae14 fffa8d',
    'frost':    '070f53 062693 0646ce 1672fa 5ac9ff 62f5ff f1ffff',
    'storm':    '532805 965000 c67c00 f6b200 ffe351 fffe42 ffffe5',
    'blood':    '380626 61001a 960621 cf0d37 ff4771 ff7247 fff9ad',
    'life':     '062e24 075523 06822e 05b952 5ff87f 7eff9f f4ffda',
    'time':     '53210a 8e3805 bf5307 ec8007 ffc547 ffce53 fffbd2',
    'arcane':   '390543 620353 960775 cf1db2 ff70ea ff93e6 fffff0',
    'wind':     '033342 005972 027c98 0bb4c7 59fafe 4feefb f1ffff',
    'earth':    '2e1612 48251a 74402c b87551 e79b64 ffc388 fff4d9',
    'void':     '1e0d37 2e0f5a 511a8b 8739d2 b17efa d485fa ffeffd',
    'shape':    '001e2a 013632 00574e 00837a 10d7aa 8affdb ffffe7',
    'modifier': '532608 843507 b95006 e87603 f6b339 ffca35 fffedf',
    'link':     '370735 68083e 970754 cd156f ff719e ff9bbd fffde9',
}


def palette(key):
    return [tuple(bytes.fromhex(value)) for value in GLASS[key].split()]


def crest(name):
    """Pictograms for the first spells learned at the scribing desk."""
    mask = Image.new('L',(32,32))
    p = ImageDraw.Draw(mask)
    if name == 'fire':
        p.polygon([(13,25),(9,23),(8,21),(8,17),(11,12),(11,16),
                   (13,15),(13,12),(16,8),(16,5),(19,8),(20,11),(19,15),
                   (21,16),(22,13),(24,17),(24,21),(21,24),(18,25),
                   (20,21),(19,18),(17,19),(16,15),(13,19),(12,22)],255)
    elif name == 'frost':
        for start,end in [((16,6),(16,25)),((8,11),(24,20)),((8,20),(24,11))]:
            p.line([start,end],255,2)
        for x,y in [(6,1),(-6,-1)]:
            p.line((13,15-x,16,15-x+2*y,19,15-x),255,2)
        for x,d in [(9,1),(23,-1)]:
            for y,b in [(11,1),(20,-1)]:
                p.line((x+3*d,y-2*b,x+3*d,y+2*b,x,y+3*b),255,1)
    elif name == 'lightning':
        p.polygon([(23,5),(18,14),(24,14),(10,26),(15,17),(8,17),(18,6)],255)
    elif name == 'rend':
        for i in (0,5,10):
            p.polygon([(15+i,7),(12+i,16),(6+i,24),(9+i,15)],255)
    elif name == 'heal':
        pts = [(16,23),(8,15),(8,12),(10,10),(13,10),(16,13),(19,10),(22,10),(24,12),(24,15),(16,23)]
        p.line(pts,255,2,joint='curve')
        p.rectangle((15,22,16,23),255)
    elif name == 'rewind':
        for y in (12,20):
            p.polygon([(8,y),(14,y-4),(14,y-1),(23,y-1),(23,y+1),(14,y+1),(14,y+4)],255)
    elif name == 'haste':
        p.polygon([(7,24),(9,17),(13,13),(22,10),(26,7),(24,11),(13,16),
                   (10,21),(9,24)],255)
        p.polygon([(12,18),(22,14),(20,17)],255)
        p.polygon([(11,21),(18,19),(15,21)],255)
    elif name == 'time_skip':
        p.ellipse((7,7,24,24),outline=255,width=2)
        p.line((15,10,15,16,19,18),255,2)
        for x,y in ((10,11),(21,11),(11,20),(20,20),(9,15),(22,15),(15,22)):
            p.point((x,y),255)
    elif name == 'stasis':
        p.line((9,8,22,8,22,11,10,21,10,23,22,23,22,21,10,11,10,8),255,2,joint='curve')
        p.polygon([(11,11),(21,11),(16,12)],255)
        p.polygon([(11,22),(16,21),(21,22)],255)
    elif name == 'levitate':
        p.polygon([(8,13),(16,5),(24,13),(17,10),(17,16),(15,17),(15,10)],255)
        p.line((10,15,7,18,8,20,12,20,22,17,24,15),255,2)
        p.line((10,25,12,23,22,20,24,18),255,2)
    elif name == 'meteor':
        p.polygon([(8,17),(20,7),(18,12),(26,6),(19,15),(25,12),(16,23)],255)
        p.ellipse((7,14,17,24),255)
        p.ellipse((10,17,14,21),0)
    elif name == 'shield':
        p.line((8,11,12,10,16,7,20,10,23,11,23,16,21,20,16,24,11,20,8,16,8,11),255,2,joint='curve')
    elif name == 'bolt':
        p.polygon([(7,15),(19,14),(14,9),(25,16),(14,23),(19,18),(6,17)],255)
        p.line((9,11,14,12),255)
        p.line((9,21,14,20),255)
    elif name == 'self':
        p.line((7,23,8,20,13,17,11,15,11,11,14,8,17,8,20,11,20,15,18,17,23,20,24,23),255,2,joint='curve')
        p.line((8,23,23,23),255)
    elif name == 'burst':
        p.polygon([(16,5),(18,13),(23,9),(19,15),(26,16),(19,18),(23,23),(18,20),
                   (16,26),(14,20),(9,23),(13,18),(5,16),(13,15),(9,9),(14,13)],255)
    elif name == 'homing':
        for x,dx in ((9,4),(23,-4)):
            for y,dy in ((9,4),(23,-4)):
                p.line((x+dx,y,x,y,x,y+dy),255,2)
        p.ellipse((14,14,18,18),255)
    else:
        return rune_glyphs.draw(name)
    return mask


# Young caster, chisel and join marks have different cuts to distinguish them
# when the spell hotbar desaturates during cooldown.
CUTS = {
    'effect': [(11,1),(20,1),(27,6),(30,12),(30,19),(26,25),(21,29),(10,29),(5,25),(1,19),(1,12),(4,6)],
    'shape': [(10,1),(21,1),(28,7),(30,11),(30,20),(27,25),(21,29),(10,29),(4,25),(1,20),(1,11),(3,7)],
    'modifier': [(8,1),(23,1),(28,5),(30,8),(30,22),(28,25),(23,29),(8,29),(3,25),(1,22),(1,8),(3,5)],
    'link': [(12,1),(19,1),(29,5),(29,11),(30,20),(27,25),(19,29),(12,29),(4,25),(1,20),(2,11),(2,5)]
}


def stone(r, paths, color, second, tier, phase):
    name = r['path']
    key = r['element'] or r['family']
    values = palette('blood' if name == 'meteor' else key)
    cut = CUTS[r['family']]
    icon = Image.new('RGBA',(32,32))
    pen = ImageDraw.Draw(icon)
    trim = (16,7,24)
    pen.polygon([(x,y+1) for x,y in cut],trim)

    def scaled(scale):
        return [(round(15.5+(x-15.5)*scale),round(15+(y-15)*scale)) for x,y in cut]

    pen.polygon(cut,values[0],trim)
    rim,table = scaled(.92),scaled(.69)
    for i,index in enumerate((4,3,2,1,1,2,1,2,2,3,4,4)):
        pen.polygon([rim[i-1],rim[i],table[i]],values[index])
        pen.polygon([rim[i-1],table[i-1],table[i]],values[max(0,index-1)])
    pen.polygon(table,values[1])
    pen.polygon(table[8:]+[table[0],table[1],table[9]],mix(values[1],values[2],.48))
    pen.line(rim[10:]+rim[:2],values[4])
    pen.line(table[2:9],values[2])
    pen.line(rim[5:8],values[3])
    # Incandescent reflections in opposing corners. No neutral-gold setting.
    pen.polygon([(4,9),(9,4),(12,3),(13,5),(8,9)],mix(values[4],(255,255,255),.68+phase*.29))
    pen.line((5,8,10,3,12,3),(255,255,255),2)
    pen.line((17,3,20,3,22,5),values[3])
    pen.line((23,26,27,22),values[4])
    if second:
        # The cleaved bevel of a fusion exposes the second material.
        pen.polygon([table[3],rim[3],rim[4],rim[5],rim[6],table[6],table[5],table[4]],
                    mix(values[0],second,.77))
        pen.line(rim[3:7],mix(second,(255,255,255),.38))
    for i in range(tier):
        x = 17-tier*2+i*4
        pen.rectangle((x-1,27,x+1,29),values[0])
        pen.rectangle((x-1,27,x,28),values[6])
    mark = crest(name)

    def light(mask, tint, k):
        icon.paste(tint,(0,0,32,32),mask.point(lambda a: int(k*a)))

    light(mark.filter(ImageFilter.MaxFilter(7)),values[3],.025)
    light(mark.filter(ImageFilter.MaxFilter(5)),values[3],.05)
    light(mark.filter(ImageFilter.MaxFilter(3)),values[4],.09+phase*.13)
    light(mark.filter(ImageFilter.GaussianBlur(.64)),values[5],.23)
    light(mark,values[5],1)
    # Leave breathing room in solid shapes without reducing the stroke mask.
    body = mix(values[5],values[6],.88+phase*.12)
    light(mark,body,1)
    if name in ('lightning','fire','meteor','burst','haste','bolt'):
        light(mark.filter(ImageFilter.MinFilter(3)),values[6],1)
        if name == 'fire':
            pen.polygon([(11,21),(11,17),(14,18),(16,13),(17,16),(19,19),
                         (18,21),(16,18),(13,22)],values[5])
    return icon


def frames(r, tier, paths, color, second):
    count = 12 if tier >= 3 else 1
    return [stone(r, paths, color, second, tier, (1-cos(2*pi*i/count))/2) for i in range(count)]
