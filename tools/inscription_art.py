"""Shared stroke drawings for cast seals and faceted rune jewellery."""
from math import cos, pi
from pathlib import Path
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


# The four cuts leave a 17-pixel square for the writing. The bail and bottom
# facets sit outside it so that they read against light and dark GUI slots.
CUTS = {
    'shape': [(7,2),(24,2),(29,7),(29,24),(24,29),(7,29),(2,24),(2,7)],
    'effect': [(15,0),(26,4),(29,9),(28,24),(16,30),(15,30),(3,24),(2,9),(5,4)],
    'modifier': [(9,1),(22,1),(30,10),(30,20),(22,29),(9,29),(1,20),(1,10)],
    'link': [(4,2),(27,2),(30,6),(28,15),(30,24),(26,29),(5,29),(1,24),(3,15),(1,6)]
}


def stone(r, paths, color, second, tier, phase):
    icon = Image.new("RGBA", (32,32))
    pen = ImageDraw.Draw(icon)
    outline = (14, 10, 24)
    metal = [(142,160,184),(175,159,145),(208,146,80),(239,190,95),(255,215,127)][min(tier,4)]
    metal = mix(metal, color, .24)
    ice = (255,249,220)
    cut = CUTS[r['family']]
    pen.polygon([(x,y+1) for x,y in cut], outline)
    for scale, fill in [(1,outline),(.93,mix(metal,outline,.55)),(.79,metal),(.73,outline)]:
        pts = [(round(15.5+(x-15.5)*scale),round(15+(y-15)*scale)) for x,y in cut]
        pen.polygon(pts,fill)
        if scale == .93:
            inner = [(round(15.5+(x-15.5)*.79),round(15+(y-15)*.79)) for x,y in cut]
            for i,(x,y) in enumerate(pts):
                pen.polygon([pts[i-1],(x,y),inner[i],inner[i-1]], mix(outline,metal,.25+.7*(62-x-y)/62))
            pen.line(pts[-2:]+pts[:2],mix(ice,metal,.38))
    pen.polygon([(6,8),(11,5),(21,5),(25,8),(25,22),(16,26),(6,22)],mix(outline,color,.14))
    pen.polygon([(6,8),(11,5),(21,5),(6,19)],mix(outline,color,.22))
    # Hanging jewel, inset tier studs and engraved shadow.
    for x,y in [(15,3),(15,27)]:
        pen.polygon([(x-3,y),(x,y-2),(x+4,y),(x+1,y+2)],outline)
        pen.rectangle((x-1,y,x+2,y+1), color)
        pen.point((x,y),ice)
    for j in range(min(4,tier)):
        y = 15+3*j-(min(4,tier)-1)*1.5
        for x in (4,27):
            pen.rectangle((x,int(y),x+1,int(y)+1),outline)
            pen.point((x,int(y)),ice)
    mask = stroke_mask(paths,2,7,2,32)
    icon.paste(outline, (0,0,32,32), mask.filter(ImageFilter.MaxFilter(3)))
    for group, ink in [(paths[:1],color),(paths[1:],second or color)]:
        layer = stroke_mask(group,2,7,2,32)
        icon.paste(mix(ink,ice,.15+phase*.5), (0,0,32,32), layer)
        shine = stroke_mask(group,2,7,1,32)
        icon.paste(mix(ink,ice,.62+phase*.35), (0,0,32,32), shine)
    return icon


def frames(r, tier, paths, color, second):
    count = 12 if tier >= 3 else 1
    return [stone(r, paths, color, second, tier, (1-cos(2*pi*i/count))/2) for i in range(count)]

